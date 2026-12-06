package com.example.kopimandailing;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.example.kopimandailing.model.PesananKopi;

public class DetailActivity extends AppCompatActivity {

    private static final String TAG = "KopiMandailing_Detail";

    private View rootLayout;
    private TextView tvStrukPelanggan, tvStrukDetail, tvStrukTotal;
    private Button btnShareStruk, btnHubungiKasir, btnKembali;

    private String namaPelanggan;
    private String ringkasanStruk;
    private int totalHarga;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        Log.d(TAG, "onCreate: DetailActivity dibuka");

        rootLayout = findViewById(R.id.detailRootLayout);
        tvStrukPelanggan = findViewById(R.id.tvStrukPelanggan);
        tvStrukDetail = findViewById(R.id.tvStrukDetail);
        tvStrukTotal = findViewById(R.id.tvStrukTotal);
        btnShareStruk = findViewById(R.id.btnShareStruk);
        btnHubungiKasir = findViewById(R.id.btnHubungiKasir);
        btnKembali = findViewById(R.id.btnKembali);

        // Menangkap data dari MainActivity menggunakan getIntent()
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("EXTRA_NAMA")) {
            namaPelanggan = intent.getStringExtra("EXTRA_NAMA");
            ringkasanStruk = intent.getStringExtra("EXTRA_RINGKASAN");
            totalHarga = intent.getIntExtra("EXTRA_TOTAL", 0);

            Log.i(TAG, "Data diterima untuk pelanggan: " + namaPelanggan);
            tampilkanStruk();
            Snackbar.make(rootLayout, "Struk berhasil dibuat!", Snackbar.LENGTH_SHORT).show();
        } else {
            Log.e(TAG, "Data Intent kosong atau tidak ditemukan");
            Toast.makeText(this, "Data pesanan tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Implicit Intent 1: Membagikan ringkasan struk (ACTION_SEND)
        btnShareStruk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.i(TAG, "Tombol Bagikan Struk diklik (Implicit Intent ACTION_SEND)");
                bagikanStruk();
            }
        });

        // Implicit Intent 2: Membuka dialer telepon kasir (ACTION_DIAL)
        btnHubungiKasir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.i(TAG, "Tombol Hubungi Kasir diklik (Implicit Intent ACTION_DIAL)");
                hubungiKasir();
            }
        });

        // Kembali ke MainActivity
        btnKembali.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "Kembali ke MainActivity");
                finish();
            }
        });
    }

    private void tampilkanStruk() {
        tvStrukPelanggan.setText("Pelanggan: " + namaPelanggan);
        tvStrukDetail.setText(ringkasanStruk);
        tvStrukTotal.setText("Total: " + PesananKopi.formatRupiah(totalHarga));
    }

    private void bagikanStruk() {
        String teksBagikan = "*STRUK KOPI MANDAILING*\n"
                + "Pelanggan: " + namaPelanggan + "\n"
                + ringkasanStruk + "\n"
                + "Total Bayar: " + PesananKopi.formatRupiah(totalHarga);

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Struk Pesanan Kopi Mandailing");
        shareIntent.putExtra(Intent.EXTRA_TEXT, teksBagikan);

        startActivity(Intent.createChooser(shareIntent, "Bagikan Struk Melalui:"));
    }

    private void hubungiKasir() {
        String nomor = getString(R.string.nomor_kasir);
        Intent dialIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + nomor));
        startActivity(dialIntent);
    }
}