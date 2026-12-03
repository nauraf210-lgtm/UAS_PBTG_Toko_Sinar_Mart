package model;

public class NonTunai extends Pembayaran {
    public NonTunai(String jenisNonTunai, long nominalBayar) {
        super(jenisNonTunai, nominalBayar);
    }

    @Override
    public void validasi(long totalTagihan) {
        if (nominalBayar < totalTagihan) {
            throw new IllegalArgumentException("Nominal pembayaran " + metode + " kurang dari total belanja.");
        }
    }
}