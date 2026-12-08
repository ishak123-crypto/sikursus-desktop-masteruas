package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import model.User;
import util.PasswordUtil;

public class UserDAO {
    private User mapUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("id_user"),
                rs.getString("username"),
                rs.getString("role"),
                rs.getBoolean("aktif"),
                rs.getString("nama_lengkap"),
                rs.getString("email"),
                rs.getString("no_hp"),
                rs.getString("foto_profil")
        );
    }

    public User authenticate(String username, char[] password) throws SQLException {
        String sql = "SELECT id_user, username, nama_lengkap, email, no_hp, foto_profil, "
                + "password_hash, role, aktif "
                + "FROM users WHERE username=? AND aktif=1";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && PasswordUtil.verify(password, rs.getString("password_hash"))) {
                    return mapUser(rs);
                }
            }
        }
        return null;
    }

    public User findById(int idUser) throws SQLException {
        String sql = "SELECT id_user, username, nama_lengkap, email, no_hp, foto_profil, "
                + "role, aktif FROM users WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }
        return null;
    }

    public boolean updateProfil(int idUser, String namaLengkap, String email, String noHp, String fotoProfil)
            throws SQLException {
        String sql = "UPDATE users SET nama_lengkap=?, email=?, no_hp=?, foto_profil=? "
                + "WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaLengkap);
            ps.setString(2, email);
            ps.setString(3, noHp);
            ps.setString(4, fotoProfil);
            ps.setInt(5, idUser);
            return ps.executeUpdate() > 0;
        }
    }

    public String gantiPassword(int idUser, char[] passwordLama, char[] passwordBaru, char[] konfirmasiPassword)
            throws SQLException {
        try {
            if (passwordLama == null || passwordLama.length == 0) {
                return "Password lama wajib diisi.";
            }
            if (passwordBaru == null || passwordBaru.length == 0) {
                return "Password baru tidak boleh kosong.";
            }
            if (!Arrays.equals(passwordBaru, konfirmasiPassword)) {
                return "Konfirmasi password baru tidak sama.";
            }
            if (Arrays.equals(passwordLama, passwordBaru)) {
                return "Password baru tidak boleh sama dengan password lama.";
            }

            String selectSql = "SELECT password_hash FROM users WHERE id_user=? AND aktif=1";
            String currentHash = null;
            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(selectSql)) {
                ps.setInt(1, idUser);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        currentHash = rs.getString("password_hash");
                    }
                }
            }

            if (currentHash == null || !PasswordUtil.verify(passwordLama, currentHash)) {
                return "Password lama salah.";
            }

            String newHash = PasswordUtil.hash(passwordBaru);
            String updateSql = "UPDATE users SET password_hash=? WHERE id_user=?";
            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setString(1, newHash);
                ps.setInt(2, idUser);
                int updated = ps.executeUpdate();
                return updated > 0 ? null : "Gagal memperbarui password di database.";
            }
        } finally {
            if (passwordLama != null) {
                Arrays.fill(passwordLama, '\0');
            }
            if (passwordBaru != null) {
                Arrays.fill(passwordBaru, '\0');
            }
            if (konfirmasiPassword != null) {
                Arrays.fill(konfirmasiPassword, '\0');
            }
        }
    }
}