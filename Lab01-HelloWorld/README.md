# LAB 01 – Android Native (Java XML) · HelloWorld Counter

| | |
|---|---|
| **Môn học** | Mobile Programming – Lập trình di động |
| **Bài** | Lab 01 – HelloWorld Counter App |
| **Họ tên** | Võ Xuân Phú |
| **MSSV** | 24090006 |
| **Nền tảng** | Android Native XML (Java) |
| **Thư mục** | `Lab01-HelloWorld/` |

## Chức năng đã hoàn thành
- Giao diện gồm `TextView` hiển thị bộ đếm ở giữa màn hình và 3 nút `FloatingActionButton` (`+`, `−`, Reset).
- Thực hiện **4 cách xử lý sự kiện click** khác nhau trong `MainActivity.java`:
  1. **Count Up (`+`):** `setOnClickListener` với **anonymous inner class**.
  2. **Count Down (`−`):** thuộc tính `android:onClick="onCountDown"` trong `activity_main.xml`.
  3. **Reset:** `Activity implements View.OnClickListener` rồi gọi `fabReset.setOnClickListener(this)`.
  4. **Bonus – Nhân đôi (bấm vào con số):** lambda expression `v -> { count *= 2; updateCount(); }`.
- Lưu và khôi phục giá trị đếm khi xoay màn hình bằng `onSaveInstanceState` / `onRestoreInstanceState`.

## File chính
- `app/src/main/java/com/example/helloworld/MainActivity.java`
- `app/src/main/res/layout/activity_main.xml`
- `app/src/main/res/drawable/ic_add.xml`, `ic_remove.xml`, `ic_refresh.xml`
