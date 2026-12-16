# Catatan Minggu 09: Exception Handling

## Yang saya kerjakan
Pada minggu ini saya melengkapi konstruktor tiga kelas exception domain (`PeminjamanBentrokException`, `KuotaHabisException`, dan `StatusTidakSahException`) agar menyertakan pesan kesalahan yang informatif dan memuat konteks masalah. Selanjutnya, saya mengimplementasikan metode `ubahStatus` pada kelas `Peminjaman` untuk memvalidasi perpindahan status sesuai mesin status di `docs/aturan-bisnis.md` tanpa mengubah status saat terjadi pelanggaran. Terakhir, saya mengimplementasikan metode `ajukan` serta memperbarui `bentrok` pada kelas `JadwalPeminjaman` untuk menegakkan batas kuota laptop dan mencegah tabrakan jadwal.

## Keputusan desain
1. Perhitungan kuota laptop (`DIAJUKAN` tidak dihitung): Sesuai aturan bisnis bahwa kuota dihitung dari peminjaman berstatus `DISETUJUI` atau `DIPINJAM` milik peminjam yang sama, pengajuan baru yang masih berstatus `DIAJUKAN` tidak dihitung ke dalam pemakaian kuota sampai disetujui petugas. Keputusan ini mencegah kuota peminjam terkunci oleh pengajuan yang belum tentu disetujui (dicatat pada `docs/asumsi.md`).
2. Peminjaman `DITOLAK` atau `DIBATALKAN` tidak menempati jadwal: Pada metode `JadwalPeminjaman.bentrok`, peminjaman dengan status `DITOLAK` atau `DIBATALKAN` diabaikan saat pemeriksaan tumpang tindih waktu. Dengan demikian, slot waktu pada aset terkait langsung bebas dan dapat diajukan kembali oleh peminjam lain (dicatat pada `docs/asumsi.md`).
3. Konsistensi objek (*exception safety*): Pada `Peminjaman.ubahStatus` dan `JadwalPeminjaman.ajukan`, seluruh validasi aturan bisnis dilakukan sebelum perubahan state (`this.status = baru` atau `tambah(baru)`) dijalankan, sehingga jika exception dilempar, objek dan daftar jadwal tetap konsisten seperti semula.

## Kendala
Sempat terjadi duplikasi metode `bentrok` di `JadwalPeminjaman.java` saat memperbarui logika pengecekan status serta kesalahan pemanggilan accessor `getPeminjam().getId()` karena kelas `Peminjam` ternyata didefinisikan sebagai Java `record`. Masalah tersebut diatasi dengan menghapus deklarasi metode `bentrok` yang lama dan mengganti pemanggilan getter menjadi `getPeminjam().id()`.

## Penggunaan AI
- Alat yang dipakai: Gemini
- Bagian yang dibantu AI: Penyusunan konstruktor `PeminjamanBentrokException`, `KuotaHabisException`, `StatusTidakSahException`, implementasi `Peminjaman.ubahStatus`, `JadwalPeminjaman.ajukan`, dan pembaruan `JadwalPeminjaman.bentrok`.
- Prompt utama: `"Jelaskan alur pengerjaan minggu 9"`
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya menyesuaikan pemanggilan `getPeminjam().getId()` menjadi `getPeminjam().id()` setelah memeriksa bahwa `Peminjam` merupakan Java `record` dan bukan kelas biasa.
- Satu hal yang saya pahami lebih baik sekarang: Validasi dan pelemparan exception harus dilakukan sebelum memodifikasi state objek agar data tetap konsisten ketika operasi gagal di tengah jalan.