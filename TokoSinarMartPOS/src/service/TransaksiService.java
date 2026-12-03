package service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class TransaksiService {

    public static class ItemTransaksi {
        public final String kodeBarang;
        public final int qty;
        public final long hargaSatuan;
        public final long subtotal;

        public ItemTransaksi(String kodeBarang, int qty, long hargaSatuan, long subtotal) {
            this.kodeBarang = kodeBarang;
            this.qty = qty;
            this.hargaSatuan = hargaSatuan;
            this.subtotal = subtotal;
        }
    }

    public static boolean simpanTransaksi(
            String noTransaksi,
            String metodePembayaran,
            long subtotal,
            long diskon,
            long total,
            long bayar,
            long kembali,
            List<ItemTransaksi> items
    ) {
        String sqlTransaksi = "INSERT INTO transaksi (no_transaksi, tanggal, metode_pembayaran, subtotal, diskon, total, bayar, kembali, status) "
                            + "VALUES (?, NOW(), ?, ?, ?, ?, ?, ?, 'LUNAS')";
        String sqlDetail = "INSERT INTO detail_transaksi (id_transaksi, kode_barang, qty, harga_satuan, subtotal) "
                         + "VALUES (?, ?, ?, ?, ?)";
        String sqlKurangiStok = "UPDATE barang SET stok = stok - ? WHERE kode = ? AND stok >= ?";

        try (Connection conn = KoneksiDB.getConnection()) {
            conn.setAutoCommit(false);

            long idTransaksi = 0;
            try (PreparedStatement psTrx = conn.prepareStatement(sqlTransaksi, Statement.RETURN_GENERATED_KEYS)) {
                psTrx.setString(1, noTransaksi);
                psTrx.setString(2, metodePembayaran);
                psTrx.setLong(3, subtotal);
                psTrx.setLong(4, diskon);
                psTrx.setLong(5, total);
                psTrx.setLong(6, bayar);
                psTrx.setLong(7, kembali);
                psTrx.executeUpdate();

                try (ResultSet keys = psTrx.getGeneratedKeys()) {
                    if (keys.next()) {
                        idTransaksi = keys.getLong(1);
                    }
                }
            }

            try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
                 PreparedStatement psStok = conn.prepareStatement(sqlKurangiStok)) {

                for (ItemTransaksi item : items) {
                    psDetail.setLong(1, idTransaksi);
                    psDetail.setString(2, item.kodeBarang);
                    psDetail.setInt(3, item.qty);
                    psDetail.setLong(4, item.hargaSatuan);
                    psDetail.setLong(5, item.subtotal);
                    psDetail.addBatch();

                    psStok.setInt(1, item.qty);
                    psStok.setString(2, item.kodeBarang);
                    psStok.setInt(3, item.qty);
                    int updated = psStok.executeUpdate();
                    if (updated == 0) {
                        conn.rollback();
                        return false;
                    }
                }
                psDetail.executeBatch();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("Gagal menyimpan transaksi ke DB: " + e.getMessage());
            return false;
        }
    }
}