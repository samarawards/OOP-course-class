package StudentDatabaseApp;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {

    // Konfigurasi Database MySQL (Default Laragon & XAMPP: User root, Password kosong)
    private static final String DB_HOST = "localhost";
    private static final String DB_PORT = "3306";
    private static final String DB_NAME = "db_mahasiswa";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    // JDBC Base URL (tanpa nama database, untuk auto-create database)
    private static final String JDBC_BASE_URL = "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/"
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    // JDBC URL ke database spesifik
    private static final String JDBC_URL = "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME 
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";

    // Mendaftarkan driver saat class dimuat
    static {
        try {
            Class.forName(DRIVER_CLASS);
        } catch (ClassNotFoundException e) {
            System.err.println("[JDBC WARNING] Driver MySQL Connector/J belum terbaca di classpath: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(DRIVER_CLASS);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL Connector tidak ditemukan di classpath (lib/mysql-connector-j-8.3.0.jar).\nPastikan file JAR sudah ada di Referenced Libraries VS Code.", e);
        }
        return DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASSWORD);
    }

    public static boolean isDriverAvailable() {
        try {
            Class.forName(DRIVER_CLASS);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    public static void initializeDatabase() throws SQLException {
        try {
            Class.forName(DRIVER_CLASS);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL Connector tidak ditemukan di classpath.", e);
        }

        // 1. Auto-create database jika belum dibuat di phpMyAdmin / HeidiSQL
        try (Connection baseConn = DriverManager.getConnection(JDBC_BASE_URL, DB_USER, DB_PASSWORD);
             Statement stmt = baseConn.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
            System.out.println("[DB INFO] Database '" + DB_NAME + "' berhasil diverifikasi/dibuat.");
        }

        // 2. Auto-create tabel students
        String createTableSQL = "CREATE TABLE IF NOT EXISTS students ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "nim VARCHAR(20) NOT NULL UNIQUE, "
                + "nama VARCHAR(100) NOT NULL, "
                + "jurusan VARCHAR(50) NOT NULL, "
                + "ipk DOUBLE NOT NULL"
                + ")";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(createTableSQL);
            System.out.println("[DB INFO] Tabel 'students' berhasil diverifikasi/dibuat.");
        }
    }
}
