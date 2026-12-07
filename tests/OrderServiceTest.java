package tests;

import java.util.LinkedHashMap;
import java.util.Map;
import model.Customer;
import model.Order;
import model.ProdukCetakSatuan;
import service.CatalogService;
import service.CustomerService;
import service.OrderService;

public class OrderServiceTest {
    public static void main(String[] args) {
        CatalogService catalog = new CatalogService();
        ProdukCetakSatuan pin = new ProdukCetakSatuan(
                "PIN-58", "Pin 58mm", "Pin", "Matte", 10000, 10, "Matte", "Art Paper");
        ProdukCetakSatuan photocard = new ProdukCetakSatuan(
                "PC-01", "Photocard", "Cetak", "Holo", 7000, 8, "Hologram", "Art Paper");
        catalog.tambahProduk(pin);
        catalog.tambahProduk(photocard);
        CustomerService customers = new CustomerService();
        Customer communityCustomer = customers.tambahCustomer(
                "Komunitas", "Umum", "kontak", "komunitas");
        Customer regularCustomer = customers.tambahCustomer(
                "Reguler", "Umum", "kontak", "reguler");
        OrderService orders = new OrderService(catalog, customers);
        assert communityCustomer.getPricingStrategy().hitungHargaDeal(10005, 1) == 9005;

        Map<String, Integer> qty = new LinkedHashMap<>();
        qty.put("PIN-58", 2);
        qty.put("PC-01", 3);
        Order komunitas = orders.buatOrder(communityCustomer, qty, Map.of());
        assert komunitas.getTotalHarga() == 36900;
        assert pin.getStokBahan() == 8;
        assert photocard.getStokBahan() == 5;
        assert pin.hitungEstimasiHariProduksi(Integer.MAX_VALUE) == 10737419;
        komunitas.getItems().get(0).setQty(99);
        assert komunitas.getTotalHarga() == 36900;

        expectFailure(() -> komunitas.updateStatus("SELESAI"));
        expectFailure(() -> komunitas.updateStatus("DIBATALKAN"));
        assert pin.getStokBahan() == 8;
        orders.updateStatus(komunitas.getKodeOrder(), "DIBATALKAN");
        assert pin.getStokBahan() == 10;
        assert photocard.getStokBahan() == 8;
        assert orders.hitungTotalOmzet() == 0;
        expectFailure(() -> orders.updateStatus(komunitas.getKodeOrder(), "DIBATALKAN"));

        Map<String, Integer> terlaluBanyak = Map.of("PIN-58", 11);
        expectFailure(() -> orders.buatOrder(
                new Customer(99, "Tidak Terdaftar", "kontak", "reguler"),
                Map.of("PIN-58", 1), Map.of()));
        expectFailure(() -> orders.buatOrder(
                new Customer(communityCustomer.getIdCustomer(), "Salinan", "kontak", "reguler"),
                Map.of("PIN-58", 1), Map.of()));
        expectFailure(() -> orders.buatOrder(regularCustomer, terlaluBanyak, Map.of()));
        expectFailure(() -> orders.buatOrder(
                regularCustomer,
                Map.of("PIN-58", 6, "pin-58", 6), Map.of()));
        assert pin.getStokBahan() == 10;
        assert orders.getOrders().size() == 1;
        expectUnsupportedOperation(() -> orders.getOrders().clear());
        assert orders.getOrders().size() == 1;

        Order reguler = orders.buatOrder(
                regularCustomer,
                Map.of("PIN-58", 1), Map.of());
        assert reguler.getTotalHarga() == 10000;
        orders.updateStatus(reguler.getKodeOrder(), "DIPROSES");
        expectFailure(() -> orders.updateStatus(reguler.getKodeOrder(), "DIBATALKAN"));
        assert pin.getStokBahan() == 9;
        assert orders.hitungTotalOmzet() == 10000;
        System.out.println("OrderService checks passed.");
    }

    private static void expectFailure(Runnable action) {
        boolean failed = false;
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            failed = true;
        }
        assert failed : "Expected IllegalArgumentException";
    }

    private static void expectUnsupportedOperation(Runnable action) {
        boolean failed = false;
        try {
            action.run();
        } catch (UnsupportedOperationException expected) {
            failed = true;
        }
        assert failed : "Expected UnsupportedOperationException";
    }
}
