package model;

import interfaces.PricingStrategy;
import strategy.KomunitasPricing;
import strategy.RegulerPricing;

public class Customer {
    private int idCustomer;
    private String nama;
    private String kontak;
    private String instansiKomunitas;
    private String tier;
    private PricingStrategy pricingStrategy;

    public Customer(int idCustomer, String nama, String kontak, String tier) {
        this(idCustomer, nama, kontak, "Umum", tier);
    }

    public Customer(int idCustomer, String nama, String kontak,
                    String instansiKomunitas, String tier) {
        if (idCustomer <= 0) {
            throw new IllegalArgumentException("ID pelanggan harus lebih dari nol.");
        }
        this.idCustomer = idCustomer;
        this.nama = teksWajib(nama, "Nama pelanggan");
        this.kontak = teksWajib(kontak, "Kontak pelanggan");
        this.instansiKomunitas = teksWajib(instansiKomunitas, "Instansi/komunitas");
        this.pricingStrategy = strategiUntukTier(tier);
        this.tier = pricingStrategy.getNamaTier();
    }

    public int getIdCustomer() {
        return idCustomer;
    }

    public void setIdCustomer(int idCustomer) {
        if (idCustomer <= 0) {
            throw new IllegalArgumentException("ID pelanggan harus lebih dari nol.");
        }
        this.idCustomer = idCustomer;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = teksWajib(nama, "Nama pelanggan");
    }

    public String getKontak() {
        return kontak;
    }

    public void setKontak(String kontak) {
        this.kontak = teksWajib(kontak, "Kontak pelanggan");
    }

    public String getInstansiKomunitas() {
        return instansiKomunitas;
    }

    public void setInstansiKomunitas(String instansiKomunitas) {
        this.instansiKomunitas = teksWajib(instansiKomunitas, "Instansi/komunitas");
    }

    public String getTier() {
        return tier;
    }

    public void setTier(String tier) {
        PricingStrategy strategi = strategiUntukTier(tier);
        this.tier = strategi.getNamaTier();
        this.pricingStrategy = strategi;
    }

    private static PricingStrategy strategiUntukTier(String tier) {
        if (tier == null) {
            throw new IllegalArgumentException("Tier harus reguler atau komunitas.");
        }
        String tierNormal = tier.trim().toLowerCase(java.util.Locale.ROOT);
        if ("reguler".equals(tierNormal)) {
            return new RegulerPricing();
        }
        if ("komunitas".equals(tierNormal)) {
            return new KomunitasPricing();
        }
        throw new IllegalArgumentException("Tier harus reguler atau komunitas.");
    }

    public PricingStrategy getPricingStrategy() {
        return pricingStrategy;
    }

    public String getKodeCustomer() {
        return String.format(java.util.Locale.ROOT, "CUST-%03d", idCustomer);
    }

    private static String teksWajib(String nilai, String namaField) {
        if (nilai == null || nilai.isBlank()) {
            throw new IllegalArgumentException(namaField + " wajib diisi.");
        }
        return nilai.trim();
    }
}
