public class Pelanggan {
    private final String idPelanggan;
    private final String namaPelanggan;
    private final String saldoPoin;

    public Pelanggan(String idPelanggan, String namaPelanggan, String saldoPoin) {
        this.idPelanggan = idPelanggan;
        this.namaPelanggan = namaPelanggan;
        this.saldoPoin = saldoPoin;
    }

    public String getIdPelanggan() {
        return idPelanggan;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public String getSaldoPoin() {
        return saldoPoin;
    }
}