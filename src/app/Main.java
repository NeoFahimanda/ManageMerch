package app;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import model.Customer;
import model.Order;
import model.ProdukAksesorisCustom;
import model.ProdukCetakSatuan;
import model.StudioItem;
import service.CatalogService;
import service.CustomerService;
import service.OrderService;

public class Main {
    private static final Scanner INPUT = new Scanner(System.in);
    private static final CatalogService KATALOG = new CatalogService();
    private static final CustomerService CUSTOMER_SERVICE = new CustomerService();
    private static final OrderService ORDER_SERVICE = new OrderService(KATALOG, CUSTOMER_SERVICE);

    public static void main(String[] args) {
        isiDataAwal();
        boolean berjalan = true;
        while (berjalan) {
            clearScreen();
            tampilkanMenu();
            switch (bacaBilangan("Pilihan: ")) {
                case 1 -> menuProduk();
                case 2 -> menuPelanggan();
                case 3 -> buatOrder();
                case 4 -> updateStatusProduksi();
                case 5 -> laporanOmzet();
                case 0 -> berjalan = false;
                default -> {
                    System.out.println("Pilihan tidak tersedia.");
                    pause(INPUT);
                }
            }
        }
        System.out.println("Sesi selesai.");
    }

    private static void isiDataAwal() {
        KATALOG.tambahProduk(new ProdukCetakSatuan(
                "KYT-PIN-58-MAT", "Pin Peniti 58mm Matte", "Button Pin 58mm",
                "Matte", 10000, 500, "Matte", "Art Paper"));
        KATALOG.tambahProduk(new ProdukCetakSatuan(
                "KYT-STK-DCA6", "Stiker Vinyl Die-Cut A6", "Vinyl Sticker",
                "Die-Cut A6", 8000, 300, "Glossy", "Vinyl"));
        KATALOG.tambahProduk(new ProdukAksesorisCustom(
                "KYT-KEY-2S", "Gantungan Kunci Akrilik 2 Sisi", "Acrylic Keychain",
                "Akrilik 2 sisi", 25000, 150, 3, "Ring"));
        KATALOG.tambahProduk(new ProdukCetakSatuan(
                "KYT-PC-HOLO", "Photocard Laminasi Hologram", "Photocard Art Paper",
                "Art Paper Hologram", 7000, 500, "Hologram", "Art Paper"));
        KATALOG.tambahProduk(new ProdukAksesorisCustom(
                "KYT-LAN-STD", "Lanyard Custom", "Lanyard", "Lebar 2 cm",
                15000, 200, 1, "Hook"));

        CUSTOMER_SERVICE.tambahCustomer(
                "EEPIS English Community", "E2C", "081200000101", "komunitas");
        CUSTOMER_SERVICE.tambahCustomer(
                "Janaka PENS", "Janaka PENS", "081200000102", "komunitas");
        CUSTOMER_SERVICE.tambahCustomer(
                "Nadia Putri", "Umum", "081200000201", "reguler");
        CUSTOMER_SERVICE.tambahCustomer(
                "Raka Pratama", "Umum", "081200000202", "reguler");
    }

    private static void tampilkanMenu() {
        System.out.println("=== ManageMerch ===");
        System.out.println("1. Kelola data produk (CRUD & restock)");
        System.out.println("2. Kelola data pelanggan (CRUD)");
        System.out.println("3. Buat order baru");
        System.out.println("4. Update status produksi");
        System.out.println("5. Laporan omzet");
        System.out.println("0. Keluar");
    }

    private static void menuProduk() {
        clearScreen();
        KATALOG.tampilkanKatalog();
        System.out.println("\n1. Tampilkan produk");
        System.out.println("2. Tambah produk");
        System.out.println("3. Ubah produk");
        System.out.println("4. Hapus produk");
        System.out.println("5. Restock bahan");
        System.out.println("0. Kembali");
        switch (bacaBilangan("Pilihan: ")) {
            case 1 -> lihatProduk();
            case 2 -> tambahProduk();
            case 3 -> ubahProduk();
            case 4 -> hapusProduk();
            case 5 -> restockProduk();
            case 0 -> {
            }
            default -> hasilDanJeda("Pilihan tidak tersedia.");
        }
    }

