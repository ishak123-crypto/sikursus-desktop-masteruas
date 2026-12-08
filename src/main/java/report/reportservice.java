package report;

import config.Database;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.Date;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.view.JasperViewer;

public class reportservice {

    public static void tampilkanLaporanPeserta() {
        try (Connection conn = Database.getConnection();
             InputStream in = reportservice.class.getResourceAsStream(
                     "/report/laporan_peserta_1.jasper")) {

            if (in == null) {
                throw new IllegalStateException(
                        "File laporan_peserta_1.jasper tidak ditemukan di /report/."
                );
            }

            JasperPrint print = JasperFillManager.fillReport(
                    in,
                    new HashMap<String, Object>(),
                    conn
            );

            if (print.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Data laporan peserta tidak ditemukan.");
                return;
            }

            JasperViewer.viewReport(print, false);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    null,
                    "Gagal membuka laporan: " + e.getMessage(),
                    "Laporan Peserta",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public static void cetakPendaftaran(int idPendaftaran) {
        try (Connection conn = Database.getConnection();
             InputStream in = reportservice.class.getResourceAsStream(
                     "/report/laporan_pendaftaran.jasper")) {

            if (in == null) {
                throw new IllegalStateException(
                        "File laporan_pendaftaran.jasper tidak ditemukan di /report/."
                );
            }

            Map<String, Object> params = new HashMap<>();
            params.put("P_ID_PENDAFTARAN", idPendaftaran);

            JasperPrint print = JasperFillManager.fillReport(in, params, conn);

            if (print.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Data laporan pendaftaran tidak ditemukan.");
                return;
            }

            JasperViewer.viewReport(print, false);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    null,
                    "Gagal mencetak laporan pendaftaran: " + e.getMessage(),
                    "Laporan Pendaftaran",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public static void cetakLaporanPembayaran(Date tanggalAwal, Date tanggalAkhir) {
        try (Connection conn = Database.getConnection();
             InputStream in = reportservice.class.getResourceAsStream(
                     "/report/laporan_pembayaran.jasper")) {

            if (in == null) {
                throw new IllegalStateException(
                        "File laporan_pembayaran.jasper tidak ditemukan di /report/."
                );
            }

            if (tanggalAwal == null || tanggalAkhir == null) {
                JOptionPane.showMessageDialog(null, "Tanggal awal dan tanggal akhir wajib diisi.");
                return;
            }

            if (tanggalAwal.after(tanggalAkhir)) {
                JOptionPane.showMessageDialog(null, "Tanggal awal tidak boleh lebih besar dari tanggal akhir.");
                return;
            }

            Map<String, Object> params = new HashMap<>();
            params.put("P_TANGGAL_AWAL", tanggalAwal);
            params.put("P_TANGGAL_AKHIR", tanggalAkhir);

            JasperPrint print = JasperFillManager.fillReport(in, params, conn);

            if (print.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Data laporan pembayaran tidak ditemukan.");
                return;
            }

            JasperViewer.viewReport(print, false);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    null,
                    "Gagal mencetak laporan pembayaran: " + e.getMessage(),
                    "Laporan Pembayaran",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public static void cetakKuitansiPembayaran(int idPembayaran) {
        try (Connection conn = Database.getConnection()) {
            JasperReport jasperReport;
            try (InputStream jasperStream = reportservice.class
                    .getResourceAsStream("/report/kuitansi_pembayaran.jasper")) {
                if (jasperStream != null) {
                    jasperReport = (JasperReport) JRLoader.loadObject(jasperStream);
                } else {
                    try (InputStream jrxmlStream = reportservice.class
                            .getResourceAsStream("/report/kuitansi_pembayaran.jrxml")) {
                        if (jrxmlStream == null) {
                            throw new IllegalStateException(
                                    "File kuitansi_pembayaran.jasper atau .jrxml tidak ditemukan di /report/."
                            );
                        }
                        jasperReport = JasperCompileManager.compileReport(jrxmlStream);
                    }
                }
            }

            Map<String, Object> params = new HashMap<>();
            params.put("P_ID_PEMBAYARAN", idPembayaran);

            JasperPrint print = JasperFillManager.fillReport(jasperReport, params, conn);

            if (print.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Data kuitansi pembayaran tidak ditemukan.");
                return;
            }

            JasperViewer.viewReport(print, false);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    null,
                    "Gagal mencetak kuitansi pembayaran: " + e.getMessage(),
                    "Kuitansi Pembayaran",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}