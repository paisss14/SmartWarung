# SmartWarung

Aplikasi desktop pencatatan keuangan warung berbasis **Java + JavaFX** dengan arsitektur **MVC**.
Tema: Smart Economy. Project akhir (UAP) mata kuliah Pemrograman Berorientasi Objek, S1 Sistem Informasi, Universitas Lampung.

Pengembang: Restu Faiz Choirulah Prayoga (2517052061), kelas B.

## Deskripsi

SmartWarung membantu pemilik warung mencatat uang masuk dan uang keluar, lalu menampilkan saldo dan
saran keuangan otomatis (Smart Financial Insight).

Fitur:

- **Penjualan barang**: catat nama barang, jumlah, satuan (pcs, gram, kg, liter, atau ketik sendiri), dan harga per satuan. Total dihitung otomatis.
- **Pengeluaran barang**: dicatat dengan cara yang sama seperti penjualan (pembelian stok).
- **Pemasukan Lain (non-penjualan)**: catat uang masuk di luar penjualan, misalnya tambahan modal, bonus, atau titip jual, cukup dengan keterangan dan nominal.
- **Dashboard**: total pemasukan (penjualan + pemasukan lain), total pengeluaran, dan saldo.
- **Smart Financial Insight**: pesan otomatis untuk kondisi saldo positif, negatif, atau seimbang.
- **Riwayat transaksi** dalam tabel, dengan fitur hapus transaksi.
- **Penyimpanan lokal**: data tersimpan otomatis ke file `data_smartwarung.dat` dan dimuat saat aplikasi dibuka lagi.
- **Validasi input**: kolom kosong, angka salah, tanggal tidak valid, dan nilai di luar batas ditampilkan lewat pop-up peringatan.

## Struktur MVC

```
src/main/java
├─ module-info.java
└─ com/mycompany/smartwarung
   ├─ App.java                      titik masuk, merangkai View dan Controller
   ├─ model/
   │  ├─ Transaksi.java             superclass abstrak semua transaksi
   │  ├─ TransaksiBarang.java       transaksi yang punya jumlah, satuan, harga
   │  ├─ Penjualan.java             pemasukan dari penjualan barang
   │  ├─ Pengeluaran.java           pengeluaran pembelian barang
   │  ├─ PemasukanLain.java         pemasukan non-penjualan
   │  ├─ DetailBarang.java          jumlah + satuan + harga per satuan
   │  ├─ LaporanKeuangan.java       daftar transaksi, saldo, dan insight
   │  ├─ PenyimpananData.java       baca/tulis file (Object Serialization)
   │  ├─ Arus.java                  enum MASUK / KELUAR
   │  └─ FormatRupiah.java          format angka ke Rupiah
   ├─ view/
   │  └─ MainView.java              tampilan JavaFX, tanpa logika bisnis
   └─ controller/
      ├─ MainController.java        event handler, penghubung View dan Model
      └─ PembuatTransaksi.java      parsing + validasi input (tanpa JavaFX)
src/test/java                       unit test JUnit 5 untuk model dan controller
```

Pembagian tanggung jawab:

| Bagian | Tugas | Tidak boleh |
|---|---|---|
| Model | Data, aturan bisnis, validasi, penyimpanan | Mengenal tombol, layout, atau warna |
| View | Menyusun dan menampilkan komponen | Berisi rumus atau aturan bisnis |
| Controller | Menangkap event, memanggil model, memperbarui view | Menyusun layout |

Konsep OOP yang dipakai: **Encapsulation** (atribut `private`, objek immutable), **Inheritance**
(`Penjualan`, `Pengeluaran` turunan `TransaksiBarang`; `PemasukanLain` turunan `Transaksi`),
**Polymorphism** (`getTotal()`, `getJenis()`, `getArus()` di-override per jenis), dan **Abstraction** (`Transaksi` abstrak).

## Prasyarat

- JDK 17 atau lebih baru
- Maven (sudah termasuk di Apache NetBeans)
- JavaFX diunduh otomatis lewat Maven (`pom.xml`)

## Cara menjalankan program

