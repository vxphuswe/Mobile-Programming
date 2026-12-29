import React, { useCallback, useEffect, useRef, useState } from 'react';
import {
  Animated, FlatList, Platform, StyleSheet, Text, TextInput, TextInputInstance, View, useWindowDimensions,
} from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { useCalculations } from '../context/CalculationContext';
import { Calculation, OPERATIONS, OperationKey, getOperation } from '../models/calculation';
import { formatNumber, expressionOf } from '../utils/calculator';
import { confirmDelete } from '../utils/actions';
import { CalculationItem } from '../components/CalculationItem';
import {
  AppButton, EmptyState, IconButton, PressableScale, ScreenHeader, SectionTitle,
} from '../components/ui';
import { useToast } from '../components/Toast';
import { ScreenProps } from '../navigation/types';
import { radius } from '../theme/theme';

/**
 * Màn hình Calculator (Task 1, 2, 3).
 * - State cục bộ (useState): 2 ô nhập, phép toán đang chọn, kết quả, lỗi.
 * - Danh sách ĐỘNG "Phép tính gần đây": FlatList đọc history từ Context.
 */
export default function CalculatorScreen({ navigation }: ScreenProps<'Calculator'>) {
  const { colors, history, calculate, remove, reuse, consumeReuse, darkMode, toggleTheme } = useCalculations();
  const { show, node: toast } = useToast();
  const { width } = useWindowDimensions();

  const [first, setFirst] = useState('');
  const [second, setSecond] = useState('');
  const [op, setOp] = useState<OperationKey>('add');
  const [result, setResult] = useState<Calculation | null>(null);
  const [error, setError] = useState<string | null>(null);
  const secondRef = useRef<TextInputInstance>(null);

  // Hiệu ứng mỗi khi màn hình hiển thị đổi kết quả
  const pop = useRef(new Animated.Value(1)).current;
  const animateDisplay = () => {
    pop.setValue(0);
    Animated.spring(pop, { toValue: 1, useNativeDriver: true, speed: 16, bounciness: 9 }).start();
  };

  // ---- Reuse (Task 6): Detail gửi yêu cầu -> điền lại ô nhập, KHÔNG thêm bản ghi ----
  useEffect(() => {
    if (!reuse) return;
    setFirst(String(reuse.numberA));
    setSecond(String(reuse.numberB));
    setOp(reuse.operation);
    setResult(null);
    setError(null);
    consumeReuse();
    show('Đã điền lại phép tính – bấm Tính để tính lại', 'info');
  }, [reuse, consumeReuse, show]);

  const onCalculate = () => {
    const r = calculate(first, second, op);
    if (r.ok) {
      setResult(r.item);
      setError(null);
    } else {
      setResult(null);
      setError(r.error);
    }
    animateDisplay();
  };

  // ---- Reset: chỉ xóa dữ liệu nhập, giữ nguyên lịch sử (Task 4) ----
  const onReset = () => {
    setFirst('');
    setSecond('');
    setOp('add');
    setResult(null);
    setError(null);
    show('Đã đặt lại – lịch sử vẫn được giữ', 'success');
  };

  const onSwap = () => {
    setFirst(second);
    setSecond(first);
    setResult(null);
    setError(null);
  };

  const openDetail = useCallback((item: Calculation) => navigation.navigate('Detail', { id: item.id }), [navigation]);
  const askDelete = useCallback((item: Calculation) => confirmDelete(item, () => remove(item.id)), [remove]);

  const info = getOperation(op);
  const preview = `${first.trim() || 'A'} ${info.symbol} ${second.trim() || 'B'}`;
  // 3 phím mỗi hàng, co giãn theo chiều rộng màn hình (tối đa 560)
  const opWidth = Math.floor((Math.min(width, 560) - 40 - 2 * 10) / 3);

  const header = (
    <View>
      {/* ---------- Màn hình hiển thị ---------- */}
      <View style={[styles.display, { backgroundColor: colors.display, borderColor: (error ? colors.danger : info.color) + '66' }]}>
        <View style={[styles.glow, { backgroundColor: error ? colors.danger : info.color }]} />
        <View style={styles.displayTop}>
          <View style={[styles.opChip, { backgroundColor: info.color + '26' }]}>
            <Text style={[styles.opChipText, { color: info.color }]}>{info.symbol}  {info.english.toUpperCase()}</Text>
          </View>
          <Text style={styles.recCount}>{history.length} bản ghi</Text>
        </View>
        <Text style={styles.preview} numberOfLines={1}>
          {result ? `${expressionOf(result)} =` : preview}
        </Text>
        <Animated.View style={{ opacity: pop, transform: [{ scale: pop.interpolate({ inputRange: [0, 1], outputRange: [0.92, 1] }) }] }}>
          {error ? (
            <View style={styles.errorBox}>
              <Text style={[styles.errorTitle, { color: colors.danger }]}>Lỗi</Text>
              <Text style={styles.errorText}>{error}</Text>
            </View>
          ) : (
            <Text
              style={[styles.resultText, !result && { color: 'rgba(255,255,255,0.28)' }]}
              numberOfLines={1}
              adjustsFontSizeToFit
            >
              {result ? formatNumber(result.result) : '0'}
            </Text>
          )}
        </Animated.View>
      </View>

      {/* ---------- Ô nhập ---------- */}
      <View style={styles.inputsRow}>
        <NumberField label="Số thứ nhất (A)" value={first} onChange={setFirst}
          returnKeyType="next" onSubmit={() => secondRef.current?.focus()} />
        <PressableScale onPress={onSwap} accessibilityLabel="Đổi chỗ A và B" hitSlop={6}
          style={[styles.swap, { backgroundColor: colors.primarySoft, borderColor: colors.border }]}>
          <Ionicons name="swap-horizontal" size={18} color={colors.primary} />
        </PressableScale>
        <NumberField label="Số thứ hai (B)" value={second} onChange={setSecond}
          inputRef={secondRef} returnKeyType="done" onSubmit={onCalculate} />
      </View>

      {/* ---------- Chọn phép toán ---------- */}
      <View style={styles.opsGrid}>
        {OPERATIONS.map((o) => {
          const selected = o.key === op;
          return (
            <PressableScale
              key={o.key}
              onPress={() => { setOp(o.key); setError(null); }}
              accessibilityRole="radio"
              accessibilityState={{ selected }}
              accessibilityLabel={o.name}
              style={[styles.opKey, {
                width: opWidth,
                backgroundColor: selected ? o.color : colors.surface,
                borderColor: selected ? o.color : colors.border,
              }]}
            >
              <Text style={[styles.opSymbol, { color: selected ? '#0A0E1A' : o.color }]}>{o.symbol}</Text>
              <Text style={[styles.opName, { color: selected ? '#0A0E1A' : colors.muted }]}>{o.name}</Text>
            </PressableScale>
          );
        })}
      </View>

      {/* ---------- Reset + Tính ---------- */}
      <View style={styles.actions}>
        <AppButton label="Reset" icon="refresh" onPress={onReset} style={{ flex: 1 }} />
        <AppButton label="Tính  =" icon="calculator" variant="primary" onPress={onCalculate} style={{ flex: 2 }} />
      </View>

      <SectionTitle
        title="PHÉP TÍNH GẦN ĐÂY"
        right={history.length > 0 ? (
          <AppButton label={`Lịch sử (${history.length})`} icon="time-outline" variant="ghost"
            onPress={() => navigation.navigate('History')} style={styles.seeAll} />
        ) : undefined}
      />
    </View>
  );

  return (
    <View style={[styles.screen, { backgroundColor: colors.bg }]}>
      <ScreenHeader
        title="Smart Calculator"
        subtitle="Lab 4.2 · React Native"
        right={
          <View style={styles.headerRight}>
            <IconButton icon="list-outline" label="Phép toán hỗ trợ" onPress={() => navigation.navigate('Operations')} />
            <IconButton icon={darkMode ? 'sunny-outline' : 'moon-outline'} label="Đổi giao diện sáng tối" onPress={toggleTheme} />
            <IconButton icon="time-outline" label="Lịch sử" onPress={() => navigation.navigate('History')} />
          </View>
        }
      />
      {/* Danh sách ĐỘNG (Task 3): data = state history, tự vẽ lại khi thêm/xóa */}
      <FlatList
        data={history}
        keyExtractor={(item) => item.id}
        renderItem={({ item }) => (
          <CalculationItem item={item} onPress={openDetail} onLongPress={askDelete} compact />
        )}
        ListHeaderComponent={header}
        ListEmptyComponent={
          <EmptyState icon="sparkles-outline" title="Chưa có phép tính nào" hint="Nhập hai số, chọn phép toán rồi bấm Tính." />
        }
        ItemSeparatorComponent={() => <View style={{ height: 10 }} />}
        contentContainerStyle={styles.content}
        keyboardShouldPersistTaps="handled"
        showsVerticalScrollIndicator={false}
      />
      {toast}
    </View>
  );
}

