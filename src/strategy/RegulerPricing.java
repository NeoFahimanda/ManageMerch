package strategy;

import interfaces.PricingStrategy;

public class RegulerPricing implements PricingStrategy {
    @Override
    public long hitungHargaDeal(long hargaDasar, int qty) {
        validasiHargaDanQty(hargaDasar, qty);
        return hargaDasar;
    }

    @Override
    public String getNamaTier() {
        return "reguler";
    }

    @Override
    public double getPersentaseDiskon() {
        return 0;
    }

    static void validasiHargaDanQty(long hargaDasar, int qty) {
        if (hargaDasar < 0 || qty <= 0) {
            throw new IllegalArgumentException("Harga harus valid dan jumlah harus lebih dari nol.");
        }
    }
}
