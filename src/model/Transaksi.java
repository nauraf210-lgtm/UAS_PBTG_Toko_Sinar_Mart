package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Transaksi {
    private static int urutanHarian = 0;
    private static LocalDate tanggalUrutan = null;

    private final String noTransaksi;
    private final String kunciUnik;
    private final LocalDateTime waktuTransaksi;
    private final String namaKasir;
    private final List<DetailTransaksi> daftarDetail = new ArrayList<>();
    private boolean lunas = false;
    private String metodePembayaran = "-";
    private long nominalBayar = 0;
    private long kembalian = 0;

    public Transaksi(String namaKasir) {
        this.namaKasir = (namaKasir == null || namaKasir.isBlank()) ? "Kasir" : namaKasir.trim();
        this.waktuTransaksi = LocalDateTime.now();
        this.noTransaksi = generateNoTransaksi(this.waktuTransaksi.toLocalDate());
        this.kunciUnik = "KEY-" + UUID.randomUUID().toString();
    }

    private static synchronized String generateNoTransaksi(LocalDate tanggal) {
        if (!tanggal.equals(tanggalUrutan)) {
            tanggalUrutan = tanggal;
            urutanHarian = 0;
        }
        urutanHarian++;
        String tglStr = tanggal.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return String.format("TRX-%s-%04d", tglStr, urutanHarian);
    }

    public static synchronized void resetCounterUntukTest() {
        urutanHarian = 0;
        tanggalUrutan = null;
    }

    private void cekBelumLunas() {
        if (lunas) {
            throw new IllegalStateException("Transaksi yang sudah lunas tidak boleh diubah atau dihapus.");
        }
    }

    public void tambahBarang(Barang barang, int qty) {
        cekBelumLunas();
        if (!barang.cekStok(qty)) {
            throw new IllegalArgumentException("Stok tidak mencukupi untuk " + barang.getNama() + " (tersedia: " + barang.getStok() + ").");
        }
        for (DetailTransaksi d : daftarDetail) {
            if (d.getBarang().getKode().equals(barang.getKode())) {
                int qtyGabungan = d.getQty() + qty;
                if (!barang.cekStok(qtyGabungan)) {
                    throw new IllegalArgumentException("Stok tidak mencukupi untuk " + barang.getNama() + " (tersedia: " + barang.getStok() + ").");
                }
                d.ubahQty(qtyGabungan);
                return;
            }
        }
        daftarDetail.add(new DetailTransaksi(barang, qty));
    }

    public void ubahJumlahBarang(String kodeBarang, int qtyBaru) {
        cekBelumLunas();
        for (DetailTransaksi d : daftarDetail) {
            if (d.getBarang().getKode().equals(kodeBarang)) {
                d.ubahQty(qtyBaru);
                return;
            }
        }
        throw new IllegalArgumentException("Barang dengan kode " + kodeBarang + " tidak ada di keranjang.");
    }

    public void batalkanBarang(String kodeBarang) {
        cekBelumLunas();
        boolean dihapus = daftarDetail.removeIf(d -> d.getBarang().getKode().equals(kodeBarang));
        if (!dihapus) {
            throw new IllegalArgumentException("Barang dengan kode " + kodeBarang + " tidak ditemukan di keranjang.");
        }
    }

    public long hitungSubtotal() {
        long subtotal = 0;
        for (DetailTransaksi d : daftarDetail) {
            subtotal += d.getSubtotal();
        }
        return subtotal;
    }

    public long hitungDiskon() {
        long subtotal = hitungSubtotal();
        if (subtotal > 100_000L) {
            return Math.round(subtotal * 0.05);
        }
        return 0L;
    }

    public long hitungTotal() {
        return hitungSubtotal() - hitungDiskon();
    }

    public long gethitungTotalAman() {
        return hitungTotal();
    }

    public void lunasi(Pembayaran pembayaran) {
        cekBelumLunas();
        if (daftarDetail.isEmpty()) {
            throw new IllegalStateException("Keranjang belanja masih kosong.");
        }
        for (DetailTransaksi d : daftarDetail) {
            if (!d.getBarang().cekStok(d.getQty())) {
                throw new IllegalArgumentException("Stok tidak mencukupi untuk " + d.getBarang().getNama() + ".");
            }
        }
        long total = hitungTotal();
        pembayaran.validasi(total);

        for (DetailTransaksi d : daftarDetail) {
            d.getBarang().kurangiStok(d.getQty());
        }

        this.lunas = true;
        this.metodePembayaran = pembayaran.getMetode();
        this.nominalBayar = pembayaran.getNominalBayar();
        this.kembalian = pembayaran.hitungKembalian(total);
    }

    public String getNoTransaksi() { return noTransaksi; }
    public String getKunciUnik() { return kunciUnik; }
    public LocalDateTime getWaktuTransaksi() { return waktuTransaksi; }
    public String getNamaKasir() { return namaKasir; }
    public List<DetailTransaksi> getDaftarDetail() { return Collections.unmodifiableList(daftarDetail); }
    public boolean isLunas() { return lunas; }
    public String getMetodePembayaran() { return metodePembayaran; }
    public long getNominalBayar() { return nominalBayar; }
    public long getKembalian() { return kembalian; }

    public static void main(String[] args) {
        Transaksi trx = new Transaksi("Budi");
        try {
            java.lang.reflect.Field fieldLunas = Transaksi.class.getDeclaredField("lunas");
            fieldLunas.setAccessible(true);
            fieldLunas.setBoolean(trx, true);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Gagal set status lunas untuk uji: " + e.getMessage(), e);
        }

        System.out.println("Status transaksi lunas: " + trx.isLunas());

        try {
            trx.ubahJumlahBarang("BRG01", 2);
            System.out.println("Perubahan berhasil (seharusnya ditolak)");
        } catch (IllegalStateException e) {
            System.out.println("DITOLAK (ubah): " + e.getMessage());
        }

        try {
            trx.batalkanBarang("BRG01");
            System.out.println("Penghapusan berhasil (seharusnya ditolak)");
        } catch (IllegalStateException e) {
            System.out.println("DITOLAK (hapus): " + e.getMessage());
        }
    }
}