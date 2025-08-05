package com.mycompany.busreservationproject;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List; // Explicitly import java.util.List
import java.util.Queue; // Explicitly import java.util.Queue
import java.util.LinkedList; // Explicitly import java.util.LinkedList

import javax.swing.*;
import javax.swing.border.TitledBorder;

import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

public class SeatBooking extends JFrame {

    private JPanel seatPanel;
    private JButton btnBook, btnUndo;
    private JLabel lblInfo;
    private ArrayList<JButton> seatButtons = new ArrayList<>();

    // --- NEW: TaskManager instance to manage actions ---
    private TaskManager taskManager;

    private String selectedBusNumber;
    private String customerEmail;

    // --- NEW: Queue for confirmed bookings (before DB commit) ---
    private Queue<String> confirmedBookingsQueue = new LinkedList<>();

    // --- NEW: Static nested Task class ---
    static class Task {
        enum TaskType {
            RESERVATION,
            CANCELLATION // Though we're mostly using RESERVATION tasks for selection
        }

        private TaskType type;
        private String customer;
        private String busNumber;
        private String seatNumber;

        public Task(TaskType type, String customer, String busNumber, String seatNumber) {
            this.type = type;
            this.customer = customer;
            this.busNumber = busNumber;
            this.seatNumber = seatNumber;
        }

        public TaskType getType() { return type; }
        public String getCustomer() { return customer; }
        public String getBusNumber() { return busNumber; }
        public String getSeatNumber() { return seatNumber; }

        @Override
        public String toString() {
            return "[" + type + "]" +
                   " Customer: " + customer +
                   ", Bus: " + busNumber +
                   ", Seat: " + seatNumber;
        }
    }

    // --- NEW: Static nested TaskManager class ---
    static class TaskManager {
        private Stack<Task> taskStack;

        public TaskManager() {
            taskStack = new Stack<>();
        }

        // Method to push a new seat selection onto the stack
        public void pushSeatSelection(String customer, String busNumber, String seatNumber) {
            Task task = new Task(Task.TaskType.RESERVATION, customer, busNumber, seatNumber);
            taskStack.push(task);
            System.out.println("Pushed selection task: " + task);
        }

        // Method to remove a specific seat selection if user deselects it by clicking again
        public boolean removeSeatSelection(String seatNumber) {
            boolean removed = false;
            removed = taskStack.removeIf(task -> task.getSeatNumber().equals(seatNumber) && task.getType() == Task.TaskType.RESERVATION);
            System.out.println("Removed deselection task for seat " + seatNumber + ". Stack: " + taskStack);
            return removed;
        }
        
        // Method to pop the last seat selection for undo
        public Task popLastSelection() {
            if (!taskStack.isEmpty()) {
                Task lastTask = taskStack.pop();
                System.out.println("Popped last selection: " + lastTask);
                return lastTask;
            }
            return null; // No task to pop
        }

        public boolean isEmpty() {
            return taskStack.isEmpty();
        }
        
        // This method processes all remaining tasks (seats that are yellow)
        // In this context, it will act as the "confirm booking" logic.
        // It will iterate through the buttons directly to get the final list of selected seats
        // and not rely solely on the stack for the *final* list to book.
        // The stack is primarily for undoing *individual selections* before final confirmation.
        // The actual booking logic is handled in bookSelectedSeats().
        // So, this processTasks is more for logging/debugging the LIFO selection sequence if needed.
        public void processAllPendingSelectionsForDebug() {
             System.out.println("\n--- Debugging Pending Selections (LIFO order): ---");
             Stack<Task> tempStack = new Stack<>();
             while(!taskStack.isEmpty()){
                 tempStack.push(taskStack.pop());
             }
             while(!tempStack.isEmpty()){
                 Task task = tempStack.pop();
                 System.out.println("Pending selection from stack (LIFO): " + task);
                 taskStack.push(task); // Push back for consistency
             }
             System.out.println("--- End Debugging ---\n");
        }
    }

