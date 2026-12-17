# User Directory - Tugas Pertemuan 9 (Reactive Data Pipeline)

- NIM: 0102523033 (digit 3, tema **User Directory**)
- Nama: M. Ikmal
- Repository: https://github.com/ikmaale/UserDirectory-Tugas09

## Fitur
- Mengambil daftar user dari REST API dengan Retrofit
- Search nama/email secara reaktif (debounce 400 ms, tanpa tombol Submit)
- Filter berdasarkan company, digabung dengan search memakai `combine`
- State Loading, Refreshing, Success, Empty, Error, dan Retry
- Jika refresh gagal, data terakhir tetap tampil bersama pesan error
- Layar detail user

## Endpoint
`GET https://jsonplaceholder.typicode.com/users`

## Cara menjalankan
1. Buka folder ini di Android Studio (Ladybug atau lebih baru).
2. Tunggu Gradle Sync selesai (perlu internet).
3. Pilih emulator/HP dengan Android 7.0 (API 24) atau lebih baru, lalu klik Run.

Stack: Kotlin 2.0.21, AGP 8.7.3, Gradle 8.14.3, Compose BOM 2024.12.01, compileSdk 35.

## Arsitektur
```
Compose UI  ->  UsersViewModel  ->  UserRepository  ->  UserRemoteDataSource (Retrofit)
   ^  state (StateFlow)                            \->  UserLocalDataSource  (cache Flow)
```

## Struktur package
```
com.example.userdirectory
├── data/local        cache in-memory (StateFlow)
├── data/remote       Retrofit API, DTO, mapping
├── data/repository   kontrak + implementasi repository
├── domain            model User
├── ui/users          list, search, filter, ViewModel, UiState
├── ui/detail         detail user
├── AppContainer.kt   manual dependency injection
└── MainActivity.kt   NavHost
```

## Operator Flow
`debounce`, `map`, `distinctUntilChanged`, `combine`, `stateIn`

## Keterbatasan
Cache hanya di memori, jadi hilang bila proses aplikasi dimatikan.
