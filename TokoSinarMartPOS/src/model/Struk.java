package model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;

public class Struk {
    private final Transaksi transaksi;
    private final String isiTeks;

    public Struk(Transaksi transaksi) {
        if (transaksi == null) {
            throw new IllegalArgumentException("Objek Transaksi tidak boleh null.");
        }
        this.transaksi = transaksi;
        this.isiTeks = susunFormatStruk(transaksi);
    }

    private String formatRibuan(long nilai) {
        DecimalFormatSymbols sym = new DecimalFormatSymbols();
        sym.setGroupingSeparator('.');
        return new DecimalFormat("#,##0", sym).format(nilai);
    }

    private String susunFormatStruk(Transaksi trx) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        StringBuilder sb = new StringBuilder();
        sb.append("        TOKO SINAR MART\n");
        sb.append("   Jl. Mawar No. 12, Kota Contoh\n");
        sb.append("----------------------------------\n");
        sb.append("No   : ").append(trx.getNoTransaksi()).append("\n");
        sb.append("Tgl  : ").append(trx.getWaktuTransaksi().format(fmt)).append("\n");
        sb.append("Kasir: ").append(trx.getNamaKasir()).append("\n");
        sb.append("----------------------------------\n");
        for (DetailTransaksi d : trx.getDaftarDetail()) {
            sb.append(d.getBarang().getNama()).append("\n");
            sb.append(String.format("  %d x %s = %s\n",
                    d.getQty(),
                    formatRibuan(d.getHargaSatuan()),
                    formatRibuan(d.getSubtotal())));
        }
        sb.append("----------------------------------\n");
        sb.append(String.format("Subtotal           %12s\n", formatRibuan(trx.hitungSubtotal())));
        sb.append(String.format("Diskon 5%%          %12s\n",
                trx.hitungDiskon() > 0 ? "-" + formatRibuan(trx.hitungDiskon()) : "0"));
        sb.append(String.format("TOTAL              %12s\n", formatRibuan(trx.hitungTotal())));
        sb.append(String.format("%-18s %12s\n", trx.getMetodePembayaran(), formatRibuan(trx.getNominalBayar())));
        sb.append(String.format("Kembali            %12s\n", formatRibuan(trx.getKembalian())));
        sb.append("----------------------------------\n");
        sb.append("  Terima kasih, selamat belanja\n");
        return sb.toString();
    }

    public Path simpanKeFileTxt(Path folderTujuan) throws IOException {
        Files.createDirectories(folderTujuan);
        Path filePath = folderTujuan.resolve(transaksi.getNoTransaksi() + ".txt");
        Files.writeString(filePath, isiTeks, StandardCharsets.UTF_8);
        return filePath;
    }

    public Transaksi getTransaksi() { return transaksi; }
    public String getIsiTeks() { return isiTeks; }
}