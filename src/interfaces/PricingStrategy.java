package interfaces;

public interface PricingStrategy {
    long hitungHargaDeal(long hargaDasar, int qty);

    String getNamaTier();

    double getPersentaseDiskon();
}