    private static void lihatProduk() {
        clearScreen();
        KATALOG.tampilkanKatalog();
        pause(INPUT);
    }

    private static void tambahProduk() {
        clearScreen();
        System.out.println("=== Tambah Produk ===");
        System.out.println("1. Produk cetak");
        System.out.println("2. Aksesori custom");
        System.out.println("0. Batal");
        try {
            int tipe = bacaBilangan("Jenis produk: ");
            if (tipe == 0) {
                return;
            }
            String sku = bacaTeks("SKU: ");
            String nama = bacaTeks("Nama produk: ");
            String kategori = bacaTeks("Kategori: ");
            String varian = bacaTeks("Varian: ");
            long harga = bacaBilanganRupiah("Harga satuan: ");
            int stok = bacaBilangan("Stok bahan: ");
            StudioItem item;
            if (tipe == 1) {
                item = new ProdukCetakSatuan(sku, nama, kategori, varian, harga, stok,
                        bacaTeks("Jenis laminasi: "), bacaTeks("Bahan kertas: "));
            } else if (tipe == 2) {
                double ketebalan = bacaBilanganDesimal("Ketebalan (mm): ");
                item = new ProdukAksesorisCustom(sku, nama, kategori, varian, harga, stok,
                        ketebalan, bacaTeks("Jenis pengait: "));
            } else {
                hasilDanJeda("Jenis produk tidak tersedia.");
                return;
            }
            KATALOG.tambahProduk(item);
            hasilDanJeda("Produk berhasil ditambahkan.");
        } catch (IllegalArgumentException ex) {
            hasilDanJeda("Gagal: " + ex.getMessage());
        }
    }

    private static void ubahProduk() {
        clearScreen();
        KATALOG.tampilkanKatalog();
        try {
            String pilihan = bacaTeks("Nomor produk/SKU: ");
            StudioItem item = KATALOG.cariProduk(pilihan);
            if (item == null) {
                throw new IllegalArgumentException("Produk tidak ditemukan.");
            }
            System.out.println("Kosongkan input untuk mempertahankan nilai saat ini.");
            String nama = teksOpsional(bacaTeksApaSaja(
                    "Nama [" + item.getNamaProduk() + "]: "));
            String varian = teksOpsional(bacaTeksApaSaja(
                    "Varian [" + item.getVarian() + "]: "));
            Long harga = bacaOpsionalRupiah(
                    "Harga [" + item.getHargaSatuan() + "]: ");
            Integer stok = bacaOpsionalBilangan(
                    "Stok [" + item.getStokBahan() + "]: ");
            String detailSatu = null;
            String detailDua = null;
            if (item instanceof ProdukCetakSatuan cetak) {
                detailSatu = teksOpsional(bacaTeksApaSaja(
                        "Jenis laminasi [" + cetak.getJenisLaminasi() + "]: "));
                detailDua = teksOpsional(bacaTeksApaSaja(
                        "Bahan kertas [" + cetak.getBahanKertas() + "]: "));
            } else if (item instanceof ProdukAksesorisCustom aksesoris) {
                detailSatu = teksOpsional(bacaTeksApaSaja(
                        "Ketebalan mm [" + aksesoris.getKetebalanMm() + "]: "));
                detailDua = teksOpsional(bacaTeksApaSaja(
                        "Jenis pengait [" + aksesoris.getJenisPengait() + "]: "));
            }
            KATALOG.perbaruiProduk(
                    pilihan, nama, varian, harga, stok, detailSatu, detailDua);
            hasilDanJeda("Produk berhasil diperbarui.");
        } catch (IllegalArgumentException ex) {
            hasilDanJeda("Gagal: " + ex.getMessage());
        }
    }

    private static void hapusProduk() {
        clearScreen();
        KATALOG.tampilkanKatalog();
        try {
            String pilihan = bacaTeks("Nomor produk/SKU yang akan dihapus: ");
            KATALOG.hapusProduk(pilihan, ORDER_SERVICE.getOrders());
            hasilDanJeda("Produk berhasil dihapus.");
        } catch (IllegalArgumentException ex) {
            hasilDanJeda("Gagal: " + ex.getMessage());
        }
    }

