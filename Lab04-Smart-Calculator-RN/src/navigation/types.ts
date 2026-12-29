import type { NativeStackScreenProps } from '@react-navigation/native-stack';

/** Danh sách màn hình và tham số của từng màn (Task 5). Detail nhận ID thật. */
export type RootStackParamList = {
  Calculator: undefined;
  History: undefined;
  Detail: { id: string };
  Operations: undefined;
};

export type ScreenProps<T extends keyof RootStackParamList> = NativeStackScreenProps<RootStackParamList, T>;
