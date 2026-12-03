package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Shift {
    private static final Set<String> KASIR_SHIFT_TERBUKA = new HashSet<>();

    private final String namaKasir;
    private final String jadwalShift;
    private final long modalAwal;
    private final LocalDateTime waktuBuka;
    private LocalDateTime waktuTutup;
    private boolean terbuka;
    private long penjualanTunai;
    private long penjualanNonTunai;
    private long uangFisikLaci;
    private long selisihKas;
    private final List<Transaksi> daftarTransaksi = new ArrayList<>();

    public static void resetKasirAktifUntukTest() {
        synchronized (KASIR_SHIFT_TERBUKA) {
            KASIR_SHIFT_TERBUKA.clear();
        }
    }

    public Shift(String namaKasir, String jadwalShift, long modalAwal) {
        String keyKasir = (namaKasir == null ? "" : namaKasir.trim().toLowerCase());
        if (keyKasir.isEmpty()) {
            throw new IllegalArgumentException("Nama kasir tidak boleh kosong.");
        }
        if (modalAwal < 0) {
            throw new IllegalArgumentException("Modal awal tidak boleh negatif.");
        }
        synchronized (KASIR_SHIFT_TERBUKA) {
            if (KASIR_SHIFT_TERBUKA.contains(keyKasir)) {
                throw new IllegalStateException("Kasir " + namaKasir.trim() + " masih memiliki shift terbuka.");
            }
            KASIR_SHIFT_TERBUKA.add(keyKasir);
        }
        this.namaKasir = namaKasir.trim();
        this.jadwalShift = jadwalShift;
        this.modalAwal = modalAwal;
        this.waktuBuka = LocalDateTime.now();
        this.terbuka = true;
    }

    public void catatTransaksi(Transaksi transaksi) {
        if (!terbuka) {
            throw new IllegalStateException("Shift sudah ditutup/terkunci; transaksi baru tidak dapat dicatat.");
        }
        if (!transaksi.isLunas()) {
            throw new IllegalStateException("Hanya transaksi lunas yang dicatat pada shift.");
        }
        daftarTransaksi.add(transaksi);
        if ("Tunai".equalsIgnoreCase(transaksi.getMetodePembayaran())) {
            penjualanTunai += transaksi.hitungTotal();
        } else {
            penjualanNonTunai += transaksi.hitungTotal();
        }
    }

    public void tutupShift(long uangFisik) {
        if (!terbuka) {
            throw new IllegalStateException("Shift sudah ditutup dan terkunci.");
        }
        if (uangFisik < 0) {
            throw new IllegalArgumentException("Uang fisik di laci tidak boleh negatif.");
        }
        this.uangFisikLaci = uangFisik;
        long kasSeharusnya = modalAwal + penjualanTunai;
        this.selisihKas = uangFisik - kasSeharusnya;
        this.waktuTutup = LocalDateTime.now();
        this.terbuka = false;

        synchronized (KASIR_SHIFT_TERBUKA) {
            KASIR_SHIFT_TERBUKA.remove(namaKasir.toLowerCase());
        }
    }

    public String getNamaKasir() { return namaKasir; }
    public String getJadwalShift() { return jadwalShift; }
    public long getModalAwal() { return modalAwal; }
    public LocalDateTime getWaktuBuka() { return waktuBuka; }
    public LocalDateTime getWaktuTutup() { return waktuTutup; }
    public boolean isTerbuka() { return terbuka; }
    public long getPenjualanTunai() { return penjualanTunai; }
    public long getPenjualanNonTunai() { return penjualanNonTunai; }
    public long getUangFisikLaci() { return uangFisikLaci; }
    public long getSelisihKas() { return selisihKas; }
    public List<Transaksi> getDaftarTransaksi() { return Collections.unmodifiableList(daftarTransaksi); }

    public static void main(String[] args) {
        resetKasirAktifUntukTest();

        Shift shiftPertama = new Shift("Budi", "Shift 1 (07.00 - 14.00)", 50000);
        System.out.println("Shift 1 dibuka untuk: " + shiftPertama.getNamaKasir());

        try {
            Shift shiftKedua = new Shift("Budi", "Shift 2 (14.00 - 21.00)", 50000);
            System.out.println("Shift 2 terbuka (seharusnya ditolak)");
        } catch (IllegalStateException e) {
            System.out.println("DITOLAK: " + e.getMessage());
        }
    }
}