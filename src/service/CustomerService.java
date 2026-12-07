package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.Customer;
import model.Order;

public class CustomerService {
    private final List<Customer> customers = new ArrayList<>();
    private int nextId = 1;

    public Customer tambahCustomer(String nama, String instansiKomunitas,
                                   String kontak, String tier) {
        Customer customer = new Customer(nextId, nama, kontak, instansiKomunitas, tier);
        customers.add(customer);
        nextId++;
        return customer;
    }

    public Customer cariCustomer(String pilihan) {
        if (pilihan == null || pilihan.isBlank()) {
            return null;
        }
        String nilai = pilihan.trim();
        try {
            int nomor = Integer.parseInt(nilai);
            return nomor >= 1 && nomor <= customers.size() ? customers.get(nomor - 1) : null;
        } catch (NumberFormatException ex) {
            return customers.stream()
                    .filter(customer -> customer.getKodeCustomer().equalsIgnoreCase(nilai))
                    .findFirst()
                    .orElse(null);
        }
    }

    public void perbaruiCustomer(String pilihan, String nama,
                                 String instansiKomunitas, String tier) {
        Customer customer = cariCustomer(pilihan);
        if (customer == null) {
            throw new IllegalArgumentException("Pelanggan tidak ditemukan: " + pilihan);
        }
        if (nama != null && nama.isBlank()
                || instansiKomunitas != null && instansiKomunitas.isBlank()) {
            throw new IllegalArgumentException("Nama dan instansi/komunitas tidak boleh kosong.");
        }
        if (tier != null && !tier.trim().equalsIgnoreCase("reguler")
                && !tier.trim().equalsIgnoreCase("komunitas")) {
            throw new IllegalArgumentException("Tier harus reguler atau komunitas.");
        }
        if (nama != null) {
            customer.setNama(nama);
        }
        if (instansiKomunitas != null) {
            customer.setInstansiKomunitas(instansiKomunitas);
        }
        if (tier != null) {
            customer.setTier(tier);
        }
    }

    public void hapusCustomer(String pilihan, List<Order> riwayatOrder) {
        Customer customer = cariCustomer(pilihan);
        if (customer == null) {
            throw new IllegalArgumentException("Pelanggan tidak ditemukan: " + pilihan);
        }
        if (riwayatOrder == null) {
            throw new IllegalArgumentException("Riwayat order wajib tersedia untuk validasi.");
        }
        boolean memilikiOrder = riwayatOrder.stream()
                .anyMatch(order -> order.getCustomer().getIdCustomer()
                        == customer.getIdCustomer());
        if (memilikiOrder) {
            throw new IllegalArgumentException(
                    "Pelanggan yang memiliki riwayat order tidak dapat dihapus.");
        }
        customers.remove(customer);
    }

    public List<Customer> getCustomers() {
        return Collections.unmodifiableList(customers);
    }

    public void tampilkanCustomers() {
        if (customers.isEmpty()) {
            System.out.println("Belum ada data pelanggan.");
            return;
        }
        System.out.printf("%-4s %-12s %-28s %-24s %-12s %10s %s%n",
                "No.", "ID", "Nama", "Instansi/komunitas", "Tier", "Diskon", "Kontak");
        for (int i = 0; i < customers.size(); i++) {
            Customer customer = customers.get(i);
            System.out.printf("%-4d %-12s %-28s %-24s %-12s %9.0f%% %s%n",
                    i + 1, customer.getKodeCustomer(), customer.getNama(),
                    customer.getInstansiKomunitas(), customer.getTier(),
                    customer.getPricingStrategy().getPersentaseDiskon(),
                    customer.getKontak());
        }
    }
}
