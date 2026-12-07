package model;

public class ProdukAksesorisCustom extends StudioItem {
    private double ketebalanMm;
    private String jenisPengait;

    public ProdukAksesorisCustom(String kodeSku, String namaProduk, String kategori, String varian,
                                 long hargaSatuan, int stokBahan, double ketebalanMm,
                                 String jenisPengait) {
        super(kodeSku, namaProduk, kategori, varian, hargaSatuan, stokBahan);
        if (!Double.isFinite(ketebalanMm) || ketebalanMm <= 0) {
            throw new IllegalArgumentException("Ketebalan harus lebih dari nol.");
        }
        this.ketebalanMm = ketebalanMm;
        this.jenisPengait = teksWajib(jenisPengait, "Jenis pengait");
    }

    @Override
    public int hitungEstimasiHariProduksi(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Jumlah produksi harus lebih dari nol.");
        }
        return Math.max(2, 1 + (qty - 1) / 50);
    }

    @Override
    public String getInfoSpesifik() {
        return "Ketebalan: " + ketebalanMm + " mm, pengait: " + jenisPengait;
    }

    public double getKetebalanMm() {
        return ketebalanMm;
    }

    public void setKetebalanMm(double ketebalanMm) {
        if (!Double.isFinite(ketebalanMm) || ketebalanMm <= 0) {
            throw new IllegalArgumentException("Ketebalan harus lebih dari nol.");
        }
        this.ketebalanMm = ketebalanMm;
    }

    public String getJenisPengait() {
        return jenisPengait;
    }

    public void setJenisPengait(String jenisPengait) {
        this.jenisPengait = teksWajib(jenisPengait, "Jenis pengait");
    }
}
