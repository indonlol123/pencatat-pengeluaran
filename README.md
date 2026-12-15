# Pencatat Pengeluaran Harian

Aplikasi baris perintah (CLI) sederhana untuk mencatat pengeluaran harian,
berbahasa Indonesia. Dibuat dengan Python, hanya memakai pustaka standar
(tidak butuh instalasi tambahan).

## Cara memakai

```bash
# Catat pengeluaran
python pencatat_pengeluaran.py tambah 15000 "makan siang" --kategori makanan
python pencatat_pengeluaran.py tambah 25000 bensin --kategori transport

# Lihat semua catatan
python pencatat_pengeluaran.py daftar

# Lihat total per kategori
python pencatat_pengeluaran.py total
```

Data tersimpan di `pengeluaran.json` di folder yang sama.

## Perintah

| Perintah | Fungsi |
|----------|--------|
| `tambah <jumlah> <keterangan> [--kategori]` | Catat satu pengeluaran baru |
| `daftar [--kategori]` | Tampilkan semua catatan |
| `total [--kategori]` | Tampilkan total per kategori |

## Kebutuhan

- Python 3.8 atau lebih baru. Tidak ada dependensi lain.

## Lisensi

MIT

## Versi Android

Pencatat Pengeluaran juga tersedia sebagai aplikasi Android. Unduh APK dari [GitHub Releases](https://github.com/indonlol123/pencatat-pengeluaran/releases/latest), lalu pasang berkas `pencatat-pengeluaran-v1.0.0.apk`. Kode sumber Android dan cara build ulang ada di folder [`android/`](android/).
