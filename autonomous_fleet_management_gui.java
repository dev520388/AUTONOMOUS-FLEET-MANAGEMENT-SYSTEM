import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

/**
 * Autonomous Fleet Management System - Single file Java Swing application
 * Designed for GUVI: single-file, runnable with `java Main` after compilation.
 *
 * Features (simplified, in-memory):
 * - Fleet Manager dashboard: fleet monitoring, route optimization (simulated), logistics
 * - Vehicle Operator dashboard: view vehicle status, send commands (start/stop/reroute)
 * - Maintenance Technician dashboard: schedule & track repairs
 *
 * This is intended as a starter/template you can extend: plug in real telemetry,
 * routing APIs, persistence, and authentication as needed.
 */

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FleetManagementFrame().setVisible(true));
    }
}

// --------------------------- Data Models ---------------------------
class Vehicle {
    String id;
    String model;
    Point location; // simplified as (x,y)
    double batteryPct;
    double healthPct; // 0-100
    long mileage;
    String status; // "idle", "enroute", "charging", "maintenance"
    Date nextMaintenance;

    Vehicle(String id, String model, Point loc, double battery, double health, long mileage, String status) {
        this.id = id;
        this.model = model;
        this.location = loc;
        this.batteryPct = battery;
        this.healthPct = health;
        this.mileage = mileage;
        this.status = status;
        this.nextMaintenance = null;
    }
}

class FleetRepository {
    // In-memory vehicles
    List<Vehicle> vehicles = new ArrayList<>();

    FleetRepository() {
        // create sample fleet
        vehicles.add(new Vehicle("V-1001", "Sedan-A", new Point(10, 20), 78.5, 92.0, 12000, "idle"));
        vehicles.add(new Vehicle("V-1002", "Van-B", new Point(40, 80), 56.0, 68.0, 22000, "enroute"));
        vehicles.add(new Vehicle("V-1003", "SUV-C", new Point(5, 12), 34.0, 45.0, 45000, "maintenance"));
        vehicles.add(new Vehicle("V-1004", "Sedan-D", new Point(60, 10), 90.0, 98.0, 8000, "idle"));
        vehicles.add(new Vehicle("V-1005", "Van-E", new Point(70, 75), 20.0, 55.0, 15000, "charging"));
    }

    List<Vehicle> getAll() { return vehicles; }

    Vehicle findById(String id) {
        for (Vehicle v : vehicles) if (v.id.equals(id)) return v;
        return null;
    }
}

// --------------------------- Main Frame ---------------------------
class FleetManagementFrame extends JFrame {
    FleetRepository repo = new FleetRepository();

    // Shared components
    JTabbedPane tabbedPane = new JTabbedPane();

    FleetManagementFrame() {
        setTitle("Autonomous Fleet Management System - GUVI Demo");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        tabbedPane.addTab("Fleet Manager", new FleetManagerPanel(repo));
        tabbedPane.addTab("Vehicle Operator", new VehicleOperatorPanel(repo));
        tabbedPane.addTab("Maintenance Technician", new MaintenancePanel(repo));

        add(tabbedPane);
    }
}

// --------------------------- Fleet Manager Panel ---------------------------
class FleetManagerPanel extends JPanel {
    FleetRepository repo;
    JTable fleetTable;
    DefaultTableModel fleetTableModel;
    JTextArea activityLog;

    FleetManagerPanel(FleetRepository repo) {
        this.repo = repo;
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(8, 8, 8, 8));

