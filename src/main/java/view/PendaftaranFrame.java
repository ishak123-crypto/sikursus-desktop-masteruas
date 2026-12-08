/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package view;

import config.Database;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import report.reportservice;

/**
 * Form Transaksi Pendaftaran Kursus (setema dengan PesertaFrame)
 */
public class PendaftaranFrame extends javax.swing.JFrame {

    private int idPendaftaran = 0;

    public PendaftaranFrame() {
        initComponents();
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        muatComboPeserta();
        muatComboKelas();
        tampilkanDataPendaftaran("");
    }

    private void muatComboPeserta() {
        cmbPeserta.removeAllItems();
        String sql = "SELECT id_peserta, nim, nama FROM peserta ORDER BY nama ASC";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String item = rs.getInt("id_peserta") + " - " + rs.getString("nim") + " - " + rs.getString("nama");
                cmbPeserta.addItem(item);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal memuat data peserta: " + e.getMessage(),
                "Error Database",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void muatComboKelas() {
        cmbKelas.removeAllItems();
        String sql = "SELECT k.id_kelas, k.kode_kelas, k.nama_kelas, kr.nama_kursus "
                   + "FROM kelas k "
                   + "INNER JOIN kursus kr ON k.id_kursus = kr.id_kursus "
                   + "ORDER BY k.nama_kelas ASC";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String item = rs.getInt("id_kelas")
                            + " - " + rs.getString("kode_kelas")
                            + " - " + rs.getString("nama_kelas")
                            + " (" + rs.getString("nama_kursus") + ")";
                cmbKelas.addItem(item);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal memuat data kelas: " + e.getMessage(),
                "Error Database",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private int ambilIdDariCombo(javax.swing.JComboBox<String> combo) {
        Object terpilih = combo.getSelectedItem();
        if (terpilih == null) {
            return 0;
        }
        String teks = terpilih.toString().trim();
        String[] bagian = teks.split(" - ", 2);
        try {
            return Integer.parseInt(bagian[0].trim());
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private void pilihComboBerdasarkanId(javax.swing.JComboBox<String> combo, int targetId) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            String item = combo.getItemAt(i);
            String prefix = item.split(" - ", 2)[0].trim();
            if (prefix.equals(String.valueOf(targetId))) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void resetForm() {
        idPendaftaran = 0;
        if (cmbPeserta.getItemCount() > 0) {
            cmbPeserta.setSelectedIndex(0);
        }
        if (cmbKelas.getItemCount() > 0) {
            cmbKelas.setSelectedIndex(0);
        }
        txtTanggalDaftar.setText("");
        cmbStatus.setSelectedIndex(0);
        txtCari.setText("");
        tblPendaftaran.clearSelection();
        txtTanggalDaftar.requestFocusInWindow();
    }

    private void tampilkanDataPendaftaran(String keyword) {
        DefaultTableModel model = new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID Pendaftaran", "NIM", "Nama Peserta", "Kelas", "Tanggal Daftar", "Status"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        String baseSql = "SELECT p.id_pendaftaran, ps.nim, ps.nama AS nama_peserta, "
                       + "kls.nama_kelas, p.tanggal_daftar, p.status "
                       + "FROM pendaftaran p "
                       + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                       + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas ";

        String whereSql = "";
        if (keyword != null && !keyword.trim().isEmpty()) {
            whereSql = "WHERE ps.nim LIKE ? OR ps.nama LIKE ? OR kls.nama_kelas LIKE ? OR p.status LIKE ? ";
        }

        String finalSql = baseSql + whereSql + "ORDER BY p.id_pendaftaran ASC";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(finalSql)) {

            if (keyword != null && !keyword.trim().isEmpty()) {
                String pattern = "%" + keyword.trim() + "%";
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                ps.setString(3, pattern);
                ps.setString(4, pattern);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("id_pendaftaran"),
                        rs.getString("nim"),
                        rs.getString("nama_peserta"),
                        rs.getString("nama_kelas"),
                        rs.getDate("tanggal_daftar"),
                        rs.getString("status")
                    });
                }
            }

            tblPendaftaran.setModel(model);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal menampilkan data pendaftaran: " + e.getMessage(),
                "Error Database",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        cmbPeserta = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        cmbKelas = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        txtTanggalDaftar = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        cmbStatus = new javax.swing.JComboBox<>();
        btnSimpan = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();
        btnCetakTerpilih = new javax.swing.JButton();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        txtCari = new javax.swing.JTextField();
        btnCari = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblPendaftaran = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(0, 51, 255));
        jPanel1.setForeground(new java.awt.Color(0, 204, 51));
        jPanel1.setToolTipText("");

        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Transaksi Pendaftaran Kursus");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(134, 134, 134)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 36, Short.MAX_VALUE)
        );

