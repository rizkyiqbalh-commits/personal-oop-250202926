package id.ac.upb.asetpinjam.exception;

/** Minggu 9: kuota peminjaman peminjam sudah habis. Pesan harus menyebut id peminjam dan angka kuota. */
public class KuotaHabisException extends AsetPinjamException {

    public KuotaHabisException(String idPeminjam, int kuota) {
        super("Kuota laptop (" + kuota + ") sudah habis untuk peminjam " + idPeminjam);
    }
}
