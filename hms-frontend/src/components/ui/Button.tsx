import React from 'react';
import {
  ActivityIndicator,
  Pressable,
  StyleSheet,
  Text,
  ViewStyle,
} from 'react-native';

interface ButtonProps {
  title: string;
  onPress: () => void;
  variant?: 'primary' | 'secondary' | 'outline' | 'danger';
  size?: 'sm' | 'md' | 'lg';
  loading?: boolean;
  disabled?: boolean;
  style?: ViewStyle;
}

export const Button: React.FC<ButtonProps> = ({
  title,
  onPress,
  variant = 'primary',
  size = 'md',
  loading = false,
  disabled = false,
  style,
}) => {
  const getBackgroundColor = (pressed: boolean) => {
    if (disabled || loading) return '#E2E8F0';
    switch (variant) {
      case 'primary':
        return pressed ? '#1D4ED8' : '#2563EB';
      case 'secondary':
        return pressed ? '#334155' : '#475569';
      case 'danger':
        return pressed ? '#B91C1C' : '#DC2626';
      case 'outline':
        return pressed ? '#EFF6FF' : 'transparent';
    }
  };

  const getTextColor = () => {
    if (disabled || loading) return '#94A3B8';
    if (variant === 'outline') return '#2563EB';
    return '#FFFFFF';
  };

  return (
    <Pressable
      onPress={onPress}
      disabled={disabled || loading}
      style={({ pressed }) => [
        styles.base,
        styles[size],
        variant === 'outline' && styles.outlineBorder,
        { backgroundColor: getBackgroundColor(pressed) },
        style,
      ]}
    >
      {loading ? (
        <ActivityIndicator size="small" color={getTextColor()} />
      ) : (
        <Text style={[styles.text, styles[`text_${size}`], { color: getTextColor() }]}>
          {title}
        </Text>
      )}
    </Pressable>
  );
};

const styles = StyleSheet.create({
  base: {
    borderRadius: 8,
    alignItems: 'center',
    justifyContent: 'center',
    flexDirection: 'row',
  },
  sm: {
    paddingVertical: 6,
    paddingHorizontal: 12,
  },
  md: {
    paddingVertical: 10,
    paddingHorizontal: 16,
  },
  lg: {
    paddingVertical: 14,
    paddingHorizontal: 24,
  },
  outlineBorder: {
    borderWidth: 1.5,
    borderColor: '#2563EB',
  },
  text: {
    fontWeight: '600',
  },
  text_sm: {
    fontSize: 13,
  },
  text_md: {
    fontSize: 15,
  },
  text_lg: {
    fontSize: 17,
  },
});
