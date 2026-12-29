# LAB 3.2 – Jetpack Compose · Smart Calculator

<p>
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white">
  <img alt="Material 3" src="https://img.shields.io/badge/Material%203-UI-3DA9FC">
  <img alt="Navigation Compose" src="https://img.shields.io/badge/Navigation%20Compose-2.9.0-4CAF50">
  <img alt="ViewModel" src="https://img.shields.io/badge/Lifecycle%20ViewModel-2.11.1-FF9F43">
  <img alt="Android" src="https://img.shields.io/badge/Tested%20on-Android%2015%20(API%2035)-3DDC84?logo=android&logoColor=white">
</p>

| | |
|---|---|
| **Môn học** | Mobile Programming – Lập trình di động |
| **Bài** | LAB 3.2 – Jetpack Compose: Smart Calculator (UI, Lists, State, Navigation) |
| **Họ tên** | Võ Xuân Phú |
| **MSSV** | 24090006 |
| **Ngôn ngữ** | Kotlin |
| **GitHub** | https://github.com/vxphuswe/Lab03-Smart-Calculator |
| **Video demo** | [▶ Xem video demo (3:38)](https://drive.google.com/file/d/15Ds0G8Cph0Jb7gD0aTUwjMzJMV6VHhy3/view?usp=sharing) |

**Smart Calculator** là ứng dụng máy tính **phong cách Casio**, viết hoàn toàn bằng **Jetpack Compose + Material 3**. Ứng dụng có các chức năng:

- thực hiện 6 phép toán;
- báo lỗi khi nhập sai;
- lưu lịch sử phép tính, kể cả sau khi tắt app;
- xem chi tiết, dùng lại, xóa và chia sẻ kết quả;
- mở tài liệu tham khảo của từng phép toán.

Ba màn hình **Calculator – History – Detail** dùng chung một **Shared ViewModel**, nên dữ liệu luôn đồng bộ.

---

## Mục lục

1. [Ảnh màn hình](#1-ảnh-màn-hình)
2. [Video demo](#2-video-demo)
3. [Hướng dẫn cài đặt và chạy](#3-hướng-dẫn-cài-đặt-và-chạy)
4. [Cấu trúc project](#4-cấu-trúc-project)
5. [Các task đã hoàn thành](#5-các-task-đã-hoàn-thành)
6. [Chức năng mở rộng (Task 7)](#6-chức-năng-mở-rộng-task-7)
7. [Giải thích cơ chế State, List và Navigation](#7-giải-thích-cơ-chế-state-list-và-navigation)
8. [Kiểm thử](#8-kiểm-thử)
9. [Lỗi gặp phải và cách khắc phục](#9-lỗi-gặp-phải-và-cách-khắc-phục)

---

## 1. Ảnh màn hình

| Calculator | History | Detail |
|:---:|:---:|:---:|
| ![Calculator](screenshots/01-calculator.png) | ![History](screenshots/02-history.png) | ![Detail](screenshots/03-detail.png) |
| Nhập số, chọn phép toán, LCD hiển thị kết quả, danh sách *Phép tính gần đây* | Danh sách tùy chỉnh, tìm kiếm, sắp xếp, thống kê Σ/MAX/MIN | Chi tiết phép tính, các nút Reuse / Share / Tài liệu / Delete |

| Danh sách tĩnh (Phép toán) | Báo lỗi | Xác nhận xóa | Chế độ sáng |
|:---:|:---:|:---:|:---:|
| ![Operations](screenshots/04-operations.png) | ![Error](screenshots/05-error.png) | ![Delete](screenshots/06-delete-confirm.png) | ![Light](screenshots/07-light-mode.png) |

---

## 2. Video demo

🎬 **Link video:** [Google Drive – Lab3.2_VoXuanPhu_24090006.mp4](https://drive.google.com/file/d/15Ds0G8Cph0Jb7gD0aTUwjMzJMV6VHhy3/view?usp=sharing) · thời lượng **3:38** · 1080p · có nhạc nền nhẹ

| Thời gian | Nội dung |
|---|---|
| 0:00 | Giới thiệu – Smart Calculator, Jetpack Compose |
| 0:06 | **Phần 1 · Kiến trúc & State** – `CalculatorViewModel` (`mutableStateListOf`), hàm `calculate()` kiểm tra dữ liệu, lưu lịch sử bằng `SharedPreferences` |
| 0:30 | Sơ đồ **State & List**: một ViewModel → 3 màn hình, recompose, `rememberSaveable` |
| 0:42 | `NavHost` + hiệu ứng chuyển màn hình, route `detail/{id}`, `CalculationRow` với `combinedClickable` |
| 1:02 | **Phần 2 · Tính toán** – cộng, chia, số thập phân, lũy thừa, số âm; nút ⇄ đổi chỗ A/B |
| 1:28 | Kiểm tra lỗi: nhập `abc`, chia cho 0 → **MATH ERROR**, không lưu vào lịch sử |
| 1:43 | **Phần 3 · Danh sách** – danh sách tĩnh (Phép toán), danh sách tùy chỉnh (History), tìm kiếm & sắp xếp |
| 2:10 | **Phần 4 · Điều hướng & Detail** – sơ đồ Navigation, Calculator → History → Detail |
| 2:31 | Detail, **Share** (`ACTION_SEND`), **Tài liệu** (`ACTION_VIEW` mở Wikipedia), **Delete** đồng bộ 2 danh sách |
| 2:46 | **Phần 5 · Tiện ích** – AC · Reset (giữ lịch sử), nhấn giữ để xóa, Clear History, chế độ sáng |
| 3:08 | Tổng kết 7/7 task, lỗi đã xử lý, kết luận |

---

## 3. Hướng dẫn cài đặt và chạy

**Yêu cầu**

- Android Studio bản mới, đã cài Android SDK **API 37** (compileSdk).
- Máy ảo hoặc điện thoại Android **7.0 trở lên (API 24+)**.
- Đã thử trên **Pixel 6 – Android 15 (API 35)**.

**Các bước**

1. Clone repository:
   ```bash
   git clone https://github.com/vxphuswe/Lab03-Smart-Calculator.git
   ```
2. Mở Android Studio, chọn **File › Open**, chọn thư mục vừa clone, rồi chờ **Gradle Sync** xong.
3. Chọn máy ảo và bấm **Run ▶** (`Shift + F10`).
4. (Tùy chọn) Để app chạy mượt hơn trên máy ảo, chọn **Build › Select Build Variant › `release`**. Bản release đã được cấu hình ký bằng debug key nên chạy được ngay.

**Thư viện thêm** trong `app/build.gradle.kts`:

```kotlin
dependencies {
    implementation("androidx.navigation:navigation-compose:2.9.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1")
    // ... các thư viện Compose mặc định của template Empty Activity
}
```

**Cấu hình bản release:**

```kotlin
buildTypes {
    release {
        signingConfig = signingConfigs.getByName("debug")
        optimization { enable = false }   // tắt R8 tối ưu – tránh crash khi mở app
    }
}
```

---

## 4. Cấu trúc project

```
app/src/main/java/com/example/smartcalculator/
├── MainActivity.kt              # tạo Shared ViewModel (cấp Activity), áp dụng CasioTheme, gọi AppNavigation
├── model/
│   └── Calculation.kt           # data class Calculation + enum Operation (+ − × ÷ ^ %)
└── ui/
    ├── CalculatorViewModel.kt   # Shared ViewModel – single source of truth cho lịch sử
    ├── AppNavigation.kt         # NavHost, NavController, route "detail/{id}", hiệu ứng chuyển màn hình
    ├── CalculatorScreen.kt      # màn hình tính toán + danh sách "Phép tính gần đây" (dynamic list)
    ├── HistoryScreen.kt         # danh sách tùy chỉnh + tìm kiếm, sắp xếp, thống kê, Clear History
    ├── DetailScreen.kt          # chi tiết, Reuse, Share, mở tài liệu, Delete
    ├── OperationsScreen.kt      # danh sách tĩnh các phép toán được hỗ trợ
    ├── CalculationRow.kt        # composable dòng tùy chỉnh (combinedClickable: chạm / nhấn giữ)
    ├── CasioComponents.kt       # màn LCD, phím Casio, ô nhập, top bar dùng chung
    ├── CasioTheme.kt            # bảng màu Casio sáng / tối (CompositionLocal)
    └── Common.kt                # định dạng số & thời gian, Intent chia sẻ / mở trình duyệt
screenshots/                     # 7 ảnh màn hình dùng trong README
```

**Mô hình dữ liệu** (`model/Calculation.kt`):

```kotlin
data class Calculation(
    val id: Long,              // ID duy nhất – dùng làm key của LazyColumn và tham số điều hướng
    val numberA: Double,
    val numberB: Double,
    val operation: Operation,  // ADD, SUBTRACT, MULTIPLY, DIVIDE, POWER, MODULO
    val result: Double,
    val timestamp: Long
)
```

Số được lưu dưới dạng `Double` và chỉ định dạng khi hiển thị: bỏ `.0` thừa, làm tròn 12 chữ số có nghĩa, và đặt số âm ở vế phải trong ngoặc, ví dụ `4 − (−8)`.

---

## 5. Các task đã hoàn thành

| Task | Yêu cầu | Cách thực hiện | |
|---|---|---|:---:|
| **1 – Giao diện (15đ)** | 3 màn hình Calculator, History, Detail | Dùng `Scaffold`, `Column`, `Row`, `Box`, `OutlinedTextField`, `Button`, `Modifier`. Bố cục lồng nhau, dùng `weight` để co giãn theo màn hình, không bị chồng lấn. Có thêm màn **Phép toán**. | ✅ |
| **2 – Tính toán (15đ)** | `+ − × ÷`, kiểm tra dữ liệu | Ô nhập dùng `rememberSaveable`, đổi sang số bằng `toDoubleOrNull()` (chấp nhận cả dấu phẩy). Báo lỗi khi **ô trống, sai định dạng, chia cho 0, kết quả không hữu hạn**. Hỗ trợ **số âm và số thập phân**. Phép tính lỗi **không** được lưu. | ✅ |
| **3 – Danh sách tĩnh & động (20đ)** | Một danh sách cố định và một danh sách cập nhật theo thời gian chạy | **Tĩnh:** màn Phép toán dùng `LazyColumn` với `Operation.entries`. **Động:** *Phép tính gần đây* thêm bản ghi mới lên đầu sau mỗi phép tính hợp lệ, không ghi đè dữ liệu cũ. | ✅ |
| **4 – Danh sách tùy chỉnh (15đ)** | Dòng tùy chỉnh, chạm, nhấn giữ, Clear, Reset | `CalculationRow` gồm icon màu theo phép toán, biểu thức, thời gian và kết quả trên ô LCD nhỏ. `items(list, key = { it.id })`. `combinedClickable`: **chạm → Detail**, **nhấn giữ → hộp thoại xác nhận xóa**. **Clear History** cũng hỏi xác nhận. **AC · Reset** chỉ xóa ô nhập, giữ nguyên lịch sử. | ✅ |
| **5 – Điều hướng (15đ)** | Calculator → History → Detail | `NavHost` + `NavController`, route `detail/{id}` với `NavType.LongType` để truyền **ID thật** của bản ghi. Có thêm đường Calculator → Detail trực tiếp. Có hiệu ứng trượt + mờ khi chuyển màn hình. | ✅ |
| **6 – Đồng bộ & chia sẻ (15đ)** | Delete, Reuse, Share, mở trang web | **Shared ViewModel** tạo ở cấp Activity. **Delete** cập nhật cả 2 danh sách rồi `popBackStack()`. **Reuse** điền lại A, B và phép toán, **không thêm bản ghi** cho tới khi bấm Calculate. **Share** dùng `ACTION_SEND` + chooser. **Tài liệu ↗** dùng `ACTION_VIEW` mở Wikipedia của phép toán. Có bắt `ActivityNotFoundException`. | ✅ |
| **7 – Mở rộng (5đ)** | Ít nhất 2 chức năng | Xem [mục 6](#6-chức-năng-mở-rộng-task-7) (6 chức năng). | ✅ |

---

## 6. Chức năng mở rộng (Task 7)

| # | Chức năng | Mô tả |
|---|---|---|
| 1 | **Lũy thừa `^` và chia dư `%`** | Thêm vào enum `Operation`, có kiểm tra chia dư cho 0 và kết quả quá lớn (`isFinite`). |
| 2 | **Tìm kiếm, sắp xếp, thống kê** | Lọc theo số, ký hiệu hoặc tên phép toán. Sắp xếp *Mới nhất · Cũ nhất · KQ ↓ · KQ ↑*. LCD thống kê **Σ, MAX, MIN** và số bản ghi đang hiển thị. |
| 3 | **Lưu lịch sử lâu dài** | Lưu bằng `SharedPreferences` (JSON) sau mỗi thay đổi; tắt và mở lại app vẫn còn lịch sử. |
| 4 | **Chế độ sáng / tối** | Nút ☀ / ☾ trên thanh tiêu đề. Lựa chọn được lưu lại, thanh trạng thái đổi màu theo. |
| 5 | **Giao diện phong cách Casio** | Màn LCD có hiệu ứng chuyển số và con trỏ nhấp nháy. Phím có hiệu ứng nhấn (spring) và rung phản hồi. Nhãn phím ADD/SUB/MUL/DIV/POW/MOD; LCD hiển thị chỉ báo phép toán và số bản ghi. |
| 6 | **Tiện ích thao tác** | Nút **⇄** đổi chỗ A và B. Phím **Enter**: từ ô A chuyển sang ô B, ở ô B thì tính luôn. Nhấn giữ LCD để **sao chép kết quả**. Nút ✕ xóa nhanh từng ô. Có chống bấm 2 lần khi điều hướng. |

---

## 7. Giải thích cơ chế State, List và Navigation

```mermaid
flowchart LR
    VM["CalculatorViewModel<br/>mutableStateListOf&lt;Calculation&gt;"]
    VM --> C["Calculator<br/>Phép tính gần đây"]
    VM --> H["History<br/>CalculationRow"]
    VM --> D["Detail<br/>Delete · Reuse · Share"]
    C -- "navigate(history)" --> H
    H -- "navigate(detail/id)" --> D
    C -- "navigate(detail/id)" --> D
    D -- "popBackStack()" --> H
```

**Giao diện khai báo (declarative)**
- Giao diện được tính ra từ state. Khi state đổi, Compose tự **recompose** những phần liên quan.
- Không cần `findViewById`, `setText()` hay `notifyDataSetChanged()` như Android XML.

**State cục bộ**
- Ô nhập, phép toán đang chọn và kết quả dùng `rememberSaveable { mutableStateOf(...) }`.
- Nhờ vậy giá trị vẫn còn khi xoay màn hình hoặc khi đi sang màn khác rồi quay lại.

**State dùng chung (single source of truth)**
- Lịch sử nằm trong `CalculatorViewModel` dưới dạng `mutableStateListOf<Calculation>()`.
- ViewModel được tạo **một lần** ở `MainActivity` rồi truyền xuống mọi màn hình (state hoisting).
- Nhờ vậy, xóa ở Detail thì danh sách ở Calculator và History cùng cập nhật ngay.

**Danh sách**
- `LazyColumn` chỉ dựng các dòng đang hiển thị nên vẫn nhẹ khi lịch sử dài.
- `items(..., key = { it.id })` giúp Compose nhận ra từng dòng khi thêm, xóa hoặc sắp xếp.
- Kết hợp với `Modifier.animateItem()`, dòng mới trượt vào và dòng bị xóa mờ dần.

**Điều hướng**
- `NavHost` khai báo các route `calculator`, `history`, `operations`, `detail/{id}`.
- `navigate("detail/$id")` chỉ truyền **ID**. Màn Detail gọi `vm.find(id)` để lấy dữ liệu mới nhất, không truyền cả object qua route.
- `popBackStack()` dùng để quay lại.
- **Reuse:** gọi `vm.requestReuse(item)` rồi quay về Calculator. Calculator đọc yêu cầu này, điền vào ô nhập và gọi `consumeReuse()`.

---

## 8. Kiểm thử

| # | Ca kiểm thử | Kết quả mong đợi | Kết quả |
|---|---|---|:---:|
| 1 | 10 + 5 · 10 − 5 · 10 × 5 · 10 ÷ 4 | 15 · 5 · 50 · 2.5 | ✅ |
| 2 | −3 + 1.5 · 4 − 8 | −1.5 · −4 | ✅ |
| 3 | 2 ^ 10 · 17 % 5 · 4 ÷ 8 | 1024 · 2 · 0.5 | ✅ |
| 4 | Ô trống · `abc` · 10 ÷ 0 · 17 % 0 | Báo **MATH ERROR** kèm thông báo, không thêm lịch sử | ✅ |
| 5 | Tính nhiều lần liên tiếp | Danh sách hiển thị đủ bản ghi, mới nhất ở đầu | ✅ |
| 6 | Chạm một dòng · nhấn giữ một dòng | Mở đúng Detail · hiện hộp thoại xác nhận xóa | ✅ |
| 7 | Delete ở Detail · Clear History | Cả 2 danh sách đồng bộ · danh sách trống “LỊCH SỬ TRỐNG” | ✅ |
| 8 | Reuse · AC Reset | Điền lại ô nhập, không thêm bản ghi · xóa ô nhập, giữ lịch sử | ✅ |
| 9 | Share Result · Tài liệu ↗ | Mở bảng chia sẻ hệ thống · mở trang Wikipedia | ✅ |
| 10 | Điều hướng qua lại, bấm Back liên tục | Lịch sử nhất quán, không bị mở trùng màn hình | ✅ |
| 11 | Xoay màn hình khi đang nhập | Giá trị ô nhập vẫn còn (`rememberSaveable`) | ✅ |
| 12 | Tắt rồi mở lại app | Lịch sử vẫn còn (SharedPreferences) | ✅ |

---

## 9. Lỗi gặp phải và cách khắc phục

| Lỗi | Nguyên nhân | Cách khắc phục |
|---|---|---|
| `Unresolved reference 'rint'` khi build | Kotlin không có hàm `rint` như Java | Đổi sang `kotlin.math.round` |
| Tạo project báo *“Lab03 already exists … not empty”* | Thư mục đích đã chứa file giải nén trước đó | Đổi tên thư mục cũ, đặt Save location riêng `D:\Lab03\SmartCalculator` |
| Bản **release** crash ngay khi mở app | Tối ưu R8 (`optimization { enable = true }`) xóa nhầm code mà Navigation / ViewModel cần | Tắt `optimization` cho bản release |
| Không kéo thả được ảnh vào máy ảo | Android Studio chạy với quyền Administrator nên Windows chặn kéo thả (UIPI) | Dùng `adb push <file> /sdcard/Pictures/` hoặc Device Explorer |
| Máy ảo chạy chậm | Bản debug chưa tối ưu, Compose chạy chế độ debug | Chạy bản `release`, cấp thêm RAM cho máy ảo, thêm thư mục SDK vào ngoại lệ Windows Defender |
| Ổ C gần đầy | SDK và máy ảo chiếm nhiều dung lượng | Để SDK, Gradle cache và AVD ở ổ D |

---

<p align="center"><i>Võ Xuân Phú · 24090006 · Mobile Programming – LAB 3.2 · Jetpack Compose</i></p>
