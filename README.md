# Notes App

**Nama:** Anisah Octa Rohila  
**NIM:** 123140137  
**Kelas:** Pengembangan Aplikasi Mobile RB  

## Deskripsi Aplikasi

Notes App adalah aplikasi mobile berbasis Android yang dirancang untuk membantu pengguna dalam mengelola catatan harian. Aplikasi ini dibangun menggunakan Kotlin dan Jetpack Compose, dengan fokus pada navigasi antar layar yang lancar sesuai tugas praktikum minggu 5.

## Fitur Utama

- **Bottom Navigation**: Navigasi dengan 3 tab utama yaitu Notes, Favorites, dan Profile.
- **Navigasi Detail Catatan**: Dari daftar catatan ke detail catatan dengan passing noteId.
- **Tambah Catatan**: Menggunakan Floating Action Button (FAB) untuk menambah catatan baru.
- **Edit Catatan**: Fitur untuk mengedit catatan yang sudah ada.
- **Back Navigation**: Navigasi kembali yang berfungsi dengan benar di seluruh aplikasi.

## Checklist Implementasi Rubrik

✅ **Bottom Navigation (25%)**: Sealed class, NavigationBar, item tabs, selected state, Scaffold dengan bottomBar.
✅ **Navigation with Arguments (25%)**: Route dengan `{noteId}`, passing data ke NoteDetailScreen & EditNoteScreen.
✅ **Navigation Flow (20%)**: `navigate()` antar layar dan `popBackStack()` berfungsi.
✅ **Code Structure (20%)**: Folder `navigation/`, `screens/`, dan `components/` sudah lengkap, routes terpusat.
✅ **Documentation (10%)**: README, Screenshots, Navigation flow diagram, dan Video Demo tersedia.
✅ **BONUS (+10%)**: Navigation Drawer terimplementasi (Menu Hamburger).

## Teknologi yang Digunakan

- **Kotlin**: Bahasa pemrograman utama untuk pengembangan aplikasi Android.
- **Jetpack Compose**: Framework UI modern untuk membangun antarmuka pengguna yang deklaratif.
- **Navigation Component**: Komponen untuk mengelola navigasi antar layar dalam aplikasi.

## Struktur Folder

- `navigation/`: Berisi kode terkait navigasi aplikasi, seperti definisi route dan NavHost.
- `screens/`: Berisi komponen layar utama seperti NotesScreen, FavoritesScreen, ProfileScreen, dan NoteDetailScreen.
- `components/`: Berisi komponen UI reusable seperti NoteItem, FAB, dan BottomNavigationBar.

## Screenshot Aplikasi

Berikut adalah beberapa screenshot dari aplikasi Notes App:

<table>
  <tr>
    <td width="50%">
      <img src="assets/ss1.jpeg" alt="Membuat catatan baru"/>
      <br/><center><b>1. Membuat catatan baru</b></center>
    </td>
    <td width="50%">
      <img src="assets/ss2.jpeg" alt="Catatan saya"/>
      <br/><center><b>2. Catatan saya (Semua catatan)</b></center>
    </td>
  </tr>
  <tr>
    <td>
      <img src="assets/ss3.jpeg" alt="Profil"/>
      <br/><center><b>3. Profil</b></center>
    </td>
    <td>
      <img src="assets/ss4.jpeg" alt="Menu aplikasi"/>
      <br/><center><b>4. Menu aplikasi (Sidebar/Drawer)</b></center>
    </td>
  </tr>
  <tr>
    <td>
      <img src="assets/ss5.jpeg" alt="Catatan favorit"/>
      <br/><center><b>5. Catatan favorit</b></center>
    </td>
    <td>
      <img src="assets/ss6.jpeg" alt="Detail catatan"/>
      <br/><center><b>6. Detail catatan</b></center>
    </td>
  </tr>
</table>

## Navigation Flow

Aplikasi menggunakan bottom navigation untuk berpindah antara tiga tab utama: Notes, Favorites, dan Profile. Dari layar Notes, pengguna dapat menekan item catatan untuk navigasi ke NoteDetailScreen dengan passing noteId. FAB di layar Notes memungkinkan navigasi ke layar tambah catatan. Navigasi kembali diimplementasikan dengan benar menggunakan Navigation Component, memungkinkan pengguna kembali ke layar sebelumnya tanpa masalah.

```mermaid
graph TD
    A[App Navigation] --> B[Modal Navigation Drawer]
    B --> C{Bottom Navigation}
    
    C -->|Tab 1| D[Note List Screen]
    C -->|Tab 2| E[Favorites Screen]
    C -->|Tab 3| F[Profile Screen]
    
    D -->|FAB Click| G[Add Note Screen]
    D -->|Note Click| H[Note Detail Screen]
    E -->|Note Click| H
    
    H -->|Edit Click| I[Edit Note Screen]
    
    G -.->|popBackStack| D
    H -.->|popBackStack| D
    H -.->|popBackStack| E
    I -.->|popBackStack| H
```

## Video Demo 

> Video demo terkait aplikasi dapat dilihat pada tautan berikut: [Link Video](https://drive.google.com/file/d/1GlbaDXgXBwQDACgrdyn_zDLEpuKmw8iO/view?usp=drivesdk)

## Cara Menjalankan Project

1. Pastikan Anda memiliki Android Studio terinstal di perangkat Anda.
2. Clone atau download project ini ke direktori lokal.
3. Buka project di Android Studio.
4. Sinkronkan project dengan Gradle.
5. Jalankan aplikasi pada emulator atau perangkat Android yang terhubung.
   - Gunakan run configuration dari toolbar Android Studio atau jalankan perintah berikut di terminal:
     ```
     .\gradlew.bat :composeApp:assembleDebug
     ```
