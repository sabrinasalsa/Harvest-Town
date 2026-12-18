# 🌾 Harvest Town: Tales of the Valley

Game simulasi pertanian 2D berbasis **Java Swing** dan **MySQL/JDBC** dengan 3 peta utama: **Farm**, **Village**, dan **Whispering Forest**.

---

## 👥 Anggota Kelompok

| Nama | NIM |
|---|---|
| `[ LALU MOH HABIB ADRIAN MAULANA]` | `[F1D02410066]` |
| `[SABRINA SALSABILA]` | `[F1D02410093]` |
| `[ANNISA MAKARIMA AHLAQ]` | `[F1D02410106]` |

---

## 🗺️ Sitemap & Alur Navigasi

```mermaid
flowchart TD
    Menu["🏠 Main Menu (Start / Load)"] --> Farm["🌱 Farm (Map Awal)"]
    Farm -->|"Selesaikan Quest Clara (3 Tomat)"| Village["🏘️ Village (Portal Kanan Farm)"]
    Village -->|"Selesaikan Quest Oliver (5 Padi)"| Forest["🌲 Whispering Forest (Portal Kanan Village)"]

    Village -->|"Tekan E di Toko / Oliver"| Shop["🛒 Toko Oliver (Beli & Jual)"]
    Farm -->|"Tekan I / Q"| UI["🎒 Inventori / 📜 Quest"]
    Village -->|"Tekan I / Q"| UI
    Forest -->|"Tekan I / Q"| UI
```

---

## 🎮 Alur Permainan

1. **Farm**: Tanam, siram, dan panen tanaman (**Padi**, **Jagung**, **Tomat**). Bicara dengan **Clara** untuk mengambil quest **Panen Tomat** (3 Tomat → hadiah Rp 60 & **membuka kunci Village**).
2. **Village**: Masuk lewat portal di sisi kanan Farm. Kunjungi **Toko Oliver** (tekan `E` di depan bangunan toko atau bicara dengan Oliver) untuk membeli benih dan menjual hasil panen. Selesaikan quest **Kunci Hutan** (5 Padi → hadiah Rp 50 & **membuka kunci Whispering Forest**).
3. **Whispering Forest**: Masuk lewat portal di sisi kanan Village. Semua pohon di hutan dapat ditebang untuk mendapatkan **Kayu**, dan bunga liar dapat dipetik untuk mendapatkan **Bunga**. Selesaikan quest **Kayu untuk Rowan** (5 Kayu → hadiah Rp 80).

---


