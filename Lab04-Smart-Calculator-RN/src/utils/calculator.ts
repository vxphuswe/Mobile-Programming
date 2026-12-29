import { Calculation, OperationKey, getOperation } from '../models/calculation';

export type CalcOutcome =
  | { ok: true; value: number }
  | { ok: false; error: string };

/**
 * Đổi chuỗi người dùng nhập thành số.
 * - Chấp nhận số âm, số thập phân, dấu phẩy thập phân ("1,5").
 * - Trả về null nếu rỗng, sai định dạng hoặc không hữu hạn.
 */
export function parseNumber(text: string): number | null {
  const cleaned = text.trim().replace(',', '.').replace('−', '-');
  if (cleaned === '') return null;
  // Number("") = 0 và Number("1e") = NaN, nên kiểm tra định dạng trước bằng regex
  if (!/^[-+]?(\d+\.?\d*|\.\d+)([eE][-+]?\d+)?$/.test(cleaned)) return null;
  const value = Number(cleaned);
  return Number.isFinite(value) ? value : null;
}

function inputError(text: string, label: string): string {
  return text.trim() === ''
    ? `Vui lòng nhập số ${label}`
    : `Số ${label} không hợp lệ: "${text.trim()}"`;
}

/** Tính toán + kiểm tra lỗi (Task 2). Hàm thuần, không đụng tới giao diện. */
export function calculate(aText: string, bText: string, op: OperationKey): CalcOutcome & { a?: number; b?: number } {
  const a = parseNumber(aText);
  if (a === null) return { ok: false, error: inputError(aText, 'thứ nhất') };
  const b = parseNumber(bText);
  if (b === null) return { ok: false, error: inputError(bText, 'thứ hai') };

  if ((op === 'divide' || op === 'modulo') && b === 0) {
    return { ok: false, error: 'Không thể chia cho 0' };
  }

  let value: number;
  switch (op) {
    case 'add': value = a + b; break;
    case 'subtract': value = a - b; break;
    case 'multiply': value = a * b; break;
    case 'divide': value = a / b; break;
    case 'power': value = Math.pow(a, b); break;
    case 'modulo': value = a % b; break;
  }

  if (!Number.isFinite(value)) {
    return { ok: false, error: 'Kết quả không hợp lệ (quá lớn hoặc không xác định)' };
  }
  return { ok: true, value, a, b };
}

let counter = 0;
/** ID duy nhất: thời gian + bộ đếm (không trùng kể cả khi bấm rất nhanh). */
export function newId(): string {
  counter = (counter + 1) % 1000;
  return `${Date.now()}${String(counter).padStart(3, '0')}`;
}

/** Định dạng số để HIỂN THỊ: bỏ số 0 thừa, làm tròn 12 chữ số có nghĩa, dấu trừ đẹp. */
export function formatNumber(n: number): string {
  if (Object.is(n, -0)) n = 0;
  let text: string;
  const abs = Math.abs(n);
  if (abs !== 0 && (abs >= 1e15 || abs < 1e-9)) {
    text = n.toExponential(6).replace(/\.?0+e/, 'e');
  } else {
    text = String(Number(n.toPrecision(12)));
  }
  return text.replace('-', '−');
}

export function expressionOf(c: Pick<Calculation, 'numberA' | 'numberB' | 'operation'>): string {
  const b = formatNumber(c.numberB);
  return `${formatNumber(c.numberA)} ${getOperation(c.operation).symbol} ${c.numberB < 0 ? `(${b})` : b}`;
}

export function fullText(c: Calculation): string {
  return `${expressionOf(c)} = ${formatNumber(c.result)}`;
}

const pad = (n: number) => String(n).padStart(2, '0');

export function formatTime(ms: number): string {
  const d = new Date(ms);
  return `${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;
}

export function formatDateTime(ms: number): string {
  const d = new Date(ms);
  return `${pad(d.getDate())}/${pad(d.getMonth() + 1)}/${d.getFullYear()} · ${formatTime(ms)}`;
}