function NumberField({
  label, value, onChange, inputRef, returnKeyType, onSubmit,
}: {
  label: string; value: string; onChange: (t: string) => void;
  inputRef?: React.RefObject<TextInputInstance | null>; returnKeyType: 'next' | 'done'; onSubmit: () => void;
}) {
  const { colors } = useCalculations();
  const [focused, setFocused] = useState(false);
  return (
    <View style={{ flex: 1 }}>
      <Text style={[styles.fieldLabel, { color: colors.muted }]}>{label}</Text>
      <View style={[styles.field, {
        backgroundColor: colors.surface,
        borderColor: focused ? colors.primary : colors.border,
      }]}>
        <TextInput
          ref={inputRef}
          value={value}
          onChangeText={onChange}
          placeholder="0"
          placeholderTextColor={colors.faint}
          // Bàn phím đầy đủ để thử cả dữ liệu sai như "abc" (đề yêu cầu kiểm tra)
          keyboardType={Platform.OS === 'ios' ? 'numbers-and-punctuation' : 'default'}
          autoCorrect={false}
          autoCapitalize="none"
          returnKeyType={returnKeyType}
          submitBehavior={returnKeyType === 'next' ? 'submit' : 'blurAndSubmit'}
          onSubmitEditing={onSubmit}
          onFocus={() => setFocused(true)}
          onBlur={() => setFocused(false)}
          style={[styles.input, { color: colors.text }]}
          accessibilityLabel={label}
        />
        {value.length > 0 && (
          <PressableScale onPress={() => onChange('')} hitSlop={10} accessibilityLabel={`Xóa ${label}`}>
            <Ionicons name="close-circle" size={18} color={colors.faint} />
          </PressableScale>
        )}
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  screen: { flex: 1 },
  content: { paddingHorizontal: 20, paddingBottom: 40, width: '100%', maxWidth: 560, alignSelf: 'center' },
  headerRight: { flexDirection: 'row', gap: 8 },
  display: {
    borderRadius: radius.xl, borderWidth: 1, padding: 20, paddingTop: 16, minHeight: 168, overflow: 'hidden',
  },
  glow: { position: 'absolute', width: 220, height: 220, borderRadius: 110, right: -80, top: -110, opacity: 0.13 },
  displayTop: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between' },
  opChip: { paddingHorizontal: 10, paddingVertical: 5, borderRadius: 8 },
  opChipText: { fontSize: 11.5, fontWeight: '800', letterSpacing: 1 },
  recCount: { color: 'rgba(255,255,255,0.5)', fontSize: 12, fontWeight: '600' },
  preview: { color: 'rgba(255,255,255,0.62)', fontSize: 18, marginTop: 18, textAlign: 'right', fontVariant: ['tabular-nums'] },
  resultText: { color: '#FFFFFF', fontSize: 52, fontWeight: '800', textAlign: 'right', letterSpacing: -1, fontVariant: ['tabular-nums'] },
  errorBox: { alignItems: 'flex-end', marginTop: 8 },
  errorTitle: { fontSize: 26, fontWeight: '800' },
  errorText: { color: 'rgba(255,255,255,0.85)', fontSize: 14.5, marginTop: 4, textAlign: 'right' },
  inputsRow: { flexDirection: 'row', alignItems: 'flex-end', gap: 10, marginTop: 18 },
  fieldLabel: { fontSize: 12, fontWeight: '700', marginBottom: 6, marginLeft: 4 },
  field: {
    flexDirection: 'row', alignItems: 'center', borderWidth: 1.5, borderRadius: radius.md,
    paddingHorizontal: 14, height: 54,
  },
  input: { flex: 1, fontSize: 20, fontWeight: '700', paddingVertical: 0, fontVariant: ['tabular-nums'] },
  swap: {
    width: 40, height: 54, borderRadius: radius.md, borderWidth: 1, alignItems: 'center', justifyContent: 'center',
  },
  opsGrid: { flexDirection: 'row', flexWrap: 'wrap', gap: 10, marginTop: 16 },
  opKey: { height: 66, borderRadius: radius.md, borderWidth: 1, alignItems: 'center', justifyContent: 'center' },
  opSymbol: { fontSize: 24, fontWeight: '800', lineHeight: 28 },
  opName: { fontSize: 11.5, fontWeight: '700', marginTop: 2 },
  actions: { flexDirection: 'row', gap: 10, marginTop: 16 },
  seeAll: { minHeight: 32, paddingHorizontal: 6 },
});
