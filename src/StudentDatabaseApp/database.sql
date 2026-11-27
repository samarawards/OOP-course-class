-- 1. Buat Database jika belum ada
CREATE DATABASE IF NOT EXISTS db_mahasiswa;
USE db_mahasiswa;

-- 2. Buat Tabel students
CREATE TABLE IF NOT EXISTS students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nim VARCHAR(20) NOT NULL UNIQUE,
    nama VARCHAR(100) NOT NULL,
    jurusan VARCHAR(50) NOT NULL,
    ipk DOUBLE NOT NULL
);

-- 3. Data Awal (Dummy Data) untuk Pengujian CRUD
INSERT INTO students (nim, nama, jurusan, ipk) VALUES
('23001001', 'Ahmad Pratama', 'Teknik Informatika', 3.82),
('23001002', 'Budi Santoso', 'Sistem Informasi', 3.65),
('23001003', 'Citra Dewi', 'Teknik Informatika', 3.91),
('23001004', 'Dimas Anggara', 'Teknik Komputer', 3.45)
ON DUPLICATE KEY UPDATE nama=VALUES(nama);
