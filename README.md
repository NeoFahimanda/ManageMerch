# ManageMerch — Kyata Art Studio

Aplikasi konsol Java 17+ untuk membantu operasional Kyata Art Studio: katalog produk dan bahan, data pelanggan, order multi-item, produksi, dan omzet. Seluruh data disimpan di memori proses menggunakan koleksi Java, tanpa database atau dependency eksternal.

## Menjalankan dan menguji

Jalankan dari root proyek menggunakan PowerShell:

```powershell
$sources = Get-ChildItem .\src -Recurse -Filter *.java | ForEach-Object FullName
javac --release 17 -Xlint:all -encoding UTF-8 -d .\out $sources
java -cp .\out app.Main
```

Kompilasi sumber dan tes sekaligus, lalu jalankan tes:

```powershell
$sources = (Get-ChildItem .\src -Recurse -Filter *.java | ForEach-Object FullName) + (Get-ChildItem .\tests -Recurse -Filter *.java | ForEach-Object FullName)
javac --release 17 -Xlint:all -encoding UTF-8 -d .\out $sources
java -ea -cp .\out tests.OrderServiceTest
java -ea -cp .\out tests.CrudServiceTest
```

Folder `out/` berisi hasil kompilasi dan diabaikan oleh Git. Data katalog, pelanggan, dan order kembali ke data seeder saat aplikasi dimulai ulang.

# Bab 1: Analisis Kebutuhan & Proses Bisnis

## Deskripsi dan latar belakang

ManageMerch adalah sistem operasional sederhana untuk Kyata Art Studio. Studio membuat barang cetak dan aksesori custom seperti button pin, stiker vinyl, photocard, acrylic keychain, dan lanyard. Pengelolaan manual berisiko menyebabkan stok bahan tidak akurat, harga tier pelanggan tidak konsisten, atau status produksi dan omzet sulit dilacak.

Aplikasi konsol ini menggabungkan katalog, pelanggan, dan transaksi dalam satu alur. Sistem berjalan untuk satu operator dalam satu proses; data in-memory tidak disimpan setelah aplikasi ditutup. Proyek ini sengaja tidak memakai database karena fokusnya demonstrasi OOP Java.

## Alur bisnis utama

1. **Manajemen katalog dan stok bahan.** Operator melihat katalog, menambah produk cetak atau aksesori, memperbarui atribut produk, atau menghapus produk yang belum pernah masuk riwayat order. Restock menambah stok berdasarkan SKU atau nomor daftar. Sebelum order dibuat, stok seluruh SKU divalidasi lebih dahulu.
2. **Manajemen pelanggan dan tier harga.** Operator membuat pelanggan bertier `reguler` atau `komunitas`, mengubah data dan tier, serta melihat persentase diskon. Tier reguler memakai harga normal; tier komunitas mendapat diskon 10% per unit. Harga komunitas dibulatkan ke Rupiah penuh dengan pembulatan setengah ke atas.
3. **Pembuatan order multi-item.** Operator memilih pelanggan terdaftar atau mendaftarkan pelanggan baru saat transaksi, lalu menambahkan satu atau lebih produk beserta kuantitas dan catatan desain. Sistem memvalidasi pelanggan, SKU, kuantitas, stok, dan total sebelum mengurangi stok. Harga deal per unit disimpan sebagai snapshot pada `OrderItem`.
4. **Pelacakan produksi, pembatalan, dan omzet.** Status bergerak `MENUNGGU_DP` → `DIPROSES` → `SIAP_DIAMBIL` → `SELESAI`. Order hanya dapat dibatalkan saat `MENUNGGU_DP`; pembatalan mengembalikan stok dalam operasi yang sama dengan perubahan status. Omzet menghitung order yang tidak dibatalkan.

# Bab 2: Desain Sistem & UML Class Diagram

