package model;

public class Tunai extends Pembayaran {
    public Tunai(long nominalBayar) {
        super("Tunai", nominalBayar);
    }

    @Override
    public void validasi(long totalTagihan) {
        if (nominalBayar < totalTagihan) {
            throw new IllegalArgumentException("Pembayaran tunai kurang dari total belanja (Total: Rp" + totalTagihan + ").");
        }
    }
}