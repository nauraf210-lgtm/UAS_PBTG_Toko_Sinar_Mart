package service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.Transaksi;

public class AntreanKirim {
    public static class ItemAntrean {
        private final Transaksi transaksi;
        private String statusKirim;

        public ItemAntrean(Transaksi transaksi, String statusKirim) {
            this.transaksi = transaksi;
            this.statusKirim = statusKirim;
        }

        public Transaksi getTransaksi() { return transaksi; }
        public String getStatusKirim() { return statusKirim; }
        public void setStatusKirim(String statusKirim) { this.statusKirim = statusKirim; }
    }

    private final List<ItemAntrean> daftarItem = new ArrayList<>();
    private final Path fileLogLokal;

    public AntreanKirim(Path fileLogLokal) {
        this.fileLogLokal = fileLogLokal;
    }

    public void masukkanKeAntrean(Transaksi transaksi, boolean terkirimLangsung) {
        for (ItemAntrean item : daftarItem) {
            if (item.getTransaksi().getKunciUnik().equals(transaksi.getKunciUnik())) {
                if (terkirimLangsung) {
                    item.setStatusKirim("Terkirim");
                }
                simpanSnapshotLokal();
                return;
            }
        }
        String status = terkirimLangsung ? "Terkirim" : "Menunggu kirim";
        daftarItem.add(new ItemAntrean(transaksi, status));
        simpanSnapshotLokal();
    }

    public int kirimAntrean(LayananServer server) {
        if (server == null || !server.isOnline()) {
            return 0;
        }
        int berhasilDikirim = 0;
        for (ItemAntrean item : daftarItem) {
            if (!"Terkirim".equals(item.getStatusKirim())) {
                boolean diterima = server.terimaTransaksi(item.getTransaksi());
                if (diterima) {
                    item.setStatusKirim("Terkirim");
                    berhasilDikirim++;
                }
            }
        }
        simpanSnapshotLokal();
        return berhasilDikirim;
    }

    private void simpanSnapshotLokal() {
        if (fileLogLokal == null) {
            return;
        }
        try {
            if (fileLogLokal.getParent() != null) {
                Files.createDirectories(fileLogLokal.getParent());
            }
            StringBuilder sb = new StringBuilder("[\n");
            for (int i = 0; i < daftarItem.size(); i++) {
                ItemAntrean it = daftarItem.get(i);
                Transaksi t = it.getTransaksi();
                sb.append("  {\"noTransaksi\":\"").append(t.getNoTransaksi())
                  .append("\",\"kunciUnik\":\"").append(t.getKunciUnik())
                  .append("\",\"total\":").append(t.hitungTotal())
                  .append(",\"status\":\"").append(it.getStatusKirim()).append("\"}");
                if (i < daftarItem.size() - 1) {
                    sb.append(",");
                }
                sb.append("\n");
            }
            sb.append("]\n");
            Files.writeString(fileLogLokal, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }

    public List<ItemAntrean> getDaftarItem() {
        return Collections.unmodifiableList(daftarItem);
    }
}