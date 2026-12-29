import React, { memo, useEffect, useRef } from 'react';
import { Animated, StyleSheet, Text, View } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { Calculation, getOperation } from '../models/calculation';
import { expressionOf, formatNumber, formatTime } from '../utils/calculator';
import { useCalculations } from '../context/CalculationContext';
import { OperationBadge, PressableScale } from './ui';
import { radius } from '../theme/theme';

/**
 * Dòng tùy chỉnh (Task 4): icon phép toán, biểu thức, kết quả, thời gian.
 * onPress -> mở Detail; onLongPress -> hỏi xác nhận xóa.
 */
function CalculationItemBase({
  item, onPress, onLongPress, compact = false,
}: {
  item: Calculation;
  onPress: (item: Calculation) => void;
  onLongPress: (item: Calculation) => void;
  compact?: boolean;
}) {
  const { colors } = useCalculations();
  const info = getOperation(item.operation);

  // Bản ghi vừa tạo (< 1.5 giây) thì trượt vào nhẹ nhàng
  const isNew = Date.now() - item.timestamp < 1500;
  const enter = useRef(new Animated.Value(isNew ? 0 : 1)).current;
  useEffect(() => {
    if (isNew) Animated.spring(enter, { toValue: 1, useNativeDriver: true, speed: 14, bounciness: 8 }).start();
  }, [enter, isNew]);

  return (
    <Animated.View style={{
      opacity: enter,
      transform: [{ translateY: enter.interpolate({ inputRange: [0, 1], outputRange: [-16, 0] }) }],
    }}>
    <PressableScale
      scaleTo={0.97}
      onPress={() => onPress(item)}
      onLongPress={() => onLongPress(item)}
      delayLongPress={350}
      accessibilityRole="button"
      accessibilityLabel={`${expressionOf(item)} bằng ${formatNumber(item.result)}`}
      accessibilityHint="Chạm để xem chi tiết, nhấn giữ để xóa"
      style={[styles.row, { backgroundColor: colors.surface, borderColor: colors.border }, compact && styles.compact]}
    >
      <View style={[styles.accent, { backgroundColor: info.color }]} />
      <OperationBadge op={item.operation} size={compact ? 36 : 42} />
      <View style={styles.middle}>
        <Text style={[styles.expr, { color: colors.text }]} numberOfLines={1}>{expressionOf(item)}</Text>
        <View style={styles.meta}>
          <Ionicons name="time-outline" size={12} color={colors.faint} />
          <Text style={[styles.metaText, { color: colors.faint }]}>{formatTime(item.timestamp)} · {info.name}</Text>
        </View>
      </View>
      <View style={[styles.resultPill, { backgroundColor: info.color + '1F' }]}>
        <Text style={[styles.result, { color: info.color }]} numberOfLines={1} adjustsFontSizeToFit>
          = {formatNumber(item.result)}
        </Text>
      </View>
      <Ionicons name="chevron-forward" size={16} color={colors.faint} />
    </PressableScale>
    </Animated.View>
  );
}

// memo: dòng không đổi thì không vẽ lại khi danh sách thay đổi
export const CalculationItem = memo(CalculationItemBase);

const styles = StyleSheet.create({
  row: {
    flexDirection: 'row', alignItems: 'center', gap: 12,
    paddingVertical: 12, paddingLeft: 16, paddingRight: 12,
    borderRadius: radius.lg, borderWidth: 1, overflow: 'hidden',
  },
  compact: { paddingVertical: 10 },
  accent: { position: 'absolute', left: 0, top: 0, bottom: 0, width: 4 },
  middle: { flex: 1, minWidth: 0 },
  expr: { fontSize: 16, fontWeight: '700', fontVariant: ['tabular-nums'] },
  meta: { flexDirection: 'row', alignItems: 'center', gap: 4, marginTop: 4 },
  metaText: { fontSize: 12, fontWeight: '500' },
  resultPill: { maxWidth: '38%', paddingHorizontal: 10, paddingVertical: 6, borderRadius: 10 },
  result: { fontSize: 15, fontWeight: '800', fontVariant: ['tabular-nums'] },
});
