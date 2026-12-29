import React from 'react';
import { FlatList, StyleSheet, Text, View } from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { useCalculations } from '../context/CalculationContext';
import { OPERATIONS } from '../models/calculation';
import { OperationBadge, ScreenHeader } from '../components/ui';
import { ScreenProps } from '../navigation/types';
import { radius } from '../theme/theme';

/** Danh sách TĨNH (Task 3): FlatList với dữ liệu cố định OPERATIONS. */
export default function OperationsScreen({ navigation }: ScreenProps<'Operations'>) {
  const { colors } = useCalculations();
  const insets = useSafeAreaInsets();
  return (
    <View style={[styles.screen, { backgroundColor: colors.bg }]}>
      <ScreenHeader title="Phép toán hỗ trợ" subtitle="Danh sách tĩnh · FlatList" onBack={() => navigation.goBack()} />
      <FlatList
        data={OPERATIONS}
        keyExtractor={(o) => o.key}
        contentContainerStyle={[styles.content, { paddingBottom: insets.bottom + 24 }]}
        ItemSeparatorComponent={() => <View style={{ height: 10 }} />}
        renderItem={({ item }) => (
          <View style={[styles.row, { backgroundColor: colors.surface, borderColor: colors.border }]}>
            <OperationBadge op={item.key} />
            <View style={{ flex: 1 }}>
              <View style={styles.titleRow}>
                <Text style={[styles.name, { color: colors.text }]}>{item.name}</Text>
                <Text style={[styles.english, { color: colors.muted }]}>{item.english}</Text>
                {item.extra && (
                  <View style={[styles.tag, { backgroundColor: colors.primarySoft }]}>
                    <Text style={[styles.tagText, { color: colors.primary }]}>MỞ RỘNG</Text>
                  </View>
                )}
              </View>
              <Text style={[styles.example, { color: item.color }]}>{item.example}</Text>
            </View>
          </View>
        )}
      />
    </View>
  );
}

const styles = StyleSheet.create({
  screen: { flex: 1 },
  content: { paddingHorizontal: 20, width: '100%', maxWidth: 560, alignSelf: 'center' },
  row: { flexDirection: 'row', alignItems: 'center', gap: 14, padding: 14, borderRadius: radius.lg, borderWidth: 1 },
  titleRow: { flexDirection: 'row', alignItems: 'center', gap: 8, flexWrap: 'wrap' },
  name: { fontSize: 16, fontWeight: '800' },
  english: { fontSize: 13, fontWeight: '500' },
  tag: { paddingHorizontal: 7, paddingVertical: 2, borderRadius: 6 },
  tagText: { fontSize: 10, fontWeight: '800', letterSpacing: 0.8 },
  example: { fontSize: 14, fontWeight: '700', marginTop: 4, fontVariant: ['tabular-nums'] },
});
