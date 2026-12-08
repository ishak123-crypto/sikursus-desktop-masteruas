/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package view;

import config.Database;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import report.reportservice;

/**
 * Form Transaksi Pembayaran Kursus (setema dengan PesertaFrame)
 */
public class PembayaranFrame extends javax.swing.JFrame {

    private int idPembayaran = 0;

    public PembayaranFrame() {
        initComponents();
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        muatComboPendaftaran();
        tampilkanDataPembayaran("");
    }

    private void muatComboPendaftaran() {
        cmbPendaftaran.removeAllItems();
        String sql = "SELECT p.id_pendaftaran, ps.nim, ps.nama, kls.nama_kelas "
                   + "FROM pendaftaran p "
                   + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                   + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
                   + "ORDER BY p.id_pendaftaran ASC";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String item = rs.getInt("id_pendaftaran")
                            + " - " + rs.getString("nim")
                            + " - " + rs.getString("nama")
                            + " (" + rs.getString("nama_kelas") + ")";
                cmbPendaftaran.addItem(item);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal memuat data pendaftaran: " + e.getMessage(),
                "Error Database",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private int ambilIdPendaftaranCombo() {
        Object terpilih = cmbPendaftaran.getSelectedItem();
        if (terpilih == null) {
            return 0;
        }
        String prefix = terpilih.toString().split(" - ", 2)[0].trim();
        try {
            return Integer.parseInt(prefix);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private void pilihPendaftaranBerdasarkanId(int targetId) {
        for (int i = 0; i < cmbPendaftaran.getItemCount(); i++) {
            String item = cmbPendaftaran.getItemAt(i);
            String prefix = item.split(" - ", 2)[0].trim();
            if (prefix.equals(String.valueOf(targetId))) {
                cmbPendaftaran.setSelectedIndex(i);
                return;
            }
        }
    }

    private void resetForm() {
        idPembayaran = 0;
        if (cmbPendaftaran.getItemCount() > 0) {
            cmbPendaftaran.setSelectedIndex(0);
        }
        txtTanggalBayar.setText("");
        txtJumlahBayar.setText("");
        cmbMetode.setSelectedIndex(0);
        cmbStatusBayar.setSelectedIndex(0);
        txtTanggalAwal.setText("");
        txtTanggalAkhir.setText("");
        txtCari.setText("");
        tblPembayaran.clearSelection();
        txtTanggalBayar.requestFocusInWindow();
    }

    private void tampilkanDataPembayaran(String keyword) {
        DefaultTableModel model = new DefaultTableModel(
            new Object[][]{},
            new String[]{
                "ID Bayar", "ID Daftar", "Tanggal Bayar", "NIM",
                "Nama Peserta", "Kelas", "Jumlah Bayar", "Metode", "Status Bayar"
            }
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        String baseSql = "SELECT pb.id_pembayaran, p.id_pendaftaran, pb.tanggal_bayar, "
                       + "ps.nim, ps.nama AS nama_peserta, kls.nama_kelas, "
                       + "pb.jumlah_bayar, pb.metode, pb.status_bayar "
                       + "FROM pembayaran pb "
                       + "INNER JOIN pendaftaran p ON pb.id_pendaftaran = p.id_pendaftaran "
                       + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                       + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas ";

        String whereSql = "";
        if (keyword != null && !keyword.trim().isEmpty()) {
            whereSql = "WHERE ps.nim LIKE ? OR ps.nama LIKE ? OR kls.nama_kelas LIKE ? "
                     + "OR pb.metode LIKE ? OR pb.status_bayar LIKE ? ";
        }

        String finalSql = baseSql + whereSql + "ORDER BY pb.tanggal_bayar, pb.id_pembayaran";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(finalSql)) {

            if (keyword != null && !keyword.trim().isEmpty()) {
                String pattern = "%" + keyword.trim() + "%";
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                ps.setString(3, pattern);
                ps.setString(4, pattern);
                ps.setString(5, pattern);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("id_pembayaran"),
                        rs.getInt("id_pendaftaran"),
                        rs.getDate("tanggal_bayar"),
                        rs.getString("nim"),
                        rs.getString("nama_peserta"),
                        rs.getString("nama_kelas"),
                        rs.getBigDecimal("jumlah_bayar"),
                        rs.getString("metode"),
                        rs.getString("status_bayar")
                    });
                }
            }

            tblPembayaran.setModel(model);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal menampilkan data pembayaran: " + e.getMessage(),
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
        cmbPendaftaran = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        txtTanggalBayar = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtJumlahBayar = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        cmbMetode = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        cmbStatusBayar = new javax.swing.JComboBox<>();
        btnSimpan = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();
        btnCetakKuitansi = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        txtTanggalAwal = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        txtTanggalAkhir = new javax.swing.JTextField();
        btnCetakRentang = new javax.swing.JButton();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        txtCari = new javax.swing.JTextField();
        btnCari = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblPembayaran = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(0, 51, 255));
        jPanel1.setForeground(new java.awt.Color(0, 204, 51));
        jPanel1.setToolTipText("");

        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Transaksi Pembayaran Kursus");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(154, 154, 154)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 36, Short.MAX_VALUE)
        );

