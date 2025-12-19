package com.student.ui;

import com.student.dao.StudentDAO;
import com.student.model.Student;
import com.student.util.DatabaseConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class StudentForm extends JFrame {
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> tableSorter;
    private JTextField txtFirstName, txtLastName, txtLatinName, txtGender, txtPhone, txtEmail;
    private JTextArea txtPOB, txtAddress;
    private JSpinner spnDOB;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnRefresh, btnTestConnection;
    private JButton btnSearch, btnExport, btnPrint, btnStatistics;
    private JTextField txtSearch;
    private JComboBox<String> cmbSearchField;
    private StudentDAO studentDAO;
    private JLabel statusLabel;

    // Khmer OS Battambang font
    private Font khmerFont;
    private Font khmerFontBold;
    private Font khmerFontLarge;

    public StudentForm() {
        loadKhmerFont();
        studentDAO = new StudentDAO();
        initializeUI();
        loadStudentData();
    }

    private void loadKhmerFont() {
        try {
            // Try to load Khmer OS Battambang
            khmerFont = new Font("Khmer OS Battambang", Font.PLAIN, 12);
            khmerFontBold = new Font("Khmer OS Battambang", Font.BOLD, 12);
            khmerFontLarge = new Font("Khmer OS Battambang", Font.BOLD, 14);

            if (!khmerFont.getFamily().equals("Khmer OS Battambang")) {
                System.out.println("Khmer OS Battambang not found. Using fallback...");
                khmerFont = new Font("Arial Unicode MS", Font.PLAIN, 12);
                khmerFontBold = new Font("Arial Unicode MS", Font.BOLD, 12);
                khmerFontLarge = new Font("Arial Unicode MS", Font.BOLD, 14);
            }
            System.out.println("Using font: " + khmerFont.getFamily());
        } catch (Exception e) {
            System.err.println("Error loading Khmer font: " + e.getMessage());
            khmerFont = new Font("Dialog", Font.PLAIN, 12);
            khmerFontBold = new Font("Dialog", Font.BOLD, 12);
            khmerFontLarge = new Font("Dialog", Font.BOLD, 14);
        }
    }

    private void initializeUI() {
        setTitle("ប្រព័ន្ធគ្រប់គ្រងសិស្ស - SQL Server");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1300, 750);
        setLayout(new BorderLayout());

        // Create a main panel that holds everything
        JPanel mainPanel = new JPanel(new BorderLayout());

        // Top section (title + search)
        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(createTopPanel(), BorderLayout.NORTH);
        northPanel.add(createSearchPanel(), BorderLayout.CENTER);
        mainPanel.add(northPanel, BorderLayout.NORTH);

        // Center section (form + table)
        JPanel centerPanel = new JPanel(new BorderLayout(10, 0));
        centerPanel.add(createFormPanel(), BorderLayout.WEST);
        centerPanel.add(new JScrollPane(createTablePanel()), BorderLayout.CENTER);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Button panel
        mainPanel.add(createButtonPanel(), BorderLayout.SOUTH);

        // Add main panel to frame
        add(mainPanel, BorderLayout.CENTER);

        // Status bar
        statusLabel = new JLabel(" ត្រៀមខ្លួន | សរុបសិស្ស: 0");
        statusLabel.setFont(khmerFont);
        statusLabel.setBorder(BorderFactory.createEtchedBorder());
        add(statusLabel, BorderLayout.PAGE_END);

        setLocationRelativeTo(null);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(70, 130, 180));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel titleLabel = new JLabel("🏫 ប្រព័ន្ធគ្រប់គ្រងសិស្ស - SQL Server");
        titleLabel.setFont(khmerFontLarge);
        titleLabel.setForeground(Color.WHITE);

        JLabel dbLabel = new JLabel("អ្នកប្រើ: sa | មូលដ្ឋានទិន្នន័យ: StudentDB");
        dbLabel.setFont(khmerFont);
        dbLabel.setForeground(new Color(220, 220, 220));

        panel.add(titleLabel, BorderLayout.WEST);
        panel.add(dbLabel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panel.setBackground(new Color(240, 248, 255));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JLabel lblSearch = new JLabel("ស្វែងរក:");
        lblSearch.setFont(khmerFontBold);

        txtSearch = new JTextField(20);
        txtSearch.setFont(khmerFont);
        txtSearch.setToolTipText("វាយបញ្ចូលពាក្យស្វែងរក...");

        // Add real-time search
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filterTable();
            }
        });

        String[] searchFields = {"ទាំងអស់", "លេខសម្គាល់", "នាមខ្លួន", "នាមត្រកូល", "ឈ្មោះឡាតាំង", "លេខទូរស័ព្ទ"};
        cmbSearchField = new JComboBox<>(searchFields);
        cmbSearchField.setFont(khmerFont);
        cmbSearchField.addActionListener(e -> filterTable());

        btnSearch = createStyledButton("ស្វែងរក", new Color(30, 144, 255));
        btnSearch.addActionListener(e -> filterTable());

        btnExport = createStyledButton("ចេញជា CSV", new Color(46, 139, 87));
        btnExport.addActionListener(e -> exportToCSV());

        btnPrint = createStyledButton("បោះពុម្ព", new Color(218, 165, 32));
        btnPrint.addActionListener(e -> printTable());

        btnStatistics = createStyledButton("ស្ថិតិ", new Color(148, 0, 211));
        btnStatistics.addActionListener(e -> showStatistics());

        panel.add(lblSearch);
        panel.add(txtSearch);
        panel.add(cmbSearchField);
        panel.add(btnSearch);
        panel.add(btnExport);
        panel.add(btnPrint);
        panel.add(btnStatistics);

        return panel;
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(0, 102, 204), 2),
                "បញ្ចូលព័ត៌មានសិស្ស"
        ));
        panel.setPreferredSize(new Dimension(450, 650));
        panel.setBackground(new Color(248, 248, 255));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Initialize components with Khmer font
        txtFirstName = createStyledTextField();
        txtLastName = createStyledTextField();
        txtLatinName = createStyledTextField();
        txtGender = createStyledTextField();
        txtPhone = createStyledTextField();
        txtEmail = createStyledTextField();

        txtPOB = new JTextArea(3, 20);
        txtPOB.setFont(khmerFont);
        txtPOB.setLineWrap(true);
        txtPOB.setWrapStyleWord(true);
        txtPOB.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        txtAddress = new JTextArea(5, 20);
        txtAddress.setFont(khmerFont);
        txtAddress.setLineWrap(true);
        txtAddress.setWrapStyleWord(true);
        txtAddress.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        // Date spinner
        spnDOB = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(spnDOB, "yyyy-MM-dd");
        spnDOB.setEditor(dateEditor);
        spnDOB.setFont(khmerFont);
        spnDOB.setValue(new java.util.Date());

        // Gender combo box
        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        genderPanel.setBackground(panel.getBackground());
        ButtonGroup genderGroup = new ButtonGroup();
        JRadioButton rbMale = new JRadioButton("ប្រុស");
        JRadioButton rbFemale = new JRadioButton("ស្រី");
        rbMale.setFont(khmerFont);
        rbFemale.setFont(khmerFont);
        rbMale.setSelected(true);
        genderGroup.add(rbMale);
        genderGroup.add(rbFemale);
        genderPanel.add(rbMale);
        genderPanel.add(rbFemale);

        // Add action to set gender text
        rbMale.addActionListener(e -> txtGender.setText("ប្រុស"));
        rbFemale.addActionListener(e -> txtGender.setText("ស្រី"));

        // Add components
        int row = 0;

        gbc.gridy = row++;
        panel.add(createStyledLabel("នាមខ្លួន (ខ្មែរ): *"), gbc);
        gbc.gridy = row++;
        panel.add(txtFirstName, gbc);

        gbc.gridy = row++;
        panel.add(createStyledLabel("នាមត្រកូល (ខ្មែរ): *"), gbc);
        gbc.gridy = row++;
        panel.add(txtLastName, gbc);

        gbc.gridy = row++;
        panel.add(createStyledLabel("ឈ្មោះឡាតាំង: *"), gbc);
        gbc.gridy = row++;
        panel.add(txtLatinName, gbc);

        gbc.gridy = row++;
        panel.add(createStyledLabel("ភេទ: *"), gbc);
        gbc.gridy = row++;
        panel.add(genderPanel, gbc);

        gbc.gridy = row++;
        panel.add(createStyledLabel("ថ្ងៃខែឆ្នាំកំណើត: *"), gbc);
        gbc.gridy = row++;
        panel.add(spnDOB, gbc);

        gbc.gridy = row++;
        panel.add(createStyledLabel("លេខទូរស័ព្ទ (៩-១០ខ្ទង់): *"), gbc);
        gbc.gridy = row++;
        panel.add(txtPhone, gbc);

        gbc.gridy = row++;
        panel.add(createStyledLabel("អ៊ីមែល: *"), gbc);
        gbc.gridy = row++;
        panel.add(txtEmail, gbc);

        gbc.gridy = row++;
        panel.add(createStyledLabel("ទីកន្លែងកំណើត:"), gbc);
        gbc.gridy = row++;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 0.5;
        panel.add(new JScrollPane(txtPOB), gbc);

        gbc.gridy = row++;
        panel.add(createStyledLabel("អាសយដ្ឋាន:"), gbc);
        gbc.gridy = row++;
        gbc.weighty = 1.0;
        panel.add(new JScrollPane(txtAddress), gbc);

        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(0, 102, 0), 2),
                "បញ្ជីសិស្ស"
        ));

        String[] columns = {"លេខសម្គាល់", "នាមខ្លួន", "នាមត្រកូល", "ឈ្មោះឡាតាំង",
                "ភេទ", "ថ្ងៃកំណើត", "លេខទូរស័ព្ទ", "អ៊ីមែល"};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                return column == 0 ? Integer.class : String.class;
            }
        };

        studentTable = new JTable(tableModel);
        studentTable.setRowHeight(30);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.setFont(khmerFont);
        studentTable.getTableHeader().setFont(khmerFontBold);
        studentTable.getTableHeader().setBackground(new Color(0, 102, 204));
        studentTable.getTableHeader().setForeground(Color.black);
        studentTable.setSelectionBackground(new Color(173, 216, 230));
        studentTable.setGridColor(new Color(200, 200, 200));
        studentTable.setShowGrid(true);

        // Enable sorting
        tableSorter = new TableRowSorter<>(tableModel);
        studentTable.setRowSorter(tableSorter);

        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedStudent();
            }
        });

        // Set column widths
        studentTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        studentTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        studentTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        studentTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        studentTable.getColumnModel().getColumn(4).setPreferredWidth(70);
        studentTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        studentTable.getColumnModel().getColumn(6).setPreferredWidth(110);
        studentTable.getColumnModel().getColumn(7).setPreferredWidth(180);

        panel.add(new JScrollPane(studentTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panel.setBackground(new Color(229, 229, 229));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

        btnTestConnection = createStyledButton("🔗 តេស្តការភ្ជាប់", new Color(70, 130, 180));
        btnAdd = createStyledButton("➕ បន្ថែមសិស្ស", new Color(60, 179, 113));
        btnUpdate = createStyledButton("✏️ កែប្រែ", new Color(255, 165, 0));
        btnDelete = createStyledButton("🗑️ លុប", new Color(220, 20, 60));
        btnClear = createStyledButton("🧹 លុបបំបាត់", new Color(128, 128, 128));
        btnRefresh = createStyledButton("🔄 ផ្ទុកឡើងវិញ", new Color(30, 144, 255));

        // Add actions
        btnTestConnection.addActionListener(e -> testDatabaseConnection());
        btnAdd.addActionListener(e -> addStudent());
        btnUpdate.addActionListener(e -> updateStudent());
        btnDelete.addActionListener(e -> deleteStudent());
        btnClear.addActionListener(e -> clearForm());
        btnRefresh.addActionListener(e -> loadStudentData());

        panel.add(btnTestConnection);
        panel.add(btnAdd);
        panel.add(btnUpdate);
        panel.add(btnDelete);
        panel.add(btnClear);
        panel.add(btnRefresh);

        return panel;
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField(20);
        field.setFont(khmerFont);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(150, 150, 150)),
                BorderFactory.createEmptyBorder(1, 5, 1, 5)
        ));
        return field;
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(khmerFontBold);
        label.setForeground(new Color(0, 51, 102));
        return label;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(khmerFontBold);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });

        return button;
    }

    private void testDatabaseConnection() {
        btnTestConnection.setEnabled(false);
        btnTestConnection.setText("កំពុងពិនិត្យ...");

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                return DatabaseConnection.testConnection();
            }

            @Override
            protected void done() {
                try {
                    boolean connected = get();
                    if (connected) {
                        JOptionPane.showMessageDialog(StudentForm.this,
                                "✅ ការភ្ជាប់ទៅកាន់មូលដ្ឋានទិន្នន័យជោគជ័យ!\n\n" +
                                        "ប្រភេទការភ្ជាប់: SQL Server\n" +
                                        "អ្នកប្រើ: sa\n" +
                                        "មូលដ្ឋានទិន្នន័យ: StudentDB",
                                "ការតេស្តការភ្ជាប់",
                                JOptionPane.INFORMATION_MESSAGE);
                        statusLabel.setText(" ភ្ជាប់ទៅកាន់ SQL Server | អ្នកប្រើ: sa");
                    } else {
                        JOptionPane.showMessageDialog(StudentForm.this,
                                "❌ ការភ្ជាប់ទៅកាន់មូលដ្ឋានទិន្នន័យបរាជ័យ!\n\n" +
                                        "សូមពិនិត្យ:\n" +
                                        "1. SQL Server ដំណើរការទេ\n" +
                                        "2. ឈ្មោះអ្នកប្រើ: sa / ពាក្យសម្ងាត់: admin\n" +
                                        "3. SQL Authentication បានបើក\n" +
                                        "4. Port 1433 បើក",
                                "កំហុសការភ្ជាប់",
                                JOptionPane.ERROR_MESSAGE);
                        statusLabel.setText(" ការភ្ជាប់បរាជ័យ");
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(StudentForm.this,
                            "កំហុស: " + e.getMessage(),
                            "កំហុស",
                            JOptionPane.ERROR_MESSAGE);
                } finally {
                    btnTestConnection.setEnabled(true);
                    btnTestConnection.setText("🔗 តេស្តការភ្ជាប់");
                }
            }
        };
        worker.execute();
    }

    private void loadStudentData() {
        statusLabel.setText(" កំពុងផ្ទុកទិន្នន័យសិស្សពី SQL Server...");

        SwingWorker<List<Student>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Student> doInBackground() {
                return studentDAO.getAllStudents();
            }

            @Override
            protected void done() {
                try {
                    List<Student> students = get();
                    tableModel.setRowCount(0);

                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

                    for (Student student : students) {
                        Object[] row = {
                                student.getStudentID(),
                                student.getFirstName(),
                                student.getLastName(),
                                student.getLatinName(),
                                student.getGender(),
                                student.getDob().format(formatter),
                                student.getPhone(),
                                student.getEmail()
                        };
                        tableModel.addRow(row);
                    }

                    statusLabel.setText(" សរុបសិស្ស: " + students.size() + " នាក់ | SQL Server");
                    setTitle("ប្រព័ន្ធគ្រប់គ្រងសិស្ស - សរុប " + students.size() + " នាក់");

                } catch (Exception e) {
                    statusLabel.setText(" កំហុសក្នុងការផ្ទុកទិន្នន័យ");
                    JOptionPane.showMessageDialog(StudentForm.this,
                            "កំហុសក្នុងការផ្ទុកទិន្នន័យសិស្ស: " + e.getMessage(),
                            "កំហុសមូលដ្ឋានទិន្នន័យ",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void loadSelectedStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow >= 0) {
            int modelRow = studentTable.convertRowIndexToModel(selectedRow);
            int studentID = (int) tableModel.getValueAt(modelRow, 0);

            SwingWorker<Student, Void> worker = new SwingWorker<>() {
                @Override
                protected Student doInBackground() {
                    return studentDAO.getStudentById(studentID);
                }

                @Override
                protected void done() {
                    try {
                        Student student = get();
                        if (student != null) {
                            txtFirstName.setText(student.getFirstName());
                            txtLastName.setText(student.getLastName());
                            txtLatinName.setText(student.getLatinName());
                            txtGender.setText(student.getGender());

                            java.util.Date date = Timestamp.valueOf(student.getDob());
                            spnDOB.setValue(date);

                            txtPOB.setText(student.getPob());
                            txtAddress.setText(student.getAddress());
                            txtPhone.setText(student.getPhone());
                            txtEmail.setText(student.getEmail());

                            statusLabel.setText("កំពុងកែប្រែសិស្សលេខ: " + studentID);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };
            worker.execute();
        }
    }

    private void addStudent() {
        if (!validateForm()) return;

        statusLabel.setText(" កំពុងបន្ថែមសិស្សថ្មី...");

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                Student student = createStudentFromForm();
                return studentDAO.addStudent(student);
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(StudentForm.this,
                                "✅ សិស្សត្រូវបានបន្ថែមដោយជោគជ័យ!",
                                "ជោគជ័យ",
                                JOptionPane.INFORMATION_MESSAGE);
                        loadStudentData();
                        clearForm();
                    } else {
                        JOptionPane.showMessageDialog(StudentForm.this,
                                "❌ មិនអាចបន្ថែមសិស្សបានទេ។",
                                "បរាជ័យ",
                                JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(StudentForm.this,
                            "កំហុស: " + e.getMessage(),
                            "កំហុស",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void updateStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "សូមជ្រើសរើសសិស្សដើម្បីកែប្រែ។",
                    "ព្រមាន",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!validateForm()) return;

        statusLabel.setText(" កំពុងកែប្រែព័ត៌មានសិស្ស...");

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                int modelRow = studentTable.convertRowIndexToModel(selectedRow);
                Student student = createStudentFromForm();
                student.setStudentID((int) tableModel.getValueAt(modelRow, 0));
                return studentDAO.updateStudent(student);
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(StudentForm.this,
                                "✅ ព័ត៌មានសិស្សត្រូវបានកែប្រែដោយជោគជ័យ!",
                                "ជោគជ័យ",
                                JOptionPane.INFORMATION_MESSAGE);
                        loadStudentData();
                        clearForm();
                    } else {
                        JOptionPane.showMessageDialog(StudentForm.this,
                                "❌ មិនអាចកែប្រែព័ត៌មានសិស្សបានទេ។",
                                "បរាជ័យ",
                                JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(StudentForm.this,
                            "កំហុស: " + e.getMessage(),
                            "កំហុស",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void deleteStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "សូមជ្រើសរើសសិស្សដើម្បីលុប។",
                    "ព្រមាន",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = studentTable.convertRowIndexToModel(selectedRow);
        int studentID = (int) tableModel.getValueAt(modelRow, 0);
        String studentName = tableModel.getValueAt(modelRow, 1) + " " + tableModel.getValueAt(modelRow, 2);

        int confirm = JOptionPane.showConfirmDialog(this,
                "តើអ្នកពិតជាចង់លុបសិស្សនេះមែនទេ?\n\n" +
                        "លេខសម្គាល់: " + studentID + "\n" +
                        "ឈ្មោះ: " + studentName,
                "បញ្ជាក់ការលុប",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            statusLabel.setText(" កំពុងលុបសិស្ស...");

            SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
                @Override
                protected Boolean doInBackground() {
                    return studentDAO.deleteStudent(studentID);
                }

                @Override
                protected void done() {
                    try {
                        if (get()) {
                            JOptionPane.showMessageDialog(StudentForm.this,
                                    "✅ សិស្សត្រូវបានលុបដោយជោគជ័យ!",
                                    "ជោគជ័យ",
                                    JOptionPane.INFORMATION_MESSAGE);
                            loadStudentData();
                            clearForm();
                        } else {
                            JOptionPane.showMessageDialog(StudentForm.this,
                                    "❌ មិនអាចលុបសិស្សបានទេ។",
                                    "បរាជ័យ",
                                    JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(StudentForm.this,
                                "កំហុស: " + e.getMessage(),
                                "កំហុស",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }

    private void filterTable() {
        String searchText = txtSearch.getText().toLowerCase();
        String searchField = (String) cmbSearchField.getSelectedItem();

        if (searchText.trim().isEmpty()) {
            tableSorter.setRowFilter(null);
            return;
        }

        RowFilter<DefaultTableModel, Object> rf = null;
        try {
            switch (searchField) {
                case "ទាំងអស់":
                    rf = RowFilter.regexFilter("(?i)" + searchText);
                    break;
                case "លេខសម្គាល់":
                    rf = RowFilter.regexFilter("^" + searchText, 0);
                    break;
                case "នាមខ្លួន":
                    rf = RowFilter.regexFilter("(?i)" + searchText, 1);
                    break;
                case "នាមត្រកូល":
                    rf = RowFilter.regexFilter("(?i)" + searchText, 2);
                    break;
                case "ឈ្មោះឡាតាំង":
                    rf = RowFilter.regexFilter("(?i)" + searchText, 3);
                    break;
                case "លេខទូរស័ព្ទ":
                    rf = RowFilter.regexFilter(searchText, 6);
                    break;
            }
        } catch (java.util.regex.PatternSyntaxException e) {
            return;
        }
        tableSorter.setRowFilter(rf);

        int visibleRows = studentTable.getRowCount();
        statusLabel.setText(" រកឃើញ: " + visibleRows + " នាក់ | ស្វែងរក: " + searchText);
    }

    private void exportToCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("រក្សាទុកជា CSV");
        fileChooser.setSelectedFile(new java.io.File("students.csv"));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            java.io.File file = fileChooser.getSelectedFile();

            try (FileWriter writer = new FileWriter(file)) {
                // Write header
                for (int i = 0; i < tableModel.getColumnCount(); i++) {
                    writer.write(tableModel.getColumnName(i));
                    if (i < tableModel.getColumnCount() - 1) {
                        writer.write(",");
                    }
                }
                writer.write("\n");

                // Write data
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    for (int j = 0; j < tableModel.getColumnCount(); j++) {
                        Object value = tableModel.getValueAt(i, j);
                        writer.write(value != null ? value.toString() : "");
                        if (j < tableModel.getColumnCount() - 1) {
                            writer.write(",");
                        }
                    }
                    writer.write("\n");
                }

                JOptionPane.showMessageDialog(this,
                        "✅ ទិន្នន័យត្រូវបានរក្សាទុកជា CSV ដោយជោគជ័យ!\n" +
                                "ទីតាំង: " + file.getAbsolutePath(),
                        "ជោគជ័យ",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (IOException e) {
                JOptionPane.showMessageDialog(this,
                        "❌ មិនអាចរក្សាទុកឯកសារបានទេ: " + e.getMessage(),
                        "កំហុស",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void printTable() {
        try {
            boolean complete = studentTable.print();
            if (complete) {
                JOptionPane.showMessageDialog(this,
                        "✅ បោះពុម្ពដោយជោគជ័យ!",
                        "ជោគជ័យ",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "⚠️ ការបោះពុម្ពត្រូវបានលុបចោល",
                        "ព្រមាន",
                        JOptionPane.WARNING_MESSAGE);
            }
        } catch (java.awt.print.PrinterException e) {
            JOptionPane.showMessageDialog(this,
                    "❌ កំហុសក្នុងការបោះពុម្ព: " + e.getMessage(),
                    "កំហុស",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showStatistics() {
        int totalStudents = tableModel.getRowCount();
        int maleCount = 0;
        int femaleCount = 0;

        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String gender = tableModel.getValueAt(i, 4).toString();
            if (gender.equals("ប្រុស") || gender.equalsIgnoreCase("M")) {
                maleCount++;
            } else if (gender.equals("ស្រី") || gender.equalsIgnoreCase("F")) {
                femaleCount++;
            }
        }

        String stats = "ស្ថិតិសិស្ស:\n\n" +
                "សរុបសិស្ស: " + totalStudents + " នាក់\n" +
                "សិស្សប្រុស: " + maleCount + " នាក់\n" +
                "សិស្សស្រី: " + femaleCount + " នាក់\n" +
                "សិស្សប្រុស: " + (totalStudents > 0 ? String.format("%.1f", (maleCount * 100.0 / totalStudents)) : "0") + "%\n" +
                "សិស្សស្រី: " + (totalStudents > 0 ? String.format("%.1f", (femaleCount * 100.0 / totalStudents)) : "0") + "%";

        JOptionPane.showMessageDialog(this,
                stats,
                "ស្ថិតិសិស្ស",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private Student createStudentFromForm() {
        Student student = new Student();
        student.setFirstName(txtFirstName.getText());
        student.setLastName(txtLastName.getText());
        student.setLatinName(txtLatinName.getText());
        student.setGender(txtGender.getText());

        java.util.Date date = (java.util.Date) spnDOB.getValue();
        student.setDob(new Timestamp(date.getTime()).toLocalDateTime());

        student.setPob(txtPOB.getText());
        student.setAddress(txtAddress.getText());
        student.setPhone(txtPhone.getText());
        student.setEmail(txtEmail.getText());

        return student;
    }

    private boolean validateForm() {
        StringBuilder errors = new StringBuilder();

        if (txtFirstName.getText().trim().isEmpty())
            errors.append("• នាមខ្លួនត្រូវតែបំពេញ\n");
        if (txtLastName.getText().trim().isEmpty())
            errors.append("• នាមត្រកូលត្រូវតែបំពេញ\n");
        if (txtLatinName.getText().trim().isEmpty())
            errors.append("• ឈ្មោះឡាតាំងត្រូវតែបំពេញ\n");
        if (txtGender.getText().trim().isEmpty())
            errors.append("• ភេទត្រូវតែបំពេញ\n");
        if (!txtGender.getText().matches("ប្រុស|ស្រី|M|F"))
            errors.append("• ភេទត្រូវតែជា 'ប្រុស', 'ស្រី', 'M' ឬ 'F'\n");
        if (txtPhone.getText().trim().isEmpty())
            errors.append("• លេខទូរស័ព្ទត្រូវតែបំពេញ\n");
        if (!txtPhone.getText().matches("\\d{9,10}")) {
            errors.append("• លេខទូរស័ព្ទត្រូវតែមាន ៩ ឬ ១០ ខ្ទង់\n");
        }
        if (txtEmail.getText().trim().isEmpty())
            errors.append("• អ៊ីមែលត្រូវតែបំពេញ\n");
        if (!txtEmail.getText().matches("^[A-Za-z0-9+_.-]+@(.+)$"))
            errors.append("• ទ្រង់ទ្រាយអ៊ីមែលមិនត្រឹមត្រូវ\n");

        if (errors.length() > 0) {
            JOptionPane.showMessageDialog(this,
                    "សូមកែកំហុសខាងក្រោម:\n\n" + errors.toString(),
                    "កំហុសការផ្ទៀងផ្ទាត់",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

    private void clearForm() {
        txtFirstName.setText("");
        txtLastName.setText("");
        txtLatinName.setText("");
        txtGender.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        txtPOB.setText("");
        txtAddress.setText("");
        spnDOB.setValue(new java.util.Date());
        studentTable.clearSelection();
        txtSearch.setText("");
        statusLabel.setText(" ត្រៀមខ្លួន | SQL Server: sa");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Set system look and feel
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

                System.out.println("=".repeat(60));
                System.out.println("   STUDENT MANAGEMENT SYSTEM");
                System.out.println("   SQL Server Authentication");
                System.out.println("   Username: sa");
                System.out.println("   Password: admin");
                System.out.println("   Language: Khmer");
                System.out.println("=".repeat(60));

                // Initialize database
                DatabaseConnection.initializeDatabase();

                // Test connection
                boolean connected = DatabaseConnection.testConnection();

                if (!connected) {
                    int option = JOptionPane.showConfirmDialog(null,
                            "មិនអាចភ្ជាប់ទៅកាន់ SQL Server ជាមួយ sa/admin!\n\n" +
                                    "តើបន្តដែរឬទេ?",
                            "កំហុសការភ្ជាប់",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.ERROR_MESSAGE);

                    if (option != JOptionPane.YES_OPTION) {
                        return;
                    }
                }

                // Create and show form
                System.out.println("🚀 កំពុងចាប់ផ្ដើមកម្មវិធី...");
                StudentForm form = new StudentForm();
                form.setVisible(true);

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "មិនអាចចាប់ផ្ដើមកម្មវិធីបាន: " + e.getMessage(),
                        "កំហុសការចាប់ផ្ដើម",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}