```mermaid
classDiagram
    class PricingStrategy {
        <<interface>>
        +hitungHargaDeal(long hargaDasar, int qty) long
        +getNamaTier() String
        +getPersentaseDiskon() double
    }
    class Trackable {
        <<interface>>
        +updateStatus(String statusBaru) void
        +getStatusSaatIni() String
    }
    class StudioItem {
        <<abstract>>
        -String kodeSku
        -String namaProduk
        -String kategori
        -String varian
        -long hargaSatuan
        -int stokBahan
        #StudioItem(String kodeSku, String namaProduk, String kategori, String varian, long hargaSatuan, int stokBahan)
        +hitungEstimasiHariProduksi(int qty)* int
        +getInfoSpesifik()* String
        +kurangiStok(int qty) void
        +tambahStok(int qty) void
        +getKodeSku() String
        +setKodeSku(String kodeSku) void
        +getNamaProduk() String
        +setNamaProduk(String namaProduk) void
        +getKategori() String
        +setKategori(String kategori) void
        +getVarian() String
        +setVarian(String varian) void
        +getHargaSatuan() long
        +setHargaSatuan(long hargaSatuan) void
        +getStokBahan() int
        +setStokBahan(int stokBahan) void
        #teksWajib(String nilai, String namaField)$ String
        -validasiHarga(long hargaSatuan)$ void
    }
    class ProdukCetakSatuan {
        -String jenisLaminasi
        -String bahanKertas
        +ProdukCetakSatuan(String kodeSku, String namaProduk, String kategori, String varian, long hargaSatuan, int stokBahan, String jenisLaminasi, String bahanKertas)
        +hitungEstimasiHariProduksi(int qty) int
        +getInfoSpesifik() String
        +getJenisLaminasi() String
        +setJenisLaminasi(String jenisLaminasi) void
        +getBahanKertas() String
        +setBahanKertas(String bahanKertas) void
        -validasiQty(int qty)$ void
    }
    class ProdukAksesorisCustom {
        -double ketebalanMm
        -String jenisPengait
        +ProdukAksesorisCustom(String kodeSku, String namaProduk, String kategori, String varian, long hargaSatuan, int stokBahan, double ketebalanMm, String jenisPengait)
        +hitungEstimasiHariProduksi(int qty) int
        +getInfoSpesifik() String
        +getKetebalanMm() double
        +setKetebalanMm(double ketebalanMm) void
        +getJenisPengait() String
        +setJenisPengait(String jenisPengait) void
    }
    class Customer {
        -int idCustomer
        -String nama
        -String kontak
        -String instansiKomunitas
        -String tier
        -PricingStrategy pricingStrategy
        +Customer(int idCustomer, String nama, String kontak, String tier)
        +Customer(int idCustomer, String nama, String kontak, String instansiKomunitas, String tier)
        +getIdCustomer() int
        +setIdCustomer(int idCustomer) void
        +getKodeCustomer() String
        +getNama() String
        +setNama(String nama) void
        +getKontak() String
        +setKontak(String kontak) void
        +getInstansiKomunitas() String
        +setInstansiKomunitas(String instansiKomunitas) void
        +getTier() String
        +setTier(String tier) void
        +getPricingStrategy() PricingStrategy
        -strategiUntukTier(String tier)$ PricingStrategy
        -teksWajib(String nilai, String namaField)$ String
    }
    class OrderItem {
        -StudioItem item
        -int qty
        -long hargaDeal
        -String catatanDesain
        +OrderItem(StudioItem item, int qty, long hargaDeal, String catatanDesain)
        +getSubtotal() long
        +getItem() StudioItem
        +getQty() int
        +setQty(int qty) void
        +getHargaDeal() long
        +setHargaDeal(long hargaDeal) void
        +getCatatanDesain() String
        +setCatatanDesain(String catatanDesain) void
        -validasiQty(int qty)$ void
        -validasiHarga(long hargaDeal)$ void
        -validasiSubtotal(long hargaDeal, int qty)$ void
        -validasiCatatan(String catatanDesain)$ void
    }
    class Order {
        -String MENUNGGU_DP$
        -String DIPROSES$
        -String SIAP_DIAMBIL$
        -String SELESAI$
        -String DIBATALKAN$
        -String kodeOrder
        -Customer customer
        -List~OrderItem~ items
        -LocalDate tanggalOrder
        -String status
        +Order(String kodeOrder, Customer customer, List~OrderItem~ items)
        +getTotalHarga() long
        -validasiTotalHarga() void
        +bisaTransisiKe(String statusBaru) boolean
        +updateStatus(String statusBaru) void
        +batalkanDenganRestock() void
        +getStatusSaatIni() String
        +getKodeOrder() String
        +getCustomer() Customer
        +getItems() List~OrderItem~
        +getTanggalOrder() LocalDate
        -salin(OrderItem item)$ OrderItem
    }
    class RegulerPricing {
        +hitungHargaDeal(long hargaDasar, int qty) long
        +getNamaTier() String
        +getPersentaseDiskon() double
        ~validasiHargaDanQty(long hargaDasar, int qty)$ void
    }
    class KomunitasPricing {
        +hitungHargaDeal(long hargaDasar, int qty) long
        +getNamaTier() String
        +getPersentaseDiskon() double
    }
    class CatalogService {
        -List~StudioItem~ katalog
        +CatalogService()
        +tambahProduk(StudioItem item) void
        +cariSku(String kodeSku) StudioItem
        +cariProduk(String pilihan) StudioItem
        +perbaruiProduk(String pilihan, String namaProduk, String varian, Long hargaSatuan, Integer stokBahan, String detailSatu, String detailDua) void
        +hapusProduk(String pilihan, List~Order~ riwayatOrder) void
        +restock(String kodeSku, int qty) void
        +getKatalog() List~StudioItem~
        +tampilkanKatalog() void
        -validasiDetail(String detail, String namaField)$ void
    }
    class CustomerService {
        -List~Customer~ customers
        -int nextId
        +CustomerService()
        +tambahCustomer(String nama, String instansiKomunitas, String kontak, String tier) Customer
        +cariCustomer(String pilihan) Customer
        +perbaruiCustomer(String pilihan, String nama, String instansiKomunitas, String tier) void
        +hapusCustomer(String pilihan, List~Order~ riwayatOrder) void
        +getCustomers() List~Customer~
        +tampilkanCustomers() void
    }
    class OrderService {
        -CatalogService catalogService
        -CustomerService customerService
        -List~Order~ orders
        +OrderService(CatalogService catalogService, CustomerService customerService)
        +buatOrder(Customer customer, Map~String,Integer~ qtyPerSku, Map~String,String~ catatanPerSku) Order
        +updateStatus(String kodeOrder, String statusBaru) void
        +cariOrder(String kodeOrder) Order
        +getOrders() List~Order~
        +hitungTotalOmzet() long
    }
    class Main {
        -Scanner INPUT$
        -CatalogService KATALOG$
        -CustomerService CUSTOMER_SERVICE$
        -OrderService ORDER_SERVICE$
        +main(String[] args)$ void
        -isiDataAwal()$ void
        -tampilkanMenu()$ void
        -menuProduk()$ void
        -lihatProduk()$ void
        -tambahProduk()$ void
        -ubahProduk()$ void
        -hapusProduk()$ void
        -restockProduk()$ void
        -menuPelanggan()$ void
        -lihatPelanggan()$ void
        -tambahPelanggan()$ void
        -ubahPelanggan()$ void
        -hapusPelanggan()$ void
        -tambahPelangganDariInput()$ Customer
        -buatOrder()$ void
        -daftarkanPelangganUntukOrder()$ Customer
        -updateStatusProduksi()$ void
        -laporanOmzet()$ void
        -tampilkanOrder()$ void
        -pilihOrder(String pilihan)$ Order
        -hasilDanJeda(String pesan)$ void
        -bacaTeks(String prompt)$ String
        -bacaTeksApaSaja(String prompt)$ String
        -teksOpsional(String nilai)$ String
        -bacaOpsionalBilangan(String prompt)$ Integer
        -bacaOpsionalRupiah(String prompt)$ Long
        -bacaBilangan(String prompt)$ int
        -bacaBilanganRupiah(String prompt)$ long
        -bacaBilanganDesimal(String prompt)$ double
        -pause(Scanner scanner)$ void
        -clearScreen()$ void
        -cetakBarisKosong()$ void
    }

    StudioItem <|-- ProdukCetakSatuan : inheritance
    StudioItem <|-- ProdukAksesorisCustom : inheritance
    PricingStrategy <|.. RegulerPricing : realization
    PricingStrategy <|.. KomunitasPricing : realization
    Trackable <|.. Order : realization
    Customer --> PricingStrategy : association
    Order "1" *-- "1..*" OrderItem : composition
    Order "0..*" o-- "1" Customer : aggregation
    OrderItem --> StudioItem : association
    CatalogService "1" o-- "0..*" StudioItem : manages
    CustomerService "1" o-- "0..*" Customer : manages
    OrderService "1" o-- "0..*" Order : manages
    OrderService --> CatalogService : validates stock
    OrderService --> CustomerService : validates registration
    OrderService ..> OrderItem : creates
    OrderService ..> Customer : applies pricing strategy
    Main ..> CatalogService : uses
    Main ..> CustomerService : uses
    Main ..> OrderService : uses
```

