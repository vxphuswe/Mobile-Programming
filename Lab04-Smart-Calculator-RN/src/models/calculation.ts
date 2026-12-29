/** Các phép toán được hỗ trợ (4 phép cơ bản + 2 phép mở rộng của Task 7). */
export type OperationKey = 'add' | 'subtract' | 'multiply' | 'divide' | 'power' | 'modulo';

export interface OperationInfo {
  key: OperationKey;
  symbol: string;
  name: string;      // tên tiếng Việt
  english: string;   // tên tiếng Anh
  example: string;
  color: string;
  referenceUrl: string;
  extra?: boolean;   // phép mở rộng (Task 7)
}

/** Danh sách TĨNH – dữ liệu cố định, dùng cho màn hình "Phép toán" (Task 3). */
export const OPERATIONS: readonly OperationInfo[] = [
  {
    key: 'add', symbol: '+', name: 'Cộng', english: 'Addition', example: '10 + 5 = 15',
    color: '#34D399', referenceUrl: 'https://en.wikipedia.org/wiki/Addition',
  },
  {
    key: 'subtract', symbol: '−', name: 'Trừ', english: 'Subtraction', example: '10 − 5 = 5',
    color: '#60A5FA', referenceUrl: 'https://en.wikipedia.org/wiki/Subtraction',
  },
  {
    key: 'multiply', symbol: '×', name: 'Nhân', english: 'Multiplication', example: '10 × 5 = 50',
    color: '#A78BFA', referenceUrl: 'https://en.wikipedia.org/wiki/Multiplication',
  },
  {
    key: 'divide', symbol: '÷', name: 'Chia', english: 'Division', example: '10 ÷ 4 = 2.5',
    color: '#FBBF24', referenceUrl: 'https://en.wikipedia.org/wiki/Division_(mathematics)',
  },
  {
    key: 'power', symbol: '^', name: 'Lũy thừa', english: 'Power', example: '2 ^ 10 = 1024',
    color: '#F472B6', referenceUrl: 'https://en.wikipedia.org/wiki/Exponentiation', extra: true,
  },
  {
    key: 'modulo', symbol: '%', name: 'Chia dư', english: 'Modulo', example: '17 % 5 = 2',
    color: '#22D3EE', referenceUrl: 'https://en.wikipedia.org/wiki/Modulo', extra: true,
  },
];

export function getOperation(key: OperationKey): OperationInfo {
  return OPERATIONS.find((o) => o.key === key) ?? OPERATIONS[0];
}

/** Mô hình dữ liệu theo đề: số lưu dạng number, chỉ định dạng khi hiển thị. */
export interface Calculation {
  id: string;            // ID duy nhất
  numberA: number;
  numberB: number;
  operation: OperationKey;
  result: number;
  timestamp: number;     // milliseconds
}
