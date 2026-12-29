import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

/**
 * BioForensic Attendance System
 * Offline Java Swing prototype.
 *
 * Note: The "Verify & Mark Present" action is a demo identity check by Student ID.
 * It does NOT capture or verify a real fingerprint. Real biometric integration
 * requires supported hardware, its vendor SDK, informed consent and secure storage.
 */
public class BioForensicAttendanceSystem extends JFrame {
    private static final Path DATA_DIR = Paths.get("data");
    private static final Path STUDENTS_FILE = DATA_DIR.resolve("students.csv");
    private static final Path ATTENDANCE_FILE = DATA_DIR.resolve("attendance.csv");

    private final Map<String, Student> students = new LinkedHashMap<>();
    private final List<AttendanceRecord> attendance = new ArrayList<>();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private JLabel totalStudentsValue;
    private JLabel todayPresentValue;
    private JLabel todayAbsentValue;
    private JLabel attendanceRateValue;

    private DefaultTableModel studentModel;
    private DefaultTableModel attendanceModel;
    private JTable studentTable;
    private JTable attendanceTable;

    private JTextField studentIdField;
    private JTextField studentNameField;
    private JTextField departmentField;
    private JTextField yearField;
    private JTextField emailField;
    private JTextField searchField;
    private JTextField attendanceIdField;
    private JTextArea reportArea;

