import React from 'react';
import { StyleSheet, Text, View } from 'react-native';

interface BadgeProps {
  status: string;
  size?: 'sm' | 'md';
}

export const Badge: React.FC<BadgeProps> = ({ status, size = 'sm' }) => {
  const getBadgeStyle = (val: string) => {
    const s = val.toUpperCase();
    if (['ACTIVE', 'APPROVED', 'PAID', 'RESOLVED', 'CLOSED', 'COMPLETED', 'AVAILABLE'].includes(s)) {
      return { bg: '#DCFCE7', text: '#15803D' };
    }
    if (['PENDING', 'ASSIGNED', 'IN_PROGRESS', 'PARTIALLY_PAID', 'DAY_OUTPASS'].includes(s)) {
      return { bg: '#FEF3C7', text: '#B45309' };
    }
    if (['OCCUPIED', 'HIGH', 'URGENT', 'NIGHT_OUT', 'VACATION'].includes(s)) {
      return { bg: '#EFF6FF', text: '#1D4ED8' };
    }
    if (['REJECTED', 'CANCELLED', 'OVERDUE', 'MAINTENANCE', 'SUSPENDED'].includes(s)) {
      return { bg: '#FEE2E2', text: '#B91C1C' };
    }
    return { bg: '#F1F5F9', text: '#475569' };
  };

  const colors = getBadgeStyle(status);

  return (
    <View
      style={[
        styles.badge,
        size === 'md' && styles.badgeMd,
        { backgroundColor: colors.bg },
      ]}
    >
      <Text
        style={[
          styles.text,
          size === 'md' && styles.textMd,
          { color: colors.text },
        ]}
      >
        {status.replace(/_/g, ' ')}
      </Text>
    </View>
  );
};

const styles = StyleSheet.create({
  badge: {
    paddingHorizontal: 8,
    paddingVertical: 3,
    borderRadius: 6,
    alignSelf: 'flex-start',
  },
  badgeMd: {
    paddingHorizontal: 10,
    paddingVertical: 5,
    borderRadius: 8,
  },
  text: {
    fontSize: 11,
    fontWeight: '600',
    textTransform: 'uppercase',
  },
  textMd: {
    fontSize: 13,
    fontWeight: '600',
    textTransform: 'uppercase',
  },
});
