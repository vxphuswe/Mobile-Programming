import React, { useCallback, useEffect, useRef, useState } from 'react';
import { Animated, StyleSheet, Text } from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { Ionicons } from '@expo/vector-icons';
import { useCalculations } from '../context/CalculationContext';

type ToastKind = 'info' | 'success' | 'error';

/** Thông báo nhỏ trượt lên ở cuối màn hình (thay cho Snackbar). */
export function useToast() {
  const [toast, setToast] = useState<{ text: string; kind: ToastKind; key: number } | null>(null);
  const show = useCallback((text: string, kind: ToastKind = 'info') => {
    setToast({ text, kind, key: Date.now() });
  }, []);
  const hide = useCallback(() => setToast(null), []);
  const node = toast ? <Toast key={toast.key} text={toast.text} kind={toast.kind} onHide={hide} /> : null;
  return { show, node };
}

function Toast({ text, kind, onHide }: { text: string; kind: ToastKind; onHide: () => void }) {
  const { colors } = useCalculations();
  const insets = useSafeAreaInsets();
  const anim = useRef(new Animated.Value(0)).current;

  useEffect(() => {
    anim.setValue(0);
    const seq = Animated.sequence([
      Animated.spring(anim, { toValue: 1, useNativeDriver: true, speed: 18, bounciness: 7 }),
      Animated.delay(1800),
      Animated.timing(anim, { toValue: 0, duration: 220, useNativeDriver: true }),
    ]);
    seq.start(({ finished }) => finished && onHide());
    return () => seq.stop();
  }, [text, anim, onHide]);

  const icon = kind === 'success' ? 'checkmark-circle' : kind === 'error' ? 'alert-circle' : 'information-circle';
  const tint = kind === 'success' ? colors.success : kind === 'error' ? colors.danger : colors.primary;

  return (
    <Animated.View
      pointerEvents="none"
      style={[styles.toast, {
        bottom: insets.bottom + 20,
        backgroundColor: colors.dark ? '#1F2940' : '#1B2140',
        opacity: anim,
        transform: [{ translateY: anim.interpolate({ inputRange: [0, 1], outputRange: [30, 0] }) }],
      }]}
    >
      <Ionicons name={icon} size={20} color={tint} />
      <Text style={styles.text}>{text}</Text>
    </Animated.View>
  );
}

const styles = StyleSheet.create({
  toast: {
    position: 'absolute', left: 20, right: 20, flexDirection: 'row', alignItems: 'center', gap: 10,
    paddingHorizontal: 16, paddingVertical: 14, borderRadius: 16,
    shadowColor: '#000', shadowOpacity: 0.3, shadowRadius: 16, shadowOffset: { width: 0, height: 8 }, elevation: 10,
  },
  text: { color: '#FFFFFF', fontSize: 14, fontWeight: '600', flex: 1 },
});
