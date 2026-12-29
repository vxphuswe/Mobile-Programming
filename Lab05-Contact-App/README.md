# LAB 5.2 – Jetpack Compose · Contact App V2

<p>
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white">
  <img alt="Material 3" src="https://img.shields.io/badge/Material%203-UI-3DA9FC">
  <img alt="Room" src="https://img.shields.io/badge/Room%20DB-2.8.5-4CAF50">
  <img alt="MVVM" src="https://img.shields.io/badge/Architecture-MVVM%20%2B%20LiveData-FF9F43">
  <img alt="Android" src="https://img.shields.io/badge/Tested%20on-Android%2015%20(API%2035)-3DDC84?logo=android&logoColor=white">
</p>

| | |
|---|---|
| **Môn học** | Mobile Programming – Lập trình di động |
| **Bài** | LAB 5.2 – Contact App V2 (Local Database, Camera & MVVM) |
| **Họ tên** | Võ Xuân Phú |
| **MSSV** | 24090006 |
| **UI Framework** | Jetpack Compose (Kotlin) |
| **Database** | Room (SQLite) – `contact_database` / bảng `contacts` |
| **GitHub** | https://github.com/vxphuswe/Mobile-Programming/tree/main/Lab05-Contact-App |
| **Video demo** | [▶ Xem video demo (3:38 · 1080p)](https://github.com/vxphuswe/Mobile-Programming/blob/main/Lab05-Contact-App/demo/Lab5.2_VoXuanPhu_24090006.mp4) |

**Contact App V2** là ứng dụng quản lý danh bạ 4 màn hình (**Main – Detail – Add – Edit**), xây dựng bằng **Jetpack Compose + Material 3**, áp dụng kiến trúc **MVVM** với **Room**, **DAO**, **Repository**, **LiveData** và **ViewModel**, tích hợp chụp ảnh đại diện lưu trữ lâu dài qua **FileProvider** và **Camera API (Activity Result)**.

---

## Mục lục

1. [Ảnh màn hình](#1-ảnh-màn-hình)
2. [Kiến trúc MVVM & luồng Camera](#2-kiến-trúc-mvvm--luồng-camera)
3. [Hướng dẫn cài đặt và chạy](#3-hướng-dẫn-cài-đặt-và-chạy)
4. [Cấu trúc project](#4-cấu-trúc-project)
5. [Các task đã hoàn thành (100 điểm)](#5-các-task-đã-hoàn-thành)
6. [Chức năng mở rộng (Task 7)](#6-chức-năng-mở-rộng-task-7)
7. [Kiểm thử (TC01–TC15)](#7-kiểm-thử-tc01tc15)
8. [Minh chứng Database Inspector](#8-minh-chứng-database-inspector)
9. [Mẫu nộp bài Facebook](#9-mẫu-nộp-bài-facebook)

---

## 1. Ảnh màn hình

*(Chụp và lưu vào thư mục `screenshots/` sau khi chạy trên máy ảo Pixel 6 API 35)*

| Main | Contact Details | Add Contact | Edit Contact |
|:---:|:---:|:---:|:---:|
| ![Main](screenshots/01-main.png) | ![Details](screenshots/02-detail.png) | ![Add](screenshots/03-add.png) | ![Edit](screenshots/04-edit.png) |

| Database Inspector |
|:---:|
| ![Database Inspector](screenshots/05-database-inspector.png) |

**Các mốc trong video demo (`3:38` · 1080p · có nhạc nền nhẹ):**
- `0:00` Intro · `0:06` Sơ đồ MVVM + LiveData · `0:14` Camera FileProvider + Code `Contact.kt` / `ContactDao.kt`
- `0:22` Demo 1: `Load samples`, Search (`Alex`, `0901110104`), Filter, Sort, Dark Mode
- `1:11` Demo 2: Validation (`TC02`), chụp Camera (`TC09`), hủy Retake (`TC11`), thêm `Bao Nguyen`
- `2:10` Demo 3: Detail `ID: 6` (`TC03`), Call Dialer (`TC14`), Edit giữ nguyên `ID: 6` (`TC04`)
- `2:47` Demo 4: Delete Cancel (`TC06`), xóa `Minh Hoang` (`TC05`), Force-stop & mở lại (`TC12`)
- `3:20` Database Inspector (snapshot SQLite thật trước/sau CRUD) · `3:31` Tổng kết 7/7 task

---

## 2. Kiến trúc MVVM & luồng Camera

```mermaid
flowchart TD
    UI["Compose UI (4 màn hình)<br/>Main · Detail · Add · Edit<br/>observeAsState()"]
    VM["ContactViewModel (Shared)<br/>ViewModelProvider.Factory<br/>LiveData · MediatorLiveData · switchMap"]
    REPO["ContactRepository<br/>Lớp truy cập dữ liệu duy nhất"]
    DAO["ContactDao<br/>@Insert · @Update · @Delete · @Query"]
    DB["Room / SQLite<br/>contact_database → contacts"]

    UI -- "Hành động người dùng" --> VM
    VM -- "viewModelScope + Dispatchers.IO" --> REPO
    REPO --> DAO
    DAO --> DB
    DB -. "LiveData tự phát thay đổi" .-> DAO
    DAO -.-> REPO
    REPO -.-> VM
    VM -. "Compose tự recompose" .-> UI
```

**Cơ chế Room + LiveData + Compose tự cập nhật UI:**
- `ContactDao` trả về `LiveData<List<Contact>>` (`getAllContacts()`, `searchContacts(query)`) và `LiveData<Contact?>` (`getById(id)`).
- Mọi thao tác ghi (`insert`, `update`, `delete`, `updateFavorite`) chạy bất đồng bộ bằng coroutine trên `Dispatchers.IO` — **không dùng `allowMainThreadQueries()`**.
- Khi dữ liệu trong bảng `contacts` thay đổi, Room tự phát lại danh sách/bản ghi mới qua `LiveData`.
- Trên Compose, `observeAsState()` chuyển `LiveData` thành Compose `State`, giúp màn hình tự động **recompose** ngay lập tức mà không cần tải lại thủ công.
- Khi lưu/sửa/xóa, UI chờ `operationEvent` (`Saved` / `Updated` / `Deleted`) rồi mới điều hướng.

**Luồng chụp ảnh đại diện (FileProvider + Activity Result API):**

```mermaid
flowchart LR
    A["Tạo tệp duy nhất<br/>filesDir/avatars/avatar_*.jpg"] --> B["FileProvider.getUriForFile()<br/>(exported=false, avatars/)"]
    B --> C["TakePicture().launch(uri)<br/>Lưu pendingCameraPath bằng rememberSaveable"]
    C -- "Thành công" --> D["Xem trước ảnh<br/>Chỉ lưu path vào Room khi bấm Lưu"]
    C -- "Hủy" --> E["Xóa file tạm<br/>Giữ nguyên ảnh cũ"]
```

---

## 3. Hướng dẫn cài đặt và chạy

**Yêu cầu:**
- Android Studio bản mới (đã cài Android SDK API 37, JDK 21/25).
- Máy ảo hoặc thiết bị Android **7.0 trở lên (API 24+)**, đã cấu hình sẵn **Pixel 6 – API 35**.

**Các bước chạy:**
1. Mở Android Studio → **File › Open** → chọn thư mục project `ContactApp`.
2. Chờ **Gradle Sync** hoàn tất.
3. Chọn máy ảo **Pixel 6 API 35** rồi bấm **Run ▶** (`Shift + F10`).
4. Ở màn hình trống ban đầu, bấm **Load samples** (hoặc menu `⋮` → **Load sample contacts**) để nạp 5 liên hệ mẫu giả định (bắt đầu bằng `090...`).

**Lưu ý khi build từ dòng lệnh PowerShell:**
```powershell
$env:JAVA_HOME = 'D:\Android\Android Studio\jbr'
.\gradlew.bat assembleDebug testDebugUnitTest --no-daemon
```

---

## 4. Cấu trúc project

```
app/src/main/java/com/example/contactapp/
├── MainActivity.kt                  # Tạo singleton DB, Repository, shared ViewModel via Factory, theme
├── data/
│   ├── entity/Contact.kt            # @Entity("contacts") + initials + danh sách nhóm
│   ├── dao/ContactDao.kt            # @Insert, @Update, @Delete, LiveData queries, search bound param
│   ├── database/ContactDatabase.kt  # RoomDatabase singleton ("contact_database")
│   └── repository/ContactRepository.kt
├── viewmodel/
│   └── ContactViewModel.kt          # LiveData switchMap/MediatorLiveData, events, stats, Factory
├── utils/
│   ├── CameraHelper.kt              # FileProvider URI, lưu/xóa filesDir/avatars, đọc bitmap + EXIF
│   ├── ContactValidator.kt          # Kiểm tra họ tên, số điện thoại (giữ số 0 đầu), email
│   └── ExternalIntents.kt           # ACTION_DIAL, ACTION_SENDTO (smsto:, mailto:)
└── ui/
    ├── theme/{Color,Theme,Type}.kt  # Material 3 Light/Dark theme
    ├── AppNavigation.kt             # NavHost: main, detail/{id}, add, edit/{id}
    ├── ContactItem.kt               # ContactAvatar + dòng liên hệ
    ├── ContactFormContent.kt        # Form dùng chung cho Add & Edit
    ├── MainScreen.kt                # Danh sách, tìm kiếm, thống kê, filter chip, sort, FAB
    ├── DetailScreen.kt              # Chi tiết, Call/SMS/Email, Edit, xác nhận Delete
    ├── AddContactScreen.kt          # Thêm mới, chụp ảnh / chọn ảnh thư viện, cảnh báo trùng số
    └── EditContactScreen.kt         # Sửa theo ID, giữ ảnh cũ nếu hủy
app/src/main/res/
├── xml/file_paths.xml               # <files-path name="avatars" path="avatars/" />
└── drawable/ic_*.xml                # Vector icons gọn nhẹ (không dùng material-icons-extended)
app/src/test/java/com/example/contactapp/
└── ContactValidatorTest.kt          # Unit test kiểm tra validate, normalize SĐT, initials
```

---

## 5. Các task đã hoàn thành

| Task | Điểm | Nội dung thực hiện | Trạng thái |
|---|---:|---|:---:|
| **Task 1 – Application flow** | 15 | 4 màn hình `main`, `detail/{id}`, `add`, `edit/{id}` với Navigation Compose, chỉ truyền `id`. | ✅ |
| **Task 2 – Room Entity & Database** | 15 | `contacts` table, `phoneNumber` kiểu `String` giữ số `0` đầu, singleton `contact_database`, không dùng `allowMainThreadQueries()`. | ✅ |
| **Task 3 – DAO & CRUD** | 20 | `@Insert`, `@Update`, `@Delete`, `getAllContacts()`, `getById(id)`, `searchContacts(query)` dùng bound parameter. | ✅ |
| **Task 4 – Repository, LiveData, ViewModel** | 20 | Tách đủ 4 tầng MVVM, truyền `Repository` qua `ViewModelProvider.Factory`, UI chỉ quan sát `LiveData` và chờ event trước khi quay lại. | ✅ |
| **Task 5 – Camera avatar** | 15 | `FileProvider` giới hạn `filesDir/avatars/`, `ActivityResultContracts.TakePicture()`, `rememberSaveable` giữ path khi xoay màn hình, xóa ảnh tạm khi hủy, giữ ảnh cũ khi chỉnh sửa thất bại/hủy, xử lý xoay EXIF. | ✅ |
| **Task 6 – Search, validation, external apps** | 10 | Tìm theo tên/SĐT, validate trim họ tên/SĐT/email, hộp thoại xác nhận xóa, mở `ACTION_DIAL`, `smsto:`, `mailto:` bắt `ActivityNotFoundException`. | ✅ |
| **Task 7 – Extensions** | 5 | Xem mục 6 bên dưới (6 chức năng mở rộng). | ✅ |

---

## 6. Chức năng mở rộng (Task 7)

1. **Favorites** – Đánh dấu yêu thích trên từng dòng & trang chi tiết, lọc nhanh theo `Favorites`.
2. **Groups** – Phân loại nhóm (`General`, `Family`, `Friends`, `Work`, `Classmate`) và lọc bằng `FilterChip`.
3. **Sorting** – Sắp xếp `A → Z`, `Z → A`, `Favorites first`, `Newest first`.
4. **Dark / Light Mode** – Nút chuyển đổi trên thanh tiêu đề, lưu lựa chọn bằng `SharedPreferences`.
5. **Gallery Avatar** – Chọn ảnh từ thư viện (`PickVisualMedia`) và sao chép vào `filesDir/avatars/` để lưu lâu dài.
6. **Duplicate Phone Detection & Statistics** – Cảnh báo khi trùng số điện thoại (so sánh chuẩn hóa bỏ dấu cách/gạch nối) và thanh thống kê `Total / Favorites / Photos`.

---

## 7. Kiểm thử (TC01–TC15)

| ID | Kiểm thử | Kết quả mong đợi |
|---|---|---|
| TC01 | Thêm liên hệ mới | Lưu vào bảng `contacts` trong Room |
| TC02 | Để trống họ tên | Báo lỗi validation inline, không lưu |
| TC03 | Mở chi tiết | Hiển thị đúng liên hệ theo `id` đã chọn |
| TC04 | Chỉnh sửa liên hệ | Giữ nguyên `id`, cập nhật dữ liệu trong cùng dòng |
| TC05 | Xóa liên hệ | Xóa khỏi DB và tự biến mất trên Main |
| TC06 | Hủy hộp thoại xóa | Danh bạ không thay đổi |
| TC07 | Tìm theo tên | Chỉ hiện các dòng khớp tên |
| TC08 | Tìm theo số điện thoại | Chỉ hiện các dòng khớp SĐT (kể cả số `0` đầu) |
| TC09 | Chụp ảnh đại diện | Xem trước ảnh mới |
| TC10 | Thay ảnh đại diện | Lưu ảnh mới, xóa file ảnh cũ sau khi update thành công |
| TC11 | Hủy chụp ảnh | Xóa file tạm, giữ nguyên ảnh cũ |
| TC12 | Đóng và mở lại app | Danh bạ và ảnh vẫn còn nguyên |
| TC13 | Xoay màn hình | Không mất dữ liệu đang nhập, không ghi trùng (nhờ `isSaving`) |
| TC14 | Bấm Call / SMS / Email | Mở ứng dụng ngoài tương ứng hoặc hiện Snackbar nếu thiếu app |
| TC15 | Database thay đổi | `LiveData` tự động refresh giao diện Compose |

---

## 8. Minh chứng Database Inspector

1. Chạy app trên máy ảo **Pixel 6 API 35**.
2. Trong Android Studio: **View › Tool Windows › App Inspection › Database Inspector**.
3. Chọn tiến trình `com.example.contactapp` → mở `contact_database` → bảng `contacts`.
4. Chụp ảnh trước và sau khi thực hiện thêm/sửa/xóa để làm minh chứng báo cáo & video.

---

## 9. Mẫu nộp bài Facebook

```text
LAB 5.2 – Contact App V2
#VoXuanPhu #24090006 #Lab5 #RoomDatabase #MVVM
UI framework: Jetpack Compose
Language: Kotlin
Completed tasks: Task 1–7 (Flow, Room Entity/DB, DAO CRUD, MVVM/LiveData, Camera FileProvider, Search/Validation/Intents, Extensions)
Additional features: 1. Favorites  2. Groups  3. Sorting  4. Dark Mode  5. Gallery Avatar  6. Duplicate Detection & Statistics
GitHub repository: https://github.com/vxphuswe/Mobile-Programming/tree/main/Lab05-Contact-App
Demo video: https://github.com/vxphuswe/Mobile-Programming/blob/main/Lab05-Contact-App/demo/Lab5.2_VoXuanPhu_24090006.mp4
```

---

<p align="center"><i>Võ Xuân Phú · 24090006 · Mobile Programming – LAB 5.2 · Jetpack Compose</i></p>
