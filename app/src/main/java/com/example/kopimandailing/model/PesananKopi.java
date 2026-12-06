package com.example.kopimandailing.model;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Class Model OOP untuk merepresentasikan satu transaksi pesanan kopi.
 */
public class PesananKopi {
    private final String namaPelanggan;
    private final String menuKopi;
    private final int hargaSatuan;
    private final int jumlahGelas;
    private final String ukuran;
    private final int tambahanUkuran;
    private final String daftarTopping;
    private final int biayaTopping;

    public PesananKopi(String namaPelanggan, String menuKopi, int hargaSatuan,
                       int jumlahGelas, String ukuran, int tambahanUkuran,
                       String daftarTopping, int biayaTopping) {
        this.namaPelanggan = namaPelanggan;
        this.menuKopi = menuKopi;
        this.hargaSatuan = hargaSatuan;
        this.jumlahGelas = jumlahGelas;
        this.ukuran = ukuran;
        this.tambahanUkuran = tambahanUkuran;
        this.daftarTopping = daftarTopping;
        this.biayaTopping = biayaTopping;
    }

    // Menghitung total harga per gelas beserta ukuran dan topping, lalu dikali jumlah
    public int hitungTotalHarga() {
        int hargaPerGelas = hargaSatuan + tambahanUkuran + biayaTopping;
        return hargaPerGelas * jumlahGelas;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public String getMenuKopi() {
        return menuKopi;
    }

    public int getJumlahGelas() {
        return jumlahGelas;
    }

    public String getUkuran() {
        return ukuran;
    }

    public String getDaftarTopping() {
        return daftarTopping;
    }

    // Format angka ke mata uang Rupiah Indonesia
    public static String formatRupiah(int nominal) {
        NumberFormat formatRp = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        formatRp.setMaximumFractionDigits(0);
        return formatRp.format(nominal);
    }

    // Membuat teks struk yang rapi untuk ditampilkan maupun dibagikan via Intent
    public String buatRingkasanStruk() {
        return "Menu     : " + menuKopi + "\n"
                + "Ukuran   : " + ukuran + "\n"
                + "Topping  : " + daftarTopping + "\n"
                + "Jumlah   : " + jumlahGelas + " gelas\n"
                + "Harga/gl : " + formatRupiah(hargaSatuan + tambahanUkuran + biayaTopping);
    }
}