Di NetBeans: klik kanan project, pilih **Clean and Build**, lalu **Run** (F6).

Lewat terminal di folder project:

```
mvn clean javafx:run
```

## Cara menjalankan pengujian

Di NetBeans: klik kanan project, pilih **Test** (Alt+F6). Hasil muncul di jendela **Test Results**.

Lewat terminal:

```
mvn test
```

Pengujian memakai **JUnit 5** dengan pola Arrange-Act-Assert dan mencakup skenario normal, kasus batas, dan exception:

| Kelas tes | Yang diuji |
|---|---|
| `DetailBarangTest` | Total (bulat, desimal, pembulatan), format teks, batas minimum dan maksimum, nilai tidak valid |
| `TransaksiTest` | Total, jenis, dan arus tiap transaksi, pemasukan lain tanpa rincian, validasi tanggal/keterangan/nominal |
| `LaporanKeuanganTest` | Saldo, tiga kondisi insight, tambah/hapus, daftar tidak bisa diubah dari luar |
| `PenyimpananDataTest` | Simpan lalu muat, file belum ada, daftar kosong, file rusak |
| `PembuatTransaksiTest` | Parsing angka dan tanggal, pesan error, urutan validasi, estimasi total |

## Code quality dan refactoring

Versi awal (Tugas 4 dan kuis) berjalan benar tetapi memiliki beberapa code smell. Perbaikannya:

| Code smell di versi awal | Perbaikan |
|---|---|
| **God Class / Long Method**: `App.java` berisi UI, event, validasi, dan logika dalam satu method `start()` panjang | Dipecah menjadi `MainView`, `MainController`, dan `PembuatTransaksi` (Extract Class, Extract Method) |
| **Duplicated Code**: dua method hitung total yang kembar, parsing angka dua kali | `hitungTotal(Arus)` satu method, parsing terpusat di `PembuatTransaksi` |
| **Dead Code**: method cetak ke console dan setter yang tidak dipakai | Dihapus, objek dibuat immutable |
| **Magic Numbers/Strings**: ukuran jendela, warna, satuan awal, batas nilai | Diganti konstanta bernama (`LEBAR_JENDELA`, `WARNA_MASUK`, `MAKS_JUMLAH`, dan lain-lain) |
| **Long Parameter List**: konstruktor transaksi 5 parameter | Dibungkus menjadi objek `DetailBarang` sehingga konstruktor hanya 3 parameter |
| **Banyak tanggung jawab**: satu class menghitung, menyimpan file, dan mencetak | Dipisah menjadi `LaporanKeuangan` dan `PenyimpananData` (Single Responsibility) |
| Pengecekan tipe `instanceof` untuk memisahkan pemasukan dan pengeluaran | Diganti `Arus` dan method polimorfik `getArus()` |

## Code review dan debugging

Code review internal memakai checklist modul Pertemuan 15:

- **Kebenaran logika**: kasus batas diperiksa (jumlah 0, negatif, NaN, nilai sangat besar, tanggal 31-02, file data rusak).
- **Kejelasan dan code smell**: tidak ada duplikasi, method pendek, nama bermakna.
- **Penanganan error**: tidak ada `catch` kosong; kesalahan input menjadi pesan jelas di pop-up, kesalahan file menjadi pesan error tanpa membuat aplikasi crash.
- **Pengujian dan dokumentasi**: setiap class dan method publik memiliki Javadoc, logika utama memiliki unit test.

Debugging dilakukan memakai debugger NetBeans (Debug Project, breakpoint, Step Over, panel Variables), misalnya
dengan breakpoint pada `PembuatTransaksi.parseJumlah` untuk memastikan input `0,5` diubah menjadi `0.5`,
dan pada `DetailBarang.getTotal` untuk memeriksa hasil perkalian jumlah dan harga.

## Penyimpanan data

Data disimpan di `data_smartwarung.dat` pada folder tempat aplikasi dijalankan. File ini dibuat otomatis
dan tidak perlu di-commit ke Git. Jika file rusak, aplikasi menampilkan pesan dan mulai dengan data kosong.
