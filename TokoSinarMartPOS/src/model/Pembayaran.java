package model;

public abstract class Pembayaran {
    protected final String metode;
    protected final long nominalBayar;

    public Pembayaran(String metode, long nominalBayar) {
        this.metode = metode;
        this.nominalBayar = nominalBayar;
    }

    public abstract void validasi(long totalTagihan);

    public long hitungKembalian(long totalTagihan) {
        return Math.max(0L, nominalBayar - totalTagihan);
    }

    public String getMetode() { return metode; }
    public long getNominalBayar() { return nominalBayar; }
}