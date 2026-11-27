package StudentDatabaseApp;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;

public class StudentAppGUI extends JFrame {

    // DAO Instance
    private final StudentDAO studentDAO = new StudentDAO();

    // GUI Form Components
    private JTextField txtNim;
    private JTextField txtNama;
    private JTextField txtJurusan;
    private JTextField txtIpk;

    // GUI Action Buttons
    private JButton btnSave;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;
    private JButton btnRefresh;

    // Status Indicator Label (Menampilkan feedback live threading)
    private JLabel lblStatus;

    // Table Components
    private JTable tableStudents;
    private DefaultTableModel tableModel;

    public StudentAppGUI() {
        super("Student Management System - Thread & Database Exploration");
        initUI();
        initDatabaseAsync();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(880, 640);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // 1. HEADER PANEL
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(41, 128, 185));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel lblTitle = new JLabel("STUDENT MANAGEMENT SYSTEM");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSubtitle = new JLabel("Exploration: Asynchronous DB Threads (Background Thread > invokeLater > GUI)");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitle.setForeground(new Color(236, 240, 241));

        headerPanel.add(lblTitle, BorderLayout.NORTH);
        headerPanel.add(lblSubtitle, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // 2. MAIN CENTER CONTENT PANEL (Form & Table)
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        // Form Input Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(" Form Data Mahasiswa "));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtNim = new JTextField(15);
        txtNama = new JTextField(20);
        txtJurusan = new JTextField(15);
        txtIpk = new JTextField(10);

        // Baris 0: NIM
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(new JLabel("NIM:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        formPanel.add(txtNim, gbc);

        // Baris 1: Nama Mahasiswa
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Nama Lengkap:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1.0;
        formPanel.add(txtNama, gbc);

        // Baris 2: Jurusan
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Jurusan:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 1.0;
        formPanel.add(txtJurusan, gbc);

        // Baris 3: IPK
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formPanel.add(new JLabel("IPK:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3; gbc.weightx = 1.0;
        formPanel.add(txtIpk, gbc);

        // Button Control Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnSave = new JButton("Save (Insert)");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnClear = new JButton("Clear Form");
        btnRefresh = new JButton("Refresh Data");

        // Styling Buttons
        btnSave.setBackground(new Color(46, 204, 113));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);

        btnUpdate.setBackground(new Color(241, 196, 15));
        btnUpdate.setForeground(Color.DARK_GRAY);
        btnUpdate.setFocusPainted(false);

        btnDelete.setBackground(new Color(231, 76, 60));
        btnDelete.setForeground(Color.WHITE);
        btnDelete.setFocusPainted(false);

        buttonPanel.add(btnSave);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);
        buttonPanel.add(btnRefresh);

        // Combine Form and Buttons into Top Section of Center
        JPanel formContainer = new JPanel(new BorderLayout());
        formContainer.add(formPanel, BorderLayout.CENTER);
        formContainer.add(buttonPanel, BorderLayout.SOUTH);
        centerPanel.add(formContainer, BorderLayout.NORTH);

        // Table Panel
        String[] columnNames = {"ID", "NIM", "Nama Mahasiswa", "Jurusan", "IPK"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Table read-only langsung dari GUI
            }
        };

        tableStudents = new JTable(tableModel);
        tableStudents.setRowHeight(24);
        tableStudents.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tableStudents.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Mouse click on table row populates the form
        tableStudents.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = tableStudents.getSelectedRow();
                if (selectedRow != -1) {
                    txtNim.setText(tableModel.getValueAt(selectedRow, 1).toString());
                    txtNama.setText(tableModel.getValueAt(selectedRow, 2).toString());
                    txtJurusan.setText(tableModel.getValueAt(selectedRow, 3).toString());
                    txtIpk.setText(tableModel.getValueAt(selectedRow, 4).toString());
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tableStudents);
        scrollPane.setBorder(BorderFactory.createTitledBorder(" Daftar Data Mahasiswa (Database) "));
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // 3. STATUS BAR FOOTER PANEL
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        statusPanel.setBackground(new Color(245, 247, 250));

        lblStatus = new JLabel("Status: Ready.");
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblStatus.setForeground(Color.DARK_GRAY);

        statusPanel.add(lblStatus, BorderLayout.WEST);
        add(statusPanel, BorderLayout.SOUTH);

        // 4. ATTACH EVENT HANDLERS DENGAN THREAD PATTERN
        attachEventHandlers();
    }

    private void attachEventHandlers() {
        btnSave.addActionListener(e -> {
            // Validasi Input
            String nim = txtNim.getText().trim();
            String nama = txtNama.getText().trim();
            String jurusan = txtJurusan.getText().trim();
            String ipkStr = txtIpk.getText().trim();

            if (nim.isEmpty() || nama.isEmpty() || jurusan.isEmpty() || ipkStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Semua field input harus diisi!", "Validasi Form", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double ipk;
            try {
                ipk = Double.parseDouble(ipkStr);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Nilai IPK harus berupa angka desimal (contoh: 3.85)!", "Format Salah", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Student newStudent = new Student(nim, nama, jurusan, ipk);

            // 1. Sesuai Requirement: Click handler > Disable button > Show label "Saving…"
            setControlsEnabled(false);
            lblStatus.setText("Status: Saving to database... Please wait...");
            lblStatus.setForeground(new Color(41, 128, 185)); // Biru

            // 2. Sesuai Requirement: DB on a thread
            new Thread(() -> {
                try {
                    // Simulasi jeda latensi jaringan/I-O (agar efek thread non-blocking terlihat jelas)
                    Thread.sleep(700);

                    // Operasi DAO ke Database dengan Transaction Commit/Rollback
                    studentDAO.insert(newStudent);

                    // Ambil list terbaru di background thread
                    List<Student> latestList = studentDAO.getAll();

                    // 3. Sesuai Requirement: invokeLater > UI/GUI
                    SwingUtilities.invokeLater(() -> {
                        updateTable(latestList);
                        clearForm();
                        lblStatus.setText("Status: Data mahasiswa berhasil disimpan (Saved successfully)!");
                        lblStatus.setForeground(new Color(39, 174, 96)); // Hijau
                        setControlsEnabled(true);
                        JOptionPane.showMessageDialog(this, "Data mahasiswa berhasil disimpan ke database!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    });

                } catch (SQLException ex) {
                    // Penanganan kegagalan query / koneksi DB
                    SwingUtilities.invokeLater(() -> {
                        lblStatus.setText("Status: Database Error - " + ex.getMessage());
                        lblStatus.setForeground(new Color(192, 57, 43)); // Merah
                        setControlsEnabled(true);
                        JOptionPane.showMessageDialog(this, "Gagal menyimpan ke database:\n" + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                    });
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        });

        btnUpdate.addActionListener(e -> {
            String nim = txtNim.getText().trim();
            String nama = txtNama.getText().trim();
            String jurusan = txtJurusan.getText().trim();
            String ipkStr = txtIpk.getText().trim();

            if (nim.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pilih data dari tabel atau masukkan NIM yang akan di-update!", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double ipk;
            try {
                ipk = Double.parseDouble(ipkStr);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Nilai IPK harus berupa angka desimal!", "Format Salah", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Student student = new Student(nim, nama, jurusan, ipk);

            // Disable controls & Show "Updating..."
            setControlsEnabled(false);
            lblStatus.setText("Status: Updating record in database... Please wait...");
            lblStatus.setForeground(new Color(41, 128, 185));

            // Background Thread
            new Thread(() -> {
                try {
                    Thread.sleep(700);
                    studentDAO.update(student);
                    List<Student> latestList = studentDAO.getAll();

                    // invokeLater > UI Update
                    SwingUtilities.invokeLater(() -> {
                        updateTable(latestList);
                        clearForm();
                        lblStatus.setText("Status: Data mahasiswa NIM " + nim + " berhasil di-update!");
                        lblStatus.setForeground(new Color(39, 174, 96));
                        setControlsEnabled(true);
                        JOptionPane.showMessageDialog(this, "Data mahasiswa berhasil di-update!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    });

                } catch (SQLException ex) {
                    SwingUtilities.invokeLater(() -> {
                        lblStatus.setText("Status: Update Error - " + ex.getMessage());
                        lblStatus.setForeground(new Color(192, 57, 43));
                        setControlsEnabled(true);
                        JOptionPane.showMessageDialog(this, "Gagal meng-update database:\n" + ex.getMessage(), "Update Error", JOptionPane.ERROR_MESSAGE);
                    });
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        });

        btnDelete.addActionListener(e -> {
            String nim = txtNim.getText().trim();
            if (nim.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pilih data dari tabel atau masukkan NIM yang akan dihapus!", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Apakah Anda yakin ingin menghapus data mahasiswa dengan NIM " + nim + "?",
                    "Konfirmasi Hapus",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            // Disable controls & Show "Deleting..."
            setControlsEnabled(false);
            lblStatus.setText("Status: Deleting record from database... Please wait...");
            lblStatus.setForeground(new Color(192, 57, 43));

            // Background Thread
            new Thread(() -> {
                try {
                    Thread.sleep(700);
                    studentDAO.delete(nim);
                    List<Student> latestList = studentDAO.getAll();

                    // invokeLater > UI Update
                    SwingUtilities.invokeLater(() -> {
                        updateTable(latestList);
                        clearForm();
                        lblStatus.setText("Status: Data mahasiswa NIM " + nim + " berhasil dihapus!");
                        lblStatus.setForeground(new Color(39, 174, 96));
                        setControlsEnabled(true);
                        JOptionPane.showMessageDialog(this, "Data mahasiswa berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    });

                } catch (SQLException ex) {
                    SwingUtilities.invokeLater(() -> {
                        lblStatus.setText("Status: Delete Error - " + ex.getMessage());
                        lblStatus.setForeground(new Color(192, 57, 43));
                        setControlsEnabled(true);
                        JOptionPane.showMessageDialog(this, "Gagal menghapus data:\n" + ex.getMessage(), "Delete Error", JOptionPane.ERROR_MESSAGE);
                    });
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        });

        btnRefresh.addActionListener(e -> loadDataAsync());

        btnClear.addActionListener(e -> {
            clearForm();
            lblStatus.setText("Status: Form cleared. Ready.");
            lblStatus.setForeground(Color.DARK_GRAY);
        });
    }

    private void loadDataAsync() {
        setControlsEnabled(false);
        lblStatus.setText("Status: Loading records from database... Please wait...");
        lblStatus.setForeground(new Color(41, 128, 185));

        new Thread(() -> {
            try {
                Thread.sleep(500); // Simulasi delay fetching
                List<Student> students = studentDAO.getAll();

                SwingUtilities.invokeLater(() -> {
                    updateTable(students);
                    lblStatus.setText("Status: Data loaded successfully. Total records: " + students.size());
                    lblStatus.setForeground(new Color(39, 174, 96));
                    setControlsEnabled(true);
                });

            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Status: Failed to load data - " + ex.getMessage());
                    lblStatus.setForeground(new Color(192, 57, 43));
                    setControlsEnabled(true);
                });
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }
    
    private void initDatabaseAsync() {
        lblStatus.setText("Status: Connecting to MySQL database...");

        new Thread(() -> {
            try {
                DatabaseConnection.initializeDatabase();
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Status: Connected to Database. Ready.");
                    loadDataAsync();
                });
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Status: [DB Offline] " + ex.getMessage());
                    lblStatus.setForeground(new Color(192, 57, 43));
                    JOptionPane.showMessageDialog(
                            this,
                            "Koneksi ke MySQL gagal.\nPastikan:\n"
                            + "1. Laragon / XAMPP (MySQL) sudah di-Start (Port 3306).\n"
                            + "2. File 'mysql-connector-j-8.3.0.jar' ada di folder 'lib/' dan terdaftar di Referenced Libraries.\n\n"
                            + "Detail Error: " + ex.getMessage(),
                            "Koneksi Database Gagal",
                            JOptionPane.WARNING_MESSAGE
                    );
                });
            }
        }).start();
    }

    private void updateTable(List<Student> students) {
        tableModel.setRowCount(0);
        for (Student s : students) {
            tableModel.addRow(new Object[]{
                    s.getId(),
                    s.getNim(),
                    s.getNama(),
                    s.getJurusan(),
                    s.getIpk()
            });
        }
    }

    private void clearForm() {
        txtNim.setText("");
        txtNama.setText("");
        txtJurusan.setText("");
        txtIpk.setText("");
        tableStudents.clearSelection();
    }

    private void setControlsEnabled(boolean enabled) {
        btnSave.setEnabled(enabled);
        btnUpdate.setEnabled(enabled);
        btnDelete.setEnabled(enabled);
        btnRefresh.setEnabled(enabled);
        btnClear.setEnabled(enabled);
        txtNim.setEnabled(enabled);
        txtNama.setEnabled(enabled);
        txtJurusan.setEnabled(enabled);
        txtIpk.setEnabled(enabled);
        tableStudents.setEnabled(enabled);
    }

    public static void main(String[] args) {
        // Safe startup on Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            new StudentAppGUI().setVisible(true);
        });
    }
}
