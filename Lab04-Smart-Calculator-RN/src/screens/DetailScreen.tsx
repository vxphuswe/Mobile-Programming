import React, { useRef } from 'react';
import { ScrollView, StyleSheet, Text, View } from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { useCalculations } from '../context/CalculationContext';
import { getOperation } from '../models/calculation';
import { expressionOf, formatDateTime, formatNumber } from '../utils/calculator';
import { confirmDelete, openReference, shareCalculation } from '../utils/actions';
import { AppButton, EmptyState, OperationBadge, ScreenHeader, SectionTitle } from '../components/ui';
import { ScreenProps } from '../navigation/types';
import { radius } from '../theme/theme';

/**
 * Màn hình Detail (Task 5 + 6).
 * Nhận ID thật qua route.params, rồi TÌM dữ liệu trong shared state
 * -> luôn hiển thị dữ liệu mới nhất, không dùng ví dụ cố định.
 */
export default function DetailScreen({ navigation, route }: ScreenProps<'Detail'>) {
  const { id } = route.params;
  const { colors, findById, remove, requestReuse } = useCalculations();
  const insets = useSafeAreaInsets();
  const found = findById(id);
  // Giữ bản sao cuối cùng để màn hình không "nháy" trong lúc trượt ra sau khi xóa
  const cached = useRef(found);
  const leaving = useRef(false);
  if (found) cached.current = found;
  const item = found ?? (leaving.current ? cached.current : undefined);

  if (!item) {
    return (
      <View style={[styles.screen, { backgroundColor: colors.bg }]}>
        <ScreenHeader title="Chi tiết" onBack={() => navigation.goBack()} />
        <View style={styles.content}>
          <EmptyState icon="help-circle-outline" title="Không tìm thấy phép tính"
            hint="Phép tính này đã bị xóa hoặc không còn tồn tại." />
        </View>
      </View>
    );
  }

  const info = getOperation(item.operation);

  // Delete: cập nhật shared state TRƯỚC, rồi mới quay lại -> cả 2 danh sách đồng bộ
  const onDelete = () => confirmDelete(item, () => {
    leaving.current = true;
    remove(item.id);
    navigation.goBack();
  });

  // Reuse: gửi dữ liệu về Calculator, KHÔNG thêm bản ghi mới
  const onReuse = () => {
    requestReuse(item);
    navigation.popToTop();
  };

  const rows: [string, string][] = [
    ['Số thứ nhất (A)', formatNumber(item.numberA)],
    ['Số thứ hai (B)', formatNumber(item.numberB)],
    ['Phép toán', `${info.name} · ${info.english}`],
    ['Kết quả', formatNumber(item.result)],
    ['Thời gian', formatDateTime(item.timestamp)],
    ['Mã bản ghi', item.id],
  ];

  return (
    <View style={[styles.screen, { backgroundColor: colors.bg }]}>
      <ScreenHeader title="Chi tiết phép tính" subtitle={`${info.name} · ${info.english}`} onBack={() => navigation.goBack()} />
      <ScrollView contentContainerStyle={[styles.content, { paddingBottom: insets.bottom + 30 }]}>
        {/* Thẻ kết quả */}
        <View style={[styles.hero, { backgroundColor: colors.display, borderColor: info.color + '66' }]}>
          <View style={[styles.glow, { backgroundColor: info.color }]} />
          <OperationBadge op={item.operation} size={48} />
          <Text style={styles.heroExpr} numberOfLines={2}>{expressionOf(item)} =</Text>
          <Text style={[styles.heroResult, { color: '#FFFFFF' }]} numberOfLines={1} adjustsFontSizeToFit>
            {formatNumber(item.result)}
          </Text>
        </View>

        {/* Thông tin */}
        <SectionTitle title="THÔNG TIN" />
        <View style={[styles.card, { backgroundColor: colors.surface, borderColor: colors.border }]}>
          {rows.map(([k, v], i) => (
            <View key={k} style={[styles.row, i > 0 && { borderTopWidth: 1, borderTopColor: colors.border }]}>
              <Text style={[styles.key, { color: colors.muted }]}>{k}</Text>
              <Text style={[styles.value, { color: colors.text }]} numberOfLines={1} selectable>{v}</Text>
            </View>
          ))}
        </View>

        {/* Hành động */}
        <SectionTitle title="THAO TÁC" />
        <AppButton label="Dùng lại phép tính" icon="arrow-undo" variant="primary" onPress={onReuse} />
        <View style={styles.twoCols}>
          <AppButton label="Chia sẻ" icon="share-social-outline" onPress={() => shareCalculation(item)} style={{ flex: 1 }} />
          <AppButton label="Tài liệu" icon="open-outline" onPress={() => openReference(info.referenceUrl)} style={{ flex: 1 }} />
        </View>
        <AppButton label="Xóa phép tính" icon="trash-outline" variant="danger" onPress={onDelete} style={{ marginTop: 10 }} />
      </ScrollView>
    </View>
  );
}

const styles = StyleSheet.create({
  screen: { flex: 1 },
  content: { paddingHorizontal: 20, width: '100%', maxWidth: 560, alignSelf: 'center' },
  hero: { borderRadius: radius.xl, borderWidth: 1, padding: 22, overflow: 'hidden', alignItems: 'flex-start' },
  glow: { position: 'absolute', width: 240, height: 240, borderRadius: 120, right: -90, top: -120, opacity: 0.14 },
  heroExpr: { color: 'rgba(255,255,255,0.65)', fontSize: 20, marginTop: 18, fontVariant: ['tabular-nums'] },
  heroResult: { fontSize: 50, fontWeight: '800', letterSpacing: -1, marginTop: 2, alignSelf: 'stretch', fontVariant: ['tabular-nums'] },
  card: { borderWidth: 1, borderRadius: radius.lg, paddingHorizontal: 16 },
  row: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', paddingVertical: 14, gap: 16 },
  key: { fontSize: 14, fontWeight: '600' },
  value: { fontSize: 15, fontWeight: '700', flexShrink: 1, textAlign: 'right', fontVariant: ['tabular-nums'] },
  twoCols: { flexDirection: 'row', gap: 10, marginTop: 10 },
});
