package com.example.kopimandailing;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.example.kopimandailing.model.PesananKopi;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "KopiMandailing_Main";

    // Deklarasi komponen UI
    private View rootScrollView;
    private EditText etNamaPelanggan, etJumlahGelas;
    private Spinner spMenuKopi;
    private RadioGroup rgUkuran;
    private RadioButton rbReguler, rbLarge;
    private CheckBox cbExtraShot, cbGulaAren, cbOatMilk;
    private Button btnProses, btnReset;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Log.d(TAG, "onCreate: MainActivity berhasil dibuat");

        // Inisialisasi komponen berdasarkan ID di activity_main.xml
        rootScrollView = findViewById(R.id.mainScrollView);
        etNamaPelanggan = findViewById(R.id.etNamaPelanggan);
        etJumlahGelas = findViewById(R.id.etJumlahGelas);
        spMenuKopi = findViewById(R.id.spMenuKopi);
        rgUkuran = findViewById(R.id.rgUkuran);
        rbReguler = findViewById(R.id.rbReguler);
        rbLarge = findViewById(R.id.rbLarge);
        cbExtraShot = findViewById(R.id.cbExtraShot);
        cbGulaAren = findViewById(R.id.cbGulaAren);
        cbOatMilk = findViewById(R.id.cbOatMilk);
        btnProses = findViewById(R.id.btnProses);
        btnReset = findViewById(R.id.btnReset);

        // Penanganan aksi klik secara eksplisit menggunakan View.OnClickListener
        btnProses.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.i(TAG, "Tombol Proses Pesanan diklik");
                validasiDanKonfirmasiPesanan();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.i(TAG, "Tombol Reset Form diklik");
                resetForm();
            }
        });

        ImageButton btnAbout = findViewById(R.id.btnAbout);
        btnAbout.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Tentang Kopi Mandailing")
                .setMessage("Aplikasi Kasir & Pemesanan Kopi Mandailing.\n\nDibuat untuk Tugas 1 Pemrograman Bergerak (IF702 - Universitas Siber Asia).")
                .setPositiveButton("Tutup", null)
                .show());
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart: MainActivity mulai terlihat oleh pengguna");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume: MainActivity siap menerima interaksi");
    }

    /**
     * Memvalidasi input pengguna agar tidak kosong/salah format sebelum diproses.
     */
    private void validasiDanKonfirmasiPesanan() {
        String nama = etNamaPelanggan.getText().toString().trim();
        String jumlahStr = etJumlahGelas.getText().toString().trim();

        // Validasi Nama Pelanggan
        if (TextUtils.isEmpty(nama)) {
            etNamaPelanggan.setError("Nama pelanggan wajib diisi!");
            etNamaPelanggan.requestFocus();
            Log.e(TAG, "Validasi gagal: Nama pelanggan kosong");
            Toast.makeText(this, "Lengkapi nama pelanggan terlebih dahulu", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validasi Jumlah Gelas
        if (TextUtils.isEmpty(jumlahStr)) {
            etJumlahGelas.setError("Jumlah gelas wajib diisi!");
            etJumlahGelas.requestFocus();
            Log.e(TAG, "Validasi gagal: Jumlah gelas kosong");
            return;
        }

        int jumlahGelas;
        try {
            jumlahGelas = Integer.parseInt(jumlahStr);
            if (jumlahGelas <= 0) {
                etJumlahGelas.setError("Jumlah gelas minimal 1");
                etJumlahGelas.requestFocus();
                Log.e(TAG, "Validasi gagal: Jumlah gelas <= 0");
                return;
            }
        } catch (NumberFormatException e) {
            etJumlahGelas.setError("Format angka tidak valid");
            Log.e(TAG, "Validasi gagal: NumberFormatException - " + e.getMessage());
            return;
        }

        // Menentukan menu dan harga satuan dari Spinner
        int posisiMenu = spMenuKopi.getSelectedItemPosition();
        String menuTerpilih = spMenuKopi.getSelectedItem().toString();
        int hargaSatuan = ambilHargaMenu(posisiMenu);

        // Menentukan ukuran dari RadioGroup
        String ukuran = "Reguler";
        int tambahanUkuran = 0;
        if (rgUkuran.getCheckedRadioButtonId() == R.id.rbLarge) {
            ukuran = "Large";
            tambahanUkuran = 5000;
        }

        // Menentukan topping dari CheckBox
        List<String> listTopping = new ArrayList<>();
        int biayaTopping = 0;
        if (cbExtraShot.isChecked()) {
            listTopping.add("Extra Shot");
            biayaTopping += 5000;
        }
        if (cbGulaAren.isChecked()) {
            listTopping.add("Gula Aren");
            biayaTopping += 3000;
        }
        if (cbOatMilk.isChecked()) {
            listTopping.add("Oat Milk");
            biayaTopping += 7000;
        }
        String daftarTopping = listTopping.isEmpty() ? "Tanpa Topping" : TextUtils.join(", ", listTopping);

        // Membuat objek OOP PesananKopi
        PesananKopi pesanan = new PesananKopi(
                nama, menuTerpilih, hargaSatuan, jumlahGelas,
                ukuran, tambahanUkuran, daftarTopping, biayaTopping
        );

        Log.i(TAG, "Pesanan valid untuk: " + nama + " | Total: " + pesanan.hitungTotalHarga());

        // Menampilkan AlertDialog konfirmasi sebelum pindah ke DetailActivity
        tampilkanDialogKonfirmasi(pesanan);
    }

    private int ambilHargaMenu(int posisi) {
        switch (posisi) {
            case 0: return 18000; // Kopi Mandailing Tubruk
            case 1: return 22000; // Kopi Susu Gula Aren
            case 2: return 15000; // Mandailing Espresso
            case 3: return 25000; // Mandailing V60 Manual Brew
            default: return 18000;
        }
    }

    private void tampilkanDialogKonfirmasi(PesananKopi pesanan) {
        String pesanDialog = "Pelanggan: " + pesanan.getNamaPelanggan() + "\n"
                + pesanan.buatRingkasanStruk() + "\n\n"
                + "Total Bayar: " + PesananKopi.formatRupiah(pesanan.hitungTotalHarga());

        new AlertDialog.Builder(this)
                .setTitle("Konfirmasi Pesanan")
                .setMessage(pesanDialog)
                .setPositiveButton("Ya, Buat Struk", (dialog, which) -> {
                    Log.d(TAG, "Pengguna mengonfirmasi pesanan, mengirim data via Explicit Intent");
                    kirimKeDetailActivity(pesanan);
                })
                .setNegativeButton("Batal", (dialog, which) -> {
                    Log.d(TAG, "Pesanan dibatalkan oleh pengguna di AlertDialog");
                    Snackbar.make(rootScrollView, "Silakan periksa kembali pesanan Anda", Snackbar.LENGTH_SHORT).show();
                })
                .show();
    }

    /**
     * Explicit Intent untuk berpindah ke DetailActivity sambil membawa data via putExtra().
     */
    private void kirimKeDetailActivity(PesananKopi pesanan) {
        Intent intent = new Intent(MainActivity.this, DetailActivity.class);
        intent.putExtra("EXTRA_NAMA", pesanan.getNamaPelanggan());
        intent.putExtra("EXTRA_RINGKASAN", pesanan.buatRingkasanStruk());
        intent.putExtra("EXTRA_TOTAL", pesanan.hitungTotalHarga());
        startActivity(intent);
    }

    private void resetForm() {
        etNamaPelanggan.setText("");
        etJumlahGelas.setText("");
        etNamaPelanggan.setError(null);
        etJumlahGelas.setError(null);
        spMenuKopi.setSelection(0);
        rbReguler.setChecked(true);
        cbExtraShot.setChecked(false);
        cbGulaAren.setChecked(false);
        cbOatMilk.setChecked(false);
        etNamaPelanggan.requestFocus();

        Snackbar.make(rootScrollView, "Form pesanan telah direset", Snackbar.LENGTH_SHORT).show();
    }
}