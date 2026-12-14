package com.mycompany.smartwarung.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Menyimpan seluruh transaksi dan menghitung ringkasan keuangan warung.
 */
public class LaporanKeuangan {

    /** Insight saat pemasukan lebih besar daripada pengeluaran. */
    public static final String INSIGHT_SURPLUS =
            "Keuangan usaha menunjukkan saldo positif. Pertahankan pengelolaan pengeluaran dan pantau perkembangan pemasukan.";

    /** Insight saat pengeluaran lebih besar daripada pemasukan. */
    public static final String INSIGHT_DEFISIT =
            "Perhatian! Pengeluaran lebih besar daripada pemasukan. Evaluasi biaya operasional dan pengeluaran usaha.";

    /** Insight saat pemasukan dan pengeluaran sama besar. */
    public static final String INSIGHT_SEIMBANG =
            "Pemasukan dan pengeluaran berada pada jumlah yang sama. Tingkatkan pemasukan atau lakukan efisiensi pengeluaran.";

    private final List<Transaksi> daftar = new ArrayList<>();

    /**
     * Membuat laporan kosong.
     */
    public LaporanKeuangan() {
    }

    /**
     * Membuat laporan dari daftar transaksi yang sudah ada.
     *
     * @param transaksiAwal transaksi awal, misalnya hasil muat dari file
     * @throws IllegalArgumentException jika daftar null
     */
    public LaporanKeuangan(List<Transaksi> transaksiAwal) {
        if (transaksiAwal == null) {
            throw new IllegalArgumentException("Daftar transaksi tidak boleh null.");
        }
        daftar.addAll(transaksiAwal);
    }

    /**
     * Menambah satu transaksi.
     *
     * @param transaksi transaksi yang ditambahkan
     * @throws IllegalArgumentException jika transaksi null
     */
    public void tambah(Transaksi transaksi) {
        if (transaksi == null) {
            throw new IllegalArgumentException("Transaksi tidak boleh null.");
        }
        daftar.add(transaksi);
    }

    /**
     * Menghapus satu transaksi.
     *
     * @param transaksi transaksi yang dihapus
     * @return {@code true} jika transaksi ditemukan dan dihapus
     */
    public boolean hapus(Transaksi transaksi) {
        return daftar.remove(transaksi);
    }

    /**
     * Mengambil seluruh transaksi.
     *
     * @return daftar transaksi yang tidak dapat diubah dari luar
     */
    public List<Transaksi> getDaftar() {
        return Collections.unmodifiableList(daftar);
    }

    /**
     * Menjumlahkan total transaksi berdasarkan arahnya.
     *
     * @param arus arah uang yang dijumlahkan
     * @return jumlah total dalam Rupiah
     */
    public long hitungTotal(Arus arus) {
        return daftar.stream()
                .filter(transaksi -> transaksi.getArus() == arus)
                .mapToLong(Transaksi::getTotal)
                .sum();
    }

    /**
     * Menghitung seluruh pemasukan (penjualan dan pemasukan lain).
     *
     * @return total pemasukan dalam Rupiah
     */
    public long getTotalPemasukan() {
        return hitungTotal(Arus.MASUK);
    }

    /**
     * Menghitung seluruh pengeluaran.
     *
     * @return total pengeluaran dalam Rupiah
     */
    public long getTotalPengeluaran() {
        return hitungTotal(Arus.KELUAR);
    }

    /**
     * Menghitung saldo: total pemasukan dikurangi total pengeluaran.
     *
     * @return saldo dalam Rupiah, bisa negatif
     */
    public long getSaldo() {
        return getTotalPemasukan() - getTotalPengeluaran();
    }

    /**
     * Menentukan pesan Smart Financial Insight berdasarkan saldo.
     *
     * @return salah satu dari {@link #INSIGHT_SURPLUS}, {@link #INSIGHT_DEFISIT}, atau {@link #INSIGHT_SEIMBANG}
     */
    public String getInsight() {
        long saldo = getSaldo();
        if (saldo > 0) {
            return INSIGHT_SURPLUS;
        }
        if (saldo < 0) {
            return INSIGHT_DEFISIT;
        }
        return INSIGHT_SEIMBANG;
    }
    
        /**
     * Mengambil transaksi terbaru, dimulai dari yang paling akhir dicatat.
     *
     * @param batas jumlah maksimal transaksi yang diambil
     * @return daftar transaksi terbaru
     */
    public List<Transaksi> getDaftarTerbaru(int batas) {
        int jumlah = daftar.size();
        int mulai = Math.max(0, jumlah - batas);
        List<Transaksi> terbaru = new ArrayList<>();
        for (int i = jumlah - 1; i >= mulai; i--) {
            terbaru.add(daftar.get(i));
        }
        return terbaru;
    }