        jLabel2.setText("Pendaftaran");

        jLabel3.setText("Tanggal Bayar (yyyy-MM-dd)");

        jLabel4.setText("Jumlah Bayar");

        jLabel5.setText("Metode");

        cmbMetode.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TRANSFER", "TUNAI", "QRIS" }));

        jLabel6.setText("Status Bayar");

        cmbStatusBayar.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "BELUM_LUNAS", "LUNAS" }));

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

        btnCetakKuitansi.setText("Cetak Kuitansi");
        btnCetakKuitansi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCetakKuitansiActionPerformed(evt);
            }
        });

        jLabel8.setText("Tanggal Awal (yyyy-MM-dd)");

        jLabel9.setText("Tanggal Akhir (yyyy-MM-dd)");

        btnCetakRentang.setText("Cetak Rentang Tanggal");
        btnCetakRentang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCetakRentangActionPerformed(evt);
            }
        });

        jLabel12.setForeground(new java.awt.Color(0, 102, 255));
        jLabel12.setText("Data Pembayaran");

        jLabel13.setText("Pencarian");

        btnCari.setText("Cari");
        btnCari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCariActionPerformed(evt);
            }
        });

        tblPembayaran.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID Bayar", "ID Daftar", "Tanggal Bayar", "NIM", "Nama Peserta", "Kelas", "Jumlah Bayar", "Metode", "Status Bayar"
            }
        ));
        tblPembayaran.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPembayaranMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblPembayaran);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel12)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 560, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnSimpan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnUbah)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnHapus)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnReset)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnCetakKuitansi))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel2)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4)
                            .addComponent(jLabel5)
                            .addComponent(jLabel6)
                            .addComponent(jLabel8)
                            .addComponent(jLabel9)
                            .addComponent(jLabel13))
                        .addGap(25, 25, 25)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnCari, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(cmbPendaftaran, 0, 230, Short.MAX_VALUE)
                                    .addComponent(txtTanggalBayar)
                                    .addComponent(txtJumlahBayar)
                                    .addComponent(cmbMetode, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(cmbStatusBayar, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(txtTanggalAwal)
                                    .addComponent(txtTanggalAkhir))
                                .addGap(18, 18, 18)
                                .addComponent(btnCetakRentang)))))
                .addContainerGap(21, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(cmbPendaftaran, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtTanggalBayar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtJumlahBayar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(cmbMetode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(cmbStatusBayar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpan)
                    .addComponent(btnUbah)
                    .addComponent(btnHapus)
                    .addComponent(btnReset)
                    .addComponent(btnCetakKuitansi))
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(txtTanggalAwal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(txtTanggalAkhir, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCetakRentang))
                .addGap(14, 14, 14)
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

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {
        int idPendaftaran = ambilIdPendaftaranCombo();
        String tglStr = txtTanggalBayar.getText().trim();
        String jumlahStr = txtJumlahBayar.getText().trim();
        String metode = cmbMetode.getSelectedItem() != null ? cmbMetode.getSelectedItem().toString() : "TRANSFER";
        String statusBayar = cmbStatusBayar.getSelectedItem() != null ? cmbStatusBayar.getSelectedItem().toString() : "BELUM_LUNAS";

        if (idPendaftaran <= 0 || tglStr.isEmpty() || jumlahStr.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Pendaftaran, Tanggal Bayar (yyyy-MM-dd), dan Jumlah Bayar wajib diisi!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Date tanggalBayar;
        BigDecimal jumlahBayar;
        try {
            tanggalBayar = Date.valueOf(tglStr);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Format tanggal bayar harus yyyy-MM-dd!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            jumlahBayar = new BigDecimal(jumlahStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Jumlah bayar harus berupa angka yang valid!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String sql = "INSERT INTO pembayaran (id_pendaftaran, tanggal_bayar, jumlah_bayar, metode, status_bayar) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPendaftaran);
            ps.setDate(2, tanggalBayar);
            ps.setBigDecimal(3, jumlahBayar);
            ps.setString(4, metode);
            ps.setString(5, statusBayar);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "Data pembayaran berhasil disimpan!",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE
                );
                tampilkanDataPembayaran(txtCari.getText().trim());
                resetForm();
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Data pembayaran gagal disimpan!",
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
        if (idPembayaran == 0) {
            JOptionPane.showMessageDialog(
                this,
                "Pilih data pembayaran pada tabel terlebih dahulu!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int idPendaftaran = ambilIdPendaftaranCombo();
        String tglStr = txtTanggalBayar.getText().trim();
        String jumlahStr = txtJumlahBayar.getText().trim();
        String metode = cmbMetode.getSelectedItem() != null ? cmbMetode.getSelectedItem().toString() : "TRANSFER";
        String statusBayar = cmbStatusBayar.getSelectedItem() != null ? cmbStatusBayar.getSelectedItem().toString() : "BELUM_LUNAS";

        if (idPendaftaran <= 0 || tglStr.isEmpty() || jumlahStr.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Pendaftaran, Tanggal Bayar (yyyy-MM-dd), dan Jumlah Bayar wajib diisi!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Date tanggalBayar;
        BigDecimal jumlahBayar;
        try {
            tanggalBayar = Date.valueOf(tglStr);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Format tanggal bayar harus yyyy-MM-dd!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            jumlahBayar = new BigDecimal(jumlahStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Jumlah bayar harus berupa angka yang valid!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String sql = "UPDATE pembayaran SET id_pendaftaran = ?, tanggal_bayar = ?, jumlah_bayar = ?, metode = ?, status_bayar = ? WHERE id_pembayaran = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPendaftaran);
            ps.setDate(2, tanggalBayar);
            ps.setBigDecimal(3, jumlahBayar);
            ps.setString(4, metode);
            ps.setString(5, statusBayar);
            ps.setInt(6, idPembayaran);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "Data pembayaran berhasil diubah!",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE
                );
                tampilkanDataPembayaran(txtCari.getText().trim());
                resetForm();
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Data pembayaran gagal diubah!",
                    "Informasi",
                    JOptionPane.WARNING_MESSAGE
                );
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal mengubah data pembayaran: " + e.getMessage(),
                "Error Database",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {
        if (idPembayaran == 0) {
            JOptionPane.showMessageDialog(
                this,
                "Pilih data pembayaran pada tabel terlebih dahulu!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Apakah Anda yakin ingin menghapus data pembayaran ini?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM pembayaran WHERE id_pembayaran = ?";
            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idPembayaran);

                int rows = ps.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Data pembayaran berhasil dihapus!",
                        "Sukses",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                    resetForm();
                    tampilkanDataPembayaran(txtCari.getText().trim());
                } else {
                    JOptionPane.showMessageDialog(
                        this,
                        "Data pembayaran gagal dihapus!",
                        "Informasi",
                        JOptionPane.WARNING_MESSAGE
                    );
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(
                    this,
                    "Gagal menghapus data pembayaran: " + e.getMessage(),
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
            tampilkanDataPembayaran("");
            JOptionPane.showMessageDialog(
                this,
                "Form berhasil dikosongkan!",
                "Sukses",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void btnCetakRentangActionPerformed(java.awt.event.ActionEvent evt) {
        String awalStr = txtTanggalAwal.getText().trim();
        String akhirStr = txtTanggalAkhir.getText().trim();

        if (awalStr.isEmpty() || akhirStr.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Tanggal awal dan tanggal akhir tidak boleh kosong!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Date tanggalAwal;
        Date tanggalAkhir;
        try {
            tanggalAwal = Date.valueOf(awalStr);
            tanggalAkhir = Date.valueOf(akhirStr);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Format tanggal harus yyyy-MM-dd (contoh: 2026-12-01)!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (tanggalAwal.after(tanggalAkhir)) {
            JOptionPane.showMessageDialog(
                this,
                "Tanggal awal tidak boleh setelah tanggal akhir!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        reportservice.cetakLaporanPembayaran(tanggalAwal, tanggalAkhir);
    }

    private void btnCetakKuitansiActionPerformed(java.awt.event.ActionEvent evt) {
        int row = tblPembayaran.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Pilih satu data pembayaran pada tabel terlebih dahulu!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int idTerpilih = Integer.parseInt(tblPembayaran.getValueAt(row, 0).toString());
        reportservice.cetakKuitansiPembayaran(idTerpilih);
    }

    private void btnCariActionPerformed(java.awt.event.ActionEvent evt) {
        String keyword = txtCari.getText().trim();
        if (keyword.isEmpty()) {
            tampilkanDataPembayaran("");
            return;
        }

        tampilkanDataPembayaran(keyword);
        if (tblPembayaran.getRowCount() == 0) {
            JOptionPane.showMessageDialog(
                this,
                "Data pembayaran tidak ditemukan!",
                "Informasi",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void tblPembayaranMouseClicked(java.awt.event.MouseEvent evt) {
        int baris = tblPembayaran.getSelectedRow();
        if (baris != -1) {
            idPembayaran = Integer.parseInt(tblPembayaran.getValueAt(baris, 0).toString());
            int idDaftar = Integer.parseInt(tblPembayaran.getValueAt(baris, 1).toString());
            pilihPendaftaranBerdasarkanId(idDaftar);

            Object tglObj = tblPembayaran.getValueAt(baris, 2);
            txtTanggalBayar.setText(tglObj != null ? tglObj.toString() : "");

            Object jumlahObj = tblPembayaran.getValueAt(baris, 6);
            txtJumlahBayar.setText(jumlahObj != null ? jumlahObj.toString() : "");

            Object metodeObj = tblPembayaran.getValueAt(baris, 7);
            if (metodeObj != null) {
                cmbMetode.setSelectedItem(metodeObj.toString());
            }

            Object statusObj = tblPembayaran.getValueAt(baris, 8);
            if (statusObj != null) {
                cmbStatusBayar.setSelectedItem(statusObj.toString());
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
            java.util.logging.Logger.getLogger(PembayaranFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new PembayaranFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify
    private javax.swing.JButton btnCari;
    private javax.swing.JButton btnCetakKuitansi;
    private javax.swing.JButton btnCetakRentang;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnUbah;
    private javax.swing.JComboBox<String> cmbMetode;
    private javax.swing.JComboBox<String> cmbPendaftaran;
    private javax.swing.JComboBox<String> cmbStatusBayar;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable tblPembayaran;
    private javax.swing.JTextField txtCari;
    private javax.swing.JTextField txtJumlahBayar;
    private javax.swing.JTextField txtTanggalAkhir;
    private javax.swing.JTextField txtTanggalAwal;
    private javax.swing.JTextField txtTanggalBayar;
    // End of variables declaration
}