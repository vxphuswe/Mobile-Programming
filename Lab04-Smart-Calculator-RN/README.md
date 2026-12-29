# LAB 4.2 – React Native · Smart Calculator

<p>
  <img alt="React Native" src="https://img.shields.io/badge/React%20Native-0.88-61DAFB?logo=react&logoColor=black">
  <img alt="Expo" src="https://img.shields.io/badge/Expo%20SDK-58-000020?logo=expo&logoColor=white">
  <img alt="TypeScript" src="https://img.shields.io/badge/TypeScript-strict-3178C6?logo=typescript&logoColor=white">
  <img alt="React Navigation" src="https://img.shields.io/badge/React%20Navigation-native%20stack%207-7C5CFF">
</p>

| | |
|---|---|
| **Môn học** | Mobile Programming – Lập trình di động |
| **Bài** | LAB 4.2 – React Native: Smart Calculator (UI, Lists, State, Navigation) |
| **Họ tên** | Võ Xuân Phú |
| **MSSV** | 24090006 |
| **Ngôn ngữ** | TypeScript (React Native + Expo) |
| **GitHub** | https://github.com/vxphuswe/Lab04-Smart-Calculator-RN |
| **Video demo** | [▶ Xem video demo](LINK_VIDEO) |

**Smart Calculator** là bản làm lại máy tính của LAB 3 bằng **React Native**, với giao diện mới tên "Aurora". Ứng dụng có:

- 6 phép toán: + − × ÷ ^ %;
- báo lỗi khi nhập sai;
- lịch sử phép tính, có tìm kiếm, sắp xếp và thống kê;
- 3 màn hình **Calculator – History – Detail** (và màn danh sách phép toán) dùng chung **một nguồn dữ liệu** bằng **Context + useReducer**.

---

## Mục lục

