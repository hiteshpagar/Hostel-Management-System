import { Platform } from 'react-native';
import Constants from 'expo-constants';
import {
  ApiResponse,
  AuthResponse,
  Bed,
  Complaint,
  Hostel,
  HostelBlock,
  HostelDashboardStats,
  Invoice,
  LeaveRequest,
  Payment,
  Room,
  StudentDashboardStats,
  StudentProfile,
  SuperAdminDashboardStats,
  User,
} from '@/types';

// Dynamic API URL for Web, Android Emulator, and Physical Devices
export const getApiBaseUrl = (): string => {
  if (process.env.EXPO_PUBLIC_API_URL) {
    return process.env.EXPO_PUBLIC_API_URL;
  }

  // On Web, localhost is the browser's machine
  if (Platform.OS === 'web') {
    return 'http://localhost:8080/api/v1';
  }

  // On Mobile via Expo Go or Dev client, dynamically use the bundler host IP
  const hostUri = Constants.expoConfig?.hostUri;
  if (hostUri) {
    const ip = hostUri.split(':')[0];
    return `http://${ip}:8080/api/v1`;
  }

  // Fallback for standard Android Emulator (where host is 10.0.2.2)
  if (Platform.OS === 'android') {
    return 'http://10.0.2.2:8080/api/v1';
  }

  return 'http://localhost:8080/api/v1';
};

let authToken: string | null = null;
let logoutCallback: (() => void) | null = null;

// Cross-platform storage for token
const TOKEN_KEY = 'hms_auth_token';

export const setStoredToken = (token: string | null) => {
  authToken = token;
  if (Platform.OS === 'web' && typeof window !== 'undefined') {
    if (token) {
      localStorage.setItem(TOKEN_KEY, token);
    } else {
      localStorage.removeItem(TOKEN_KEY);
    }
  }
};

export const getStoredToken = (): string | null => {
  if (authToken) return authToken;
  if (Platform.OS === 'web' && typeof window !== 'undefined') {
    return localStorage.getItem(TOKEN_KEY);
  }
  return null;
};

export const onUnauthorized = (cb: () => void) => {
  logoutCallback = cb;
};

async function request<T>(
  endpoint: string,
  options: RequestInit = {}
): Promise<T> {
  const token = getStoredToken();
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    Accept: 'application/json',
    ...(options.headers as Record<string, string>),
  };

  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }

  const url = `${getApiBaseUrl()}${endpoint}`;

  try {
    const res = await fetch(url, {
      ...options,
      headers,
    });

    const json: ApiResponse<T> = await res.json();

    if (!res.ok) {
      if (res.status === 401 && logoutCallback) {
        setStoredToken(null);
        logoutCallback();
      }
      throw new Error(json.message || `Request failed with status ${res.status}`);
    }

    return json.data;
  } catch (err: any) {
    throw new Error(err.message || 'Network error occurred');
  }
}

// ==========================================
// AUTH API
// ==========================================
export const authApi = {
  login: (credentials: { email: string; password: string }) =>
    request<AuthResponse>('/auth/login', {
      method: 'POST',
      body: JSON.stringify(credentials),
    }),

  getCurrentUser: () => request<User>('/auth/me'),

  changePassword: (data: { oldPassword: string; newPassword: string }) =>
    request<{ message: string }>('/auth/change-password', {
      method: 'POST',
      body: JSON.stringify(data),
    }),
};

// ==========================================
// DASHBOARD API
// ==========================================
export const dashboardApi = {
  getHostelStats: (hostelId: number) =>
    request<HostelDashboardStats>(`/dashboard/hostels/${hostelId}`),

  getSuperAdminStats: () =>
    request<SuperAdminDashboardStats>('/dashboard/super-admin'),

  getStudentStats: () => request<StudentDashboardStats>('/dashboard/student'),
};

// ==========================================
// HOSTEL MANAGEMENT API
// ==========================================
export const hostelApi = {
  getAllHostels: () => request<Hostel[]>('/hostels'),

  getHostelById: (id: number) => request<Hostel>(`/hostels/${id}`),

  createHostel: (data: any) =>
    request<Hostel>('/hostels', {
      method: 'POST',
      body: JSON.stringify(data),
    }),

  getStaff: (hostelId: number) => request<User[]>(`/hostels/${hostelId}/staff`),

  addStaff: (hostelId: number, data: any) =>
    request<User>(`/hostels/${hostelId}/staff`, {
      method: 'POST',
      body: JSON.stringify(data),
    }),
};

