# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan
Pada minggu ini saya menerapkan dua pola desain utama, yaitu pola *Factory* melalui metode statis `AsetFactory.buat` untuk menyentralisasi pembuatan objek `Ruang`, `Laptop`, dan `AlatLab`, serta pola *Strategy* pada kelas `LayananDenda` dengan menyuntikkan antarmuka `AturanDenda` melalui konstruktor. Selain itu, saya menulis 6 unit test tambahan pada kelas `PatternDanAsumsiMinggu10Test` di direktori `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/` sehingga total tes mandiri mencapai 10 metode `@Test` yang mencakup pengujian pola desain sekaligus seluruh keputusan asumsi pada `docs/asumsi.md` (A-01 hingga A-04).

## Keputusan desain
1. Validasi ketat pada `AsetFactory.java`: Seluruh pemeriksaan parameter dilakukan sebelum instansiasi objek (`jenis == null`, `atribut == null`, ketidaksesuaian panjang array atribut per jenis aset, kegagalan parsing angka kapasitas pada `RUANG`, maupun nama enum `TingkatRisiko` yang tidak dikenal pada `ALAT_LAB`) dan langsung melempar `IllegalArgumentException` agar tidak ada objek aset yang terbentuk dalam keadaan setengah valid.
2. Injeksi strategi wajib pada `LayananDenda`: Konstruktor `LayananDenda(AturanDenda aturan)` menolak nilai `null` dengan `IllegalArgumentException` dan menyimpannya ke field `final` sehingga strategi perhitungan denda dapat ditukar secara fleksibel (misalnya antara `DendaFlat` dan `DendaProgresif`) tanpa memodifikasi kelas `LayananDenda`.
3. Tes buatan sendiri yang paling penting dan alasannya:
   - `KeputusanMinggu09Test.statusDitolakDanDibatalkan_tidakMenempatiJadwal` (Asumsi A-04): Sangat penting untuk memastikan pengajuan yang ditolak atau dibatalkan benar-benar membebaskan slot waktu aset sehingga peminjam lain tidak terblokir oleh jadwal semu.
   - `PatternDanAsumsiMinggu10Test.factory_menolakKapasitasBukanAngkaDanRisikoTidakValid` & `layananDenda_beralihStrategiFlatDanProgresif` (Asumsi A-02): Penting untuk menjamin *Factory* tidak bocor melemparkan `NumberFormatException` mentah di luar kontrak `IllegalArgumentException` sekaligus membuktikan perilaku polimorfik pola *Strategy* saat mengganti aturan denda flat ke progresif (1.2x dan 2.0x).
4. Manfaat dari praktik testing yang dirasakan:
   - Mendeteksi kesalahan lebih awal (umpan balik cepat): Unit test langsung menangkap ketidakcocokan kontrak atau regresi logika dalam hitungan detik tanpa harus menjalankan aplikasi secara manual dari awal.
   - Menjadi dokumentasi hidup untuk asumsi bisnis: Setiap keputusan di `docs/asumsi.md` (A-01 hingga A-04) memiliki bukti eksekusi nyata yang memastikan aturan perilaku sistem tidak berubah secara tidak sengaja saat kode dimodifikasi.
   - Memberikan rasa aman saat *refactoring*: Ketika struktur kelas diubah atau pola desain baru (*Factory* dan *Strategy*) ditambahkan, seluruh rangkaian tes yang tetap hijau memastikan fungsionalitas minggu-minggu sebelumnya tetap berjalan dengan benar.

## Kendala
Sempat terjadi kesalahan pemanggilan metode antarmuka `aturan.hitungDenda(...)` pada `LayananDenda` karena nama metode aktual pada kontrak `AturanDenda` adalah `hitung(...)`, serta penamaan berkas uji yang sempat memakai karakter `&` (`Pattern&AsumsiMinggu10Test.java`). Masalah tersebut diselesaikan dengan menyesuaikan pemanggilan ke `aturan.hitung(aset, hariTerlambat)` dan mengganti nama berkas uji menjadi `PatternDanAsumsiMinggu10Test.java` sesuai standar penamaan kelas Java.

## Penggunaan AI
- Alat yang dipakai: Gemini
- Bagian yang dibantu AI: Penyusunan implementasi `AsetFactory.java`, konstruktor dan delegasi `LayananDenda`, pembuatan unit test `PatternDanAsumsiMinggu10Test`, serta penyusunan catatan mingguan.
- Prompt utama:`"Jelaskan alur pengerjaan minggu 10 agar sesuai dan tidak ada konflik"`
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya menolak beberapa fungsi yang tidak sinkron (seperti: metode antarmuka `AturanDenda` bernama `hitung`,bukan `hitungDenda`), dan pembulatannya menggunakan casting `(long)` (bukan `Math.round`).
- Satu hal yang saya pahami lebih baik sekarang: Pola *Strategy* dan *Factory* memisahkan logika pembuatan objek dan variasi algoritma dari kelas pemakainya, dan praktik unit testing menjadi jaring pengaman sekaligus bukti objektif bahwa setiap aturan bisnis dan kasus batas bekerja sesuai spesifikasi.
