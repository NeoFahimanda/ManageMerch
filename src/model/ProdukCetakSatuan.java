package model;

public class ProdukCetakSatuan extends StudioItem {
    private String jenisLaminasi;
    private String bahanKertas;

    public ProdukCetakSatuan(String kodeSku, String namaProduk, String kategori, String varian,
                             long hargaSatuan, int stokBahan, String jenisLaminasi,
                             String bahanKertas) {
        super(kodeSku, namaProduk, kategori, varian, hargaSatuan, stokBahan);
        this.jenisLaminasi = teksWajib(jenisLaminasi, "Jenis laminasi");
        this.bahanKertas = teksWajib(bahanKertas, "Bahan kertas");
    }

    @Override
    public int hitungEstimasiHariProduksi(int qty) {
        validasiQty(qty);
        return 1 + (qty - 1) / 200;
    }

    @Override
    public String getInfoSpesifik() {
        return "Laminasi: " + jenisLaminasi + ", bahan: " + bahanKertas;
    }

    public String getJenisLaminasi() {
        return jenisLaminasi;
    }

    public void setJenisLaminasi(String jenisLaminasi) {
        this.jenisLaminasi = teksWajib(jenisLaminasi, "Jenis laminasi");
    }

    public String getBahanKertas() {
        return bahanKertas;
    }

    public void setBahanKertas(String bahanKertas) {
        this.bahanKertas = teksWajib(bahanKertas, "Bahan kertas");
    }

    private static void validasiQty(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Jumlah produksi harus lebih dari nol.");
        }
    }
}
