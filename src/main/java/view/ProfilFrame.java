package view;

import dao.UserDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.io.File;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.User;
import util.UserSession;

public class ProfilFrame extends JFrame {
    private final UserDAO userDAO = new UserDAO();

    private JLabel lblUsernameVal;
    private JLabel lblRoleVal;
    private JLabel lblStatusVal;
    private JLabel lblPreviewFoto;

    private JTextField txtNamaLengkap;
    private JTextField txtEmail;
    private JTextField txtNoHp;
    private JTextField txtFotoProfil;
    private JButton btnPilihFoto;
    private JButton btnSimpanProfil;

    private JPasswordField txtPasswordLama;
    private JPasswordField txtPasswordBaru;
    private JPasswordField txtKonfirmasiPassword;
    private JCheckBox chkTampilkanPassword;
    private char defaultEchoChar;
    private JButton btnGantiPassword;
    private JButton btnTutup;

    public ProfilFrame() {
        initComponents();
        loadProfilDariSession();
    }

    private void initComponents() {
        setTitle("Profil Saya - SIKURSUS");
        setSize(760, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel lblJudul = new JLabel("PROFIL SAYA", SwingConstants.LEFT);
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 18));
        root.add(lblJudul, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new GridLayout(1, 2, 14, 0));

        contentPanel.add(buildPanelProfil());
        contentPanel.add(buildPanelPassword());

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        root.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnTutup = new JButton("Tutup");
        btnTutup.addActionListener(e -> dispose());
        bottomPanel.add(btnTutup);
        root.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel buildPanelProfil() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Informasi Akun & Edit Profil"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        lblUsernameVal = new JLabel("-");
        lblUsernameVal.setFont(new Font("SansSerif", Font.BOLD, 12));
        addRow(panel, gbc, row++, "Username:", lblUsernameVal);

        lblRoleVal = new JLabel("-");
        lblRoleVal.setFont(new Font("SansSerif", Font.BOLD, 12));
        addRow(panel, gbc, row++, "Role:", lblRoleVal);

        lblStatusVal = new JLabel("-");
        lblStatusVal.setFont(new Font("SansSerif", Font.BOLD, 12));
        addRow(panel, gbc, row++, "Status Akun:", lblStatusVal);

        txtNamaLengkap = new JTextField();
        addRow(panel, gbc, row++, "Nama Lengkap:", txtNamaLengkap);

        txtEmail = new JTextField();
        addRow(panel, gbc, row++, "Email:", txtEmail);

        txtNoHp = new JTextField();
        addRow(panel, gbc, row++, "Nomor HP:", txtNoHp);

        txtFotoProfil = new JTextField();
        btnPilihFoto = new JButton("Pilih...");
        btnPilihFoto.addActionListener(e -> pilihFotoProfil());

        JPanel fotoInputPanel = new JPanel(new BorderLayout(4, 0));
        fotoInputPanel.add(txtFotoProfil, BorderLayout.CENTER);
        fotoInputPanel.add(btnPilihFoto, BorderLayout.EAST);
        addRow(panel, gbc, row++, "Foto Profil:", fotoInputPanel);

        lblPreviewFoto = new JLabel("Tidak ada foto", SwingConstants.CENTER);
        lblPreviewFoto.setPreferredSize(new Dimension(110, 110));
        lblPreviewFoto.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(lblPreviewFoto, gbc);
        row++;

        btnSimpanProfil = new JButton("Simpan Perubahan");
        btnSimpanProfil.addActionListener(e -> simpanProfil());
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(10, 6, 6, 6);
        panel.add(btnSimpanProfil, gbc);

