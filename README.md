# Manajemen Stok Toko

Aplikasi Android (Kotlin + Jetpack Compose + Room) untuk mengelola stok barang, pesanan pelanggan, riwayat transaksi, dan backup/restore data.

## Fitur

- **Tambah Produk** — nama, kategori, harga satuan, harga paket, isi per paket, satuan, stok awal.
- **Daftar Produk** — pencarian, lihat stok & harga, ubah stok/harga, hapus produk.
- **Buat Pesanan** — pilih produk (satuan atau paket), keranjang, diskon, catatan, struk.
- **Riwayat Pesanan** — pencarian, lihat struk, bagikan struk, hapus pesanan.
- **Backup & Restore** — export/import data JSON lewat `ACTION_SEND` / file picker.
- **Data Contoh** — tombol untuk menambah 3 produk contoh.

## Teknologi

| Komponen | Versi |
|---|---|
| Kotlin | 1.9.10 |
| AGP | 8.1.4 |
| Gradle | 8.2 |
| compileSdk / targetSdk | 34 |
| minSdk | 24 |
| Jetpack Compose | BOM 2023.10.01 |
| Navigation Compose | 2.7.5 |
| Room | 2.6.0 |
| Gson | 2.10.1 |

## Struktur

```
app/src/main/java/com/toko/stokmanager/
├── MainActivity.kt
├── data/        Entitas, DAO, AppDatabase
├── viewmodel/   StokViewModel
├── ui/theme/    Tema Material 3
├── ui/navigation/ AppNavigation
├── ui/screens/  Home, AddProduct, ProductList, CreateOrder, OrderHistory, Settings
└── util/        FileHelper (backup JSON & struk)
```

## Build

Buka folder ini di **Android Studio Hedgehog (2023.1.1)** atau lebih baru, lalu:

```
./gradlew assembleDebug
```

APK akan berada di `app/build/outputs/apk/debug/app-debug.apk`.

Atau lewat menu: **Build → Generate Signed Bundle / APK** untuk release.

## Push ke GitHub

```bash
cd stokmanager
git init
git add .
git commit -m "Initial commit: Aplikasi Manajemen Stok Toko"
git remote add origin https://github.com/<username>/<repo>.git
git branch -M main
git push -u origin main
```

> Pastikan `local.properties` tidak ikut ter-commit (sudah ada di `.gitignore`).

## Catatan

Semua data disimpan lokal di perangkat menggunakan Room Database (`stok_database`). Tidak memerlukan server atau koneksi internet saat dipakai.
