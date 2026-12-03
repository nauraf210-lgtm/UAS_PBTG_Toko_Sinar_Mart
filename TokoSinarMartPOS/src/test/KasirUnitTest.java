package test;

import java.nio.file.Files;
import java.nio.file.Path;
import model.Barang;
import model.Pembayaran;
import model.Shift;
import model.Struk;
import model.Transaksi;
import model.Tunai;
import service.AntreanKirim;
import service.LayananServer;

public class KasirUnitTest {

    public static void main(String[] args) throws Exception {
        System.out.println("=== MENJALANKAN UNIT TEST OTOMATIS TOKO SINAR MART ===");
        test1_PerhitunganBukti1DenganDiskon();
        test2_BelanjaTepatSeratusRibuTanpaDiskon();
        test3_ValidasiStokTidakCukupDitolak();
        test4_ValidasiNominalTunaiKurangDitolak();
        test5_ValidasiShiftGandaDanUbahTransaksiLunasDitolak();
        test6_OfflineDanKirimUlangAntiDuplikat();
        test7_NomorTransaksiBerurutan();
        System.out.println("=== SEMUA 7 UNIT TEST BERHASIL LULUS (PASSED) ===");
    }

    // Unit Test 1: Kasus Bukti 1 (Subtotal 119.000, Diskon 5.950, Total 113.050, Kembalian 6.950)
    public static void test1_PerhitunganBukti1DenganDiskon() {
        Barang beras = new Barang("B1", "Beras 5 kg", "Sembako", "Sak", 60000, 68000, 10, 2, true);
        Barang minyak = new Barang("B2", "Minyak 1 L", "Sembako", "Pouch", 15000, 18000, 10, 2, true);
        Barang teh = new Barang("B3", "Teh Botol", "Minuman", "Botol", 3500, 5000, 10, 2, true);

        Transaksi trx = new Transaksi("Rina");
        trx.tambahBarang(beras, 1);
        trx.tambahBarang(minyak, 2);
        trx.tambahBarang(teh, 3);

        Pembayaran bayar = new Tunai(120000);
        trx.lunasi(bayar);

        assert trx.hitungSubtotal() == 119000 : "Subtotal salah";
        assert trx.hitungDiskon() == 5950 : "Diskon 5% salah";
        assert trx.hitungTotal() == 113050 : "Total akhir salah";
        assert bayar.hitungKembalian(trx.hitungTotal()) == 6950 : "Kembalian salah";
        assert beras.getStok() == 9 && minyak.getStok() == 8 && teh.getStok() == 7 : "Pengurangan stok salah";
        assert new Struk(trx).getIsiTeks().contains("TOKO SINAR MART") : "Format struk tidak sesuai";
        System.out.println("[PASS] Test 1: Perhitungan Transaksi Bukti 1 & Pengurangan Stok");
    }

    // Unit Test 2: Boundary Case Belanja Tepat Rp100.000 (Diskon harus 0)
    public static void test2_BelanjaTepatSeratusRibuTanpaDiskon() {
        Barang paket = new Barang("B4", "Paket Pas", "Sembako", "Paket", 80000, 100000, 5, 1, true);
        Transaksi trx = new Transaksi("Rina");
        trx.tambahBarang(paket, 1);

        assert trx.hitungSubtotal() == 100000 : "Subtotal harus 100.000";
        assert trx.hitungDiskon() == 0 : "Belanja tepat 100.000 tidak boleh mendapat diskon";
        assert trx.hitungTotal() == 100000 : "Total harus 100.000";
        System.out.println("[PASS] Test 2: Belanja Tepat Rp100.000 Tanpa Diskon");
    }

    // Unit Test 3: Aturan 2 - Tolak Transaksi jika Stok Tidak Cukup
    public static void test3_ValidasiStokTidakCukupDitolak() {
        Barang sabun = new Barang("B5", "Sabun", "Mandi", "Pcs", 10000, 15000, 2, 1, true);
        Transaksi trx = new Transaksi("Rina");
        boolean ditolak = false;
        try {
            trx.tambahBarang(sabun, 5);
        } catch (IllegalArgumentException e) {
            ditolak = true;
        }
        assert ditolak : "Sistem harus menolak barang jika stok tidak cukup";
        System.out.println("[PASS] Test 3: Penolakan Stok Tidak Cukup (Aturan 2)");
    }

