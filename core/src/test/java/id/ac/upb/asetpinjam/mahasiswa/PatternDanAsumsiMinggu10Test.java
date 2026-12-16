package id.ac.upb.asetpinjam.mahasiswa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import org.junit.jupiter.api.Test;

class PatternDanAsumsiTest {

    @Test
    void factory_membuatSemuaJenisAsetValid() {
        Aset ruang = AsetFactory.buat(JenisAset.RUANG, "R-01", "Aula", "50");
        assertInstanceOf(Ruang.class, ruang);
        assertEquals(50, ((Ruang) ruang).getKapasitas());

        Aset laptop = AsetFactory.buat(JenisAset.LAPTOP, "L-01", "ThinkPad", "i7/16GB", "INV-01");
        assertInstanceOf(Laptop.class, laptop);

        Aset alat = AsetFactory.buat(JenisAset.ALAT_LAB, "A-01", "Mikroskop", "Lab Bio", "SEDANG");
        assertInstanceOf(AlatLab.class, alat);
        assertEquals(TingkatRisiko.SEDANG, ((AlatLab) alat).getTingkatRisiko());
    }

    @Test
    void factory_menolakJenisNullDanJumlahAtributSalah() {
        assertThrows(IllegalArgumentException.class,
                () -> AsetFactory.buat(null, "R-01", "Aula", "20"));
        assertThrows(IllegalArgumentException.class,
                () -> AsetFactory.buat(JenisAset.RUANG, "R-01", "Aula"));
        assertThrows(IllegalArgumentException.class,
                () -> AsetFactory.buat(JenisAset.LAPTOP, "L-01", "Laptop", "HanyaSatuAtribut"));
    }

    @Test
    void factory_menolakKapasitasBukanAngkaDanRisikoTidakValid() {
        assertThrows(IllegalArgumentException.class,
                () -> AsetFactory.buat(JenisAset.RUANG, "R-01", "Aula", "bukan-angka"));
        assertThrows(IllegalArgumentException.class,
                () -> AsetFactory.buat(JenisAset.ALAT_LAB, "A-01", "Osiloskop", "Lab Fisika", "EKSTREM"));
    }

    @Test
    void layananDenda_menolakStrategiNull() {
        assertThrows(IllegalArgumentException.class, () -> new LayananDenda(null));
    }

    @Test
    void layananDenda_beralihStrategiFlatDanProgresif() {
        Aset ruang = TestSupport.ruang("R-10");
        LayananDenda layananFlat = new LayananDenda(new DendaFlat());
        LayananDenda layananProgresif = new LayananDenda(new DendaProgresif());

        long dendaFlat10Hari = layananFlat.hitung(ruang, 10);
        long dendaProgresif10Hari = layananProgresif.hitung(ruang, 10);

        // Sesuai asumsi A-02: hari 7-13 memakai 1.2x tarif flat
        assertEquals((long) (dendaFlat10Hari * 1.2), dendaProgresif10Hari);
    }

    @Test
    void dendaProgresif_hariKe30DuaKaliLipatFlat_sesuaiAsumsiA02() {
        Aset ruang = TestSupport.ruang("R-20");
        long flat30 = new LayananDenda(new DendaFlat()).hitung(ruang, 30);
        long progresif30 = new LayananDenda(new DendaProgresif()).hitung(ruang, 30);

        // Sesuai asumsi A-02: hari ke-30 ke atas memakai 2.0x tarif flat
        assertEquals(flat30 * 2, progresif30);
    }
}