        // Top: Fleet table and controls
        JPanel top = new JPanel(new BorderLayout(8, 8));
        fleetTableModel = new DefaultTableModel(new Object[]{"ID", "Model", "Location", "Battery", "Health", "Mileage", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        fleetTable = new JTable(fleetTableModel);
        refreshFleetTable();
        top.add(new JScrollPane(fleetTable), BorderLayout.CENTER);

        // Controls
        JPanel controls = new JPanel();
        JButton btnRefresh = new JButton("Refresh");
        JButton btnOptimizeRoutes = new JButton("Optimize Routes (Simulated)");
        JButton btnGenerateReport = new JButton("Generate Fleet Report");

        controls.add(btnRefresh);
        controls.add(btnOptimizeRoutes);
        controls.add(btnGenerateReport);
        top.add(controls, BorderLayout.SOUTH);

        add(top, BorderLayout.CENTER);

        // Right: Activity log
        JPanel right = new JPanel(new BorderLayout(6,6));
        right.setPreferredSize(new Dimension(350, 0));
        right.add(new JLabel("Activity & Alerts"), BorderLayout.NORTH);
        activityLog = new JTextArea();
        activityLog.setEditable(false);
        right.add(new JScrollPane(activityLog), BorderLayout.CENTER);
        add(right, BorderLayout.EAST);

        // Button actions
        btnRefresh.addActionListener(e -> { refreshFleetTable(); log("Fleet table refreshed."); });
        btnOptimizeRoutes.addActionListener(e -> optimizeRoutes());
        btnGenerateReport.addActionListener(e -> generateReport());
    }

    void refreshFleetTable() {
        fleetTableModel.setRowCount(0);
        for (Vehicle v : repo.getAll()) {
            fleetTableModel.addRow(new Object[]{v.id, v.model, String.format("(%d,%d)", v.location.x, v.location.y),
                    String.format("%.1f%%", v.batteryPct), String.format("%.1f%%", v.healthPct), v.mileage, v.status});
        }
    }

    void log(String s) {
        activityLog.append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + " - " + s + "\n");
    }

    // Simulated route optimization: assign nearest idle vehicle to each request point.
    void optimizeRoutes() {
        // Input simple set of requests (could be user input; here we simulate)
        java.util.List<Point> requests = Arrays.asList(new Point(15, 25), new Point(55, 20), new Point(65, 70));

        StringBuilder sb = new StringBuilder();
        sb.append("Route Optimization Results:\n");

        List<Vehicle> vehicles = new ArrayList<>(repo.getAll());
        for (Point req : requests) {
            Vehicle best = null;
            double bestDist = Double.MAX_VALUE;
            for (Vehicle v : vehicles) {
                // prefer idle or nearby vehicles, avoid ones in maintenance
                if (v.status.equals("maintenance")) continue;
                double d = v.location.distance(req);
                if (d < bestDist) { bestDist = d; best = v; }
            }
            if (best != null) {
                sb.append(String.format("Assign %s to request at (%d,%d) — distance %.1f\n", best.id, req.x, req.y, bestDist));
                // mark assignment (simulated): set status to enroute
                best.status = "enroute";
                best.location = req; // jump to request for simulation
            } else {
                sb.append(String.format("No available vehicle for request at (%d,%d)\n", req.x, req.y));
            }
        }

        refreshFleetTable();
        log("Route optimization completed.");
        JOptionPane.showMessageDialog(this, sb.toString(), "Optimization", JOptionPane.INFORMATION_MESSAGE);
    }

    void generateReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("Fleet Performance Report\n\n");
        int total = 0; double avgHealth = 0; double avgBattery = 0; long totalMileage = 0;
        for (Vehicle v : repo.getAll()) {
            total++; avgHealth += v.healthPct; avgBattery += v.batteryPct; totalMileage += v.mileage;
        }
        if (total > 0) { avgHealth /= total; avgBattery /= total; }
        sb.append(String.format("Total vehicles: %d\nAverage health: %.1f%%\nAverage battery: %.1f%%\nTotal mileage: %d km\n",
                total, avgHealth, avgBattery, totalMileage));

