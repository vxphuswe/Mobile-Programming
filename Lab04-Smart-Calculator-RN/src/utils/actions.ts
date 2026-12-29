import { Alert, Linking, Share } from 'react-native';
import { Calculation, getOperation } from '../models/calculation';
import { formatDateTime, fullText } from './calculator';

/** Hộp thoại xác nhận xóa 1 phép tính (nhấn giữ / nút Delete). */
export function confirmDelete(item: Calculation, onConfirm: () => void) {
  Alert.alert(
    'Xóa phép tính?',
    `${fullText(item)}\n\nThao tác này không thể hoàn tác.`,
    [
      { text: 'Hủy', style: 'cancel' },
      { text: 'Xóa', style: 'destructive', onPress: onConfirm },
    ],
    { cancelable: true },
  );
}

/** Hộp thoại xác nhận xóa toàn bộ lịch sử. */
export function confirmClearAll(count: number, onConfirm: () => void) {
  Alert.alert(
    'Xóa toàn bộ lịch sử?',
    `Tất cả ${count} phép tính sẽ bị xóa.`,
    [
      { text: 'Hủy', style: 'cancel' },
      { text: 'Xóa tất cả', style: 'destructive', onPress: onConfirm },
    ],
  );
}

/** Chia sẻ biểu thức + kết quả THẬT qua bảng chia sẻ hệ thống (Share API). */
export async function shareCalculation(item: Calculation) {
  const op = getOperation(item.operation);
  const message =
    `🧮 Smart Calculator\n${fullText(item)}\n` +
    `Phép toán: ${op.name} (${op.english})\nThời gian: ${formatDateTime(item.timestamp)}`;
  try {
    await Share.share({ message, title: 'Kết quả phép tính' });
  } catch {
    Alert.alert('Không thể chia sẻ', 'Thiết bị không có ứng dụng hỗ trợ chia sẻ.');
  }
}

/** Mở tài liệu tham khảo trên trình duyệt (Linking API), có xử lý lỗi. */
export async function openReference(url: string) {
  try {
    await Linking.openURL(url);
  } catch {
    Alert.alert('Không thể mở liên kết', `Không tìm thấy trình duyệt để mở:\n${url}`);
  }
}