    public BioForensicAttendanceSystem() {
        super("BioForensic Attendance System");
        createDataFiles();
        loadData();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 720);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);
        add(createContent(), BorderLayout.CENTER);

        refreshAll();
    }

    private void createDataFiles() {
        try {
            Files.createDirectories(DATA_DIR);
            if (Files.notExists(STUDENTS_FILE)) {
                Files.write(STUDENTS_FILE,
                        "id,name,department,year,email\n".getBytes(StandardCharsets.UTF_8));
            }
            if (Files.notExists(ATTENDANCE_FILE)) {
                Files.write(ATTENDANCE_FILE,
                        "studentId,name,date,status\n".getBytes(StandardCharsets.UTF_8));
            }
        } catch (IOException ex) {
            showError("Could not create data files: " + ex.getMessage());
        }
    }

    private void loadData() {
        students.clear();
        attendance.clear();

        try {
            List<String> lines = Files.readAllLines(STUDENTS_FILE, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                List<String> row = parseCsvLine(lines.get(i));
                if (row.size() >= 5) {
                    Student s = new Student(row.get(0), row.get(1), row.get(2),
                            row.get(3), row.get(4));
                    students.put(s.id, s);
                }
            }
        } catch (IOException ex) {
            showError("Could not read students: " + ex.getMessage());
        }

        try {
            List<String> lines = Files.readAllLines(ATTENDANCE_FILE, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                List<String> row = parseCsvLine(lines.get(i));
                if (row.size() >= 4) {
                    attendance.add(new AttendanceRecord(
                            row.get(0), row.get(1), row.get(2), row.get(3)));
                }
            }
        } catch (IOException ex) {
            showError("Could not read attendance: " + ex.getMessage());
        }
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(new Color(24, 39, 68));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(22, 14, 18, 14));

        JLabel brand = new JLabel("<html><b>BIOFORENSIC</b><br>ATTENDANCE SYSTEM</html>");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("SansSerif", Font.BOLD, 17));
        brand.setBorder(BorderFactory.createEmptyBorder(5, 8, 28, 5));
        sidebar.add(brand);

        addNavButton(sidebar, "Dashboard", "dashboard");
        addNavButton(sidebar, "Student Management", "students");
        addNavButton(sidebar, "Attendance", "attendance");
        addNavButton(sidebar, "Reports & Analytics", "reports");

        sidebar.add(Box.createVerticalGlue());

        JLabel offline = new JLabel("●  OFFLINE MODE");
        offline.setForeground(new Color(135, 220, 170));
        offline.setFont(new Font("SansSerif", Font.BOLD, 12));
        offline.setBorder(BorderFactory.createEmptyBorder(10, 8, 8, 5));
        sidebar.add(offline);

        JLabel version = new JLabel("Version 1.0 | Java Swing");
        version.setForeground(new Color(190, 200, 215));
        version.setFont(new Font("SansSerif", Font.PLAIN, 11));
        version.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 5));
        sidebar.add(version);

        return sidebar;
    }

    private void addNavButton(JPanel sidebar, String text, String card) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(37, 57, 91));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 8));
        button.setFont(new Font("SansSerif", Font.PLAIN, 14));
        button.addActionListener(e -> {
            cardLayout.show(contentPanel, card);
            if ("students".equals(card)) refreshStudentTable();
            if ("attendance".equals(card)) refreshAttendanceTable();
            if ("reports".equals(card)) refreshReports();
            if ("dashboard".equals(card)) refreshDashboard();
        });
        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(8));
    }

    private JPanel createContent() {
        contentPanel.setBackground(new Color(244, 247, 251));
        contentPanel.add(createDashboardPage(), "dashboard");
        contentPanel.add(createStudentsPage(), "students");
        contentPanel.add(createAttendancePage(), "attendance");
        contentPanel.add(createReportsPage(), "reports");
        return contentPanel;
    }

    private JPanel pagePanel(String title, String subtitle) {
        JPanel page = new JPanel(new BorderLayout(12, 18));
        page.setBackground(new Color(244, 247, 251));
        page.setBorder(BorderFactory.createEmptyBorder(26, 28, 26, 28));

        JPanel heading = new JPanel();
        heading.setBackground(new Color(244, 247, 251));
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        titleLabel.setForeground(new Color(28, 42, 67));

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subLabel.setForeground(new Color(105, 116, 135));

        heading.add(titleLabel);
        heading.add(Box.createVerticalStrut(6));
        heading.add(subLabel);
        page.add(heading, BorderLayout.NORTH);
        return page;
    }

    private JPanel createDashboardPage() {
        JPanel page = pagePanel("Dashboard", "Overview of student and attendance activity");
        JPanel body = new JPanel(new BorderLayout(12, 16));
        body.setOpaque(false);

        JPanel cards = new JPanel(new GridLayout(2, 2, 14, 14));
        cards.setOpaque(false);

        totalStudentsValue = addStatCard(cards, "TOTAL STUDENTS", "0");
        todayPresentValue = addStatCard(cards, "PRESENT TODAY", "0");
        todayAbsentValue = addStatCard(cards, "NOT MARKED TODAY", "0");
        attendanceRateValue = addStatCard(cards, "TODAY'S ATTENDANCE", "0%");

        JTextArea note = new JTextArea(
                "SYSTEM INFORMATION\n\n" +
                "• Student details and attendance are stored locally in CSV files.\n" +
                "• Register students before marking attendance.\n" +
                "• A student can be marked present only once per date.\n" +
                "• This version uses a demo Student ID verification step.\n" +
                "• Real fingerprint scanner support is not included in this prototype."
        );
        note.setEditable(false);
        note.setFont(new Font("SansSerif", Font.PLAIN, 14));
        note.setForeground(new Color(55, 67, 87));
        note.setBackground(Color.WHITE);
        note.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 238)),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)));

        body.add(cards, BorderLayout.NORTH);
        body.add(note, BorderLayout.CENTER);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JLabel addStatCard(JPanel parent, String heading, String value) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 238)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JLabel h = new JLabel(heading);
        h.setFont(new Font("SansSerif", Font.BOLD, 12));
        h.setForeground(new Color(105, 116, 135));

        JLabel v = new JLabel(value);
        v.setFont(new Font("SansSerif", Font.BOLD, 30));
        v.setForeground(new Color(35, 91, 160));

        card.add(h);
        card.add(Box.createVerticalStrut(12));
        card.add(v);
        parent.add(card);
        return v;
    }

    private JPanel createStudentsPage() {
        JPanel page = pagePanel("Student Management", "Register, search and view student records");
        JPanel body = new JPanel(new BorderLayout(12, 12));
        body.setOpaque(false);

        JPanel form = new JPanel(new GridLayout(2, 5, 8, 8));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder("Student Registration"));

        studentIdField = new JTextField();
        studentNameField = new JTextField();
        departmentField = new JTextField();
        yearField = new JTextField();
        emailField = new JTextField();

        form.add(fieldPanel("Student ID", studentIdField));
        form.add(fieldPanel("Full Name", studentNameField));
        form.add(fieldPanel("Department", departmentField));
        form.add(fieldPanel("Year", yearField));
        form.add(fieldPanel("Email", emailField));

        JButton addButton = styledButton("Register Student");
        addButton.addActionListener(e -> registerStudent());

        JButton clearButton = styledButton("Clear");
        clearButton.addActionListener(e -> clearStudentForm());

        JPanel formActions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        formActions.setBackground(Color.WHITE);
        formActions.add(clearButton);
        formActions.add(addButton);
        form.add(formActions);

        studentModel = new DefaultTableModel(
                new String[]{"Student ID", "Name", "Department", "Year", "Email"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        studentTable = new JTable(studentModel);
        styleTable(studentTable);

        searchField = new JTextField(18);
        JButton searchButton = styledButton("Search");
        searchButton.addActionListener(e -> searchStudents());
        JButton refreshButton = styledButton("Show All");
        refreshButton.addActionListener(e -> refreshStudentTable());

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tools.setOpaque(false);
        tools.add(new JLabel("Search by ID or name:"));
        tools.add(searchField);
        tools.add(searchButton);
        tools.add(refreshButton);

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setOpaque(false);
        center.add(tools, BorderLayout.NORTH);
        center.add(new JScrollPane(studentTable), BorderLayout.CENTER);

        body.add(form, BorderLayout.NORTH);
        body.add(center, BorderLayout.CENTER);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JPanel fieldPanel(String label, JTextField field) {
        JPanel panel = new JPanel(new BorderLayout(3, 4));
        panel.setBackground(Color.WHITE);
        JLabel title = new JLabel(label);
        title.setFont(new Font("SansSerif", Font.PLAIN, 11));
        panel.add(title, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAttendancePage() {
        JPanel page = pagePanel("Attendance Management",
                "Demo identity check and daily attendance recording");
        JPanel body = new JPanel(new BorderLayout(12, 12));
        body.setOpaque(false);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 12));
        actionPanel.setBackground(Color.WHITE);
        actionPanel.setBorder(BorderFactory.createTitledBorder("Attendance Verification"));

        attendanceIdField = new JTextField(15);
        JButton markButton = styledButton("Verify & Mark Present");
        markButton.addActionListener(e -> markAttendance());

        actionPanel.add(new JLabel("Student ID:"));
        actionPanel.add(attendanceIdField);
        actionPanel.add(markButton);

        JLabel demoNote = new JLabel(
                "Demo only: Student ID lookup is used; no fingerprint is scanned.");
        demoNote.setForeground(new Color(160, 90, 25));
        actionPanel.add(demoNote);

        attendanceModel = new DefaultTableModel(
                new String[]{"Student ID", "Name", "Date", "Status"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        attendanceTable = new JTable(attendanceModel);
        styleTable(attendanceTable);

        body.add(actionPanel, BorderLayout.NORTH);
        body.add(new JScrollPane(attendanceTable), BorderLayout.CENTER);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JPanel createReportsPage() {
        JPanel page = pagePanel("Reports & Analytics",
                "Summary of attendance records stored on this device");
        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        reportArea.setBackground(Color.WHITE);
        reportArea.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JButton refresh = styledButton("Refresh Report");
        refresh.addActionListener(e -> refreshReports());

        JButton export = styledButton("Export Attendance CSV");
        export.addActionListener(e -> exportAttendance());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.setOpaque(false);
        buttons.add(refresh);
        buttons.add(export);

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setOpaque(false);
        center.add(buttons, BorderLayout.NORTH);
        center.add(new JScrollPane(reportArea), BorderLayout.CENTER);
        page.add(center, BorderLayout.CENTER);
        return page;
    }

    private JButton styledButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setBackground(new Color(37, 99, 170));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setBorder(BorderFactory.createEmptyBorder(9, 13, 9, 13));
        return button;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(225, 233, 244));
        table.setSelectionBackground(new Color(210, 228, 248));
        table.setGridColor(new Color(230, 234, 240));
        table.setFillsViewportHeight(true);
    }

    private void registerStudent() {
        String id = studentIdField.getText().trim();
        String name = studentNameField.getText().trim();
        String department = departmentField.getText().trim();
        String year = yearField.getText().trim();
        String email = emailField.getText().trim();

        if (id.isEmpty() || name.isEmpty() || department.isEmpty()
                || year.isEmpty() || email.isEmpty()) {
            showError("Please fill in all student fields.");
            return;
        }
        if (students.containsKey(id)) {
            showError("This Student ID is already registered.");
            return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            showError("Please enter a valid email address.");
            return;
        }

        Student s = new Student(id, name, department, year, email);
        students.put(id, s);

        try {
            appendCsv(STUDENTS_FILE, Arrays.asList(id, name, department, year, email));
            clearStudentForm();
            refreshAll();
            JOptionPane.showMessageDialog(this, "Student registered successfully.");
        } catch (IOException ex) {
            students.remove(id);
            showError("Could not save student: " + ex.getMessage());
        }
    }

    private void markAttendance() {
        String id = attendanceIdField.getText().trim();
        if (id.isEmpty()) {
            showError("Enter a Student ID.");
            return;
        }

        Student student = students.get(id);
        if (student == null) {
            showError("Student ID not found. Register the student first.");
            return;
        }

        String today = LocalDate.now().toString();
        for (AttendanceRecord record : attendance) {
            if (record.studentId.equals(id) && record.date.equals(today)) {
                showError("Attendance has already been marked for this student today.");
                return;
            }
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Demo verification for " + student.name + " (ID: " + id + ").\n" +
                "No fingerprint will be scanned. Mark this student present?",
                "Confirm Demo Verification", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        AttendanceRecord record =
                new AttendanceRecord(id, student.name, today, "Present");
        try {
            appendCsv(ATTENDANCE_FILE,
                    Arrays.asList(id, student.name, today, "Present"));
            attendance.add(record);
            attendanceIdField.setText("");
            refreshAll();
            JOptionPane.showMessageDialog(this, "Attendance marked successfully.");
        } catch (IOException ex) {
            showError("Could not save attendance: " + ex.getMessage());
        }
    }

    private void searchStudents() {
        String query = searchField.getText().trim().toLowerCase(Locale.ROOT);
        studentModel.setRowCount(0);
        for (Student s : students.values()) {
            if (s.id.toLowerCase(Locale.ROOT).contains(query)
                    || s.name.toLowerCase(Locale.ROOT).contains(query)) {
                studentModel.addRow(new Object[]{
                        s.id, s.name, s.department, s.year, s.email
                });
            }
        }
    }

    private void refreshAll() {
        refreshStudentTable();
        refreshAttendanceTable();
        refreshDashboard();
        refreshReports();
    }

    private void refreshStudentTable() {
        if (studentModel == null) return;
        studentModel.setRowCount(0);
        for (Student s : students.values()) {
            studentModel.addRow(new Object[]{
                    s.id, s.name, s.department, s.year, s.email
            });
        }
    }

    private void refreshAttendanceTable() {
        if (attendanceModel == null) return;
        attendanceModel.setRowCount(0);
        for (int i = attendance.size() - 1; i >= 0; i--) {
            AttendanceRecord r = attendance.get(i);
            attendanceModel.addRow(new Object[]{
                    r.studentId, r.name, r.date, r.status
            });
        }
    }

    private void refreshDashboard() {
        if (totalStudentsValue == null) return;
        String today = LocalDate.now().toString();
        Set<String> presentIds = new HashSet<>();
        for (AttendanceRecord r : attendance) {
            if (r.date.equals(today) && "Present".equalsIgnoreCase(r.status)) {
                presentIds.add(r.studentId);
            }
        }
        int total = students.size();
        int present = presentIds.size();
        int notMarked = Math.max(0, total - present);
        double rate = total == 0 ? 0.0 : (present * 100.0 / total);

        totalStudentsValue.setText(String.valueOf(total));
        todayPresentValue.setText(String.valueOf(present));
        todayAbsentValue.setText(String.valueOf(notMarked));
        attendanceRateValue.setText(String.format(Locale.US, "%.1f%%", rate));
    }

    private void refreshReports() {
        if (reportArea == null) return;
        String today = LocalDate.now().toString();
        Map<String, Integer> departmentCounts = new TreeMap<>();
        for (Student s : students.values()) {
            departmentCounts.put(s.department,
                    departmentCounts.getOrDefault(s.department, 0) + 1);
        }

        int todayPresent = 0;
        for (AttendanceRecord r : attendance) {
            if (r.date.equals(today) && "Present".equalsIgnoreCase(r.status)) {
                todayPresent++;
            }
        }

        StringBuilder report = new StringBuilder();
        report.append("BIOFORENSIC ATTENDANCE SYSTEM - REPORT\n");
        report.append("========================================\n\n");
        report.append("Report date       : ").append(today).append("\n");
        report.append("Total students    : ").append(students.size()).append("\n");
        report.append("Total attendance records: ").append(attendance.size()).append("\n");
        report.append("Present today     : ").append(todayPresent).append("\n");
        report.append("Not marked today  : ")
                .append(Math.max(0, students.size() - todayPresent)).append("\n\n");
        report.append("STUDENTS BY DEPARTMENT\n");
        report.append("----------------------\n");
        if (departmentCounts.isEmpty()) report.append("No student data available.\n");
        for (Map.Entry<String, Integer> entry : departmentCounts.entrySet()) {
            report.append(String.format("%-20s %d%n",
                    entry.getKey(), entry.getValue()));
        }

        report.append("\nRECENT ATTENDANCE\n");
        report.append("-----------------\n");
        int start = Math.max(0, attendance.size() - 10);
        for (int i = attendance.size() - 1; i >= start; i--) {
            AttendanceRecord r = attendance.get(i);
            report.append(r.date).append(" | ")
                    .append(r.studentId).append(" | ")
                    .append(r.name).append(" | ")
                    .append(r.status).append("\n");
        }
        reportArea.setText(report.toString());
        reportArea.setCaretPosition(0);
    }

    private void exportAttendance() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("attendance-report.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        try {
            Files.copy(ATTENDANCE_FILE, chooser.getSelectedFile().toPath(),
                    StandardCopyOption.REPLACE_EXISTING);
            JOptionPane.showMessageDialog(this, "Attendance CSV exported successfully.");
        } catch (IOException ex) {
            showError("Export failed: " + ex.getMessage());
        }
    }

    private void clearStudentForm() {
        studentIdField.setText("");
        studentNameField.setText("");
        departmentField.setText("");
        yearField.setText("");
        emailField.setText("");
    }

    private void appendCsv(Path file, List<String> values) throws IOException {
        StringJoiner joiner = new StringJoiner(",");
        for (String value : values) joiner.add(escapeCsv(value));
        Files.write(file, (joiner + System.lineSeparator()).getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    private String escapeCsv(String value) {
        String safe = value.replace("\"", "\"\"");
        return "\"" + safe + "\"";
    }

    private List<String> parseCsvLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == ',' && !inQuotes) {
                values.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        values.add(current.toString());
        return values;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message,
                "BioForensic Attendance System", JOptionPane.ERROR_MESSAGE);
    }

    private static class Student {
        String id, name, department, year, email;

        Student(String id, String name, String department, String year, String email) {
            this.id = id;
            this.name = name;
            this.department = department;
            this.year = year;
            this.email = email;
        }
    }

    private static class AttendanceRecord {
        String studentId, name, date, status;

        AttendanceRecord(String studentId, String name, String date, String status) {
            this.studentId = studentId;
            this.name = name;
            this.date = date;
            this.status = status;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Use the default Swing look and feel if the system one is unavailable.
            }
            new BioForensicAttendanceSystem().setVisible(true);
        });
    }
}
