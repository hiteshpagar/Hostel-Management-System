import React, { useEffect, useState } from 'react';
import {
  ActivityIndicator,
  Pressable,
  ScrollView,
  StyleSheet,
  Text,
  View,
} from 'react-native';
import { router } from 'expo-router';
import { useAuth } from '@/context/AuthContext';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { Card } from '@/components/ui/Card';
import { StatCard } from '@/components/ui/StatCard';
import { dashboardApi } from '@/services/api';
import {
  HostelDashboardStats,
  StudentDashboardStats,
  SuperAdminDashboardStats,
} from '@/types';

export default function HomeScreen() {
  const { user, isAuthenticated, isLoading, logout } = useAuth();

  const [hostelStats, setHostelStats] = useState<HostelDashboardStats | null>(null);
  const [superAdminStats, setSuperAdminStats] = useState<SuperAdminDashboardStats | null>(null);
  const [studentStats, setStudentStats] = useState<StudentDashboardStats | null>(null);
  const [loadingStats, setLoadingStats] = useState(false);

  useEffect(() => {
    if (!isAuthenticated) return;

    if (user?.mustChangePassword) {
      router.replace('/change-password');
      return;
    }

    const loadStats = async () => {
      setLoadingStats(true);
      try {
        if (user?.role === 'ROLE_SUPER_ADMIN') {
          const data = await dashboardApi.getSuperAdminStats();
          setSuperAdminStats(data);
        } else if (user?.role === 'ROLE_STUDENT') {
          const data = await dashboardApi.getStudentStats();
          setStudentStats(data);
        } else if (user?.hostelId) {
          const data = await dashboardApi.getHostelStats(user.hostelId);
          setHostelStats(data);
        }
      } catch (err) {
        console.error('Failed to load dashboard statistics', err);
      } finally {
        setLoadingStats(false);
      }
    };

    loadStats();
  }, [isAuthenticated, user]);

  if (isLoading) {
    return (
      <View style={styles.centerContainer}>
        <ActivityIndicator size="large" color="#2563EB" />
        <Text style={styles.loadingText}>Initializing HMS Platform...</Text>
      </View>
    );
  }

  if (!isAuthenticated || !user) {
    return (
      <View style={styles.centerContainer}>
        <Card style={styles.guestCard}>
          <Text style={styles.guestIcon}>🏢</Text>
          <Text style={styles.guestTitle}>Hostel Management System</Text>
          <Text style={styles.guestSubtitle}>
            Welcome to the SaaS HMS portal. Please sign in with your credentials to access your dashboard.
          </Text>
          <Button
            title="Sign In to Portal"
            onPress={() => router.push('/login')}
            size="lg"
            style={styles.signInBtn}
          />
        </Card>
      </View>
    );
  }

  return (
    <ScrollView style={styles.container} contentContainerStyle={styles.scrollContent}>
      {/* HEADER SECTION */}
      <Card style={styles.userHeaderCard}>
        <View style={styles.userHeaderLeft}>
          <View style={styles.avatar}>
            <Text style={styles.avatarText}>
              {user.fullName ? user.fullName[0].toUpperCase() : 'U'}
            </Text>
          </View>
          <View>
            <View style={styles.nameRow}>
              <Text style={styles.userName}>{user.fullName}</Text>
              <Badge status={user.role.replace('ROLE_', '')} />
            </View>
            <Text style={styles.userEmail}>
              {user.email} {user.hostelName ? `• ${user.hostelName}` : ''}
            </Text>
          </View>
        </View>
        <Button
          title="Sign Out"
          variant="outline"
          size="sm"
          onPress={() => {
            logout();
            router.replace('/login');
          }}
        />
      </Card>

      {loadingStats && (
        <View style={styles.statsLoadingRow}>
          <ActivityIndicator size="small" color="#2563EB" />
          <Text style={styles.statsLoadingText}>Refreshing live dashboard data...</Text>
        </View>
      )}

      {/* VIEW 1: SUPER ADMIN DASHBOARD */}
      {user.role === 'ROLE_SUPER_ADMIN' && superAdminStats && (
        <View style={styles.dashboardSection}>
          <Text style={styles.sectionTitle}>🌐 Platform Overview (Macro Metrics)</Text>
          <View style={styles.grid}>
            <StatCard
              title="Total Hostels"
              value={superAdminStats.totalHostels}
              subtitle={`${superAdminStats.activeHostels} Active Tenants`}
              accentColor="#2563EB"
            />
            <StatCard
              title="Platform Occupancy"
              value={`${superAdminStats.platformOccupancyRate}%`}
              subtitle={`${superAdminStats.totalOccupiedBedsPlatform} / ${superAdminStats.totalBedsPlatform} Beds`}
              accentColor="#10B981"
            />
            <StatCard
              title="Total Residents"
              value={superAdminStats.totalStudentsPlatform}
              subtitle="Registered Students"
              accentColor="#8B5CF6"
            />
          </View>

          <View style={styles.grid}>
            <StatCard
              title="Platform Revenue"
              value={`₹${superAdminStats.totalRevenueCollectedPlatform.toLocaleString()}`}
              subtitle={`Total Invoiced: ₹${superAdminStats.totalInvoicedPlatform.toLocaleString()}`}
              accentColor="#059669"
            />
            <StatCard
              title="Pending Platform Dues"
              value={`₹${superAdminStats.totalPendingDuePlatform.toLocaleString()}`}
              subtitle="Uncollected fees"
              accentColor="#DC2626"
            />
            <StatCard
              title="Active Incidents"
              value={superAdminStats.totalOpenComplaintsPlatform}
              subtitle="Open Tickets Across Hostels"
              accentColor="#F59E0B"
            />
          </View>
        </View>
      )}

      {/* VIEW 2: HOSTEL ADMIN / WARDEN DASHBOARD */}
      {(user.role === 'ROLE_HOSTEL_ADMIN' || user.role === 'ROLE_WARDEN' || user.role === 'ROLE_STAFF') &&
        hostelStats && (
          <View style={styles.dashboardSection}>
            <Text style={styles.sectionTitle}>
              📊 {hostelStats.hostelName} • Operations Command Center
            </Text>

            <View style={styles.grid}>
              <StatCard
                title="Occupancy Rate"
                value={`${hostelStats.occupancyRatePercentage}%`}
                subtitle={`${hostelStats.occupiedBeds} of ${hostelStats.totalBeds} Beds Occupied`}
                accentColor="#10B981"
              />
              <StatCard
                title="Available Beds"
                value={hostelStats.availableBeds}
                subtitle={`${hostelStats.maintenanceBeds} in Maintenance`}
                accentColor="#2563EB"
              />
              <StatCard
                title="Resident Students"
                value={hostelStats.totalStudents}
                subtitle={`Across ${hostelStats.totalBlocks} Blocks`}
                accentColor="#8B5CF6"
              />
            </View>

            <View style={styles.grid}>
              <StatCard
                title="Pending Outpasses"
                value={hostelStats.pendingLeavesCount}
                subtitle={`${hostelStats.approvedActiveLeavesCount} Residents Currently Out`}
                accentColor="#F59E0B"
              />
              <StatCard
                title="Open Complaints"
                value={hostelStats.openComplaintsCount}
                subtitle={`${hostelStats.inProgressComplaintsCount} In Progress`}
                accentColor="#EF4444"
              />
              <StatCard
                title="Revenue Collected"
                value={`₹${hostelStats.totalPaidAmount.toLocaleString()}`}
                subtitle={`Pending Dues: ₹${hostelStats.totalPendingDueAmount.toLocaleString()}`}
                accentColor="#059669"
              />
            </View>
          </View>
        )}

      {/* VIEW 3: STUDENT RESIDENT DASHBOARD */}
      {user.role === 'ROLE_STUDENT' && studentStats && (
        <View style={styles.dashboardSection}>
          <Text style={styles.sectionTitle}>🛏️ My Residence & Accommodation</Text>

          <Card style={styles.studentRoomCard}>
            <View style={styles.roomBadgeHeader}>
              <Text style={styles.roomHeaderTitle}>Room Allocation</Text>
              <Badge status={studentStats.bedLabel ? 'ACTIVE' : 'PENDING'} />
            </View>
            <View style={styles.roomDetailsGrid}>
              <View style={styles.roomDetailItem}>
                <Text style={styles.detailLabel}>Hostel</Text>
                <Text style={styles.detailValue}>{studentStats.hostelName}</Text>
              </View>
              <View style={styles.roomDetailItem}>
                <Text style={styles.detailLabel}>Block / Wing</Text>
                <Text style={styles.detailValue}>{studentStats.blockName || 'Unassigned'}</Text>
              </View>
              <View style={styles.roomDetailItem}>
                <Text style={styles.detailLabel}>Room No.</Text>
                <Text style={styles.detailValue}>{studentStats.roomNumber || '—'}</Text>
              </View>
              <View style={styles.roomDetailItem}>
                <Text style={styles.detailLabel}>Bed Label</Text>
                <Text style={styles.detailValue}>{studentStats.bedLabel || '—'}</Text>
              </View>
            </View>
          </Card>

          <View style={styles.grid}>
            <StatCard
              title="Fee Dues"
              value={`₹${studentStats.totalPendingDues.toLocaleString()}`}
              subtitle={`${studentStats.pendingInvoicesCount} Pending Invoices`}
              accentColor={studentStats.totalPendingDues > 0 ? '#DC2626' : '#10B981'}
            />
            <StatCard
              title="Gatepass Status"
              value={studentStats.hasActiveLeave ? studentStats.activeLeaveStatus : 'NORMAL'}
              subtitle={`${studentStats.totalLeavesApplied} Outpasses Applied`}
              accentColor="#2563EB"
            />
            <StatCard
              title="Open Tickets"
              value={studentStats.openComplaintsCount}
              subtitle="Maintenance Requests"
              accentColor="#F59E0B"
            />
          </View>
        </View>
      )}
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#F8FAFC',
  },
  scrollContent: {
    padding: 20,
    paddingBottom: 60,
  },
  centerContainer: {
    flex: 1,
    backgroundColor: '#F8FAFC',
    justifyContent: 'center',
    alignItems: 'center',
    padding: 24,
  },
  loadingText: {
    marginTop: 12,
    fontSize: 14,
    color: '#64748B',
  },
  guestCard: {
    width: '100%',
    maxWidth: 440,
    padding: 32,
    alignItems: 'center',
  },
  guestIcon: {
    fontSize: 48,
    marginBottom: 12,
  },
  guestTitle: {
    fontSize: 22,
    fontWeight: '800',
    color: '#0F172A',
    marginBottom: 8,
    textAlign: 'center',
  },
  guestSubtitle: {
    fontSize: 14,
    color: '#64748B',
    textAlign: 'center',
    lineHeight: 20,
    marginBottom: 24,
  },
  signInBtn: {
    width: '100%',
  },
  userHeaderCard: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    marginBottom: 20,
    padding: 16,
  },
  userHeaderLeft: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
  },
  avatar: {
    width: 44,
    height: 44,
    borderRadius: 22,
    backgroundColor: '#2563EB',
    alignItems: 'center',
    justifyContent: 'center',
  },
  avatarText: {
    color: '#FFFFFF',
    fontSize: 18,
    fontWeight: '700',
  },
  nameRow: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
  },
  userName: {
    fontSize: 16,
    fontWeight: '700',
    color: '#0F172A',
  },
  userEmail: {
    fontSize: 12,
    color: '#64748B',
    marginTop: 2,
  },
  statsLoadingRow: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
    marginBottom: 16,
  },
  statsLoadingText: {
    fontSize: 12,
    color: '#64748B',
  },
  dashboardSection: {
    gap: 16,
  },
  sectionTitle: {
    fontSize: 16,
    fontWeight: '700',
    color: '#1E293B',
    marginBottom: 4,
  },
  grid: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: 12,
  },
  studentRoomCard: {
    padding: 18,
    backgroundColor: '#FFFFFF',
  },
  roomBadgeHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 14,
  },
  roomHeaderTitle: {
    fontSize: 15,
    fontWeight: '700',
    color: '#1E293B',
  },
  roomDetailsGrid: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: 16,
  },
  roomDetailItem: {
    minWidth: 120,
    flex: 1,
  },
  detailLabel: {
    fontSize: 11,
    color: '#94A3B8',
    textTransform: 'uppercase',
    fontWeight: '600',
    marginBottom: 2,
  },
  detailValue: {
    fontSize: 14,
    fontWeight: '600',
    color: '#0F172A',
  },
});
