import React, { useCallback, useMemo, useState } from 'react';
import { FlatList, ScrollView, StyleSheet, Text, TextInput, View } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { useCalculations } from '../context/CalculationContext';
import { Calculation, getOperation } from '../models/calculation';
import { expressionOf, formatNumber } from '../utils/calculator';
import { confirmClearAll, confirmDelete } from '../utils/actions';
import { CalculationItem } from '../components/CalculationItem';
import { AppButton, EmptyState, PressableScale, ScreenHeader } from '../components/ui';
import { useToast } from '../components/Toast';
import { ScreenProps } from '../navigation/types';
import { radius } from '../theme/theme';

type SortKey = 'newest' | 'oldest' | 'desc' | 'asc';
const SORTS: { key: SortKey; label: string }[] = [
  { key: 'newest', label: 'Mới nhất' },
  { key: 'oldest', label: 'Cũ nhất' },
  { key: 'desc', label: 'KQ lớn → nhỏ' },
  { key: 'asc', label: 'KQ nhỏ → lớn' },
];

/**
 * Màn hình History (Task 4 + Task 7).
 * Danh sách TÙY CHỈNH: FlatList + renderItem + keyExtractor + CalculationItem.
 * Mở rộng: tìm kiếm / lọc, sắp xếp, thống kê.
 */
export default function HistoryScreen({ navigation }: ScreenProps<'History'>) {
  const { colors, history, remove, clearAll } = useCalculations();
  const insets = useSafeAreaInsets();
  const { show, node: toast } = useToast();
  const [query, setQuery] = useState('');
  const [sort, setSort] = useState<SortKey>('newest');

  // Lọc + sắp xếp được TÍNH RA từ state (không lưu thêm bản sao) -> luôn đồng bộ
  const visible = useMemo(() => {
    const q = query.trim().toLowerCase();
    const filtered = q === '' ? history : history.filter((c) => {
      const op = getOperation(c.operation);
      return `${expressionOf(c)} = ${formatNumber(c.result)} ${c.numberA} ${c.numberB} ${c.result} ${op.name} ${op.english}`
        .toLowerCase().includes(q);
    });
    const list = [...filtered];
    switch (sort) {
      case 'newest': list.sort((a, b) => b.timestamp - a.timestamp); break;
      case 'oldest': list.sort((a, b) => a.timestamp - b.timestamp); break;
      case 'desc': list.sort((a, b) => b.result - a.result); break;
      case 'asc': list.sort((a, b) => a.result - b.result); break;
    }
    return list;
  }, [history, query, sort]);

  const stats = useMemo(() => {
    if (visible.length === 0) return null;
    const results = visible.map((c) => c.result);
    return {
      sum: results.reduce((s, x) => s + x, 0),
      max: Math.max(...results),
      min: Math.min(...results),
    };
  }, [visible]);

  const openDetail = useCallback((item: Calculation) => navigation.navigate('Detail', { id: item.id }), [navigation]);
  const askDelete = useCallback((item: Calculation) => confirmDelete(item, () => {
    remove(item.id);
    show('Đã xóa phép tính', 'success');
  }), [remove, show]);

  const onClearAll = () => confirmClearAll(history.length, () => {
    clearAll();
    setQuery('');
    show('Đã xóa toàn bộ lịch sử', 'success');
  });

  return (
    <View style={[styles.screen, { backgroundColor: colors.bg }]}>
      <ScreenHeader
        title="Lịch sử"
        subtitle={`${history.length} phép tính · danh sách tùy chỉnh`}
        onBack={() => navigation.goBack()}
      />

      <FlatList
        data={visible}
        keyExtractor={(item) => item.id}
        renderItem={({ item }) => <CalculationItem item={item} onPress={openDetail} onLongPress={askDelete} />}
        ItemSeparatorComponent={() => <View style={{ height: 10 }} />}
        keyboardShouldPersistTaps="handled"
        contentContainerStyle={[styles.content, { paddingBottom: 110 + insets.bottom }]}
        ListHeaderComponent={
          <View>
            {/* Thống kê */}
            <View style={[styles.stats, { backgroundColor: colors.display }]}>
              <Stat label="Tổng Σ" value={stats ? formatNumber(stats.sum) : '—'} />
              <View style={styles.statDivider} />
              <Stat label="Lớn nhất" value={stats ? formatNumber(stats.max) : '—'} />
              <View style={styles.statDivider} />
              <Stat label="Nhỏ nhất" value={stats ? formatNumber(stats.min) : '—'} />
            </View>

            {/* Tìm kiếm */}
            <View style={[styles.search, { backgroundColor: colors.surface, borderColor: colors.border }]}>
              <Ionicons name="search" size={18} color={colors.faint} />
              <TextInput
                value={query}
                onChangeText={setQuery}
                placeholder="Tìm theo số, ký hiệu, tên phép toán…"
                placeholderTextColor={colors.faint}
                style={[styles.searchInput, { color: colors.text }]}
                autoCorrect={false}
                autoCapitalize="none"
                returnKeyType="search"
              />
              {query.length > 0 && (
                <PressableScale onPress={() => setQuery('')} hitSlop={10} accessibilityLabel="Xóa tìm kiếm">
                  <Ionicons name="close-circle" size={18} color={colors.faint} />
                </PressableScale>
              )}
            </View>

            {/* Sắp xếp */}
            <ScrollView horizontal showsHorizontalScrollIndicator={false} contentContainerStyle={styles.sorts}>
              {SORTS.map((s) => {
                const active = s.key === sort;
                return (
                  <PressableScale
                    key={s.key}
                    onPress={() => setSort(s.key)}
                    accessibilityRole="radio"
                    accessibilityState={{ selected: active }}
                    style={[styles.sortChip, {
                      backgroundColor: active ? colors.primary : colors.surface,
                      borderColor: active ? colors.primary : colors.border,
                    }]}
                  >
                    <Text style={[styles.sortText, { color: active ? colors.onPrimary : colors.muted }]}>{s.label}</Text>
                  </PressableScale>
                );
              })}
            </ScrollView>

            <Text style={[styles.hint, { color: colors.faint }]}>
              {query ? `${visible.length} kết quả phù hợp · ` : ''}Chạm để xem chi tiết · Nhấn giữ để xóa
            </Text>
          </View>
        }
        ListEmptyComponent={
          history.length === 0
            ? <EmptyState icon="file-tray-outline" title="Lịch sử trống" hint="Các phép tính hợp lệ sẽ xuất hiện tại đây." />
            : <EmptyState icon="search-outline" title="Không tìm thấy" hint={`Không có phép tính nào khớp với "${query}".`} />
        }
      />

      {/* Clear History (luôn nằm ở đáy màn hình) */}
      <View style={[styles.footer, { paddingBottom: insets.bottom + 14, backgroundColor: colors.bg, borderTopColor: colors.border }]}>
        <AppButton
          label="Xóa toàn bộ lịch sử"
          icon="trash-outline"
          variant="danger"
          onPress={onClearAll}
          disabled={history.length === 0}
        />
      </View>
      {toast}
    </View>
  );
}

