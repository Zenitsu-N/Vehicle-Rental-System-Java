import com.formdev.flatlaf.FlatDarkLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;

/**
 * RentalUI.java
 * Java Swing GUI for the Vehicle Rental System.
 * Styled with FlatLaf Dark theme for modern and premium visuals.
 * Provides controls to add vehicles, view available vehicles, rent vehicles, and return vehicles.
 */
public class RentalUI extends JFrame {

    // Components for Adding Vehicles
    private JComboBox<String> typeComboBox;
    private JTextField idField;
    private JTextField modelField;
    private JTextField baseRateField;
    private JButton addBtn;

    // Components for Viewing Available Vehicles
    private JTable vehicleTable;
    private DefaultTableModel tableModel;

    // Components for Renting Vehicles
    private JTextField rentIdField;
    private JTextField rentDaysField;
    private JButton rentBtn;

    // Components for Returning Vehicles
    private JTextField returnIdField;
    private JButton returnBtn;

    public RentalUI() {
        // Set Frame Properties
        setTitle("Elite Wheels - Vehicle Rental System");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen
        setLayout(new BorderLayout(10, 10));

        // Initialize Database Manager and tables
        DatabaseManager.initializeDatabase();

        // 1. Header Panel
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // 2. Left Sidebar (Management Form: Add & Return)
        JPanel sidebarPanel = createSidebarPanel();
        add(sidebarPanel, BorderLayout.WEST);

        // 3. Center Panel (Table Listing of Available Vehicles)
        JPanel centerPanel = createCenterTablePanel();
        add(centerPanel, BorderLayout.CENTER);

        // 4. Bottom Panel (Rental Calculation and Action)
        JPanel bottomPanel = createBottomActionPanel();
        add(bottomPanel, BorderLayout.SOUTH);

        // Populate Table with Initial Data
        refreshVehicleTable();

        // Add Table Selection Listener to autofill Selected Vehicle ID
        vehicleTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting() && vehicleTable.getSelectedRow() != -1) {
                    int selectedRow = vehicleTable.getSelectedRow();
                    String selectedId = tableModel.getValueAt(selectedRow, 0).toString();
                    rentIdField.setText(selectedId);
                }
            }
        });
    }

    /**
     * Creates the modern header banner panel.
     */
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(30, 30, 30));
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("ELITE WHEELS");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(new Color(224, 224, 224));

        JLabel subtitleLabel = new JLabel("Next-Gen Premium Vehicle Rental Management Console");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(150, 150, 150));

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(subtitleLabel, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Creates the sidebar panel containing the Add and Return vehicle forms.
     */
    private JPanel createSidebarPanel() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(10, 15, 10, 10));
        sidebar.setPreferredSize(new Dimension(320, 0));

        // === Add Vehicle Panel ===
        JPanel addPanel = new JPanel(new GridBagLayout());
        addPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "ADD NEW VEHICLE",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12), new Color(92, 107, 192)
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Type Selector
        gbc.gridx = 0; gbc.gridy = 0;
        addPanel.add(new JLabel("Vehicle Type:"), gbc);
        gbc.gridx = 1;
        typeComboBox = new JComboBox<>(new String[]{"Car", "Bike"});
        addPanel.add(typeComboBox, gbc);

        // Row 1: Vehicle ID
        gbc.gridx = 0; gbc.gridy = 1;
        addPanel.add(new JLabel("Vehicle ID:"), gbc);
        gbc.gridx = 1;
        idField = new JTextField();
        addPanel.add(idField, gbc);

        // Row 2: Model
        gbc.gridx = 0; gbc.gridy = 2;
        addPanel.add(new JLabel("Model Name:"), gbc);
        gbc.gridx = 1;
        modelField = new JTextField();
        addPanel.add(modelField, gbc);

        // Row 3: Base Rate
        gbc.gridx = 0; gbc.gridy = 3;
        addPanel.add(new JLabel("Base Rate ($/day):"), gbc);
        gbc.gridx = 1;
        baseRateField = new JTextField();
        addPanel.add(baseRateField, gbc);

        // Row 4: Add Button
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        addBtn = new JButton("Add Vehicle");
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        addBtn.addActionListener(new AddVehicleAction());
        addPanel.add(addBtn, gbc);

        // === Return Vehicle Panel ===
        JPanel returnPanel = new JPanel(new GridBagLayout());
        returnPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "RETURN VEHICLE",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12), new Color(92, 107, 192)
        ));
        GridBagConstraints returnGbc = new GridBagConstraints();
        returnGbc.insets = new Insets(6, 6, 6, 6);
        returnGbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Vehicle ID
        returnGbc.gridx = 0; returnGbc.gridy = 0;
        returnPanel.add(new JLabel("Vehicle ID:"), returnGbc);
        returnGbc.gridx = 1;
        returnIdField = new JTextField();
        returnPanel.add(returnIdField, returnGbc);

        // Row 1: Return Button
        returnGbc.gridx = 0; returnGbc.gridy = 1;
        returnGbc.gridwidth = 2;
        returnBtn = new JButton("Process Return");
        returnBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        returnBtn.addActionListener(new ReturnVehicleAction());
        returnPanel.add(returnBtn, returnGbc);

        // Combine on Sidebar
        sidebar.add(addPanel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));
        sidebar.add(returnPanel);
        sidebar.add(Box.createVerticalGlue()); // Keeps components aligned top

        return sidebar;
    }

    /**
     * Creates the table panel to show all available vehicles.
     */
    private JPanel createCenterTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "AVAILABLE VEHICLES",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12), new Color(92, 107, 192)
        ));

        // Columns
        String[] columns = {"Vehicle ID", "Model Name", "Type", "Base Rate ($/day)", "Pricing Details"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // read-only table cells
            }
        };

        vehicleTable = new JTable(tableModel);
        vehicleTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        vehicleTable.setRowHeight(25);
        vehicleTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        vehicleTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(vehicleTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Creates the bottom operations panel for renting a selected vehicle.
     */
    private JPanel createBottomActionPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(10, 15, 15, 15));

        JPanel rentPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        rentPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "RENTAL OPERATIONS",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12), new Color(92, 107, 192)
        ));

        rentPanel.add(new JLabel("Selected Vehicle ID:"));
        rentIdField = new JTextField(12);
        rentPanel.add(rentIdField);

        rentPanel.add(new JLabel("Rental Duration (Days):"));
        rentDaysField = new JTextField(6);
        rentPanel.add(rentDaysField);

        rentBtn = new JButton("Calculate & Rent");
        rentBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        rentBtn.addActionListener(new RentVehicleAction());
        rentPanel.add(rentBtn);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        panel.add(rentPanel, gbc);

        return panel;
    }

    /**
     * Refreshes the table with the list of available vehicles from the SQLite database.
     */
    private void refreshVehicleTable() {
        try {
            tableModel.setRowCount(0); // clear existing rows
            List<Vehicle> availableVehicles = DatabaseManager.fetchAvailableVehicles();
            for (Vehicle vehicle : availableVehicles) {
                String type = (vehicle instanceof Car) ? "Car" : "Bike";
                String details = (vehicle instanceof Car) ? "+$15.00 flat Insurance Fee" : "Flat Daily Rate";
                tableModel.addRow(new Object[]{
                        vehicle.getVehicleId(),
                        vehicle.getModel(),
                        type,
                        String.format("$%.2f", vehicle.getBaseRate()),
                        details
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Database Error while fetching vehicles:\n" + e.getMessage(),
                    "Database Connection Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==========================================
    // ACTION LISTENERS
    // ==========================================

    /**
     * Action handler for adding a new vehicle.
     */
    private class AddVehicleAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String type = (String) typeComboBox.getSelectedItem();
            String id = idField.getText().trim();
            String model = modelField.getText().trim();
            String rateStr = baseRateField.getText().trim();

            try {
                // Validation checks
                if (id.isEmpty() || model.isEmpty() || rateStr.isEmpty()) {
                    throw new IllegalArgumentException("All fields (ID, Model, Base Rate) must be filled.");
                }

                double baseRate;
                try {
                    baseRate = Double.parseDouble(rateStr);
                    if (baseRate <= 0) {
                        throw new IllegalArgumentException("Base rate must be a positive number.");
                    }
                } catch (NumberFormatException nfe) {
                    throw new IllegalArgumentException("Base rate must be a valid decimal number.");
                }

                // Check if vehicle ID already exists
                Vehicle existing = DatabaseManager.fetchVehicleById(id);
                if (existing != null) {
                    throw new IllegalArgumentException("A vehicle with ID '" + id + "' already exists.");
                }

                // Create subclass
                Vehicle vehicle;
                if ("Car".equals(type)) {
                    vehicle = new Car(id, model, baseRate, true);
                } else {
                    vehicle = new Bike(id, model, baseRate, true);
                }

                // Persist
                DatabaseManager.insertVehicle(vehicle);

                // UI Cleanup & Refresh
                idField.setText("");
                modelField.setText("");
                baseRateField.setText("");
                refreshVehicleTable();

                JOptionPane.showMessageDialog(RentalUI.this,
                        type + " '" + model + "' added successfully!",
                        "Vehicle Added",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (IllegalArgumentException iae) {
                JOptionPane.showMessageDialog(RentalUI.this,
                        iae.getMessage(),
                        "Validation Error",
                        JOptionPane.WARNING_MESSAGE);
            } catch (SQLException sqle) {
                JOptionPane.showMessageDialog(RentalUI.this,
                        "Database Error while inserting vehicle:\n" + sqle.getMessage(),
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Action handler for renting a vehicle.
     */
    private class RentVehicleAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String vehicleId = rentIdField.getText().trim();
            String daysStr = rentDaysField.getText().trim();

            try {
                // Validation checks
                if (vehicleId.isEmpty()) {
                    throw new IllegalArgumentException("Please select a vehicle or enter a Vehicle ID.");
                }
                if (daysStr.isEmpty()) {
                    throw new IllegalArgumentException("Please enter the number of rental days.");
                }

                int days;
                try {
                    days = Integer.parseInt(daysStr);
                    if (days <= 0) {
                        throw new IllegalArgumentException("Rental days must be a positive integer.");
                    }
                } catch (NumberFormatException nfe) {
                    throw new IllegalArgumentException("Rental days must be a valid whole number.");
                }

                // Fetch vehicle properties from database to calculate pricing polymorphically
                Vehicle vehicle = DatabaseManager.fetchVehicleById(vehicleId);
                if (vehicle == null) {
                    throw new IllegalArgumentException("Vehicle ID '" + vehicleId + "' does not exist.");
                }
                if (!vehicle.isAvailable()) {
                    throw new IllegalArgumentException("Vehicle ID '" + vehicleId + "' is currently rented out.");
                }

                // Calculate cost polymorphically
                double totalCost = vehicle.calculateRentalAmount(days);

                // Show confirmation Dialog
                String type = (vehicle instanceof Car) ? "Car" : "Bike";
                String message = String.format("Rental Details:\n\n" +
                                "Vehicle ID: %s\n" +
                                "Model: %s (%s)\n" +
                                "Daily Base Rate: $%.2f\n" +
                                "Duration: %d day(s)\n" +
                                "Total Cost: $%.2f\n\n" +
                                "Confirm rental booking?",
                        vehicle.getVehicleId(), vehicle.getModel(), type, vehicle.getBaseRate(), days, totalCost);

                int choice = JOptionPane.showConfirmDialog(RentalUI.this,
                        message,
                        "Confirm Rental Booking",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);

                if (choice == JOptionPane.YES_OPTION) {
                    // Update Database status
                    DatabaseManager.updateVehicleAvailability(vehicleId, false);

                    // UI Cleanup & Refresh
                    rentIdField.setText("");
                    rentDaysField.setText("");
                    refreshVehicleTable();

                    JOptionPane.showMessageDialog(RentalUI.this,
                            "Booking confirmed! Enjoy your ride.",
                            "Rental Success",
                            JOptionPane.INFORMATION_MESSAGE);
                }

            } catch (IllegalArgumentException iae) {
                JOptionPane.showMessageDialog(RentalUI.this,
                        iae.getMessage(),
                        "Validation Error",
                        JOptionPane.WARNING_MESSAGE);
            } catch (SQLException sqle) {
                JOptionPane.showMessageDialog(RentalUI.this,
                        "Database Error while processing rental:\n" + sqle.getMessage(),
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Action handler for returning a vehicle.
     */
    private class ReturnVehicleAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String vehicleId = returnIdField.getText().trim();

            try {
                // Validation checks
                if (vehicleId.isEmpty()) {
                    throw new IllegalArgumentException("Please enter a Vehicle ID to return.");
                }

                // Fetch vehicle and confirm it's currently rented
                Vehicle vehicle = DatabaseManager.fetchVehicleById(vehicleId);
                if (vehicle == null) {
                    throw new IllegalArgumentException("Vehicle ID '" + vehicleId + "' does not exist.");
                }
                if (vehicle.isAvailable()) {
                    throw new IllegalArgumentException("Vehicle ID '" + vehicleId + "' is already in stock.");
                }

                // Update Database status
                DatabaseManager.updateVehicleAvailability(vehicleId, true);

                // UI Cleanup & Refresh
                returnIdField.setText("");
                refreshVehicleTable();

                JOptionPane.showMessageDialog(RentalUI.this,
                        "Vehicle '" + vehicle.getModel() + "' (ID: " + vehicleId + ") returned successfully!",
                        "Vehicle Returned",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (IllegalArgumentException iae) {
                JOptionPane.showMessageDialog(RentalUI.this,
                        iae.getMessage(),
                        "Validation Error",
                        JOptionPane.WARNING_MESSAGE);
            } catch (SQLException sqle) {
                JOptionPane.showMessageDialog(RentalUI.this,
                        "Database Error while processing return:\n" + sqle.getMessage(),
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Main entry point of the Vehicle Rental application.
     */
    public static void main(String[] args) {
        // Setup Look and Feel using FlatLaf Dark theme
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (Exception ex) {
            System.err.println("FlatLaf Theme failed to initialize. Falling back to default Look and Feel.");
        }

        // Run GUI in the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new RentalUI().setVisible(true);
            }
        });
    }
}