    private static void restockProduk() {
        clearScreen();
        KATALOG.tampilkanKatalog();
        try {
            String pilihan = bacaTeks("Nomor produk/SKU: ");
            StudioItem item = KATALOG.cariProduk(pilihan);
            if (item == null) {
                throw new IllegalArgumentException("Produk tidak ditemukan.");
            }
            KATALOG.restock(item.getKodeSku(), bacaBilangan("Jumlah restock: "));
            hasilDanJeda("Restock berhasil. Stok sekarang: " + item.getStokBahan() + ".");
        } catch (IllegalArgumentException ex) {
            hasilDanJeda("Gagal: " + ex.getMessage());
        }
    }

    private static void menuPelanggan() {
        clearScreen();
        CUSTOMER_SERVICE.tampilkanCustomers();
        System.out.println("\n1. Tampilkan pelanggan");
        System.out.println("2. Tambah pelanggan");
        System.out.println("3. Ubah pelanggan");
        System.out.println("4. Hapus pelanggan");
        System.out.println("0. Kembali");
        switch (bacaBilangan("Pilihan: ")) {
            case 1 -> lihatPelanggan();
            case 2 -> tambahPelanggan();
            case 3 -> ubahPelanggan();
            case 4 -> hapusPelanggan();
            case 0 -> {
            }
            default -> hasilDanJeda("Pilihan tidak tersedia.");
        }
    }

    private static void lihatPelanggan() {
        clearScreen();
        CUSTOMER_SERVICE.tampilkanCustomers();
        pause(INPUT);
    }

    private static void tambahPelanggan() {
        clearScreen();
        System.out.println("=== Tambah Pelanggan ===");
        try {
            Customer customer = tambahPelangganDariInput();
            hasilDanJeda("Pelanggan " + customer.getKodeCustomer() + " berhasil ditambahkan.");
        } catch (IllegalArgumentException ex) {
            hasilDanJeda("Gagal: " + ex.getMessage());
        }
    }

    private static void ubahPelanggan() {
        clearScreen();
        CUSTOMER_SERVICE.tampilkanCustomers();
        try {
            String pilihan = bacaTeks("Nomor pelanggan/ID: ");
            Customer customer = CUSTOMER_SERVICE.cariCustomer(pilihan);
            if (customer == null) {
                throw new IllegalArgumentException("Pelanggan tidak ditemukan.");
            }
            System.out.println("Kosongkan input untuk mempertahankan nilai saat ini.");
            String nama = teksOpsional(bacaTeksApaSaja(
                    "Nama [" + customer.getNama() + "]: "));
            String instansi = teksOpsional(bacaTeksApaSaja(
                    "Instansi/komunitas [" + customer.getInstansiKomunitas() + "]: "));
            String tier = teksOpsional(bacaTeksApaSaja(
                    "Tier (reguler/komunitas) [" + customer.getTier() + "]: "));
            CUSTOMER_SERVICE.perbaruiCustomer(pilihan, nama, instansi, tier);
            hasilDanJeda("Data pelanggan berhasil diperbarui.");
        } catch (IllegalArgumentException ex) {
            hasilDanJeda("Gagal: " + ex.getMessage());
        }
    }

    private static void hapusPelanggan() {
        clearScreen();
        CUSTOMER_SERVICE.tampilkanCustomers();
        try {
            String pilihan = bacaTeks("Nomor pelanggan/ID yang akan dihapus: ");
            CUSTOMER_SERVICE.hapusCustomer(pilihan, ORDER_SERVICE.getOrders());
            hasilDanJeda("Pelanggan berhasil dihapus.");
        } catch (IllegalArgumentException ex) {
            hasilDanJeda("Gagal: " + ex.getMessage());
        }
    }

    private static Customer tambahPelangganDariInput() {
        String nama = bacaTeks("Nama pelanggan: ");
        String instansi = bacaTeks("Instansi/komunitas: ");
        String kontak = bacaTeks("Kontak: ");
        String tier = bacaTeks("Tier (reguler/komunitas): ")
                .toLowerCase(Locale.ROOT);
        return CUSTOMER_SERVICE.tambahCustomer(nama, instansi, kontak, tier);
    }

