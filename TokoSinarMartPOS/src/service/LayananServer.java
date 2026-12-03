package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import model.Transaksi;

public class LayananServer {
    private boolean online = true;
    private boolean simulasiHilangRespons = false;
    private final Set<String> kunciDiterima = new HashSet<>();
    private final List<Transaksi> transaksiTersimpan = new ArrayList<>();

    public void setOnline(boolean online) {
        this.online = online;
    }

    public boolean isOnline() {
        return online;
    }

    public void setSimulasiHilangRespons(boolean hilang) {
        this.simulasiHilangRespons = hilang;
    }

    public synchronized boolean terimaTransaksi(Transaksi transaksi) {
        if (!online) {
            return false;
        }
        String kunci = transaksi.getKunciUnik();
        if (kunciDiterima.contains(kunci)) {
            if (simulasiHilangRespons) {
                return false;
            }
            return true;
        }
        kunciDiterima.add(kunci);
        transaksiTersimpan.add(transaksi);
        if (simulasiHilangRespons) {
            return false;
        }
        return true;
    }

    public List<Transaksi> getTransaksiTersimpan() {
        return Collections.unmodifiableList(transaksiTersimpan);
    }

    public int getJumlahKunciUnik() {
        return kunciDiterima.size();
    }
}