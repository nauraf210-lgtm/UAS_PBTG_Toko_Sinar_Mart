package model;

public class DetailTransaksi {
    private Barang barang;
    private int qty;
    private long hargaSatuan;

    public DetailTransaksi(Barang barang, int qty) {
        if (barang == null || !barang.isAktif()) {
            throw new IllegalArgumentException("Barang tidak valid atau tidak aktif.");
        }
        if (qty <= 0) {
            throw new IllegalArgumentException("Jumlah barang harus lebih dari 0.");
        }
        if (!barang.cekStok(qty)) {
            throw new IllegalArgumentException("Stok tidak mencukupi untuk " + barang.getNama());
        }
        this.barang = barang;
        this.qty = qty;
        this.hargaSatuan = barang.getHargaJual();
    }

    public long getSubtotal() {
        return hargaSatuan * qty;
    }

    public void ubahQty(int qtyBaru) {
        if (qtyBaru <= 0) {
            throw new IllegalArgumentException("Jumlah barang harus lebih dari 0.");
        }
        if (!barang.cekStok(qtyBaru)) {
            throw new IllegalArgumentException("Stok tidak mencukupi untuk " + barang.getNama());
        }
        this.qty = qtyBaru;
    }

    public Barang getBarang() { return barang; }
    public int getQty() { return qty; }
    public long getHargaSatuan() { return hargaSatuan; }
}