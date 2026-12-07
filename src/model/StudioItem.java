package model;

public abstract class StudioItem {
    private String kodeSku;
    private String namaProduk;
    private String kategori;
    private String varian;
    private long hargaSatuan;
    private int stokBahan;

    protected StudioItem(String kodeSku, String namaProduk, String kategori, String varian,
                         long hargaSatuan, int stokBahan) {
        this.kodeSku = teksWajib(kodeSku, "SKU");
        this.namaProduk = teksWajib(namaProduk, "Nama produk");
        this.kategori = teksWajib(kategori, "Kategori");
        this.varian = teksWajib(varian, "Varian");
        validasiHarga(hargaSatuan);
        if (stokBahan < 0) {
            throw new IllegalArgumentException("Stok bahan tidak boleh negatif.");
        }
        this.hargaSatuan = hargaSatuan;
        this.stokBahan = stokBahan;
    }

    public abstract int hitungEstimasiHariProduksi(int qty);

    public abstract String getInfoSpesifik();

    public void kurangiStok(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Jumlah pengurangan stok harus lebih dari nol.");
        }
        if (qty > stokBahan) {
            throw new IllegalArgumentException("Stok bahan " + namaProduk + " tidak mencukupi.");
        }
        stokBahan -= qty;
    }

    public void tambahStok(int qty) {
        if (qty <= 0 || qty > Integer.MAX_VALUE - stokBahan) {
            throw new IllegalArgumentException("Jumlah restock tidak valid.");
        }
        stokBahan += qty;
    }

    public String getKodeSku() {
        return kodeSku;
    }

    public void setKodeSku(String kodeSku) {
        this.kodeSku = teksWajib(kodeSku, "SKU");
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public void setNamaProduk(String namaProduk) {
        this.namaProduk = teksWajib(namaProduk, "Nama produk");
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = teksWajib(kategori, "Kategori");
    }

    public String getVarian() {
        return varian;
    }

    public void setVarian(String varian) {
        this.varian = teksWajib(varian, "Varian");
    }

    public long getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(long hargaSatuan) {
        validasiHarga(hargaSatuan);
        this.hargaSatuan = hargaSatuan;
    }

    private static void validasiHarga(long hargaSatuan) {
        if (hargaSatuan < 0) {
            throw new IllegalArgumentException("Harga harus berupa angka nol atau lebih.");
        }
    }

    public int getStokBahan() {
        return stokBahan;
    }

    public void setStokBahan(int stokBahan) {
        if (stokBahan < 0) {
            throw new IllegalArgumentException("Stok bahan tidak boleh negatif.");
        }
        this.stokBahan = stokBahan;
    }

    protected static String teksWajib(String nilai, String namaField) {
        if (nilai == null || nilai.isBlank()) {
            throw new IllegalArgumentException(namaField + " wajib diisi.");
        }
        return nilai.trim();
    }
}