// ==========================================
// INVENTORY & ROOMS API
// ==========================================
export const inventoryApi = {
  getBlocks: (hostelId: number) =>
    request<HostelBlock[]>(`/hostels/${hostelId}/blocks`),

  createBlock: (hostelId: number, data: any) =>
    request<HostelBlock>(`/hostels/${hostelId}/blocks`, {
      method: 'POST',
      body: JSON.stringify(data),
    }),

  getRooms: (hostelId: number, floor?: number, roomType?: string) => {
    const params = new URLSearchParams();
    if (floor !== undefined) params.append('floor', floor.toString());
    if (roomType) params.append('roomType', roomType);
    const qs = params.toString() ? `?${params.toString()}` : '';
    return request<Room[]>(`/hostels/${hostelId}/rooms${qs}`);
  },

  createRoom: (blockId: number, data: any) =>
    request<Room>(`/blocks/${blockId}/rooms`, {
      method: 'POST',
      body: JSON.stringify(data),
    }),

  getAvailableBeds: (hostelId: number) =>
    request<Bed[]>(`/hostels/${hostelId}/beds/available`),

  updateBedStatus: (bedId: number, status: string) =>
    request<Bed>(`/beds/${bedId}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status }),
    }),
};

// ==========================================
// STUDENT ONBOARDING & PROFILES API
// ==========================================
export const studentApi = {
  onboardStudent: (hostelId: number, data: any) =>
    request<StudentProfile>(`/hostels/${hostelId}/students`, {
      method: 'POST',
      body: JSON.stringify(data),
    }),

  getStudentsByHostel: (hostelId: number, search?: string, department?: string) => {
    const params = new URLSearchParams();
    if (search) params.append('search', search);
    if (department) params.append('department', department);
    const qs = params.toString() ? `?${params.toString()}` : '';
    return request<StudentProfile[]>(`/hostels/${hostelId}/students${qs}`);
  },

  getStudentById: (studentId: number) =>
    request<StudentProfile>(`/students/${studentId}`),

  getMyProfile: () => request<StudentProfile>('/students/my-profile'),

  allocateBed: (studentId: number, bedId: number, notes?: string) =>
    request<StudentProfile>(`/students/${studentId}/allocate`, {
      method: 'POST',
      body: JSON.stringify({ bedId, notes }),
    }),

  transferBed: (studentId: number, newBedId: number, notes?: string) =>
    request<StudentProfile>(`/students/${studentId}/transfer`, {
      method: 'POST',
      body: JSON.stringify({ newBedId, notes }),
    }),

  vacateBed: (studentId: number, notes?: string) =>
    request<StudentProfile>(`/students/${studentId}/vacate`, {
      method: 'POST',
      body: JSON.stringify({ notes }),
    }),
};

// ==========================================
// LEAVE & OUTPASS API
// ==========================================
export const leaveApi = {
  applyLeave: (data: any) =>
    request<LeaveRequest>('/leaves', {
      method: 'POST',
      body: JSON.stringify(data),
    }),

  getMyLeaves: () => request<LeaveRequest[]>('/leaves/my-leaves'),

  cancelLeave: (id: number) =>
    request<LeaveRequest>(`/leaves/${id}/cancel`, {
      method: 'PUT',
    }),

  getHostelLeaves: (hostelId: number, status?: string, search?: string) => {
    const params = new URLSearchParams();
    if (status) params.append('status', status);
    if (search) params.append('search', search);
    const qs = params.toString() ? `?${params.toString()}` : '';
    return request<LeaveRequest[]>(`/hostels/${hostelId}/leaves${qs}`);
  },

  reviewLeave: (id: number, status: 'APPROVED' | 'REJECTED', rejectionReason?: string) =>
    request<LeaveRequest>(`/leaves/${id}/review`, {
      method: 'PUT',
      body: JSON.stringify({ status, rejectionReason }),
    }),

  recordReturn: (id: number, notes?: string) =>
    request<LeaveRequest>(`/leaves/${id}/return`, {
      method: 'PUT',
      body: JSON.stringify({ notes }),
    }),
};

// ==========================================
// COMPLAINTS & TICKETS API
// ==========================================
export const complaintApi = {
  createComplaint: (data: any) =>
    request<Complaint>('/complaints', {
      method: 'POST',
      body: JSON.stringify(data),
    }),

  getMyComplaints: () => request<Complaint[]>('/complaints/my-complaints'),

  getAssignedComplaints: () => request<Complaint[]>('/complaints/assigned'),

  getHostelComplaints: (
    hostelId: number,
    filters?: { status?: string; category?: string; priority?: string; search?: string }
  ) => {
    const params = new URLSearchParams();
    if (filters?.status) params.append('status', filters.status);
    if (filters?.category) params.append('category', filters.category);
    if (filters?.priority) params.append('priority', filters.priority);
    if (filters?.search) params.append('search', filters.search);
    const qs = params.toString() ? `?${params.toString()}` : '';
    return request<Complaint[]>(`/hostels/${hostelId}/complaints${qs}`);
  },

  assignComplaint: (id: number, staffUserId: number, notes?: string) =>
    request<Complaint>(`/complaints/${id}/assign`, {
      method: 'PUT',
      body: JSON.stringify({ staffUserId, notes }),
    }),

  updateStatus: (id: number, status: string, resolutionNotes?: string) =>
    request<Complaint>(`/complaints/${id}/status`, {
      method: 'PUT',
      body: JSON.stringify({ status, resolutionNotes }),
    }),
};

// ==========================================
// FINANCE & PAYMENTS API
// ==========================================
export const financeApi = {
  createInvoice: (hostelId: number, data: any) =>
    request<Invoice>(`/hostels/${hostelId}/invoices`, {
      method: 'POST',
      body: JSON.stringify(data),
    }),

  getHostelInvoices: (hostelId: number, status?: string, search?: string) => {
    const params = new URLSearchParams();
    if (status) params.append('status', status);
    if (search) params.append('search', search);
    const qs = params.toString() ? `?${params.toString()}` : '';
    return request<Invoice[]>(`/hostels/${hostelId}/invoices${qs}`);
  },

  getMyInvoices: () => request<Invoice[]>('/invoices/my-invoices'),

  recordPayment: (invoiceId: number, data: any) =>
    request<Payment>(`/invoices/${invoiceId}/payments`, {
      method: 'POST',
      body: JSON.stringify(data),
    }),

  getInvoicePayments: (invoiceId: number) =>
    request<Payment[]>(`/invoices/${invoiceId}/payments`),

  getPaymentByReceipt: (receiptNumber: string) =>
    request<Payment>(`/payments/${receiptNumber}`),
};
