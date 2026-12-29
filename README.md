# Mobile Programming – Lập trình di động (VNUK)

<p>
  <img alt="Java" src="https://img.shields.io/badge/Java-Android%20XML-ED8B00?logo=openjdk&logoColor=white">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white">
  <img alt="Flutter" src="https://img.shields.io/badge/Flutter-3.50.2-02569B?logo=flutter&logoColor=white">
  <img alt="React Native" src="https://img.shields.io/badge/React%20Native-Expo%20SDK%2058-61DAFB?logo=react&logoColor=black">
  <img alt="Room" src="https://img.shields.io/badge/Room%20DB-MVVM%20%2B%20LiveData-4CAF50">
</p>

| | |
|---|---|
| **Môn học** | Mobile Programming – Lập trình di động (VNUK) |
| **Sinh viên** | **Võ Xuân Phú** |
| **MSSV** | `24090006` |
| **GitHub** | https://github.com/vxphuswe/Mobile-Programming |

Repository tổng hợp toàn bộ các bài thực hành **Lab 01 → Lab 05** môn **Mobile Programming**.

---

## Danh sách các bài Lab

| Lab | Thư mục | Nền tảng / Công nghệ | Nội dung chính | Video / Repo lẻ |
|---|---|---|---|---|
| **Lab 01** | [`Lab01-HelloWorld/`](Lab01-HelloWorld/) | Android Native XML (Java) | Counter App với `TextView`, 3 `FloatingActionButton`, 4 cách bắt sự kiện click & giữ state khi xoay màn hình | — |
| **Lab 02** | [`Lab02-Mobile-Frameworks/`](Lab02-Mobile-Frameworks/) | Jetpack Compose · Flutter · React Native | Cùng 1 ứng dụng bộ đếm chạy trên máy ảo Android qua 3 framework, so sánh & ghi lại lỗi cài đặt | [Video](https://drive.google.com/file/d/12LJPRzEEXK4sv2iaydcAfxbUOGJCdtRj/view?usp=sharing) · [Repo cũ](https://github.com/vxphuswe/Lab02-Mobile-Frameworks) |
| **Lab 03** | [`Lab03-Smart-Calculator/`](Lab03-Smart-Calculator/) | Jetpack Compose (Kotlin, Material 3) | Smart Calculator phong cách Casio: 6 phép toán, lịch sử, tìm kiếm, Navigation Compose, Shared ViewModel, `SharedPreferences` | [Video](https://drive.google.com/file/d/15Ds0G8Cph0Jb7gD0aTUwjMzJMV6VHhy3/view?usp=sharing) · [Repo cũ](https://github.com/vxphuswe/Lab03-Smart-Calculator) |
| **Lab 04** | [`Lab04-Smart-Calculator-RN/`](Lab04-Smart-Calculator-RN/) | React Native + Expo SDK 58 (TypeScript) | Smart Calculator bản Aurora: Context + `useReducer`, React Navigation native-stack, AsyncStorage | — |
| **Lab 05** | [`Lab05-Contact-App/`](Lab05-Contact-App/) | Jetpack Compose (Kotlin) · Room · LiveData · MVVM | **Contact App V2**: 4 màn hình (`main`, `detail/{id}`, `add`, `edit/{id}`), CRUD Room, tìm kiếm bound param, Camera + `FileProvider`, `ACTION_DIAL`/`smsto:`/`mailto:`, Favorites/Groups/Sorting/Dark Mode | [Video (3:38)](https://github.com/vxphuswe/Mobile-Programming/blob/main/Lab05-Contact-App/demo/Lab5.2_VoXuanPhu_24090006.mp4) · [README](Lab05-Contact-App/README.md) |

---

## Xem nhanh Lab 05 – Contact App V2

| Main | Contact Details | Database Inspector (SQLite thật) |
|:---:|:---:|:---:|
| ![Main](Lab05-Contact-App/screenshots/01-main.png) | ![Details](Lab05-Contact-App/screenshots/02-detail.png) | ![DB](Lab05-Contact-App/screenshots/05-database-inspector.png) |

---

## Cấu trúc repository

```text
Mobile-Programming/
├── Lab01-HelloWorld/             # Lab 01 – Android XML (Java) Counter App
├── Lab02-Mobile-Frameworks/      # Lab 02 – HelloCompose, hello_flutter, HelloRN
├── Lab03-Smart-Calculator/       # Lab 03 – Smart Calculator (Jetpack Compose)
├── Lab04-Smart-Calculator-RN/    # Lab 04 – Smart Calculator Aurora (React Native)
├── Lab05-Contact-App/            # Lab 05 – Contact App V2 (Compose + Room + Camera + MVVM)
├── .gitignore
└── README.md
```

---

<p align="center"><i>Võ Xuân Phú · 24090006 · Mobile Programming (VNUK)</i></p>
