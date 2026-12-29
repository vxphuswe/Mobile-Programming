import React, { createContext, useCallback, useContext, useEffect, useMemo, useReducer } from 'react';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { Calculation, OperationKey } from '../models/calculation';
import { calculate, newId } from '../utils/calculator';
import { darkPalette, lightPalette, Palette } from '../theme/theme';

/**
 * Shared state (Task 6): MỘT nguồn dữ liệu duy nhất cho lịch sử,
 * đặt ở gốc ứng dụng bằng Context + useReducer.
 * Calculator, History, Detail đều đọc cùng một mảng `history`.
 */

interface State {
  history: Calculation[];          // mới nhất ở đầu
  reuse: Calculation | null;       // yêu cầu "Dùng lại" chờ màn Calculator xử lý
  darkMode: boolean;
  loaded: boolean;
}

type Action =
  | { type: 'LOAD'; history: Calculation[]; darkMode: boolean }
  | { type: 'ADD'; item: Calculation }
  | { type: 'DELETE'; id: string }
  | { type: 'CLEAR' }
  | { type: 'REQUEST_REUSE'; item: Calculation }
  | { type: 'CONSUME_REUSE' }
  | { type: 'TOGGLE_THEME' };

function reducer(state: State, action: Action): State {
  switch (action.type) {
    case 'LOAD':
      return { ...state, history: action.history, darkMode: action.darkMode, loaded: true };
    case 'ADD':
      // tạo MẢNG MỚI (immutable) -> React biết state đổi -> FlatList vẽ lại
      return { ...state, history: [action.item, ...state.history] };
    case 'DELETE':
      return { ...state, history: state.history.filter((c) => c.id !== action.id) };
    case 'CLEAR':
      return { ...state, history: [] };
    case 'REQUEST_REUSE':
      return { ...state, reuse: action.item };
    case 'CONSUME_REUSE':
      return { ...state, reuse: null };
    case 'TOGGLE_THEME':
      return { ...state, darkMode: !state.darkMode };
  }
}

const STORAGE_HISTORY = 'smart-calculator/history';
const STORAGE_THEME = 'smart-calculator/dark';

export type CalculateResult = { ok: true; item: Calculation } | { ok: false; error: string };

interface ContextValue {
  history: Calculation[];
  reuse: Calculation | null;
  darkMode: boolean;
  colors: Palette;
  calculate: (aText: string, bText: string, op: OperationKey) => CalculateResult;
  findById: (id: string) => Calculation | undefined;
  remove: (id: string) => void;
  clearAll: () => void;
  requestReuse: (item: Calculation) => void;
  consumeReuse: () => void;
  toggleTheme: () => void;
}

const CalculationContext = createContext<ContextValue | null>(null);

function isCalculation(x: unknown): x is Calculation {
  const c = x as Calculation;
  return !!c && typeof c.id === 'string' && typeof c.numberA === 'number' && typeof c.numberB === 'number'
    && typeof c.result === 'number' && typeof c.timestamp === 'number' && typeof c.operation === 'string';
}

export function CalculationProvider({ children }: { children: React.ReactNode }) {
  const [state, dispatch] = useReducer(reducer, { history: [], reuse: null, darkMode: true, loaded: false });

  // ---- Task 7: lưu lịch sử lâu dài (AsyncStorage) ----
  useEffect(() => {
    (async () => {
      try {
        const [h, t] = await Promise.all([AsyncStorage.getItem(STORAGE_HISTORY), AsyncStorage.getItem(STORAGE_THEME)]);
        const parsed: unknown = h ? JSON.parse(h) : [];
        const history = Array.isArray(parsed) ? parsed.filter(isCalculation) : [];
        dispatch({ type: 'LOAD', history, darkMode: t === null ? true : t === '1' });
      } catch {
        dispatch({ type: 'LOAD', history: [], darkMode: true });
      }
    })();
  }, []);

  useEffect(() => {
    if (!state.loaded) return;
    AsyncStorage.setItem(STORAGE_HISTORY, JSON.stringify(state.history)).catch(() => {});
  }, [state.history, state.loaded]);

  useEffect(() => {
    if (!state.loaded) return;
    AsyncStorage.setItem(STORAGE_THEME, state.darkMode ? '1' : '0').catch(() => {});
  }, [state.darkMode, state.loaded]);

  const doCalculate = useCallback((aText: string, bText: string, op: OperationKey): CalculateResult => {
    const r = calculate(aText, bText, op);
    if (!r.ok) return { ok: false, error: r.error };
    const item: Calculation = {
      id: newId(), numberA: r.a!, numberB: r.b!, operation: op, result: r.value, timestamp: Date.now(),
    };
    dispatch({ type: 'ADD', item });   // chỉ phép tính HỢP LỆ mới được thêm
    return { ok: true, item };
  }, []);

  const value = useMemo<ContextValue>(() => ({
    history: state.history,
    reuse: state.reuse,
    darkMode: state.darkMode,
    colors: state.darkMode ? darkPalette : lightPalette,
    calculate: doCalculate,
    findById: (id) => state.history.find((c) => c.id === id),
    remove: (id) => dispatch({ type: 'DELETE', id }),
    clearAll: () => dispatch({ type: 'CLEAR' }),
    requestReuse: (item) => dispatch({ type: 'REQUEST_REUSE', item }),
    consumeReuse: () => dispatch({ type: 'CONSUME_REUSE' }),
    toggleTheme: () => dispatch({ type: 'TOGGLE_THEME' }),
  }), [state.history, state.reuse, state.darkMode, doCalculate]);

  return <CalculationContext.Provider value={value}>{children}</CalculationContext.Provider>;
}

export function useCalculations(): ContextValue {
  const ctx = useContext(CalculationContext);
  if (!ctx) throw new Error('useCalculations phải nằm trong <CalculationProvider>');
  return ctx;
}
