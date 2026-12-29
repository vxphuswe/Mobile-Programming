import React, { useRef } from 'react';
import {
  Animated, Pressable, PressableProps, StyleProp, StyleSheet, Text, View, ViewStyle,
} from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { Ionicons } from '@expo/vector-icons';
import { useCalculations } from '../context/CalculationContext';
import { getOperation, OperationKey } from '../models/calculation';
import { radius } from '../theme/theme';

type IconName = React.ComponentProps<typeof Ionicons>['name'];

const AnimatedPressable = Animated.createAnimatedComponent(Pressable);

/** Pressable có hiệu ứng nhún nhẹ khi nhấn – dùng cho mọi nút. */
export function PressableScale({
  style, children, scaleTo = 0.95, ...rest
}: Omit<PressableProps, 'style' | 'children'> & { style?: StyleProp<ViewStyle>; children: React.ReactNode; scaleTo?: number }) {
  const scale = useRef(new Animated.Value(1)).current;
  const to = (v: number) => Animated.spring(scale, { toValue: v, useNativeDriver: true, speed: 40, bounciness: 6 }).start();
  return (
    <AnimatedPressable
      {...rest}
      onPressIn={(e) => { to(scaleTo); rest.onPressIn?.(e); }}
      onPressOut={(e) => { to(1); rest.onPressOut?.(e); }}
      style={[style, { transform: [{ scale }] }, rest.disabled ? { opacity: 0.45 } : null]}
    >
      {children}
    </AnimatedPressable>
  );
}

type Variant = 'primary' | 'secondary' | 'danger' | 'ghost';

export function AppButton({
  label, icon, onPress, variant = 'secondary', style, disabled,
}: {
  label: string; icon?: IconName; onPress: () => void; variant?: Variant;
  style?: StyleProp<ViewStyle>; disabled?: boolean;
}) {
  const { colors } = useCalculations();
  const bg = {
    primary: colors.primary, secondary: colors.surfaceAlt, danger: colors.dangerSoft, ghost: 'transparent',
  }[variant];
  const fg = {
    primary: colors.onPrimary, secondary: colors.text, danger: colors.danger, ghost: colors.primary,
  }[variant];
  return (
    <PressableScale
      onPress={onPress}
      disabled={disabled}
      accessibilityRole="button"
      accessibilityLabel={label}
      style={[
        styles.button,
        { backgroundColor: bg, borderColor: variant === 'secondary' ? colors.border : 'transparent' },
        variant === 'primary' && { shadowColor: colors.primary, shadowOpacity: 0.45, shadowRadius: 14, shadowOffset: { width: 0, height: 6 }, elevation: 6 },
        style,
      ]}
    >
      {icon && <Ionicons name={icon} size={18} color={fg} />}
      <Text style={[styles.buttonText, { color: fg }]} numberOfLines={1}>{label}</Text>
    </PressableScale>
  );
}

export function IconButton({ icon, onPress, label }: { icon: IconName; onPress: () => void; label: string }) {
  const { colors } = useCalculations();
  return (
    <PressableScale
      onPress={onPress}
      accessibilityRole="button"
      accessibilityLabel={label}
      hitSlop={8}
      style={[styles.iconButton, { backgroundColor: colors.surface, borderColor: colors.border }]}
    >
      <Ionicons name={icon} size={20} color={colors.text} />
    </PressableScale>
  );
}

/** Thanh tiêu đề tự làm (đẹp hơn header mặc định), có nút Back và vùng nút bên phải. */
export function ScreenHeader({
  title, subtitle, onBack, right,
}: { title: string; subtitle?: string; onBack?: () => void; right?: React.ReactNode }) {
  const { colors } = useCalculations();
  const insets = useSafeAreaInsets();
  return (
    <View style={[styles.header, { paddingTop: insets.top + 10 }]}>
      {onBack && <IconButton icon="chevron-back" onPress={onBack} label="Quay lại" />}
      <View style={{ flex: 1 }}>
        <Text style={[styles.title, { color: colors.text }]} numberOfLines={1}>{title}</Text>
        {subtitle ? <Text style={[styles.subtitle, { color: colors.muted }]} numberOfLines={1}>{subtitle}</Text> : null}
      </View>
      {right}
    </View>
  );
}

/** Ô vuông màu có ký hiệu phép toán. */
export function OperationBadge({ op, size = 42 }: { op: OperationKey; size?: number }) {
  const info = getOperation(op);
  return (
    <View style={[styles.badge, {
      width: size, height: size, borderRadius: size * 0.32,
      backgroundColor: info.color + '22', borderColor: info.color + '55',
    }]}>
      <Text style={{ color: info.color, fontSize: size * 0.48, fontWeight: '800', marginTop: -2 }}>{info.symbol}</Text>
    </View>
  );
}

export function SectionTitle({ title, right }: { title: string; right?: React.ReactNode }) {
  const { colors } = useCalculations();
  return (
    <View style={styles.section}>
      <View style={[styles.sectionDot, { backgroundColor: colors.primary }]} />
      <Text style={[styles.sectionText, { color: colors.muted }]}>{title}</Text>
      <View style={{ flex: 1 }} />
      {right}
    </View>
  );
}

export function EmptyState({ icon, title, hint }: { icon: IconName; title: string; hint: string }) {
  const { colors } = useCalculations();
  return (
    <View style={[styles.empty, { borderColor: colors.border }]}>
      <View style={[styles.emptyIcon, { backgroundColor: colors.primarySoft }]}>
        <Ionicons name={icon} size={26} color={colors.primary} />
      </View>
      <Text style={[styles.emptyTitle, { color: colors.text }]}>{title}</Text>
      <Text style={[styles.emptyHint, { color: colors.muted }]}>{hint}</Text>
    </View>
  );
}

const styles = StyleSheet.create({
  button: {
    minHeight: 50, borderRadius: radius.md, paddingHorizontal: 16, borderWidth: 1,
    flexDirection: 'row', alignItems: 'center', justifyContent: 'center', gap: 8,
  },
  buttonText: { fontSize: 15, fontWeight: '700' },
  iconButton: {
    width: 42, height: 42, borderRadius: 13, borderWidth: 1, alignItems: 'center', justifyContent: 'center',
  },
  header: { flexDirection: 'row', alignItems: 'center', gap: 12, paddingHorizontal: 20, paddingBottom: 12 },
  title: { fontSize: 22, fontWeight: '800', letterSpacing: -0.3 },
  subtitle: { fontSize: 12.5, marginTop: 2, fontWeight: '500' },
  badge: { alignItems: 'center', justifyContent: 'center', borderWidth: 1 },
  section: { flexDirection: 'row', alignItems: 'center', gap: 8, marginTop: 22, marginBottom: 10 },
  sectionDot: { width: 6, height: 6, borderRadius: 3 },
  sectionText: { fontSize: 12, fontWeight: '800', letterSpacing: 1.4 },
  empty: { alignItems: 'center', paddingVertical: 30, paddingHorizontal: 20, borderWidth: 1, borderStyle: 'dashed', borderRadius: radius.lg },
  emptyIcon: { width: 54, height: 54, borderRadius: 18, alignItems: 'center', justifyContent: 'center', marginBottom: 12 },
  emptyTitle: { fontSize: 16, fontWeight: '700' },
  emptyHint: { fontSize: 13, marginTop: 4, textAlign: 'center' },
});
