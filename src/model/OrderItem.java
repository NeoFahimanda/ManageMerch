package model;

public class OrderItem {
    private final StudioItem item;
    private int qty;
    private long hargaDeal;
    private String catatanDesain;

    public OrderItem(StudioItem item, int qty, long hargaDeal, String catatanDesain) {
        if (item == null) {
            throw new IllegalArgumentException("Produk order wajib dipilih.");
        }
        validasiQty(qty);
        validasiHarga(hargaDeal);
        validasiSubtotal(hargaDeal, qty);
        this.item = item;
        validasiCatatan(catatanDesain);
        this.qty = qty;
        this.hargaDeal = hargaDeal;
        this.catatanDesain = catatanDesain == null || catatanDesain.isBlank()
                ? "" : catatanDesain.trim();
    }

    public long getSubtotal() {
        return Math.multiplyExact(hargaDeal, qty);
    }

    public StudioItem getItem() {
        return item;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        validasiQty(qty);
        validasiSubtotal(hargaDeal, qty);
        this.qty = qty;
    }

    private static void validasiQty(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Jumlah order harus lebih dari nol.");
        }
    }

    public long getHargaDeal() {
        return hargaDeal;
    }

    public void setHargaDeal(long hargaDeal) {
        validasiHarga(hargaDeal);
        validasiSubtotal(hargaDeal, qty);
        this.hargaDeal = hargaDeal;
    }

    private static void validasiHarga(long hargaDeal) {
        if (hargaDeal < 0) {
            throw new IllegalArgumentException("Harga deal harus valid dan tidak negatif.");
        }
    }

    private static void validasiSubtotal(long hargaDeal, int qty) {
        try {
            Math.multiplyExact(hargaDeal, qty);
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Subtotal order melebihi batas nilai Rupiah.", ex);
        }
    }

    public String getCatatanDesain() {
        return catatanDesain;
    }

    public void setCatatanDesain(String catatanDesain) {
        validasiCatatan(catatanDesain);
        this.catatanDesain = catatanDesain == null || catatanDesain.isBlank()
                ? "" : catatanDesain.trim();
    }

    private static void validasiCatatan(String catatanDesain) {
        if (catatanDesain != null && catatanDesain.length() > 255) {
            throw new IllegalArgumentException("Catatan desain maksimal 255 karakter.");
        }
    }
}