        jLabel2.setText("Peserta");

        jLabel3.setText("Kelas");

        jLabel4.setText("Tanggal Daftar (yyyy-MM-dd)");

        txtTanggalDaftar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTanggalDaftarActionPerformed(evt);
            }
        });

        jLabel5.setText("Status");

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TERDAFTAR", "SELESAI", "BATAL" }));

        btnSimpan.setText("Simpan");
        btnSimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanActionPerformed(evt);
            }
        });

        btnUbah.setText("Ubah");
        btnUbah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUbahActionPerformed(evt);
            }
        });

        btnHapus.setText("Hapus");
        btnHapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusActionPerformed(evt);
            }
        });

        btnReset.setText("Reset");
        btnReset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetActionPerformed(evt);
            }
        });

        btnCetakTerpilih.setText("Cetak Terpilih");
        btnCetakTerpilih.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCetakTerpilihActionPerformed(evt);
            }
        });

        jLabel12.setForeground(new java.awt.Color(0, 102, 255));
        jLabel12.setText("Data Pendaftaran");

        jLabel13.setText("Pencarian");

        btnCari.setText("Cari");
        btnCari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCariActionPerformed(evt);
            }
        });

        tblPendaftaran.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID Pendaftaran", "NIM", "Nama Peserta", "Kelas", "Tanggal Daftar", "Status"
            }
        ));
        tblPendaftaran.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPendaftaranMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblPendaftaran);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel12)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 510, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(105, 105, 105)
                        .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnCari, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel2)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4)
                            .addComponent(jLabel5)
                            .addComponent(jLabel13))
                        .addGap(28, 28, 28)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(cmbPeserta, 0, 230, Short.MAX_VALUE)
                            .addComponent(cmbKelas, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtTanggalDaftar)
                            .addComponent(cmbStatus, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnSimpan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnUbah)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnHapus)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnReset)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnCetakTerpilih)))
                .addContainerGap(21, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(cmbPeserta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(cmbKelas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtTanggalDaftar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(28, 28, 28)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpan)
                    .addComponent(btnUbah)
                    .addComponent(btnHapus)
                    .addComponent(btnReset)
                    .addComponent(btnCetakTerpilih))
                .addGap(18, 18, 18)
                .addComponent(jLabel12)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel13)
                    .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCari))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(15, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>

    private void txtTanggalDaftarActionPerformed(java.awt.event.ActionEvent evt) {
        // TODO add your handling code here:
    }

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {
        int idPeserta = ambilIdDariCombo(cmbPeserta);
        int idKelas = ambilIdDariCombo(cmbKelas);
        String tanggalStr = txtTanggalDaftar.getText().trim();
        String status = cmbStatus.getSelectedItem() != null ? cmbStatus.getSelectedItem().toString() : "TERDAFTAR";

        if (idPeserta <= 0 || idKelas <= 0 || tanggalStr.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Peserta, Kelas, dan Tanggal Daftar (yyyy-MM-dd) wajib diisi!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Date tanggalDaftar;
        try {
            tanggalDaftar = Date.valueOf(tanggalStr);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Format tanggal harus yyyy-MM-dd (contoh: 2026-12-01)!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String sql = "INSERT INTO pendaftaran (id_peserta, id_kelas, tanggal_daftar, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPeserta);
            ps.setInt(2, idKelas);
            ps.setDate(3, tanggalDaftar);
            ps.setString(4, status);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "Data pendaftaran berhasil disimpan!",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE
                );
                tampilkanDataPendaftaran(txtCari.getText().trim());
                resetForm();
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Data pendaftaran gagal disimpan!",
                    "Gagal",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal menyimpan data: " + e.getMessage(),
                "Error Database",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void btnUbahActionPerformed(java.awt.event.ActionEvent evt) {
        if (idPendaftaran == 0) {
            JOptionPane.showMessageDialog(
                this,
                "Pilih data pendaftaran pada tabel terlebih dahulu!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int idPeserta = ambilIdDariCombo(cmbPeserta);
        int idKelas = ambilIdDariCombo(cmbKelas);
        String tanggalStr = txtTanggalDaftar.getText().trim();
        String status = cmbStatus.getSelectedItem() != null ? cmbStatus.getSelectedItem().toString() : "TERDAFTAR";

        if (idPeserta <= 0 || idKelas <= 0 || tanggalStr.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Peserta, Kelas, dan Tanggal Daftar (yyyy-MM-dd) wajib diisi!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Date tanggalDaftar;
        try {
            tanggalDaftar = Date.valueOf(tanggalStr);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Format tanggal harus yyyy-MM-dd (contoh: 2026-12-01)!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String sql = "UPDATE pendaftaran SET id_peserta = ?, id_kelas = ?, tanggal_daftar = ?, status = ? WHERE id_pendaftaran = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPeserta);
            ps.setInt(2, idKelas);
            ps.setDate(3, tanggalDaftar);
            ps.setString(4, status);
            ps.setInt(5, idPendaftaran);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "Data pendaftaran berhasil diubah!",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE
                );
                tampilkanDataPendaftaran(txtCari.getText().trim());
                resetForm();
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Data pendaftaran gagal diubah!",
                    "Informasi",
                    JOptionPane.WARNING_MESSAGE
                );
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal mengubah data pendaftaran: " + e.getMessage(),
                "Error Database",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {
        if (idPendaftaran == 0) {
            JOptionPane.showMessageDialog(
                this,
                "Pilih data pendaftaran pada tabel terlebih dahulu!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Apakah Anda yakin ingin menghapus data pendaftaran ini?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM pendaftaran WHERE id_pendaftaran = ?";
            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idPendaftaran);

                int rows = ps.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Data pendaftaran berhasil dihapus!",
                        "Sukses",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                    resetForm();
                    tampilkanDataPendaftaran(txtCari.getText().trim());
                } else {
                    JOptionPane.showMessageDialog(
                        this,
                        "Data pendaftaran gagal dihapus!",
                        "Informasi",
                        JOptionPane.WARNING_MESSAGE
                    );
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(
                    this,
                    "Gagal menghapus data pendaftaran: " + e.getMessage(),
                    "Error Database",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {
        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Kosongkan seluruh form dan muat ulang data tabel?",
            "Konfirmasi Reset",
            JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            resetForm();
            tampilkanDataPendaftaran("");
            JOptionPane.showMessageDialog(
                this,
                "Form berhasil dikosongkan!",
                "Sukses",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void btnCetakTerpilihActionPerformed(java.awt.event.ActionEvent evt) {
        int row = tblPendaftaran.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Pilih satu data pendaftaran terlebih dahulu.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int idTerpilih = Integer.parseInt(tblPendaftaran.getValueAt(row, 0).toString());
        System.out.println("ID terpilih: " + idTerpilih);
        reportservice.cetakPendaftaran(idTerpilih);
    }

    private void btnCariActionPerformed(java.awt.event.ActionEvent evt) {
        String keyword = txtCari.getText().trim();
        if (keyword.isEmpty()) {
            tampilkanDataPendaftaran("");
            return;
        }

        tampilkanDataPendaftaran(keyword);
        if (tblPendaftaran.getRowCount() == 0) {
            JOptionPane.showMessageDialog(
                this,
                "Data pendaftaran tidak ditemukan!",
                "Informasi",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void tblPendaftaranMouseClicked(java.awt.event.MouseEvent evt) {
        int baris = tblPendaftaran.getSelectedRow();
        if (baris != -1) {
            idPendaftaran = Integer.parseInt(tblPendaftaran.getValueAt(baris, 0).toString());
            Object tglObj = tblPendaftaran.getValueAt(baris, 4);
            txtTanggalDaftar.setText(tglObj != null ? tglObj.toString() : "");

            Object statusObj = tblPendaftaran.getValueAt(baris, 5);
            if (statusObj != null) {
                cmbStatus.setSelectedItem(statusObj.toString());
            }

            String sql = "SELECT id_peserta, id_kelas FROM pendaftaran WHERE id_pendaftaran = ?";
            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idPendaftaran);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        pilihComboBerdasarkanId(cmbPeserta, rs.getInt("id_peserta"));
                        pilihComboBerdasarkanId(cmbKelas, rs.getInt("id_kelas"));
                    }
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat detail pendaftaran: " + e.getMessage(),
                    "Error Database",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(PendaftaranFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new PendaftaranFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify
    private javax.swing.JButton btnCari;
    private javax.swing.JButton btnCetakTerpilih;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnUbah;
    private javax.swing.JComboBox<String> cmbKelas;
    private javax.swing.JComboBox<String> cmbPeserta;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable tblPendaftaran;
    private javax.swing.JTextField txtCari;
    private javax.swing.JTextField txtTanggalDaftar;
    // End of variables declaration
}