    /**
     * Mencari transaksi berdasarkan kata kunci dan jenis.
     *
     * @param kataKunci kata yang dicari di keterangan atau tanggal (boleh kosong)
     * @param jenis jenis transaksi, atau "Semua" untuk semua jenis
     * @return daftar transaksi yang cocok
     */
    public List<Transaksi> cari(String kataKunci, String jenis) {
        String kunci = kataKunci == null ? "" : kataKunci.trim().toLowerCase(Locale.ROOT);
        boolean semuaJenis = jenis == null || jenis.equals("Semua");
        return daftar.stream()
                .filter(t -> semuaJenis || t.getJenis().equals(jenis))
                .filter(t -> kunci.isEmpty()
                        || t.getKeterangan().toLowerCase(Locale.ROOT).contains(kunci)
                        || t.getTanggalTeks().contains(kunci))
                .collect(Collectors.toList());
    }

    /**
     * Menjumlahkan total transaksi untuk satu jenis.
     *
     * @param jenis nama jenis transaksi
     * @return total dalam Rupiah
     */
    public long hitungTotalByJenis(String jenis) {
        return daftar.stream()
                .filter(transaksi -> transaksi.getJenis().equals(jenis))
                .mapToLong(Transaksi::getTotal)
                .sum();
    }

    /**
     * Menghitung banyaknya transaksi untuk satu jenis.
     *
     * @param jenis nama jenis transaksi
     * @return jumlah transaksi
     */
    public long hitungJumlahByJenis(String jenis) {
        return daftar.stream()
                .filter(transaksi -> transaksi.getJenis().equals(jenis))
                .count();
    }

    /**
     * Menghitung rasio pengeluaran terhadap pemasukan dalam persen.
     *
     * @return rasio pengeluaran (100 jika tidak ada pemasukan tetapi ada pengeluaran)
     */
    public double getRasioPengeluaranPersen() {
        long pemasukan = getTotalPemasukan();
        if (pemasukan <= 0) {
            return getTotalPengeluaran() > 0 ? 100.0 : 0.0;
        }
        return (getTotalPengeluaran() * 100.0) / pemasukan;
    }

    /**
     * Menyusun ringkasan laporan dalam bentuk teks.
     *
     * @return teks laporan keuangan
     */
    public String buatRingkasanTeks() {
        StringBuilder sb = new StringBuilder();
        sb.append("LAPORAN KEUANGAN SMARTWARUNG\n");
        sb.append("============================\n");
        sb.append("Total Penjualan      : ").append(FormatRupiah.format(hitungTotalByJenis("Penjualan")))
                .append(" (").append(hitungJumlahByJenis("Penjualan")).append(" transaksi)\n");
        sb.append("Total Pemasukan Lain : ").append(FormatRupiah.format(hitungTotalByJenis("Pemasukan Lain")))
                .append(" (").append(hitungJumlahByJenis("Pemasukan Lain")).append(" transaksi)\n");
        sb.append("Total Pemasukan      : ").append(FormatRupiah.format(getTotalPemasukan())).append("\n");
        sb.append("Total Pengeluaran    : ").append(FormatRupiah.format(getTotalPengeluaran()))
                .append(" (").append(hitungJumlahByJenis("Pengeluaran")).append(" transaksi)\n");
        sb.append("Saldo Akhir          : ").append(FormatRupiah.format(getSaldo())).append("\n");
        sb.append(String.format(Locale.US, "Rasio Pengeluaran    : %.1f%%\n", getRasioPengeluaranPersen()));
        sb.append("Smart Insight        : ").append(getInsight()).append("\n\n");
        sb.append("RINCIAN TRANSAKSI (").append(daftar.size()).append(" data)\n");
        sb.append("----------------------------\n");
        if (daftar.isEmpty()) {
            sb.append("Belum ada transaksi tercatat.\n");
        } else {
            for (int i = 0; i < daftar.size(); i++) {
                Transaksi t = daftar.get(i);
                sb.append(i + 1).append(". [").append(t.getTanggalTeks()).append("] ")
                        .append(t.getJenis()).append(" - ").append(t.getKeterangan())
                        .append(" | ").append(t.getRincianJumlah())
                        .append(" | ").append(FormatRupiah.format(t.getTotal())).append("\n");
            }
        }
        return sb.toString();
    }
}