### Penjelasan relasi

- **Inheritance (`<|--`):** dua jenis produk merupakan turunan `StudioItem`, sehingga katalog dapat menyimpan keduanya melalui tipe induk.
- **Realization (`<|..`):** strategi harga mengimplementasikan `PricingStrategy`; `Order` mengimplementasikan kontrak `Trackable`.
- **Composition (`*--`):** `Order` memiliki salinan detail `OrderItem` yang dibuat khusus untuk transaksi.
- **Aggregation (`o--`):** `Order` menyimpan referensi pelanggan yang tetap dapat hidup terpisah dari order. Service juga mengelola koleksi entitas tanpa memilikinya sebagai bagian tak terpisahkan.
- **Association (`-->`):** `Customer` memiliki strategi harga; `OrderItem` menunjuk produk yang dipesan.
- **Dependency (`..>`):** `Main` menggunakan service; `OrderService` menggunakan strategi pelanggan dan membuat detail item. Service katalog dan pelanggan membaca riwayat order untuk melindungi data transaksi.

# Bab 3: Implementasi Konsep OOP & Design Pattern

| Konsep | Class/method | Penerapan |
|---|---|---|
| Encapsulation | Atribut `private` pada model; setter tervalidasi | Data SKU, harga, stok, pelanggan, dan order hanya berubah lewat operasi dengan validasi. |
| Inheritance | `ProdukCetakSatuan`, `ProdukAksesorisCustom` → `StudioItem` | Kedua produk memakai atribut dan operasi stok yang sama, tetapi memiliki detail serta estimasi produksi berbeda. |
| Abstract class | `StudioItem` | Mendefinisikan data dan operasi umum serta kontrak `hitungEstimasiHariProduksi` dan `getInfoSpesifik`. |
| Interface | `PricingStrategy`, `Trackable` | Memisahkan kontrak perhitungan harga dan pelacakan status dari implementasinya. |
| Polymorphism / dynamic dispatch | `StudioItem.hitungEstimasiHariProduksi`, `StudioItem.getInfoSpesifik`, `PricingStrategy.hitungHargaDeal` | Pemanggilan melalui referensi tipe induk/interface menjalankan implementasi subtype yang sesuai saat runtime. |
| Collection | `ArrayList`, `LinkedHashMap`, `List.copyOf` | Katalog, pelanggan, order, dan item transaksi dikelola di memori; daftar order tidak dapat diubah lewat koleksinya. |
| Strategy Pattern | `Customer.pricingStrategy`, `RegulerPricing`, `KomunitasPricing` | Order meminta harga dari strategi pelanggan tanpa menanamkan aturan tier ke `OrderService`. |
| Composition dan aggregation | `Order`–`OrderItem`, `Order`–`Customer` | Detail transaksi disalin untuk order; pelanggan direferensikan sebagai entitas mandiri. |