    private static void buatOrder() {
        clearScreen();
        CUSTOMER_SERVICE.tampilkanCustomers();
        System.out.println("Ketik BARU untuk mendaftarkan pelanggan saat transaksi.");
        String pilihanCustomer = bacaTeks("Nomor pelanggan/ID, BARU, atau 0 untuk kembali: ");
        if ("0".equals(pilihanCustomer)) {
            return;
        }
        Customer customer;
        if ("BARU".equalsIgnoreCase(pilihanCustomer)) {
            customer = daftarkanPelangganUntukOrder();
            if (customer == null) {
                return;
            }
        } else {
            customer = CUSTOMER_SERVICE.cariCustomer(pilihanCustomer);
            if (customer == null) {
                hasilDanJeda("Pelanggan tidak ditemukan.");
                return;
            }
        }

        clearScreen();
        System.out.println("Pelanggan: " + customer.getNama()
                + " (" + customer.getKodeCustomer() + ", " + customer.getTier() + ")");
        KATALOG.tampilkanKatalog();
        Map<String, Integer> qtyPerSku = new LinkedHashMap<>();
        Map<String, String> catatanPerSku = new LinkedHashMap<>();
        while (true) {
            String pilihanProduk = bacaTeks("Nomor produk/SKU (0 untuk selesai): ");
            if ("0".equals(pilihanProduk)) {
                break;
            }
            StudioItem item = KATALOG.cariProduk(pilihanProduk);
            if (item == null) {
                System.out.println("Produk tidak ditemukan. Coba nomor atau SKU.");
                continue;
            }
            int qty = bacaBilangan("Jumlah: ");
            if (qty <= 0) {
                System.out.println("Jumlah harus lebih dari nol.");
                continue;
            }
            try {
                qtyPerSku.merge(item.getKodeSku(), qty, Math::addExact);
            } catch (ArithmeticException ex) {
                System.out.println("Jumlah melebihi batas.");
                continue;
            }
            catatanPerSku.put(item.getKodeSku(), bacaTeksApaSaja("Catatan desain: "));
        }

        try {
            Order order = ORDER_SERVICE.buatOrder(customer, qtyPerSku, catatanPerSku);
            hasilDanJeda(String.format(Locale.ROOT,
                    "Order %s dibuat. Tier %s, total Rp%d, status %s.",
                    order.getKodeOrder(), customer.getTier(),
                    order.getTotalHarga(), order.getStatusSaatIni()));
        } catch (IllegalArgumentException ex) {
            hasilDanJeda("Order gagal: " + ex.getMessage());
        }
    }

    private static Customer daftarkanPelangganUntukOrder() {
        clearScreen();
        System.out.println("=== Daftarkan Pelanggan untuk Order ===");
        try {
            Customer customer = tambahPelangganDariInput();
            hasilDanJeda("Pelanggan " + customer.getKodeCustomer()
                    + " terdaftar. Order dilanjutkan.");
            return customer;
        } catch (IllegalArgumentException ex) {
            hasilDanJeda("Pendaftaran gagal: " + ex.getMessage());
            return null;
        }
    }

    private static void updateStatusProduksi() {
        clearScreen();
        tampilkanOrder();
        if (ORDER_SERVICE.getOrders().isEmpty()) {
            pause(INPUT);
            return;
        }
        Order order = pilihOrder(bacaTeks("Nomor order/kode order: "));
        if (order == null) {
            hasilDanJeda("Order tidak ditemukan.");
            return;
        }
        System.out.println("Status: DIPROSES, SIAP_DIAMBIL, SELESAI, DIBATALKAN");
        String status = bacaTeks("Status baru: ")
                .trim()
                .toUpperCase(Locale.ROOT)
                .replace(' ', '_');
        try {
            ORDER_SERVICE.updateStatus(order.getKodeOrder(), status);
            hasilDanJeda("Status order diperbarui.");
        } catch (IllegalArgumentException ex) {
            hasilDanJeda("Gagal: " + ex.getMessage());
        }
    }

    private static void laporanOmzet() {
        clearScreen();
        System.out.printf(Locale.ROOT, "Total omzet non-batal: Rp%d%n",
                ORDER_SERVICE.hitungTotalOmzet());
        pause(INPUT);
    }

