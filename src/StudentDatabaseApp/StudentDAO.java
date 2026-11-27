package StudentDatabaseApp;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public void insert(Student student) throws SQLException {
        String sql = "INSERT INTO students (nim, nama, jurusan, ipk) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            // 1. Dapatkan Connection
            conn = DatabaseConnection.getConnection();

            // 2. Memulai Transaction (Non-Auto-Commit)
            conn.setAutoCommit(false);

            // 3. Menggunakan PreparedStatement
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, student.getNim());
            pstmt.setString(2, student.getNama());
            pstmt.setString(3, student.getJurusan());
            pstmt.setDouble(4, student.getIpk());

            // Eksekusi DML
            pstmt.executeUpdate();

            // 4. Commit Transaction jika seluruh operasi berhasil
            conn.commit();
            System.out.println("[DAO TRANSACTION COMMIT] Mahasiswa NIM " + student.getNim() + " berhasil disimpan.");

        } catch (SQLException ex) {
            // Rollback jika terjadi kesalahan/kegagalan eksekusi
            if (conn != null) {
                try {
                    conn.rollback();
                    System.err.println("[DAO TRANSACTION ROLLBACK] Terjadi error pada insert: " + ex.getMessage());
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                }
            }
            throw ex;

        } finally {
            // Kembalikan status auto-commit dan tutup resource
            if (pstmt != null) {
                try { pstmt.close(); } catch (SQLException e) { /* ignore */ }
            }
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) { /* ignore */ }
            }
        }
    }

    public List<Student> getAll() throws SQLException {
        String sql = "SELECT id, nim, nama, jurusan, ipk FROM students ORDER BY id DESC";
        List<Student> students = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            // Membaca baris-baris dari ResultSet
            while (rs.next()) {
                Student s = new Student();
                s.setId(rs.getInt("id"));
                s.setNim(rs.getString("nim"));
                s.setNama(rs.getString("nama"));
                s.setJurusan(rs.getString("jurusan"));
                s.setIpk(rs.getDouble("ipk"));
                students.add(s);
            }
        }
        return students;
    }

    public void update(Student student) throws SQLException {
        String sql = "UPDATE students SET nama = ?, jurusan = ?, ipk = ? WHERE nim = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Transaction begin

            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, student.getNama());
            pstmt.setString(2, student.getJurusan());
            pstmt.setDouble(3, student.getIpk());
            pstmt.setString(4, student.getNim());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Update gagal, data dengan NIM " + student.getNim() + " tidak ditemukan.");
            }

            conn.commit(); // Transaction commit
            System.out.println("[DAO TRANSACTION COMMIT] Update data NIM " + student.getNim() + " berhasil.");

        } catch (SQLException ex) {
            if (conn != null) {
                try {
                    conn.rollback(); // Transaction rollback
                    System.err.println("[DAO TRANSACTION ROLLBACK] Terjadi error pada update: " + ex.getMessage());
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                }
            }
            throw ex;

        } finally {
            if (pstmt != null) {
                try { pstmt.close(); } catch (SQLException e) { /* ignore */ }
            }
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) { /* ignore */ }
            }
        }
    }

    public void delete(String nim) throws SQLException {
        String sql = "DELETE FROM students WHERE nim = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Transaction begin

            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, nim);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Hapus data gagal, data dengan NIM " + nim + " tidak ditemukan.");
            }

            conn.commit(); // Transaction commit
            System.out.println("[DAO TRANSACTION COMMIT] Hapus data NIM " + nim + " berhasil.");

        } catch (SQLException ex) {
            if (conn != null) {
                try {
                    conn.rollback(); // Transaction rollback
                    System.err.println("[DAO TRANSACTION ROLLBACK] Terjadi error pada delete: " + ex.getMessage());
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                }
            }
            throw ex;

        } finally {
            if (pstmt != null) {
                try { pstmt.close(); } catch (SQLException e) { /* ignore */ }
            }
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) { /* ignore */ }
            }
        }
    }

    public Student getByNim(String nim) throws SQLException {
        String sql = "SELECT id, nim, nama, jurusan, ipk FROM students WHERE nim = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nim);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Student(
                            rs.getInt("id"),
                            rs.getString("nim"),
                            rs.getString("nama"),
                            rs.getString("jurusan"),
                            rs.getDouble("ipk")
                    );
                }
            }
        }
        return null;
    }
}
