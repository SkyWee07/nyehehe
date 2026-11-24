# Sabrina Juice Mobile

Aplikasi Android native untuk pelanggan Sabrina Juice. Project ini dikembangkan dengan Kotlin dan Jetpack Compose sebagai bagian dari tugas mata kuliah Pemrograman Mobile.

> **Status proyek:** Prototipe frontend pelanggan. Build APK debug berhasil dibuat. Pengujian pada perangkat fisik dan integrasi backend masih menunggu.

## Ruang Lingkup

Aplikasi ini berfokus pada pengalaman pelanggan untuk melihat menu, memilih produk, meninjau keranjang, dan mengisi checkout. Aplikasi admin, dashboard penjualan, pengelolaan menu, dan fitur administrasi lainnya tidak termasuk dalam ruang lingkup project Android ini.

## Teknologi

- **Bahasa:** Kotlin
- **UI:** Jetpack Compose dengan Material 3
- **Build:** Gradle Wrapper dan Android Gradle Plugin
- **Minimum Android:** API 24 (Android 7.0)
- **Target SDK:** API 37, sesuai konfigurasi project saat ini

## Fitur yang Tersedia

- Katalog menu dengan data produk mock untuk prototipe.
- Pencarian produk dan filter kategori.
- Informasi harga serta penanda produk yang habis.
- Penambahan dan pengurangan kuantitas produk.
- Keranjang dengan subtotal dan total sementara.
- Form checkout lokal dengan validasi nama pelanggan.
- Layar konfirmasi dan status lokal yang menjelaskan bahwa pesanan belum dikirim dan nomor antrean belum tersedia.
- Informasi jam operasional toko: **17.00–22.00 WIB**.

Seluruh produk, harga, dan status ketersediaan pada prototipe masih menggunakan data contoh. Data WhatsApp toko masih berupa placeholder.

## Struktur Kode Utama

```text
app/src/main/java/com/kelompok1/sabrinajuicemobile/
├── MainActivity.kt
├── CustomerApp.kt
└── feature/
    ├── cart/
    │   └── CartScreen.kt
    ├── checkout/
    │   ├── CheckoutScreen.kt
    │   ├── CheckoutNotSentScreen.kt
    │   └── OrderConfirmationScreen.kt
    ├── menu/
    │   ├── MenuMockData.kt
    │   ├── MenuScreen.kt
    │   └── ShopInfo.kt
    └── orderstatus/
        ├── LocalOrder.kt
        └── OrderStatusScreen.kt
```

## Prasyarat Pengembangan

- Android Studio dengan dukungan project Kotlin dan Jetpack Compose.
- Android SDK yang sesuai dengan konfigurasi project.
- JDK yang kompatibel dengan Gradle dan Android Gradle Plugin project.
- Koneksi internet saat Gradle perlu mengunduh distribusi atau dependency.

## Mengambil Kode Project

Repository ini bersifat privat. Pastikan akun GitHub telah diberi akses oleh pemilik repository sebelum melakukan clone.

```bash
git clone https://github.com/mobile-pnm/project-ti-3c-01.git
cd project-ti-3c-01
git fetch origin
git switch --track origin/frontend
```

Buka folder hasil clone di Android Studio dan tunggu proses Gradle Sync selesai. Untuk mulai bekerja dari salinan branch `frontend` yang sudah tersedia secara lokal, gunakan `git switch frontend`.

## Build APK Debug

Dari root project—folder yang berisi `gradlew`, `settings.gradle.kts`, dan direktori `app`—jalankan:

```bash
./gradlew assembleDebug
```

Jika wrapper belum dapat dieksekusi di Linux:

```bash
chmod +x gradlew
./gradlew assembleDebug
```

APK debug akan dibuat di:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Untuk memasang ke perangkat Android melalui USB setelah perangkat terdeteksi dan USB debugging diotorisasi:

```bash
adb devices -l
./gradlew installDebug
```

Build APK debug terakhir yang dilaporkan berhasil. Perangkat fisik belum berhasil diuji karena koneksi ADB belum stabil/terdeteksi.

## Alur Penggunaan Lokal

1. Jelajahi katalog, cari produk, atau pilih kategori.
2. Tambahkan produk yang tersedia ke keranjang.
3. Ubah jumlah produk dan periksa subtotal serta total.
4. Isi nama pada checkout; nomor WhatsApp dan catatan bersifat opsional.
5. Lihat konfirmasi dan status lokal.

Alur ini berjalan menggunakan state dan data lokal pada sesi aplikasi. Referensi demo bukan ID pesanan atau nomor antrean sungguhan. Aplikasi belum mengirim pesanan ke toko.

## Konfigurasi Informasi Toko

Jam operasional dan placeholder kontak berada di:

```text
app/src/main/java/com/kelompok1/sabrinajuicemobile/feature/menu/ShopInfo.kt
```

Nomor WhatsApp dapat diisi pada konstanta `whatsappNumber` setelah kelompok menyepakati nomor toko yang boleh ditampilkan. Jangan menambahkan nomor pribadi atau kredensial tanpa persetujuan pemiliknya.

## Status Integrasi Backend

Integrasi backend belum dilakukan. Sebelum menghubungkan aplikasi, tim perlu menyepakati kontrak API, termasuk:

- Base URL HTTPS.
- Endpoint dan metode untuk katalog, pengiriman pesanan, serta status pesanan.
- Contoh format JSON request dan response.
- Validasi data, nilai status pesanan, dan penanganan kegagalan.

Data produk mock dan layar konfirmasi/status lokal perlu disesuaikan setelah kontrak tersebut tersedia. Sampai saat itu, UI secara sengaja menyatakan bahwa pesanan belum dikirim dan nomor antrean belum tersedia.

## Kolaborasi Git

Branch `frontend` digunakan untuk pekerjaan frontend. Perubahan sebaiknya dicatat dengan format pesan commit:

```text
jenis(lingkup): deskripsi
```

Contoh:

```bash
git add app/src/main/java/com/kelompok1/sabrinajuicemobile/
git commit -m "feat(menu): perbarui tampilan katalog"
git push
```

Untuk perubahan yang dikerjakan pada branch fitur terpisah, ajukan Pull Request ke branch tujuan yang disepakati kelompok. Jangan memasukkan `local.properties`, file credential, token, password, keystore, atau konfigurasi IDE pribadi ke commit.

## Catatan Pengujian

Tahap berikutnya adalah menguji build dan alur interaksi pada perangkat fisik yang kompatibel (Android API 24 atau lebih baru), kemudian mencatat dan memperbaiki bug yang ditemukan. Uji lokal tidak mengonfirmasi keberhasilan pemesanan karena backend belum terhubung.
