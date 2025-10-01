package Individual_Project_NguyenThiGiangMy;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class CafeStaffManager extends JFrame {


    enum Position {
        BARISTA, WAITER
    }                

    enum Shift {
        MORNING, AFTERNOON, EVENING
    }        

    enum WorkStatus {
        ON_DUTY, OFF
    }                  

    static class Employee {

        private String id;
        private String name;
        private Date birthday; 
        private Position position;
        private Shift shift;
        private WorkStatus status;

        public Employee(String id, String name, Date birthday, Position position, Shift shift, WorkStatus status) {
            this.id = id;
            this.name = name;
            this.birthday = birthday;
            this.position = position;
            this.shift = shift;
            this.status = status;
        }

        public String getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public Date getBirthday() {
            return birthday;
        }

        public Position getPosition() {
            return position;
        }

        public Shift getShift() {
            return shift;
        }

        public WorkStatus getStatus() {
            return status;
        }

        public void setName(String name) {
            this.name = name;
        }

        public void setBirthday(Date birthday) {
            this.birthday = birthday;
        }

        public void setPosition(Position position) {
            this.position = position;
        }

        public void setShift(Shift shift) {
            this.shift = shift;
        }

        public void setStatus(WorkStatus status) {
            this.status = status;
        }
    }

    static class EmployeeTableModel extends AbstractTableModel {

        private final List<Employee> data;
        private final String[] cols = {"ID", "Name", "Birthday", "Position", "Shift", "Status"};
        private final SimpleDateFormat df = new SimpleDateFormat("dd/MM/yyyy");

        public EmployeeTableModel(List<Employee> data) {
            this.data = data;
        }

        @Override
        public int getRowCount() {
            return data.size();
        }

        @Override
        public int getColumnCount() {
            return cols.length;
        }

        @Override
        public String getColumnName(int col) {
            return cols[col];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Employee e = data.get(rowIndex);
            switch (columnIndex) {
                case 0:
                    return e.getId();
                case 1:
                    return e.getName();
                case 2:
                    return e.getBirthday() == null ? "" : df.format(e.getBirthday());
                case 3:
                    return e.getPosition();
                case 4:
                    return e.getShift();
                case 5:
                    return e.getStatus();
                default:
                    return "";
            }
        }

        public void refresh() {
            fireTableDataChanged();
        }
    }

    // ====== App State ======
    private final List<Employee> employees = new ArrayList<>();
    private final EmployeeTableModel tableModel = new EmployeeTableModel(employees);
    private final JTable table = new JTable(tableModel);
    private final SimpleDateFormat df = new SimpleDateFormat("dd/MM/yyyy");

    // Salary rates (VND per hour)
    private static final int RATE_BARISTA = 25000;
    private static final int RATE_WAITER = 20000;

    public CafeStaffManager() {
        super("Cafe Staff Manager");

        // ---- Look & Feel basic tweak ----
        UIManager.put("Panel.background", new Color(246, 248, 250)); // nhẹ, không chói
        UIManager.put("Button.arc", 16);
        UIManager.put("Component.arc", 16);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 580);
        setLocationRelativeTo(null);

        // ---- Top action bar ----
        JToolBar bar = new JToolBar();
        bar.setFloatable(false);
        bar.setBorder(new EmptyBorder(8, 8, 8, 8));

        bar.add(makeButton("Add", e -> showAddDialog()));
        bar.add(makeButton("Update", e -> showUpdateDialog()));
        bar.add(makeButton("Find", e -> showFindDialog()));
        bar.add(makeButton("Delete", e -> showDeleteDialog()));
        bar.addSeparator(new Dimension(16, 0));
        bar.add(makeButton("Calculate Salary", e -> showSalaryDialog()));
        bar.add(makeButton("Export CSV", e -> exportCSV()));
        bar.addSeparator(new Dimension(16, 0));
        bar.add(makeButton("Show All", e -> tableModel.refresh()));


        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);


        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        root.add(bar, BorderLayout.NORTH);
        root.add(new JScrollPane(table), BorderLayout.CENTER);

        setContentPane(root);


        seedDemo();
    }

    private JButton makeButton(String text, java.awt.event.ActionListener listener) {
        JButton btn = new JButton(text);
        btn.addActionListener(listener);
        btn.setFocusable(false);
        return btn;
    }


    private void showAddDialog() {
        EmployeeForm form = new EmployeeForm(this, "Add Employee", null);
        Employee emp = form.showDialog();
        if (emp != null) {
            if (findById(emp.getId()) != null) {
                JOptionPane.showMessageDialog(this, "ID already exists!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            employees.add(emp);
            tableModel.refresh();
            JOptionPane.showMessageDialog(this, "Employee added.");
        }
    }

    private void showUpdateDialog() {
        String id = JOptionPane.showInputDialog(this, "Enter Employee ID to update:");
        if (id == null || id.trim().isEmpty()) {
            return;
        }
        Employee existing = findById(id.trim());
        if (existing == null) {
            JOptionPane.showMessageDialog(this, "Employee not found.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        EmployeeForm form = new EmployeeForm(this, "Update Employee", existing);
        Employee updated = form.showDialog();
        if (updated != null) {
            existing.setName(updated.getName());
            existing.setBirthday(updated.getBirthday());
            existing.setPosition(updated.getPosition());
            existing.setShift(updated.getShift());
            existing.setStatus(updated.getStatus());
            tableModel.refresh();
            JOptionPane.showMessageDialog(this, "Employee updated.");
        }
    }

    private void showFindDialog() {
        String id = JOptionPane.showInputDialog(this, "Enter Employee ID to find:");
        if (id == null || id.trim().isEmpty()) {
            return;
        }
        Employee e = findById(id.trim());
        if (e == null) {
            JOptionPane.showMessageDialog(this, "Employee not found.", "Info", JOptionPane.INFORMATION_MESSAGE);
        } else {
            String info = String.format(
                    "ID: %s%nName: %s%nBirthday: %s%nPosition: %s%nShift: %s%nStatus: %s",
                    e.getId(), e.getName(), e.getBirthday() == null ? "" : df.format(e.getBirthday()),
                    e.getPosition(), e.getShift(), e.getStatus()
            );
            JOptionPane.showMessageDialog(this, info, "Employee Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showDeleteDialog() {
        String id = JOptionPane.showInputDialog(this, "Enter Employee ID to delete:");
        if (id == null || id.trim().isEmpty()) {
            return;
        }
        Employee e = findById(id.trim());
        if (e == null) {
            JOptionPane.showMessageDialog(this, "Employee not found.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int cfm = JOptionPane.showConfirmDialog(this,
                "Delete employee " + e.getName() + " (ID: " + e.getId() + ")?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (cfm == JOptionPane.YES_OPTION) {
            employees.remove(e);
            tableModel.refresh();
            JOptionPane.showMessageDialog(this, "Employee deleted.");
        }
    }

    private void showSalaryDialog() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 6, 6));
        JTextField idField = new JTextField();
        JTextField hoursField = new JTextField();

        // Optional helper: compute by number of shifts
        Integer[] shiftCountChoices = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        JComboBox<Integer> cbShiftCount = new JComboBox<>(shiftCountChoices);
        JLabel hint = new JLabel("(Each shift = 5 hours)");
        hint.setFont(hint.getFont().deriveFont(Font.ITALIC, 11f));

        panel.add(new JLabel("Employee ID:"));
        panel.add(idField);
        panel.add(new JLabel("Working hours (manual):"));
        panel.add(hoursField);
        panel.add(new JLabel("OR number of shifts:"));
        panel.add(cbShiftCount);
        panel.add(hint);

        int ok = JOptionPane.showConfirmDialog(this, panel, "Calculate Salary",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) {
            return;
        }

        String id = idField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID is required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Employee e = findById(id);
        if (e == null) {
            JOptionPane.showMessageDialog(this, "Employee not found.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        double hours;
        try {
            String h = hoursField.getText().trim();
            if (!h.isEmpty()) {
                hours = Double.parseDouble(h);
            } else {
                int shifts = (int) cbShiftCount.getSelectedItem();
                hours = shifts * 5.0; // mỗi ca 5 tiếng
            }
            if (hours < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid hours.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int rate = (e.getPosition() == Position.BARISTA) ? RATE_BARISTA : RATE_WAITER;
        long salary = Math.round(rate * hours);

        String msg = String.format(
                "ID: %s%nName: %s%nPosition: %s%nHours: %.2f%nRate: %,d VND/h%n--------------------%nSalary: %,d VND",
                e.getId(), e.getName(), e.getPosition(), hours, rate, salary
        );
        JOptionPane.showMessageDialog(this, msg, "Salary Result", JOptionPane.INFORMATION_MESSAGE);
    }


    private void exportCSV() {
        if (employees.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No data to export.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export to CSV");
        chooser.setSelectedFile(new File("employees.csv"));
        int opt = chooser.showSaveDialog(this);
        if (opt != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), "UTF-8"))) {
            pw.println("ID,Name,Birthday,Position,Shift,Status");
            for (Employee e : employees) {
                String line = String.join(",",
                        escapeCsv(e.getId()),
                        escapeCsv(e.getName()),
                        escapeCsv(e.getBirthday() == null ? "" : df.format(e.getBirthday())),
                        escapeCsv(e.getPosition().name()),
                        escapeCsv(e.getShift().name()),
                        escapeCsv(e.getStatus().name())
                );
                pw.println(line);
            }
            JOptionPane.showMessageDialog(this, "Exported: " + file.getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String escapeCsv(String s) {
        if (s == null) {
            return "";
        }
        boolean needQuote = s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r");
        String r = s.replace("\"", "\"\"");
        return needQuote ? "\"" + r + "\"" : r;
    }


    private Employee findById(String id) {
        for (Employee e : employees) {
            if (e.getId().equalsIgnoreCase(id)) {
                return e;
            }
        }
        return null;
    }

    private void seedDemo() {
        try {
            employees.add(new Employee("E001", "Nguyen Van A", df.parse("12/04/2003"),
                    Position.BARISTA, Shift.MORNING, WorkStatus.ON_DUTY));
            employees.add(new Employee("E002", "Tran Thi B", df.parse("21/09/2004"),
                    Position.WAITER, Shift.AFTERNOON, WorkStatus.OFF));
            employees.add(new Employee("E003", "Le Van C", df.parse("01/01/2002"),
                    Position.WAITER, Shift.EVENING, WorkStatus.ON_DUTY));
        } catch (ParseException ignored) {
        }
        tableModel.refresh();
    }

    // ====== Employee Form Dialog ======
    private class EmployeeForm extends JDialog {

        private final JTextField tfId = new JTextField();
        private final JTextField tfName = new JTextField();
        private final JTextField tfBirthday = new JTextField(); // dd/MM/yyyy
        private final JComboBox<Position> cbPosition = new JComboBox<>(Position.values());
        private final JComboBox<Shift> cbShift = new JComboBox<>(Shift.values());
        private final JComboBox<WorkStatus> cbStatus = new JComboBox<>(WorkStatus.values());

        private Employee result = null;
        private final boolean editingExisting;

        EmployeeForm(Frame owner, String title, Employee existing) {
            super(owner, title, true);
            this.editingExisting = (existing != null);

            JPanel form = new JPanel(new GridBagLayout());
            form.setBorder(new EmptyBorder(12, 12, 12, 12));
            GridBagConstraints gc = new GridBagConstraints();
            gc.insets = new Insets(6, 6, 6, 6);
            gc.anchor = GridBagConstraints.WEST;
            gc.fill = GridBagConstraints.HORIZONTAL;
            gc.weightx = 1;

            int r = 0;
            addRow(form, gc, r++, "ID:", tfId);
            addRow(form, gc, r++, "Name:", tfName);
            addRow(form, gc, r++, "Birthday (dd/MM/yyyy):", tfBirthday);
            addRow(form, gc, r++, "Position:", cbPosition);
            addRow(form, gc, r++, "Shift:", cbShift);
            addRow(form, gc, r++, "Status:", cbStatus);

            JButton btnOk = new JButton(new AbstractAction("OK") {
                @Override
                public void actionPerformed(ActionEvent e) {
                    onOK(existing);
                }
            });
            JButton btnCancel = new JButton(new AbstractAction("Cancel") {
                @Override
                public void actionPerformed(ActionEvent e) {
                    result = null;
                    dispose();
                }
            });

            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            actions.add(btnCancel);
            actions.add(btnOk);

            getContentPane().setLayout(new BorderLayout(0, 8));
            getContentPane().add(form, BorderLayout.CENTER);
            getContentPane().add(actions, BorderLayout.SOUTH);

            if (existing != null) {
                tfId.setText(existing.getId());
                tfId.setEnabled(false); // không cho sửa id khi update
                tfName.setText(existing.getName());
                tfBirthday.setText(existing.getBirthday() == null ? "" : df.format(existing.getBirthday()));
                cbPosition.setSelectedItem(existing.getPosition());
                cbShift.setSelectedItem(existing.getShift());
                cbStatus.setSelectedItem(existing.getStatus());
            }

            pack();
            setSize(420, getHeight());
            setLocationRelativeTo(owner);
        }

        private void onOK(Employee existing) {
            String id = tfId.getText().trim();
            String name = tfName.getText().trim();
            String bdStr = tfBirthday.getText().trim();
            Position pos = (Position) cbPosition.getSelectedItem();
            Shift shift = (Shift) cbShift.getSelectedItem();
            WorkStatus st = (WorkStatus) cbStatus.getSelectedItem();

            if (id.isEmpty() || name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "ID and Name are required.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!editingExisting && findById(id) != null) {
                JOptionPane.showMessageDialog(this, "ID already exists.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Date bd = null;
            if (!bdStr.isEmpty()) {
                try {
                    bd = df.parse(bdStr);
                } catch (ParseException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid birthday format. Use dd/MM/yyyy", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            result = new Employee(id, name, bd, pos, shift, st);
            dispose();
        }

        private void addRow(JPanel panel, GridBagConstraints gc, int row, String label, JComponent field) {
            gc.gridx = 0;
            gc.gridy = row;
            gc.weightx = 0;
            gc.gridwidth = 1;
            panel.add(new JLabel(label), gc);
            gc.gridx = 1;
            gc.gridy = row;
            gc.weightx = 1;
            gc.gridwidth = 2;
            panel.add(field, gc);
        }

        public Employee showDialog() {
            setVisible(true);
            return result;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CafeStaffManager().setVisible(true));
    }
}