1. [Ảnh màn hình](#1-ảnh-màn-hình)
2. [Hướng dẫn cài đặt và chạy](#2-hướng-dẫn-cài-đặt-và-chạy)
3. [Cấu trúc project](#3-cấu-trúc-project)
4. [Các task đã hoàn thành](#4-các-task-đã-hoàn-thành)
5. [Chức năng mở rộng (Task 7)](#5-chức-năng-mở-rộng-task-7)
6. [Cơ chế State và List](#6-cơ-chế-state-và-list)
7. [So sánh với LAB 3 (Jetpack Compose)](#7-so-sánh-với-lab-3-jetpack-compose)
8. [Kiểm thử](#8-kiểm-thử)

---

## 1. Ảnh màn hình

| Calculator | History | Detail |
|:---:|:---:|:---:|
| ![Calculator](screenshots/01-calculator.png) | ![History](screenshots/02-history.png) | ![Detail](screenshots/03-detail.png) |

| Phép toán (danh sách tĩnh) | Báo lỗi | Xác nhận xóa | Chế độ sáng |
|:---:|:---:|:---:|:---:|
| ![Operations](screenshots/04-operations.png) | ![Error](screenshots/05-error.png) | ![Delete](screenshots/06-delete-confirm.png) | ![Light](screenshots/07-light-mode.png) |

---

## 2. Hướng dẫn cài đặt và chạy

**Yêu cầu**

- **Node.js 22.13 trở lên.** Kiểm tra bằng `node -v`.
- **Android Studio** có sẵn một máy ảo Android, hoặc điện thoại Android đã cài **Expo Go**.

**Các bước**

```bash
git clone https://github.com/vxphuswe/Lab04-Smart-Calculator-RN.git
cd Lab04-Smart-Calculator-RN
npm install
npx expo start
```

1. Mở máy ảo Android trong Android Studio (**Device Manager › ▶**).
2. Ở cửa sổ đang chạy `npx expo start`, nhấn phím **`a`**. Expo sẽ tự cài **Expo Go** lên máy ảo và mở app.
3. Nếu dùng điện thoại thật: mở Expo Go và quét mã QR hiện trong terminal. Máy tính và điện thoại phải dùng chung Wi-Fi.

**Kiểm tra lỗi code**

```bash
npx tsc --noEmit
```

**Thư viện đã dùng** (cài bằng `npx expo install` để tự chọn phiên bản đúng với Expo SDK 58):

| Thư viện | Dùng để |
|---|---|
| `@react-navigation/native`, `@react-navigation/native-stack` | Điều hướng giữa các màn hình (native stack) |
| `react-native-screens`, `react-native-safe-area-context` | Thư viện phụ trợ của React Navigation, xử lý tai thỏ và vùng an toàn |
| `@react-native-async-storage/async-storage` | Lưu lịch sử và chế độ sáng/tối |
| `@expo/vector-icons` | Icon (Ionicons) |

`Share` và `Linking` có sẵn trong React Native nên không cần cài thêm.

---

## 3. Cấu trúc project

```
App.tsx                               # gốc app: SafeAreaProvider + CalculationProvider + Navigator
src/
├── models/calculation.ts             # kiểu Calculation + danh sách tĩnh OPERATIONS
├── context/CalculationContext.tsx    # shared state: Context + useReducer + AsyncStorage
├── navigation/types.ts               # RootStackParamList (Detail nhận { id })
├── screens/
│   ├── CalculatorScreen.tsx          # tính toán + danh sách động "Phép tính gần đây"
│   ├── HistoryScreen.tsx             # danh sách tùy chỉnh + tìm kiếm, sắp xếp, thống kê
│   ├── DetailScreen.tsx              # chi tiết, Dùng lại, Chia sẻ, Tài liệu, Xóa
│   └── OperationsScreen.tsx          # danh sách tĩnh các phép toán
├── components/
│   ├── CalculationItem.tsx           # dòng tùy chỉnh (onPress / onLongPress)
│   ├── ui.tsx                        # nút có hiệu ứng nhún, header, badge, empty state
│   └── Toast.tsx                     # thông báo nhỏ trượt lên
├── utils/
│   ├── calculator.ts                 # parseNumber, calculate, formatNumber (hàm thuần)
│   └── actions.ts                    # Alert xác nhận, Share.share, Linking.openURL
└── theme/theme.ts                    # bảng màu tối / sáng
```

**Mô hình dữ liệu:**

```ts
interface Calculation {
  id: string;            // ID duy nhất
  numberA: number;
  numberB: number;
  operation: OperationKey; // 'add' | 'subtract' | 'multiply' | 'divide' | 'power' | 'modulo'
  result: number;
  timestamp: number;
}
```

Số được lưu dạng `number` và chỉ định dạng khi hiển thị: bỏ số 0 thừa, làm tròn 12 chữ số có nghĩa, và đặt số âm ở vế phải trong ngoặc, ví dụ `4 − (−8)`.

---

## 4. Các task đã hoàn thành

| Task | Cách thực hiện | |
|---|---|:---:|
| **1 – Giao diện (15đ)** | `View`, `Text`, `TextInput`, `Pressable`, `StyleSheet`, Flexbox. Bố cục lồng nhau (`flexDirection: 'row'`, `flex`, `gap`). Phím phép toán co giãn theo `useWindowDimensions`. Giới hạn `maxWidth` trên màn hình lớn. Không bị chồng lấn. | ✅ |
| **2 – Tính toán (15đ)** | `useState` cho ô nhập; `onChangeText`, `onPress`. Dùng `Number()` + `Number.isFinite()` để kiểm tra. Báo lỗi khi **ô trống, sai định dạng (`abc`, `1.2.3`), chia hoặc chia dư cho 0, kết quả vô cực**. Hỗ trợ **số âm, số thập phân, dấu phẩy**. Phép tính lỗi **không** được lưu. | ✅ |
| **3 – Danh sách tĩnh & động (20đ)** | **Tĩnh:** `FlatList` với dữ liệu cố định `OPERATIONS` (màn Phép toán). **Động:** `FlatList` với `data = history` từ state. Mỗi phép tính hợp lệ được thêm lên đầu danh sách. | ✅ |
| **4 – Danh sách tùy chỉnh (15đ)** | Component `CalculationItem` gồm icon phép toán, biểu thức, kết quả và thời gian. Dùng `renderItem` + `keyExtractor`. `onPress` mở Detail; `onLongPress` hiện `Alert` xác nhận xóa. **Xóa toàn bộ lịch sử** cũng hỏi xác nhận. **Reset** chỉ xóa ô nhập, giữ nguyên lịch sử. | ✅ |
| **5 – Điều hướng (15đ)** | React Navigation **native stack**. Điều hướng Calculator → History → Detail và Calculator → Detail trực tiếp. `navigation.navigate('Detail', { id: item.id })` truyền **ID thật**; Detail tìm dữ liệu bằng `findById(id)`. | ✅ |
| **6 – Đồng bộ & chia sẻ (15đ)** | **Context + useReducer ở gốc app** là nguồn dữ liệu duy nhất. **Xóa:** cập nhật state **trước**, rồi `goBack()`, nên cả 2 danh sách đồng bộ. **Dùng lại:** `requestReuse()` rồi `popToTop()`; Calculator điền lại A, B và phép toán, **không thêm bản ghi** cho tới khi bấm Tính. **Chia sẻ:** `Share.share()`. **Tài liệu:** `Linking.openURL()` mở Wikipedia. Cả hai có `try/catch` báo lỗi. | ✅ |
| **7 – Mở rộng (5đ)** | 6 chức năng, xem mục 5. | ✅ |

---

## 5. Chức năng mở rộng (Task 7)

1. **Lũy thừa `^` và chia dư `%`**, có kiểm tra chia dư cho 0 và kết quả quá lớn.
2. **Tìm kiếm / lọc** theo số, ký hiệu hoặc tên phép toán (tiếng Việt và tiếng Anh).
3. **Sắp xếp**: mới nhất, cũ nhất, kết quả lớn → nhỏ, nhỏ → lớn.
4. **Thống kê**: tổng Σ, lớn nhất, nhỏ nhất. Số liệu cập nhật theo kết quả lọc.
5. **Lưu lịch sử lâu dài** bằng AsyncStorage: tắt và mở lại app vẫn còn lịch sử.
6. **Chế độ sáng / tối**: lựa chọn được lưu lại, thanh trạng thái đổi màu theo.

Ngoài ra có thêm các tiện ích:
- nút ⇄ đổi chỗ A và B;
- phím Enter: từ ô A chuyển sang ô B, ở ô B thì tính luôn;
- nút xóa nhanh từng ô;
- hiệu ứng nhún khi bấm nút, kết quả "bật" lên khi tính xong, dòng mới trượt vào danh sách;
- thông báo nhỏ (toast) khi Reset, Dùng lại hoặc Xóa.

---

## 6. Cơ chế State và List

```mermaid
flowchart LR
    P["CalculationProvider<br/>useReducer(history)"] --> C["Calculator<br/>FlatList động"]
    P --> H["History<br/>FlatList + CalculationItem"]
    P --> D["Detail<br/>findById(id)"]
    C -- "navigate('History')" --> H
    H -- "navigate('Detail', {id})" --> D
    C -- "navigate('Detail', {id})" --> D
    D -- "goBack() / popToTop()" --> C
```

**State cục bộ**
- Ô nhập, phép toán đang chọn, kết quả và lỗi dùng `useState` trong `CalculatorScreen`.
- Khi gọi `setFirst(...)`, React render lại màn hình với giá trị mới.

**State dùng chung**
- `CalculationContext` dùng `useReducer` với các action `ADD`, `DELETE`, `CLEAR`, `REQUEST_REUSE`, …
- Reducer luôn tạo **mảng mới** (`[item, ...history]`, `filter(...)`), không sửa mảng cũ. Nhờ vậy React nhận ra state đã đổi và các màn đang dùng `history` tự render lại.
- Mọi màn đều đọc cùng một mảng, nên xóa ở Detail thì Calculator và History cùng cập nhật.

**Danh sách**
- `FlatList` chỉ render những dòng đang hiện trên màn hình (virtualization).
- `keyExtractor={item => item.id}` giúp React nhận diện đúng từng dòng khi thêm, xóa hoặc sắp xếp.
- `CalculationItem` được bọc `memo`, nên dòng không đổi thì không bị vẽ lại.
- Lọc và sắp xếp được tính bằng `useMemo` từ state gốc, không lưu thêm bản sao, nên luôn đồng bộ.

---

## 7. So sánh với LAB 3 (Jetpack Compose)

| | LAB 3 – Jetpack Compose | LAB 4.2 – React Native |
|---|---|---|
| Ngôn ngữ | Kotlin | TypeScript |
| Chạy trên | Chỉ Android | Android + iOS (đa nền tảng) |
| State cục bộ | `rememberSaveable { mutableStateOf() }` | `useState()` |
| State dùng chung | `ViewModel` + `mutableStateListOf` | `Context` + `useReducer` |
| Cập nhật danh sách | Sửa trực tiếp danh sách quan sát được | Tạo mảng mới (immutable) |
| Danh sách | `LazyColumn` + `items(key = …)` | `FlatList` + `keyExtractor` |
| Điều hướng | Navigation Compose, route `detail/{id}` | React Navigation, `navigate('Detail', { id })` |
| Chia sẻ / mở web | `Intent.ACTION_SEND` / `ACTION_VIEW` | `Share.share()` / `Linking.openURL()` |
| Lưu dữ liệu | SharedPreferences | AsyncStorage |
| Chạy thử | Build Gradle, cài APK | Expo: `npx expo start`, có hot reload |

Hai nền tảng có ý tưởng giống nhau: **giao diện được tính từ state** (declarative). Khác biệt chính là Compose theo dõi thay đổi của đối tượng state, còn React so sánh tham chiếu. Vì vậy với React, cần tạo mảng hoặc đối tượng mới khi cập nhật.

---

## 8. Kiểm thử

| Ca kiểm thử | Kết quả mong đợi | Kết quả |
|---|---|:---:|
| 10 + 5; 10 − 5; 10 × 5; 10 ÷ 4 | 15; 5; 50; 2.5 | ✅ |
| −3 + 1.5 | −1.5 | ✅ |
| 2 ^ 10; 17 % 5; 0.1 + 0.2 | 1024; 2; 0.3 | ✅ |
| Ô trống; `abc`; 10 ÷ 0; 17 % 0 | Báo lỗi, không thêm lịch sử | ✅ |
| Tính nhiều lần | Đủ bản ghi, mới nhất ở đầu | ✅ |
| Chạm dòng; nhấn giữ dòng | Mở Detail; hỏi xác nhận xóa | ✅ |
| Xóa ở Detail; Xóa toàn bộ lịch sử | Cả hai danh sách đồng bộ | ✅ |
| Dùng lại; Reset | Điền lại ô nhập, không thêm bản ghi; Reset giữ lịch sử | ✅ |
| Chia sẻ; Tài liệu | Mở bảng chia sẻ hệ thống; mở trình duyệt | ✅ |
| Điều hướng qua lại nhiều lần | Lịch sử nhất quán | ✅ |

Logic tính toán (`src/utils/calculator.ts`) đã được thử với 18 trường hợp, bao gồm tất cả các ca trong bảng trên.

---

<p align="center"><i>Võ Xuân Phú · 24090006 · Mobile Programming – LAB 4.2 · React Native</i></p>
