package service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Customer;
import model.Order;
import model.OrderItem;
import model.StudioItem;

public class OrderService {
    private final CatalogService catalogService;
    private final CustomerService customerService;
    private final List<Order> orders = new ArrayList<>();

    public OrderService(CatalogService catalogService, CustomerService customerService) {
        if (catalogService == null || customerService == null) {
            throw new IllegalArgumentException("CatalogService dan CustomerService wajib tersedia.");
        }
        this.catalogService = catalogService;
        this.customerService = customerService;
    }

    public Order buatOrder(Customer customer, Map<String, Integer> qtyPerSku,
                           Map<String, String> catatanPerSku) {
        if (customer == null || qtyPerSku == null || qtyPerSku.isEmpty()) {
            throw new IllegalArgumentException("Pelanggan dan minimal satu item wajib dipilih.");
        }
        if (customerService.cariCustomer(customer.getKodeCustomer()) != customer) {
            throw new IllegalArgumentException("Pelanggan harus terdaftar pada CustomerService.");
        }

        Map<StudioItem, Integer> produkDanQty = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : qtyPerSku.entrySet()) {
            StudioItem item = catalogService.cariSku(entry.getKey());
            Integer qty = entry.getValue();
            if (item == null) {
                throw new IllegalArgumentException("SKU tidak ditemukan: " + entry.getKey());
            }
            if (qty == null || qty <= 0) {
                throw new IllegalArgumentException("Jumlah order harus lebih dari nol.");
            }
            try {
                produkDanQty.merge(item, qty, Math::addExact);
            } catch (ArithmeticException ex) {
                throw new IllegalArgumentException("Jumlah order melebihi batas.", ex);
            }
        }
        for (Map.Entry<StudioItem, Integer> entry : produkDanQty.entrySet()) {
            StudioItem item = entry.getKey();
            if (entry.getValue() > item.getStokBahan()) {
                throw new IllegalArgumentException("Stok bahan " + item.getNamaProduk()
                        + " tidak mencukupi (tersedia: " + item.getStokBahan() + ").");
            }
        }

        List<OrderItem> items = new ArrayList<>();
        for (Map.Entry<StudioItem, Integer> entry : produkDanQty.entrySet()) {
            StudioItem item = entry.getKey();
            int qty = entry.getValue();
            long hargaDeal = customer.getPricingStrategy()
                    .hitungHargaDeal(item.getHargaSatuan(), qty);
            String catatan = catatanPerSku == null ? null : catatanPerSku.get(item.getKodeSku());
            items.add(new OrderItem(item, qty, hargaDeal, catatan));
        }

        Order order = new Order(String.format("KYT-%04d", orders.size() + 1), customer, items);
        try {
            Math.addExact(hitungTotalOmzet(), order.getTotalHarga());
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Omzet melebihi batas nilai Rupiah.", ex);
        }
        for (Map.Entry<StudioItem, Integer> entry : produkDanQty.entrySet()) {
            entry.getKey().kurangiStok(entry.getValue());
        }
        orders.add(order);
        return order;
    }

    public void updateStatus(String kodeOrder, String statusBaru) {
        Order order = cariOrder(kodeOrder);
        if (order == null) {
            throw new IllegalArgumentException("Order tidak ditemukan: " + kodeOrder);
        }
        if (!order.bisaTransisiKe(statusBaru)) {
            throw new IllegalArgumentException("Perubahan status order tidak diizinkan.");
        }
        if ("DIBATALKAN".equals(statusBaru)) {
            order.batalkanDenganRestock();
            return;
        }
        order.updateStatus(statusBaru);
    }

    public Order cariOrder(String kodeOrder) {
        if (kodeOrder == null || kodeOrder.isBlank()) {
            return null;
        }
        return orders.stream()
                .filter(order -> order.getKodeOrder().equalsIgnoreCase(kodeOrder.trim()))
                .findFirst()
                .orElse(null);
    }

    public List<Order> getOrders() {
        return List.copyOf(orders);
    }

    public long hitungTotalOmzet() {
        long total = 0;
        for (Order order : orders) {
            if (!"DIBATALKAN".equals(order.getStatusSaatIni())) {
                try {
                    total = Math.addExact(total, order.getTotalHarga());
                } catch (ArithmeticException ex) {
                    throw new IllegalArgumentException("Omzet melebihi batas nilai Rupiah.", ex);
                }
            }
        }
        return total;
    }
}
