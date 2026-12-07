package model;

import interfaces.Trackable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Order implements Trackable {
    private static final String MENUNGGU_DP = "MENUNGGU_DP";
    private static final String DIPROSES = "DIPROSES";
    private static final String SIAP_DIAMBIL = "SIAP_DIAMBIL";
    private static final String SELESAI = "SELESAI";
    private static final String DIBATALKAN = "DIBATALKAN";

    private final String kodeOrder;
    private final Customer customer;
    private final List<OrderItem> items;
    private final LocalDate tanggalOrder;
    private String status;

    public Order(String kodeOrder, Customer customer, List<OrderItem> items) {
        if (kodeOrder == null || kodeOrder.isBlank()) {
            throw new IllegalArgumentException("Kode order wajib diisi.");
        }
        if (customer == null) {
            throw new IllegalArgumentException("Pelanggan wajib dipilih.");
        }
        if (items == null || items.isEmpty() || items.contains(null)) {
            throw new IllegalArgumentException("Order harus memiliki item yang valid.");
        }
        this.kodeOrder = kodeOrder.trim();
        this.customer = customer;
        this.items = new ArrayList<>();
        for (OrderItem item : items) {
            this.items.add(salin(item));
        }
        this.tanggalOrder = LocalDate.now();
        this.status = MENUNGGU_DP;
        hitungTotalHarga(this.items);
    }

    public long getTotalHarga() {
        return hitungTotalHarga(items);
    }

    private static long hitungTotalHarga(List<OrderItem> items) {
        long total = 0;
        for (OrderItem item : items) {
            try {
                total = Math.addExact(total, item.getSubtotal());
            } catch (ArithmeticException ex) {
                throw new IllegalArgumentException("Total order melebihi batas nilai Rupiah.", ex);
            }
        }
        return total;
    }

    public boolean bisaTransisiKe(String statusBaru) {
        if (MENUNGGU_DP.equals(status)) {
            return DIPROSES.equals(statusBaru) || DIBATALKAN.equals(statusBaru);
        }
        if (DIPROSES.equals(status)) {
            return SIAP_DIAMBIL.equals(statusBaru);
        }
        return SIAP_DIAMBIL.equals(status) && SELESAI.equals(statusBaru);
    }

    @Override
    public void updateStatus(String statusBaru) {
        if (DIBATALKAN.equals(statusBaru)) {
            throw new IllegalArgumentException(
                    "Pembatalan harus dilakukan melalui alur yang mengembalikan stok.");
        }
        if (!bisaTransisiKe(statusBaru)) {
            throw new IllegalArgumentException("Perubahan status order tidak diizinkan.");
        }
        status = statusBaru;
    }

    public void batalkanDenganRestock() {
        if (!bisaTransisiKe(DIBATALKAN)) {
            throw new IllegalArgumentException("Perubahan status order tidak diizinkan.");
        }
        Map<StudioItem, Integer> jumlahPerProduk = new LinkedHashMap<>();
        for (OrderItem item : items) {
            try {
                jumlahPerProduk.merge(item.getItem(), item.getQty(), Math::addExact);
            } catch (ArithmeticException ex) {
                throw new IllegalArgumentException("Jumlah restock melebihi batas.", ex);
            }
        }
        for (Map.Entry<StudioItem, Integer> entry : jumlahPerProduk.entrySet()) {
            int stok = entry.getKey().getStokBahan();
            if (entry.getValue() > Integer.MAX_VALUE - stok) {
                throw new IllegalArgumentException(
                        "Stok tidak dapat dikembalikan karena batas maksimum.");
            }
        }
        for (Map.Entry<StudioItem, Integer> entry : jumlahPerProduk.entrySet()) {
            entry.getKey().tambahStok(entry.getValue());
        }
        status = DIBATALKAN;
    }

    @Override
    public String getStatusSaatIni() {
        return status;
    }

    public String getKodeOrder() {
        return kodeOrder;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<OrderItem> getItems() {
        List<OrderItem> salinan = new ArrayList<>();
        for (OrderItem item : items) {
            salinan.add(salin(item));
        }

        return Collections.unmodifiableList(salinan);
    }

    public LocalDate getTanggalOrder() {
        return tanggalOrder;
    }

    private static OrderItem salin(OrderItem item) {
        return new OrderItem(item.getItem(), item.getQty(), item.getHargaDeal(),
                item.getCatatanDesain());
    }
}
