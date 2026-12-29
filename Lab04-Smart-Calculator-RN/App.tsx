import React from 'react';
import { StatusBar } from 'expo-status-bar';
import { NavigationContainer, DarkTheme, DefaultTheme } from '@react-navigation/native';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import { SafeAreaProvider } from 'react-native-safe-area-context';
import { CalculationProvider, useCalculations } from './src/context/CalculationContext';
import { RootStackParamList } from './src/navigation/types';
import CalculatorScreen from './src/screens/CalculatorScreen';
import HistoryScreen from './src/screens/HistoryScreen';
import DetailScreen from './src/screens/DetailScreen';
import OperationsScreen from './src/screens/OperationsScreen';

const Stack = createNativeStackNavigator<RootStackParamList>();

/** Điều hướng (Task 5): Calculator → History → Detail, và Calculator → Detail trực tiếp. */
function RootNavigator() {
  const { colors, darkMode } = useCalculations();
  const base = darkMode ? DarkTheme : DefaultTheme;
  return (
    <NavigationContainer
      theme={{ ...base, colors: { ...base.colors, background: colors.bg, card: colors.bg, primary: colors.primary } }}
    >
      <StatusBar style={darkMode ? 'light' : 'dark'} />
      <Stack.Navigator
        initialRouteName="Calculator"
        screenOptions={{
          headerShown: false,           // dùng thanh tiêu đề tự thiết kế
          animation: 'slide_from_right',
          contentStyle: { backgroundColor: colors.bg },
        }}
      >
        <Stack.Screen name="Calculator" component={CalculatorScreen} />
        <Stack.Screen name="History" component={HistoryScreen} />
        <Stack.Screen name="Detail" component={DetailScreen} />
        <Stack.Screen name="Operations" component={OperationsScreen} options={{ animation: 'fade_from_bottom' }} />
      </Stack.Navigator>
    </NavigationContainer>
  );
}

export default function App() {
  return (
    <SafeAreaProvider>
      {/* Shared state ở gốc ứng dụng (Task 6) */}
      <CalculationProvider>
        <RootNavigator />
      </CalculationProvider>
    </SafeAreaProvider>
  );
}
