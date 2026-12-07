package tests;

import model.Customer;
import model.Order;
import model.ProdukCetakSatuan;
import model.ProdukAksesorisCustom;
import service.CatalogService;
import service.CustomerService;
import service.OrderService;
import java.util.Map;

public class CrudServiceTest {
    public static void main(String[] args) {
        CatalogService catalog = new CatalogService();
        ProdukCetakSatuan pin = new ProdukCetakSatuan(
                "PIN-58", "Pin", "Pin", "Matte", 10000, 10, "Matte", "Art Paper");
        ProdukAksesorisCustom gantungan = new ProdukAksesorisCustom(
                "KEY-01", "Gantungan", "Aksesori", "Akrilik", 20000, 5, 3, "Ring");
        catalog.tambahProduk(pin);
        catalog.tambahProduk(gantungan);
        expectFailure(() -> catalog.tambahProduk(new ProdukCetakSatuan(
                "pin-58", "Pin Duplikat", "Pin", "Matte", 10000, 10, "Matte", "Art Paper")));

        catalog.perbaruiProduk("1", null, null, null, null, null, null);
        assert "Pin".equals(pin.getNamaProduk());
        assert "Matte".equals(pin.getJenisLaminasi());
        catalog.perbaruiProduk("pin-58", "Pin Baru", "Glossy", 12000L, 20,
                "Glossy", "Vinyl");
        assert "Pin Baru".equals(pin.getNamaProduk());
        assert "Glossy".equals(pin.getVarian());
        assert pin.getHargaSatuan() == 12000;
        assert pin.getStokBahan() == 20;
        assert "Glossy".equals(pin.getJenisLaminasi());
        assert "Vinyl".equals(pin.getBahanKertas());

        CustomerService customers = new CustomerService();
        Customer komunitas = customers.tambahCustomer(
                "Komunitas", "PENS", "0812", "komunitas");
        Customer reguler = customers.tambahCustomer(
                "Rani", "Umum", "0813", "reguler");
        assert "CUST-001".equals(komunitas.getKodeCustomer());
        assert "CUST-002".equals(reguler.getKodeCustomer());
        customers.perbaruiCustomer("CUST-001", null, "E2C", "Reguler");
        assert "E2C".equals(komunitas.getInstansiKomunitas());
        assert "reguler".equals(komunitas.getTier());
        assert komunitas.getPricingStrategy().getPersentaseDiskon() == 0;
        customers.perbaruiCustomer("1", "Komunitas", null, "komunitas");
        assert komunitas.getPricingStrategy().getPersentaseDiskon() == 10;

        OrderService orders = new OrderService(catalog, customers);
        Order order = orders.buatOrder(
                komunitas, Map.of("PIN-58", 1), Map.of());
        expectFailure(() -> catalog.hapusProduk("PIN-58", orders.getOrders()));
        expectFailure(() -> customers.hapusCustomer("CUST-001", orders.getOrders()));
        assert orders.cariOrder(order.getKodeOrder()) == order;

        catalog.hapusProduk("2", orders.getOrders());
        assert catalog.getKatalog().size() == 1;
        customers.hapusCustomer("2", orders.getOrders());
        assert customers.getCustomers().size() == 1;

        Customer berikutnya = customers.tambahCustomer(
                "Tari", "Umum", "0814", "reguler");
        assert "CUST-003".equals(berikutnya.getKodeCustomer());
        System.out.println("CRUD service checks passed.");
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
}
