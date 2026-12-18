package dao;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Koneksi JDBC ke MySQL. Pengaturan bisa diubah tanpa mengedit kode:
 * buat file db.properties di folder proyek, isi contoh:
 *     db.host=localhost
 *     db.port=3306
 *     db.name=harvest_town
 *     db.user=root
 *     db.password=isi_password_kamu
 * Jika file tidak ada, dipakai nilai bawaan di bawah.
 */
public class DatabaseConnection {
    private static final Properties config = muatConfig();

    private static Properties muatConfig() {
        Properties p = new Properties();
        try (FileInputStream in = new FileInputStream("db.properties")) {
            p.load(in);
        } catch (IOException e) {
            // file tidak ada: pakai nilai bawaan
        }
        return p;
    }

    private static String url() {
        return "jdbc:mysql://" + config.getProperty("db.host", "localhost")
             + ":" + config.getProperty("db.port", "3306")
             + "/" + config.getProperty("db.name", "harvest_town")
             + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&connectTimeout=3000";
    }

    /** Koneksi baru. Pemanggil wajib menutupnya (pakai try-with-resources). */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url(),
                config.getProperty("db.user", "root"),
                config.getProperty("db.password", ""));
    }
}