function Stat({ label, value }: { label: string; value: string }) {
  return (
    <View style={styles.stat}>
      <Text style={styles.statLabel}>{label}</Text>
      <Text style={styles.statValue} numberOfLines={1} adjustsFontSizeToFit>{value}</Text>
    </View>
  );
}

const styles = StyleSheet.create({
  screen: { flex: 1 },
  content: { paddingHorizontal: 20, width: '100%', maxWidth: 560, alignSelf: 'center' },
  stats: { flexDirection: 'row', borderRadius: radius.lg, paddingVertical: 16, paddingHorizontal: 8 },
  stat: { flex: 1, alignItems: 'center', paddingHorizontal: 6 },
  statLabel: { color: 'rgba(255,255,255,0.55)', fontSize: 11.5, fontWeight: '700', letterSpacing: 0.6 },
  statValue: { color: '#FFFFFF', fontSize: 19, fontWeight: '800', marginTop: 4, fontVariant: ['tabular-nums'] },
  statDivider: { width: 1, backgroundColor: 'rgba(255,255,255,0.1)' },
  search: {
    flexDirection: 'row', alignItems: 'center', gap: 10, marginTop: 14,
    borderWidth: 1, borderRadius: radius.md, paddingHorizontal: 14, height: 48,
  },
  searchInput: { flex: 1, fontSize: 15, paddingVertical: 0 },
  sorts: { gap: 8, paddingVertical: 12 },
  sortChip: { paddingHorizontal: 14, paddingVertical: 8, borderRadius: 999, borderWidth: 1 },
  sortText: { fontSize: 13, fontWeight: '700' },
  hint: { fontSize: 12, marginBottom: 10, marginLeft: 2 },
  footer: {
    position: 'absolute', left: 0, right: 0, bottom: 0, paddingHorizontal: 20, paddingTop: 12, borderTopWidth: 1,
  },
});