    private static void tampilkanOrder() {
        if (ORDER_SERVICE.getOrders().isEmpty()) {
            System.out.println("Belum ada order.");
            return;
        }
        for (int i = 0; i < ORDER_SERVICE.getOrders().size(); i++) {
            Order order = ORDER_SERVICE.getOrders().get(i);
            System.out.printf(Locale.ROOT, "%d. %s | %s | %s | Rp%d | %s | %d hari%n",
                    i + 1, order.getKodeOrder(), order.getCustomer().getNama(),
                    order.getTanggalOrder(), order.getTotalHarga(), order.getStatusSaatIni(),
                    order.getItems().stream()
                            .mapToInt(line -> line.getItem()
                                    .hitungEstimasiHariProduksi(line.getQty()))
                            .max().orElse(0));
        }
    }

    private static Order pilihOrder(String pilihan) {
        String nilai = pilihan.trim();
        try {
            int nomor = Integer.parseInt(nilai);
            return nomor >= 1 && nomor <= ORDER_SERVICE.getOrders().size()
                    ? ORDER_SERVICE.getOrders().get(nomor - 1) : null;
        } catch (NumberFormatException ex) {
            return ORDER_SERVICE.cariOrder(nilai);
        }
    }

    private static void hasilDanJeda(String pesan) {
        System.out.println(pesan);
        pause(INPUT);
    }

    private static String bacaTeks(String prompt) {
        while (true) {
            String nilai = bacaTeksApaSaja(prompt).trim();
            if (!nilai.isEmpty()) {
                return nilai;
            }
            System.out.println("Nilai wajib diisi.");
        }
    }

    private static String bacaTeksApaSaja(String prompt) {
        System.out.print(prompt);
        return INPUT.nextLine().trim();
    }

    private static String teksOpsional(String nilai) {
        return nilai.isBlank() ? null : nilai;
    }

    private static Integer bacaOpsionalBilangan(String prompt) {
        String nilai = bacaTeksApaSaja(prompt).trim();
        if (nilai.isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(nilai);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Masukkan bilangan bulat yang valid.", ex);
        }
    }

    private static Long bacaOpsionalRupiah(String prompt) {
        String nilai = bacaTeksApaSaja(prompt).trim();
        if (nilai.isEmpty()) {
            return null;
        }
        try {
            return Long.valueOf(nilai);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Masukkan jumlah Rupiah bulat yang valid.", ex);
        }
    }

    private static long bacaBilanganRupiah(String prompt) {
        while (true) {
            String nilai = bacaTeksApaSaja(prompt).trim();
            try {
                return Long.parseLong(nilai);
            } catch (NumberFormatException ex) {
                System.out.println("Masukkan jumlah Rupiah bulat yang valid.");
            }
        }
    }

    private static int bacaBilangan(String prompt) {
        while (true) {
            String nilai = bacaTeksApaSaja(prompt).trim();
            try {
                return Integer.parseInt(nilai);
            } catch (NumberFormatException ex) {
                System.out.println("Masukkan bilangan bulat yang valid.");
            }
        }
    }

    private static double bacaBilanganDesimal(String prompt) {
        while (true) {
            String nilai = bacaTeksApaSaja(prompt).trim();
            try {
                return Double.parseDouble(nilai);
            } catch (NumberFormatException ex) {
                System.out.println("Masukkan angka yang valid.");
            }
        }
    }

    private static void pause(Scanner scanner) {
        System.out.print("\nTekan ENTER untuk melanjutkan...");
        if (scanner.hasNextLine()) {
            scanner.nextLine();
        }
        clearScreen();
    }

    private static void clearScreen() {
        if (System.console() == null) {
            cetakBarisKosong();
            return;
        }
        if (System.getProperty("os.name").toLowerCase(Locale.ROOT).startsWith("windows")) {
            try {
                int exitCode = new ProcessBuilder("cmd", "/c", "cls")
                        .inheritIO()
                        .start()
                        .waitFor();
                if (exitCode != 0) {
                    cetakBarisKosong();
                }
            } catch (IOException ex) {
                cetakBarisKosong();
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                cetakBarisKosong();
            }
            return;
        }
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    private static void cetakBarisKosong() {
        for (int i = 0; i < 40; i++) {
            System.out.println();
        }
    }
}