    // Unit Test 4: Aturan 4 - Tolak Pembayaran Tunai Kurang
    public static void test4_ValidasiNominalTunaiKurangDitolak() {
        Barang teh = new Barang("B3", "Teh Botol", "Minuman", "Botol", 3500, 5000, 10, 2, true);
        Transaksi trx = new Transaksi("Rina");
        trx.tambahBarang(teh, 2); // Total 10.000

        boolean ditolak = false;
        try {
            trx.lunasi(new Tunai(5000));
        } catch (IllegalArgumentException e) {
            ditolak = true;
        }
        assert ditolak && !trx.isLunas() : "Pembayaran tunai kurang wajib ditolak";
        System.out.println("[PASS] Test 4: Penolakan Nominal Tunai Kurang (Aturan 4)");
    }

    // Unit Test 5: Aturan 9 (Shift Ganda) & Aturan 6 (Ubah Transaksi Lunas)
    public static void test5_ValidasiShiftGandaDanUbahTransaksiLunasDitolak() {
        Shift.resetKasirAktifUntukTest();
        Shift s1 = new Shift("Rina", "Pagi", 200000);
        boolean shiftKeduaDitolak = false;
        try {
            new Shift("Rina", "Siang", 100000);
        } catch (IllegalStateException e) {
            shiftKeduaDitolak = true;
        }
        assert shiftKeduaDitolak : "Shift kedua oleh kasir yang sama harus ditolak";

        Barang teh = new Barang("B3", "Teh Botol", "Minuman", "Botol", 3500, 5000, 10, 2, true);
        Transaksi trx = new Transaksi("Rina");
        trx.tambahBarang(teh, 1);
        trx.lunasi(new Tunai(5000));

        boolean ubahLunasDitolak = false;
        try {
            trx.batalkanBarang("B3");
        } catch (IllegalStateException e) {
            ubahLunasDitolak = true;
        }
        assert ubahLunasDitolak : "Transaksi lunas tidak boleh diubah/dihapus";
        s1.tutupShift(205000);
        System.out.println("[PASS] Test 5: Penolakan Shift Ganda (Aturan 9) & Ubah Transaksi Lunas (Aturan 6)");
    }

    // Unit Test 6: Simulasi Offline / Respons Hilang & Kirim Ulang Tanpa Duplikasi (Bukti 1-2)
    public static void test6_OfflineDanKirimUlangAntiDuplikat() throws Exception {
        LayananServer server = new LayananServer();
        Path logTemp = Files.createTempFile("antrean-test-", ".json");
        AntreanKirim antrean = new AntreanKirim(logTemp);

        Barang beras = new Barang("B1", "Beras 5 kg", "Sembako", "Sak", 60000, 68000, 10, 2, true);
        Transaksi trx = new Transaksi("Rina");
        trx.tambahBarang(beras, 2);
        trx.lunasi(new Tunai(150000));

        // Simulasi respons server hilang saat pengiriman pertama
        server.setSimulasiHilangRespons(true);
        boolean diterimaPertama = server.terimaTransaksi(trx);
        antrean.masukkanKeAntrean(trx, diterimaPertama);

        assert "Menunggu kirim".equals(antrean.getDaftarItem().get(0).getStatusKirim())
                : "Status lokal harus tetap Menunggu kirim karena respons hilang";
        assert server.getTransaksiTersimpan().size() == 1 : "Server sudah menerima 1 data";

        // Jaringan kembali online dan kasir melakukan kirim ulang
        server.setSimulasiHilangRespons(false);
        server.setOnline(true);
        antrean.kirimAntrean(server);

        assert "Terkirim".equals(antrean.getDaftarItem().get(0).getStatusKirim())
                : "Status harus berubah menjadi Terkirim";
        assert server.getTransaksiTersimpan().size() == 1 : "Server tidak boleh mencatat transaksi ganda!";
        Files.deleteIfExists(logTemp);
        System.out.println("[PASS] Test 6: Sinkronisasi Offline-to-Online & Idempotency Key Anti-Duplikat");
    }

    // Unit Test 7: Aturan 5 - Nomor Transaksi Berurutan
    public static void test7_NomorTransaksiBerurutan() {
        Transaksi.resetCounterUntukTest();
        Transaksi t1 = new Transaksi("Rina");
        Transaksi t2 = new Transaksi("Rina");
        assert t1.getNoTransaksi().endsWith("-0001") : "Nomor pertama harus -0001";
        assert t2.getNoTransaksi().endsWith("-0002") : "Nomor kedua harus -0002";
        System.out.println("[PASS] Test 7: Format Nomor Transaksi Otomatis Berurutan (" + t1.getNoTransaksi() + " & " + t2.getNoTransaksi() + ")");
    }
}