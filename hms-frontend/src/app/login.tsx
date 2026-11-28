import React, { useState } from 'react';
import {
  KeyboardAvoidingView,
  Platform,
  Pressable,
  ScrollView,
  StyleSheet,
  Text,
  View,
} from 'react-native';
import { router } from 'expo-router';
import { useAuth } from '@/context/AuthContext';
import { Button } from '@/components/ui/Button';
import { Card } from '@/components/ui/Card';
import { Input } from '@/components/ui/Input';

export default function LoginScreen() {
  const { login } = useAuth();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [errorMessage, setErrorMessage] = useState('');

  const handleLogin = async (loginEmail = email, loginPass = password) => {
    if (!loginEmail || !loginPass) {
      setErrorMessage('Please enter both email and password');
      return;
    }

    setErrorMessage('');
    setLoading(true);

    try {
      const user = await login(loginEmail.trim(), loginPass);
      if (user.mustChangePassword) {
        router.replace('/change-password');
      } else {
        router.replace('/');
      }
    } catch (err: any) {
      setErrorMessage(err.message || 'Login failed. Please check your credentials.');
    } finally {
      setLoading(false);
    }
  };

  const fillQuickCredentials = (e: string, p: string) => {
    setEmail(e);
    setPassword(p);
    handleLogin(e, p);
  };

  return (
    <KeyboardAvoidingView
      behavior={Platform.OS === 'ios' ? 'padding' : undefined}
      style={styles.container}
    >
      <ScrollView
        contentContainerStyle={styles.scrollContent}
        keyboardShouldPersistTaps="handled"
      >
        <View style={styles.header}>
          <Text style={styles.brandTitle}>🏢 HMS SaaS Platform</Text>
          <Text style={styles.subtitle}>Enterprise Hostel Management System</Text>
        </View>

        <Card style={styles.card}>
          <Text style={styles.cardTitle}>Sign in to your account</Text>

          {!!errorMessage && (
            <View style={styles.errorBox}>
              <Text style={styles.errorText}>⚠️ {errorMessage}</Text>
            </View>
          )}

          <Input
            label="Email Address"
            placeholder="e.g. admin@sunrisehostel.com"
            value={email}
            onChangeText={(text) => {
              setEmail(text);
              setErrorMessage('');
            }}
            keyboardType="email-address"
            autoCapitalize="none"
          />

          <Input
            label="Password"
            placeholder="Enter your password"
            value={password}
            onChangeText={(text) => {
              setPassword(text);
              setErrorMessage('');
            }}
            secureTextEntry
          />

          <Button
            title="Sign In"
            onPress={() => handleLogin()}
            loading={loading}
            size="lg"
            style={styles.loginBtn}
          />

          <View style={styles.divider}>
            <View style={styles.dividerLine} />
            <Text style={styles.dividerText}>QUICK DEMO LOGINS</Text>
            <View style={styles.dividerLine} />
          </View>

          <View style={styles.quickChips}>
            <Pressable
              style={styles.chip}
              onPress={() =>
                fillQuickCredentials('superadmin@hms.com', 'SuperAdmin@123')
              }
            >
              <Text style={styles.chipRole}>Super Admin</Text>
              <Text style={styles.chipEmail}>Platform Owner</Text>
            </Pressable>

            <Pressable
              style={styles.chip}
              onPress={() =>
                fillQuickCredentials('admin@sunrisehostel.com', 'Admin@123')
              }
            >
              <Text style={styles.chipRole}>Hostel Admin</Text>
              <Text style={styles.chipEmail}>Sunrise Campus</Text>
            </Pressable>

            <Pressable
              style={styles.chip}
              onPress={() =>
                fillQuickCredentials('rohan.verma@college.edu', 'Student@123')
              }
            >
              <Text style={styles.chipRole}>Student</Text>
              <Text style={styles.chipEmail}>Room 101</Text>
            </Pressable>
          </View>
        </Card>

        <Text style={styles.footerText}>
          HMS Enterprise Edition • Secured with JWT & RBAC
        </Text>
      </ScrollView>
    </KeyboardAvoidingView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#F8FAFC',
  },
  scrollContent: {
    flexGrow: 1,
    justifyContent: 'center',
    alignItems: 'center',
    padding: 20,
  },
  header: {
    alignItems: 'center',
    marginBottom: 24,
  },
  brandTitle: {
    fontSize: 26,
    fontWeight: '800',
    color: '#0F172A',
    marginBottom: 6,
  },
  subtitle: {
    fontSize: 14,
    color: '#64748B',
  },
  card: {
    width: '100%',
    maxWidth: 440,
    padding: 28,
  },
  cardTitle: {
    fontSize: 18,
    fontWeight: '700',
    color: '#1E293B',
    marginBottom: 20,
    textAlign: 'center',
  },
  errorBox: {
    backgroundColor: '#FEE2E2',
    padding: 10,
    borderRadius: 8,
    marginBottom: 16,
    borderWidth: 1,
    borderColor: '#FCA5A5',
  },
  errorText: {
    color: '#991B1B',
    fontSize: 13,
  },
  loginBtn: {
    marginTop: 8,
  },
  divider: {
    flexDirection: 'row',
    alignItems: 'center',
    marginVertical: 20,
  },
  dividerLine: {
    flex: 1,
    height: 1,
    backgroundColor: '#E2E8F0',
  },
  dividerText: {
    fontSize: 11,
    color: '#94A3B8',
    paddingHorizontal: 10,
    fontWeight: '600',
    letterSpacing: 0.5,
  },
  quickChips: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    gap: 8,
  },
  chip: {
    flex: 1,
    backgroundColor: '#F1F5F9',
    paddingVertical: 10,
    paddingHorizontal: 6,
    borderRadius: 8,
    alignItems: 'center',
    borderWidth: 1,
    borderColor: '#CBD5E1',
  },
  chipRole: {
    fontSize: 12,
    fontWeight: '700',
    color: '#2563EB',
  },
  chipEmail: {
    fontSize: 10,
    color: '#64748B',
    marginTop: 2,
  },
  footerText: {
    marginTop: 24,
    fontSize: 12,
    color: '#94A3B8',
  },
});
