package id.ac.upb.asetpinjam.mahasiswa;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.Test;

class KeputusanMinggu09Test {

    @Test
    void statusDiajukan_tidakMengurangiKuotaLaptop() {
        // Kuota laptop maksimal 1
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);
        Peminjam peminjam = TestSupport.peminjam("U-01");

        // Pengajuan pertama masih DIAJUKAN (belum disetujui)
        Peminjaman pertama = TestSupport.pinjam("P-01", peminjam, TestSupport.laptop("L-01"), 9, 11);
        jadwal.ajukan(pertama);

        // Pengajuan kedua untuk laptop berbeda tetap berhasil karena P-01 masih DIAJUKAN
        Peminjaman kedua = TestSupport.pinjam("P-02", peminjam, TestSupport.laptop("L-02"), 9, 11);
        assertDoesNotThrow(() -> jadwal.ajukan(kedua));
    }

    @Test
    void statusDitolakDanDibatalkan_tidakMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(5);
        Aset ruang = TestSupport.ruang("R-101");
        Peminjam p1 = TestSupport.peminjam("U-01");
        Peminjam p2 = TestSupport.peminjam("U-02");

        // Peminjaman pertama diajukan lalu DITOLAK
        Peminjaman ditolak = TestSupport.pinjam("P-01", p1, ruang, 9, 11);
        ditolak.ubahStatus(StatusPeminjaman.DITOLAK);
        jadwal.tambah(ditolak);

        // Slot 09:00-11:00 tidak dianggap bentrok
        assertFalse(jadwal.bentrok(TestSupport.pinjam("P-02", p2, ruang, 9, 11)));

        // Peminjaman lain disetujui lalu DIBATALKAN
        Peminjaman dibatalkan = TestSupport.pinjam("P-03", p1, ruang, 13, 15);
        dibatalkan.ubahStatus(StatusPeminjaman.DISETUJUI);
        dibatalkan.ubahStatus(StatusPeminjaman.DIBATALKAN);
        jadwal.tambah(dibatalkan);

        // Slot 13:00-15:00 juga bebas dan bisa diajukan ulang
        assertDoesNotThrow(() -> jadwal.ajukan(TestSupport.pinjam("P-04", p2, ruang, 13, 15)));
    }
}