        return panel;
    }

    private JPanel buildPanelPassword() {
        JPanel wrapper = new JPanel(new BorderLayout());
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Ganti Password"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        txtPasswordLama = new JPasswordField();
        defaultEchoChar = txtPasswordLama.getEchoChar();
        addRow(panel, gbc, row++, "Password Lama:", txtPasswordLama);

        txtPasswordBaru = new JPasswordField();
        addRow(panel, gbc, row++, "Password Baru:", txtPasswordBaru);

        txtKonfirmasiPassword = new JPasswordField();
        addRow(panel, gbc, row++, "Konfirmasi Password Baru:", txtKonfirmasiPassword);

        chkTampilkanPassword = new JCheckBox("Tampilkan Password");
        chkTampilkanPassword.addActionListener(e -> toggleTampilkanPassword());
        gbc.gridx = 1;
        gbc.gridy = row++;
        gbc.gridwidth = 1;
        gbc.weightx = 0.65;
        gbc.insets = new Insets(2, 6, 4, 6);
        panel.add(chkTampilkanPassword, gbc);

        btnGantiPassword = new JButton("Simpan Password Baru");
        btnGantiPassword.addActionListener(e -> gantiPassword());
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(10, 6, 6, 6);
        panel.add(btnGantiPassword, gbc);

        wrapper.add(panel, BorderLayout.NORTH);
        return wrapper;
    }

    private void toggleTampilkanPassword() {
        char echo = chkTampilkanPassword.isSelected() ? (char) 0 : defaultEchoChar;
        txtPasswordLama.setEchoChar(echo);
        txtPasswordBaru.setEchoChar(echo);
        txtKonfirmasiPassword.setEchoChar(echo);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, Component field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0.35;
        gbc.insets = new Insets(5, 6, 5, 6);
        panel.add(new JLabel(labelText), gbc);

        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0.65;
        panel.add(field, gbc);
    }

    private void loadProfilDariSession() {
        User sessionUser = UserSession.getCurrentUser();
        if (sessionUser == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Session user tidak ditemukan. Silakan login terlebih dahulu.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            btnSimpanProfil.setEnabled(false);
            btnGantiPassword.setEnabled(false);
            return;
        }

        User freshUser = sessionUser;
        try {
            User fromDb = userDAO.findById(sessionUser.getIdUser());
            if (fromDb != null) {
                freshUser = fromDb;
                UserSession.setCurrentUser(fromDb);
            }
        } catch (SQLException ex) {
            // Tetap gunakan data session jika gagal refresh dari database
        }

        tampilkanDataUser(freshUser);
    }

    private void tampilkanDataUser(User user) {
        lblUsernameVal.setText(nullToEmpty(user.getUsername()));
        lblRoleVal.setText(nullToEmpty(user.getRole()));
        lblStatusVal.setText(user.isAktif() ? "Aktif" : "Nonaktif");

        txtNamaLengkap.setText(nullToEmpty(user.getNamaLengkap()));
        txtEmail.setText(nullToEmpty(user.getEmail()));
        txtNoHp.setText(nullToEmpty(user.getNoHp()));
        txtFotoProfil.setText(nullToEmpty(user.getFotoProfil()));
        tampilkanPreviewFoto(user.getFotoProfil());
    }

    private void pilihFotoProfil() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Foto Profil");
        chooser.setFileFilter(new FileNameExtensionFilter("Gambar (*.jpg, *.jpeg, *.png, *.gif)", "jpg", "jpeg", "png", "gif"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            txtFotoProfil.setText(file.getAbsolutePath());
            tampilkanPreviewFoto(file.getAbsolutePath());
        }
    }

    private void tampilkanPreviewFoto(String path) {
        if (path == null || path.trim().isEmpty()) {
            lblPreviewFoto.setIcon(null);
            lblPreviewFoto.setText("Tidak ada foto");
            return;
        }

        File file = new File(path.trim());
        if (!file.exists() || !file.isFile()) {
            lblPreviewFoto.setIcon(null);
            lblPreviewFoto.setText("Foto tidak ditemukan");
            return;
        }

        ImageIcon icon = new ImageIcon(file.getAbsolutePath());
        if (icon.getIconWidth() <= 0) {
            lblPreviewFoto.setIcon(null);
            lblPreviewFoto.setText("Format tidak didukung");
            return;
        }

        Image scaled = icon.getImage().getScaledInstance(104, 104, Image.SCALE_SMOOTH);
        lblPreviewFoto.setText(null);
        lblPreviewFoto.setIcon(new ImageIcon(scaled));
    }

    private void simpanProfil() {
        User sessionUser = UserSession.getCurrentUser();
        if (sessionUser == null) {
            JOptionPane.showMessageDialog(this, "Session tidak aktif.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String namaLengkap = txtNamaLengkap.getText().trim();
        String email = txtEmail.getText().trim();
        String noHp = txtNoHp.getText().trim();
        String fotoProfil = txtFotoProfil.getText().trim();

        if (namaLengkap.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama lengkap tidak boleh kosong.", "Validasi", JOptionPane.WARNING_MESSAGE);
            txtNamaLengkap.requestFocus();
            return;
        }

        try {
            boolean ok = userDAO.updateProfil(sessionUser.getIdUser(), namaLengkap, email, noHp, fotoProfil);
            if (ok) {
                sessionUser.setNamaLengkap(namaLengkap);
                sessionUser.setEmail(email);
                sessionUser.setNoHp(noHp);
                sessionUser.setFotoProfil(fotoProfil);
                UserSession.setCurrentUser(sessionUser);
                tampilkanPreviewFoto(fotoProfil);

                JOptionPane.showMessageDialog(
                        this,
                        "Profil berhasil diperbarui.",
                        "Sukses",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Data profil gagal diperbarui.",
                        "Gagal",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Kesalahan database saat menyimpan profil: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void gantiPassword() {
        User sessionUser = UserSession.getCurrentUser();
        if (sessionUser == null) {
            JOptionPane.showMessageDialog(this, "Session tidak aktif.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        char[] lama = txtPasswordLama.getPassword();
        char[] baru = txtPasswordBaru.getPassword();
        char[] konfirmasi = txtKonfirmasiPassword.getPassword();

        try {
            String errorMsg = userDAO.gantiPassword(sessionUser.getIdUser(), lama, baru, konfirmasi);
            if (errorMsg != null) {
                JOptionPane.showMessageDialog(this, errorMsg, "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
                return;
            }

            txtPasswordLama.setText("");
            txtPasswordBaru.setText("");
            txtKonfirmasiPassword.setText("");
            chkTampilkanPassword.setSelected(false);
            toggleTampilkanPassword();

            JOptionPane.showMessageDialog(
                    this,
                    "Password berhasil diperbarui. Silakan coba logout dan login ulang dengan password baru.",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Kesalahan database saat mengganti password: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}