    // --- Constructor ---
    public SeatBooking(String busNumber, String email) {
        this.selectedBusNumber = busNumber;
        this.customerEmail = email;
        this.taskManager = new TaskManager(); // Initialize the TaskManager

        setTitle("Seat Booking - Bus " + busNumber);
        setSize(500, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout());

        lblInfo = new JLabel("Select seats for bus: " + busNumber, SwingConstants.CENTER);
        lblInfo.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 16));
        add(lblInfo, BorderLayout.NORTH);

        seatPanel = new JPanel();
        seatPanel.setBorder(new TitledBorder("Seats"));
        add(seatPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        btnBook = new JButton("Confirm Booking");
        btnUndo = new JButton("Undo Last Seat");

        btnBook.setBackground(new Color(0, 102, 102));
        btnBook.setForeground(Color.WHITE);
        btnUndo.setBackground(new Color(153, 0, 0));
        btnUndo.setForeground(Color.WHITE);

        btnBook.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 14));
        btnUndo.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 14));

        bottomPanel.add(btnUndo);
        bottomPanel.add(btnBook);
        add(bottomPanel, BorderLayout.SOUTH);

        createSeatButtons();
        loadBookedSeats();

        btnBook.addActionListener(e -> bookSelectedSeats());
        btnUndo.addActionListener(e -> undoLastSeatSelection());
        
        updateUndoButtonState(); // Initial state
    }

    private void createSeatButtons() {
        seatPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        int seatNumber = 1;

        for (int row = 0; row < 10; row++) {
            for (int col = 0; col < 5; col++) {
                gbc.gridx = col;
                gbc.gridy = row;

                if (col == 2) { // This creates the aisle
                    seatPanel.add(Box.createRigidArea(new Dimension(20, 20)), gbc);
                    continue;
                }

                String seatLabel = "S" + seatNumber;
                JButton btn = new JButton(seatLabel);
                btn.setPreferredSize(new Dimension(60, 40));
                btn.setBackground(Color.GREEN);
                btn.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 12));
                btn.addActionListener(e -> toggleSeatSelection(btn));
                seatButtons.add(btn);
                seatPanel.add(btn, gbc);
                seatNumber++;
            }
        }
    }

    private void toggleSeatSelection(JButton btn) {
        String seatLabel = btn.getText();
        if (btn.getBackground() == Color.GREEN) {
            btn.setBackground(Color.YELLOW); // Mark as selected
            // Push the selection as a task onto the TaskManager's stack
            taskManager.pushSeatSelection(customerEmail, selectedBusNumber, seatLabel);
        } else if (btn.getBackground() == Color.YELLOW) {
            btn.setBackground(Color.GREEN); // Deselect
            // Remove the deselected seat from the TaskManager's stack
            taskManager.removeSeatSelection(seatLabel);
        }
        updateUndoButtonState();
    }

    private void undoLastSeatSelection() {
        Task lastSelectedTask = taskManager.popLastSelection(); // Pop the last selection
        if (lastSelectedTask != null) {
            String seatToUndo = lastSelectedTask.getSeatNumber();
            for (JButton btn : seatButtons) {
                // Ensure we only revert yellow seats that match the undone task
                if (btn.getText().equals(seatToUndo) && btn.getBackground() == Color.YELLOW) {
                    btn.setBackground(Color.GREEN);
                    break;
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "No seats to undo.");
        }
        updateUndoButtonState();
    }

    // Helper method to enable/disable the undo button
    private void updateUndoButtonState() {
        btnUndo.setEnabled(!taskManager.isEmpty());
    }

    private void loadBookedSeats() {
        String url = "jdbc:mysql://localhost:3306/busreservationsystem";
        String user = "root";
        String password = "";

        String query = "SELECT seat_no FROM bookings WHERE bus_number = ?";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, selectedBusNumber);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String bookedSeat = rs.getString("seat_no");
                for (JButton btn : seatButtons) {
                    if (btn.getText().equals(bookedSeat)) {
                        btn.setBackground(Color.RED);
                        btn.setEnabled(false);
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading seats: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "An unexpected error occurred: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void bookSelectedSeats() {
        List<String> seatsToBook = new ArrayList<>();
        for (JButton btn : seatButtons) {
            if (btn.getBackground() == Color.YELLOW) {
                seatsToBook.add(btn.getText());
            }
        }

        if (seatsToBook.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select at least one seat.");
            return;
        }
        
        // Add selected seats to the confirmed bookings queue
        for (String seatLabel : seatsToBook) {
            confirmedBookingsQueue.offer(seatLabel); // Add to the queue
        }

        // Visually update the UI immediately
        for (JButton btn : seatButtons) {
            if (btn.getBackground() == Color.YELLOW) {
                btn.setBackground(Color.RED);
                btn.setEnabled(false);
            }
        }

        // Clear the undo stack for the current booking session
        taskManager = new TaskManager(); // Re-initialize or clear the existing one
        updateUndoButtonState();

        JOptionPane.showMessageDialog(this, "Seats added to processing queue. Processing will begin shortly.");

        // Call the method to process the queue, which will interact with the database
        processConfirmedBookingsQueue();
    }

    private void processConfirmedBookingsQueue() {
        String url = "jdbc:mysql://localhost:3306/busreservationsystem";
        String user = "root";
        String password = "";

        String insertSQL = "INSERT INTO bookings (booking_id, bus_number, seat_no, customer_email, booking_time) VALUES (?, ?, ?, ?, ?)";

        if (confirmedBookingsQueue.isEmpty()) {
            System.out.println("No confirmed bookings to process.");
            return;
        }

        System.out.println("--- Processing Confirmed Bookings Queue ---");
        String batchBookingId = UUID.randomUUID().toString().substring(0, 8); // One ID for the batch
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());

        List<String> successfullyBookedSeats = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {

            while (!confirmedBookingsQueue.isEmpty()) {
                String seatLabel = confirmedBookingsQueue.poll(); // Get and remove from head of queue
                System.out.println("Processing booking for seat: " + seatLabel);

                pstmt.setString(1, batchBookingId);
                pstmt.setString(2, selectedBusNumber);
                pstmt.setString(3, seatLabel);
                pstmt.setString(4, customerEmail);
                pstmt.setString(5, timestamp);
                pstmt.addBatch();
                successfullyBookedSeats.add(seatLabel);
            }

            pstmt.executeBatch();
            
            // Only show success and generate PDF if something was actually booked
            if (!successfullyBookedSeats.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Successfully booked " + successfullyBookedSeats.size() + " seat(s) via queue processing.");
                generatePDFReceipt(batchBookingId, selectedBusNumber, customerEmail, String.join(", ", successfullyBookedSeats), timestamp);
            }


        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error processing confirmed bookings: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "An unexpected error occurred during queue processing: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
        System.out.println("--- Finished Processing Confirmed Bookings Queue ---");
    }

    private void generatePDFReceipt(String bookingId, String busNumber, String customerEmail, String seatList, String timestamp) {
        String message = "Confirm to generate and open PDF receipt with the following details:\n\n" +
                         "Booking ID: " + bookingId + "\n" +
                         "Customer Email: " + customerEmail + "\n" +
                         "Bus Number: " + busNumber + "\n" +
                         "Seats Booked: " + seatList + "\n" +
                         "Booking Time: " + timestamp + "\n\n" +
                         "Do you want to proceed?";

        int confirm = JOptionPane.showConfirmDialog(this, message, "Confirm PDF Generation", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            Document document = new Document();
            try {
                String fileName = "BookingReceipt_" + bookingId + ".pdf";
                PdfWriter.getInstance(document, new FileOutputStream(fileName));
                document.open();

                com.itextpdf.text.Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
                Paragraph title = new Paragraph("Bus Seat Booking Receipt", titleFont);
                title.setAlignment(Element.ALIGN_CENTER);
                title.setSpacingAfter(20);
                document.add(title);

                com.itextpdf.text.Font textFont = FontFactory.getFont(FontFactory.HELVETICA, 12);
                document.add(new Paragraph("Booking ID: " + bookingId, textFont));
                document.add(new Paragraph("Customer Email: " + customerEmail, textFont));
                document.add(new Paragraph("Bus Number: " + busNumber, textFont));
                document.add(new Paragraph("Seats Booked: " + seatList, textFont));
                document.add(new Paragraph("Booking Time: " + timestamp, textFont));

                document.close();
                JOptionPane.showMessageDialog(this, "PDF Receipt generated: " + fileName);

                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(new File(fileName));
                } else {
                    JOptionPane.showMessageDialog(this, "Desktop not supported. Open the PDF manually.");
                }

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Failed to generate PDF: " + e.getMessage(), "PDF Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        } else {
            JOptionPane.showMessageDialog(this, "PDF generation cancelled.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SeatBooking("BUS123", "test@example.com").setVisible(true));
    }
}