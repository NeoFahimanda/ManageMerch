package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.Order;
import model.OrderItem;
import model.ProdukAksesorisCustom;
import model.ProdukCetakSatuan;
import model.StudioItem;

public class CatalogService {
    private final List<StudioItem> katalog = new ArrayList<>();

    public void tambahProduk(StudioItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Produk tidak boleh kosong.");
        }
        if (cariSku(item.getKodeSku()) != null) {
            throw new IllegalArgumentException("SKU sudah terdaftar: " + item.getKodeSku());
        }
        katalog.add(item);
    }

    public StudioItem cariSku(String kodeSku) {
        if (kodeSku == null || kodeSku.isBlank()) {
            return null;
        }
        return katalog.stream()
                .filter(item -> item.getKodeSku().equalsIgnoreCase(kodeSku.trim()))
                .findFirst()
                .orElse(null);
    }

    public StudioItem cariProduk(String pilihan) {
        if (pilihan == null || pilihan.isBlank()) {
            return null;
        }
        String nilai = pilihan.trim();
        try {
            int nomor = Integer.parseInt(nilai);
            return nomor >= 1 && nomor <= katalog.size() ? katalog.get(nomor - 1) : null;
        } catch (NumberFormatException ex) {
            return cariSku(nilai);
        }
    }

    public void perbaruiProduk(String pilihan, String namaProduk, String varian,
                               Long hargaSatuan, Integer stokBahan,
                               String detailSatu, String detailDua) {
        StudioItem item = cariProduk(pilihan);
        if (item == null) {
            throw new IllegalArgumentException("Produk tidak ditemukan: " + pilihan);
        }
        if (namaProduk != null && namaProduk.isBlank()
                || varian != null && varian.isBlank()
                || hargaSatuan != null && hargaSatuan < 0
                || stokBahan != null && stokBahan < 0) {
            throw new IllegalArgumentException("Data produk tidak valid.");
        }

        Double ketebalan = null;
        if (item instanceof ProdukCetakSatuan) {
            validasiDetail(detailSatu, "Jenis laminasi");
            validasiDetail(detailDua, "Bahan kertas");
        } else if (item instanceof ProdukAksesorisCustom) {
            if (detailSatu != null) {
                try {
                    ketebalan = Double.valueOf(detailSatu);
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("Ketebalan harus berupa angka.", ex);
                }
                if (!Double.isFinite(ketebalan) || ketebalan <= 0) {
                    throw new IllegalArgumentException("Ketebalan harus lebih dari nol.");
                }
            }
            validasiDetail(detailDua, "Jenis pengait");
        }

        if (namaProduk != null) {
            item.setNamaProduk(namaProduk);
        }
        if (varian != null) {
            item.setVarian(varian);
        }
        if (hargaSatuan != null) {
            item.setHargaSatuan(hargaSatuan);
        }
        if (stokBahan != null) {
            item.setStokBahan(stokBahan);
        }
        if (item instanceof ProdukCetakSatuan cetak) {
            if (detailSatu != null) {
                cetak.setJenisLaminasi(detailSatu);
            }
            if (detailDua != null) {
                cetak.setBahanKertas(detailDua);
            }
        } else if (item instanceof ProdukAksesorisCustom aksesoris) {
            if (ketebalan != null) {
                aksesoris.setKetebalanMm(ketebalan);
            }
            if (detailDua != null) {
                aksesoris.setJenisPengait(detailDua);
            }
        }
    }

    public void hapusProduk(String pilihan, List<Order> riwayatOrder) {
        StudioItem item = cariProduk(pilihan);
        if (item == null) {
            throw new IllegalArgumentException("Produk tidak ditemukan: " + pilihan);
        }
        if (riwayatOrder == null) {
            throw new IllegalArgumentException("Riwayat order wajib tersedia untuk validasi.");
        }
        boolean pernahDipesan = riwayatOrder.stream()
                .flatMap(order -> order.getItems().stream())
                .map(OrderItem::getItem)
                .anyMatch(produk -> produk == item);
        if (pernahDipesan) {
            throw new IllegalArgumentException("Produk yang tercatat pada order tidak dapat dihapus.");
        }
        katalog.remove(item);
    }

    public void restock(String kodeSku, int qty) {
        StudioItem item = cariSku(kodeSku);
        if (item == null) {
            throw new IllegalArgumentException("SKU tidak ditemukan: " + kodeSku);
        }
        item.tambahStok(qty);
    }

    public List<StudioItem> getKatalog() {
        return Collections.unmodifiableList(katalog);
    }

    public void tampilkanKatalog() {
        if (katalog.isEmpty()) {
            System.out.println("Katalog masih kosong.");
            return;
        }
        System.out.printf("%-4s %-16s %-28s %-20s %-20s %10s %8s %s%n",
                "No.", "SKU", "Produk", "Kategori", "Varian", "Harga", "Stok", "Info spesifik");
        for (int i = 0; i < katalog.size(); i++) {
            StudioItem item = katalog.get(i);
            System.out.printf("%-4d %-16s %-28s %-20s %-20s Rp%8d %8d %s%n",
                    i + 1, item.getKodeSku(), item.getNamaProduk(), item.getKategori(),
                    item.getVarian(), item.getHargaSatuan(), item.getStokBahan(),
                    item.getInfoSpesifik());
        }
    }

    private static void validasiDetail(String detail, String namaField) {
        if (detail != null && detail.isBlank()) {
            throw new IllegalArgumentException(namaField + " tidak boleh kosong.");
        }
    }
}
