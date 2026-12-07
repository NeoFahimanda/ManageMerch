package strategy;

import interfaces.PricingStrategy;

public class KomunitasPricing implements PricingStrategy {
    @Override
    public long hitungHargaDeal(long hargaDasar, int qty) {
        RegulerPricing.validasiHargaDanQty(hargaDasar, qty);
        return (hargaDasar / 10) * 9 + Math.round((hargaDasar % 10) * 0.9);
    }

    @Override
    public String getNamaTier() {
        return "komunitas";
    }

    @Override
    public double getPersentaseDiskon() {
        return 10;
    }
}
