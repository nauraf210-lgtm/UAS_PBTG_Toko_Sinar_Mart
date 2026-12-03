package service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Barang;

public class BarangService {

    public static List<Barang> ambilBarangAktif() {
        List<Barang> daftar = new ArrayList<>();
        String sql = "SELECT kode, nama, kategori, satuan, harga_beli, harga_jual, stok, stok_minimum, aktif "
                   + "FROM barang WHERE aktif = 1 ORDER BY kode ASC";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String kode = rs.getString("kode");
                String nama = rs.getString("nama");
                String kategori = rs.getString("kategori");
                String satuan = rs.getString("satuan");
                long hargaBeli = Math.round(rs.getDouble("harga_beli"));
                long hargaJual = Math.round(rs.getDouble("harga_jual"));
                int stok = rs.getInt("stok");
                int stokMin = rs.getInt("stok_minimum");
                boolean aktif = rs.getInt("aktif") == 1;

                Barang b = new Barang(kode, nama, kategori, satuan, hargaBeli, hargaJual, stok, stokMin, aktif);
                daftar.add(b);
            }
        } catch (SQLException e) {
            System.err.println("Gagal ambil data barang: " + e.getMessage());
        }
        return daftar;
    }
}