        // Simple alerts
        sb.append("\nAlerts:\n");
        for (Vehicle v : repo.getAll()) {
            if (v.healthPct < 60) sb.append(String.format("%s requires inspection (health %.1f%%)\n", v.id, v.healthPct));
            if (v.batteryPct < 25) sb.append(String.format("%s low battery (%.1f%%)\n", v.id, v.batteryPct));
        }

        log("Fleet report generated.");

        JTextArea ta = new JTextArea(sb.toString());
        ta.setEditable(false);
        ta.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(ta), "Fleet Report", JOptionPane.INFORMATION_MESSAGE);
    }
}

// --------------------------- Vehicle Operator Panel ---------------------------
class VehicleOperatorPanel extends JPanel {
    FleetRepository repo;
    JTable vehicleTable;
    DefaultTableModel tableModel;
    JTextArea statusArea;

    VehicleOperatorPanel(FleetRepository repo) {
        this.repo = repo;
        setLayout(new BorderLayout(8,8));
        setBorder(new EmptyBorder(8,8,8,8));

        tableModel = new DefaultTableModel(new Object[]{"ID","Model","Location","Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        vehicleTable = new JTable(tableModel);
        refreshTable();
        add(new JScrollPane(vehicleTable), BorderLayout.CENTER);

        JPanel right = new JPanel(new BorderLayout(6,6));
        right.setPreferredSize(new Dimension(360, 0));

        statusArea = new JTextArea();
        statusArea.setEditable(false);
        right.add(new JLabel("Vehicle Status & Controls"), BorderLayout.NORTH);
        right.add(new JScrollPane(statusArea), BorderLayout.CENTER);

        JPanel controls = new JPanel(new GridLayout(0,1,6,6));
        JButton btnView = new JButton("View Selected Vehicle");
        JButton btnStart = new JButton("Send: Start");
        JButton btnStop = new JButton("Send: Stop");
        JButton btnReroute = new JButton("Send: Reroute (random)");

        controls.add(btnView); controls.add(btnStart); controls.add(btnStop); controls.add(btnReroute);
        right.add(controls, BorderLayout.SOUTH);

        add(right, BorderLayout.EAST);

        // Actions
        btnView.addActionListener(e -> showSelectedVehicle());
        btnStart.addActionListener(e -> sendCommandToSelected("start"));
        btnStop.addActionListener(e -> sendCommandToSelected("stop"));
        btnReroute.addActionListener(e -> sendCommandToSelected("reroute"));

        // double click to view
        vehicleTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) showSelectedVehicle();
            }
        });
    }

    void refreshTable() {
        tableModel.setRowCount(0);
        for (Vehicle v : repo.getAll())
            tableModel.addRow(new Object[]{v.id, v.model, String.format("(%d,%d)", v.location.x, v.location.y), v.status});
    }

    void showSelectedVehicle() {
        int r = vehicleTable.getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(this, "Select a vehicle first."); return; }
        String id = (String) tableModel.getValueAt(r, 0);
        Vehicle v = repo.findById(id);
        if (v == null) return;
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("ID: %s\nModel: %s\nLocation: (%d,%d)\nStatus: %s\nBattery: %.1f%%%nHealth: %.1f%%%nMileage: %d\n",
                v.id, v.model, v.location.x, v.location.y, v.status, v.batteryPct, v.healthPct, v.mileage));
        if (v.nextMaintenance != null) sb.append("Next maintenance: " + new SimpleDateFormat("yyyy-MM-dd").format(v.nextMaintenance) + "\n");
        statusArea.setText(sb.toString());
    }

    void sendCommandToSelected(String cmd) {
        int r = vehicleTable.getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(this, "Select a vehicle first."); return; }
        String id = (String) tableModel.getValueAt(r, 0);
        Vehicle v = repo.findById(id);
        if (v == null) return;

        // Simulate command execution with a small background task
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            protected Void doInBackground() throws Exception {
                Thread.sleep(700); // simulate latency
                if (cmd.equals("start")) {
                    v.status = "enroute";
                } else if (cmd.equals("stop")) {
                    v.status = "idle";
                } else if (cmd.equals("reroute")) {
                    // random move
                    v.location = new Point(v.location.x + (int)(Math.random()*21-10), v.location.y + (int)(Math.random()*21-10));
                }
                return null;
            }
            protected void done() {
                refreshTable();
                showSelectedVehicle();
                JOptionPane.showMessageDialog(VehicleOperatorPanel.this, "Command '"+cmd+"' executed on " + v.id);
            }
        };
        worker.execute();
    }
}

