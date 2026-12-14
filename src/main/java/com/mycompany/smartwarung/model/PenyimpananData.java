package com.mycompany.smartwarung.model;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Menyimpan dan membaca daftar transaksi dari file lokal memakai Object Serialization.
 */
public class PenyimpananData {

    private final Path lokasi;

    /**
     * Membuat penyimpanan untuk satu file.
     *
     * @param lokasi lokasi file data
     */
    public PenyimpananData(Path lokasi) {
        this.lokasi = lokasi;
    }

    /**
     * Menulis seluruh transaksi ke file. Isi file lama akan ditimpa.
     *
     * @param daftar transaksi yang disimpan
     * @throws IOException jika file tidak bisa ditulis
     */
    public void simpan(List<Transaksi> daftar) throws IOException {
        try (ObjectOutputStream keluaran = new ObjectOutputStream(Files.newOutputStream(lokasi))) {
            keluaran.writeObject(new ArrayList<>(daftar));
        }
    }

    /**
     * Membaca seluruh transaksi dari file.
     *
     * @return daftar transaksi, atau daftar kosong jika file belum ada
     * @throws IOException jika file tidak bisa dibaca, rusak, atau formatnya tidak dikenali
     */
    public List<Transaksi> muat() throws IOException {
        if (!Files.exists(lokasi)) {
            return new ArrayList<>();
        }
        try (ObjectInputStream masukan = new ObjectInputStream(Files.newInputStream(lokasi))) {
            return ubahKeDaftarTransaksi(masukan.readObject());
        } catch (ClassNotFoundException e) {
            throw new IOException("Format data tidak dikenali.", e);
        }
    }

    private List<Transaksi> ubahKeDaftarTransaksi(Object isi) throws IOException {
        if (!(isi instanceof List)) {
            throw new IOException("Isi file bukan daftar transaksi.");
        }
        List<Transaksi> hasil = new ArrayList<>();
        for (Object unsur : (List<?>) isi) {
            if (!(unsur instanceof Transaksi)) {
                throw new IOException("Ada data yang bukan transaksi.");
            }
            hasil.add((Transaksi) unsur);
        }
        return hasil;
    }
        /**
     * Menulis teks (misalnya laporan) ke sebuah file.
     *
     * @param tujuan lokasi file tujuan
     * @param isi teks yang ditulis
     * @throws IOException jika file tidak dapat ditulis
     */
    public void eksporTeks(Path tujuan, String isi) throws IOException {
        Files.writeString(tujuan, isi, StandardCharsets.UTF_8);
    }
}
