# Tugas 4 - State Management & MVVM (My Profile App)

**Nama Mahasiswa:** Anisah Octa Rohila  
**NIM:** 123140137

## 📋 Deskripsi Proyek

Aplikasi profil interaktif yang dibangun menggunakan Compose Multiplatform. Proyek ini mendemonstrasikan penerapan arsitektur Model-View-ViewModel (MVVM), pengelolaan UI State menggunakan StateFlow, dan penerapan State Hoisting untuk membuat komponen UI yang reusable dan stateless.

## ✨ Fitur Utama

- **MVVM Architecture**: Pemisahan logika bisnis dari UI menggunakan ProfileViewModel dan ProfileUiState data class.
- **Edit Profile Feature**: Form interaktif untuk mengubah nama dan bio menggunakan konsep State Hoisting pada komponen TextField.
- **Dark Mode Toggle**: Fitur pergantian tema terang/gelap yang state-nya disimpan dan dikelola dengan aman oleh ViewModel.

## 🛠️ Tech Stack

- Kotlin
- Compose Multiplatform
- ViewModel
- Coroutines/StateFlow

## 📸 Screenshots

| Screenshot | Deskripsi |
|------------|-----------|
| ![Profile View Awal](assets/ss1.png) | Menampilkan halaman profil awal saat aplikasi baru dibuka. |
| ![Edit Form](assets/ss2.png) | Menampilkan form input saat mode edit diaktifkan. |
| ![Profile View Setelah Edit](assets/ss3.png) | Menampilkan perubahan data profil secara real-time setelah disimpan. |
| ![Dark Mode](assets/ss4.png) | Menampilkan aplikasi saat switch Dark Mode dihidupkan. |