// --------------------------- Maintenance Panel ---------------------------
class MaintenancePanel extends JPanel {
    FleetRepository repo;
    JTable maintenanceTable;
    DefaultTableModel maintenanceModel;

    MaintenancePanel(FleetRepository repo) {
        this.repo = repo;
        setLayout(new BorderLayout(8,8));
        setBorder(new EmptyBorder(8,8,8,8));

        maintenanceModel = new DefaultTableModel(new Object[]{"ID","Model","Health","Mileage","Next Maintenance"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        maintenanceTable = new JTable(maintenanceModel);
        refreshMaintenanceTable();
        add(new JScrollPane(maintenanceTable), BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        JButton btnSchedule = new JButton("Schedule Maintenance");
        JButton btnMarkRepaired = new JButton("Mark Repaired / Close Ticket");
        JButton btnRefresh = new JButton("Refresh");
        bottom.add(btnSchedule); bottom.add(btnMarkRepaired); bottom.add(btnRefresh);
        add(bottom, BorderLayout.SOUTH);

        btnSchedule.addActionListener(e -> scheduleMaintenance());
        btnMarkRepaired.addActionListener(e -> markRepaired());
        btnRefresh.addActionListener(e -> refreshMaintenanceTable());
    }

    void refreshMaintenanceTable() {
        maintenanceModel.setRowCount(0);
        for (Vehicle v : repo.getAll()) {
            String nm = v.nextMaintenance == null ? "-" : new SimpleDateFormat("yyyy-MM-dd").format(v.nextMaintenance);
            maintenanceModel.addRow(new Object[]{v.id, v.model, String.format("%.1f%%", v.healthPct), v.mileage, nm});
        }
    }

    void scheduleMaintenance() {
        int r = maintenanceTable.getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(this, "Select a vehicle to schedule."); return; }
        String id = (String) maintenanceModel.getValueAt(r, 0);
        Vehicle v = repo.findById(id);
        if (v == null) return;

        // simple scheduling dialog: choose date
        SpinnerDateModel sm = new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH);
        JSpinner spinner = new JSpinner(sm);
        spinner.setEditor(new JSpinner.DateEditor(spinner, "yyyy-MM-dd"));
        int res = JOptionPane.showConfirmDialog(this, spinner, "Select maintenance date for " + v.id, JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            Date d = sm.getDate();
            v.nextMaintenance = d;
            v.status = "maintenance";
            refreshMaintenanceTable();
            JOptionPane.showMessageDialog(this, "Maintenance scheduled for " + v.id + " on " + new SimpleDateFormat("yyyy-MM-dd").format(d));
        }
    }

    void markRepaired() {
        int r = maintenanceTable.getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(this, "Select a vehicle to mark repaired."); return; }
        String id = (String) maintenanceModel.getValueAt(r, 0);
        Vehicle v = repo.findById(id);
        if (v == null) return;

        // collect repair notes
        String notes = JOptionPane.showInputDialog(this, "Enter repair notes for " + v.id + " (optional)");
        v.nextMaintenance = null;
        v.status = "idle";
        // simulate health improvement
        v.healthPct = Math.min(100.0, v.healthPct + 20.0);
        refreshMaintenanceTable();
        JOptionPane.showMessageDialog(this, "Vehicle " + v.id + " marked repaired. Notes: " + (notes==null?"(none)":notes));
    }
}