# Bab 4: Skenario Pengujian (Black-Box Testing)

Tes dijalankan melalui `OrderServiceTest` dan `CrudServiceTest` dengan assertion aktif (`-ea`). Semua skenario berikut lulus.

| ID | Fitur/alur | Input/aksi | Hasil yang diharapkan | Status |
|---|---|---|---|---|
| BB-01 | Order multi-item komunitas | 2 pin @ Rp10.000 dan 3 photocard @ Rp7.000 | Harga komunitas Rp9.000 dan Rp6.300 per unit; total Rp36.900; stok berkurang sesuai jumlah | PASS |
| BB-02 | Pembulatan Rupiah | Harga dasar Rp10.005 untuk tier komunitas | Harga deal dibulatkan menjadi Rp9.005, tanpa pecahan Rupiah | PASS |
| BB-03 | Harga tier reguler | Pesan 1 pin dengan harga katalog Rp10.000 | Harga deal dan total tetap Rp10.000 | PASS |
| BB-04 | Stok kurang | Pesan 11 pin saat stok 10 | Order ditolak; stok dan riwayat order tidak berubah | PASS |
| BB-05 | Pelanggan tidak terdaftar | Buat order dengan objek `Customer` yang tidak dikelola `CustomerService` | Order ditolak sebelum stok berubah | PASS |
| BB-06 | Cegah pembatalan langsung | Panggil `Order.updateStatus("DIBATALKAN")` | Perubahan ditolak; stok belum berubah | PASS |
| BB-07 | Pembatalan saat menunggu DP | Batalkan order melalui `OrderService` | Status menjadi `DIBATALKAN`; seluruh stok order kembali; omzet tidak menghitung order | PASS |
| BB-08 | Pembatalan saat diproses | Ubah status ke `DIPROSES`, lalu coba batalkan | Pembatalan ditolak; status, stok, dan omzet tetap benar | PASS |
| BB-09 | Hapus produk ber-riwayat | Hapus SKU yang tercatat pada order | Penghapusan ditolak | PASS |
| BB-10 | Hapus pelanggan ber-riwayat | Hapus pelanggan yang memiliki order | Penghapusan ditolak berdasarkan ID pelanggan | PASS |
| BB-11 | Lindungi koleksi order | Coba mengosongkan hasil `getOrders()` | Operasi koleksi ditolak; daftar order service tetap utuh | PASS |
| BB-12 | CRUD tanpa riwayat | Tambah SKU duplikat, lalu hapus produk/pelanggan yang tidak dipakai | SKU duplikat ditolak; data tanpa riwayat dapat dihapus | PASS |
#   M a n a g e M e r c h  
 