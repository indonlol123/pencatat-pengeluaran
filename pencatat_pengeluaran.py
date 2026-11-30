#!/usr/bin/env python3
"""Pencatat Pengeluaran Harian (CLI, Bahasa Indonesia).

Aplikasi baris perintah sederhana untuk mencatat pengeluaran harian.
Data disimpan di pengeluaran.json (satu berkas per folder kerja).
Tidak butuh pustaka tambahan, cukup Python 3.8+.

Contoh pemakaian:
    python pencatat_pengeluaran.py tambah 15000 "makan siang" --kategori makanan
    python pencatat_pengeluaran.py tambah 25000 bensin --kategori transport
    python pencatat_pengeluaran.py daftar
    python pencatat_pengeluaran.py total
    python pencatat_pengeluaran.py total --kategori makanan
"""

import argparse
import json
import os
import sys
from datetime import date

BERKAS_DATA = os.path.join(os.path.dirname(os.path.abspath(__file__)), "pengeluaran.json")


def muat_data():
    """Baca semua catatan dari berkas JSON. Kembalikan list kosong kalau belum ada."""
    if not os.path.exists(BERKAS_DATA):
        return []
    with open(BERKAS_DATA, "r", encoding="utf-8") as f:
        return json.load(f)


def simpan_data(catatan):
    """Tulis semua catatan ke berkas JSON."""
    with open(BERKAS_DATA, "w", encoding="utf-8") as f:
        json.dump(catatan, f, ensure_ascii=False, indent=2)


def format_rupiah(nilai):
    """Format angka menjadi string rupiah, misal 15000 -> Rp15.000."""
    return "Rp{:,.0f}".format(nilai).replace(",", ".")


def cmd_tambah(args):
    catatan = muat_data()
    entri = {
        "tanggal": str(date.today()),
        "jumlah": args.jumlah,
        "kategori": args.kategori,
        "keterangan": args.keterangan,
    }
    catatan.append(entri)
    simpan_data(catatan)
    print("Tercatat: {} | {} | {}".format(
        format_rupiah(args.jumlah), args.kategori, args.keterangan))


def cmd_daftar(args):
    catatan = muat_data()
    if args.kategori:
        catatan = [c for c in catatan if c["kategori"] == args.kategori]
    if not catatan:
        print("Belum ada catatan pengeluaran.")
        return
    total = 0
    print("{:<12} {:>12}  {:<14} {}".format("Tanggal", "Jumlah", "Kategori", "Keterangan"))
    print("-" * 60)
    for c in catatan:
        print("{:<12} {:>12}  {:<14} {}".format(
            c["tanggal"], format_rupiah(c["jumlah"]), c["kategori"], c["keterangan"]))
        total += c["jumlah"]
    print("-" * 60)
    print("Total: {}".format(format_rupiah(total)))


def cmd_total(args):
    catatan = muat_data()
    if args.kategori:
        catatan = [c for c in catatan if c["kategori"] == args.kategori]
    if not catatan:
        print("Belum ada catatan pengeluaran.")
        return
    per_kategori = {}
    for c in catatan:
        per_kategori[c["kategori"]] = per_kategori.get(c["kategori"], 0) + c["jumlah"]
    print("Total pengeluaran per kategori:")
    for kategori in sorted(per_kategori):
        print("  {:<14} {}".format(kategori, format_rupiah(per_kategori[kategori])))
    print("Total semua: {}".format(format_rupiah(sum(per_kategori.values()))))


def main(argv=None):
    parser = argparse.ArgumentParser(
        description="Pencatat Pengeluaran Harian (CLI, Bahasa Indonesia).")
    sub = parser.add_subparsers(dest="perintah", required=True)

    p_tambah = sub.add_parser("tambah", help="Catat satu pengeluaran baru.")
    p_tambah.add_argument("jumlah", type=int, help="Jumlah dalam rupiah, misal 15000.")
    p_tambah.add_argument("keterangan", help="Keterangan pengeluaran, misal 'makan siang'.")
    p_tambah.add_argument("--kategori", default="lainnya",
                          help="Kategori, misal makanan, transport, pulsa (default: lainnya).")
    p_tambah.set_defaults(func=cmd_tambah)

    p_daftar = sub.add_parser("daftar", help="Tampilkan semua catatan pengeluaran.")
    p_daftar.add_argument("--kategori", help="Tampilkan hanya kategori tertentu.")
    p_daftar.set_defaults(func=cmd_daftar)

    p_total = sub.add_parser("total", help="Tampilkan total pengeluaran per kategori.")
    p_total.add_argument("--kategori", help="Hitung total hanya kategori tertentu.")
    p_total.set_defaults(func=cmd_total)

    args = parser.parse_args(argv)
    args.func(args)


if __name__ == "__main__":
    sys.exit(main())
