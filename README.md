# CatatUMKM

Aplikasi Android untuk mencatat keuangan usaha kecil (UMKM): pemasukan,
pengeluaran, dan laba bersih per bulan, tersimpan langsung di HP tanpa internet.

## Screenshot

| Beranda | Form transaksi |
|---|---|
| ![Beranda](screenshots/beranda.png) | ![Form](screenshots/form.png) |

## Fitur

- Catat pemasukan dan pengeluaran dengan kategori, catatan, dan tanggal
- Ubah dan hapus transaksi
- Ringkasan laba bersih per bulan
- Grafik pemasukan vs pengeluaran 6 bulan terakhir
- Ekspor laporan bulanan ke file CSV (bisa dibuka di Excel / Google Sheets)
- Data tersimpan lokal, tetap ada setelah aplikasi ditutup

## Teknologi

- Kotlin
- Jetpack Compose + Material 3 (antarmuka)
- Room (database lokal)
- ViewModel + StateFlow (pengelolaan state)
- KSP

## Cara menjalankan

1. Buka project di Android Studio.
2. Tunggu Gradle Sync selesai.
3. Jalankan di emulator atau HP Android (minimal Android 7.0 / API 24).

## Pembelajaran

Bisa mencari kesalahan terhadap syntax yang di ketik, dan mempelajari error terhadap syntax

## Pembuat
Dafa Syahdan Maulana - syahdandafa@gmail.com
