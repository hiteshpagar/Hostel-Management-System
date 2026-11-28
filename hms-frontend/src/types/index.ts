export type RoleType =
  | 'ROLE_SUPER_ADMIN'
  | 'ROLE_HOSTEL_ADMIN'
  | 'ROLE_WARDEN'
  | 'ROLE_STAFF'
  | 'ROLE_STUDENT';

export type UserStatus = 'ACTIVE' | 'INACTIVE' | 'SUSPENDED';

export type BedStatus = 'AVAILABLE' | 'OCCUPIED' | 'MAINTENANCE' | 'RESERVED';

export type AllocationStatus = 'ACTIVE' | 'VACATED' | 'TRANSFERRED' | 'CANCELLED';

export type LeaveType = 'DAY_OUTPASS' | 'NIGHT_OUT' | 'VACATION' | 'EMERGENCY';

export type LeaveStatus =
  | 'PENDING'
  | 'APPROVED'
  | 'REJECTED'
  | 'CANCELLED'
  | 'COMPLETED'
  | 'EXPIRED';

export type ComplaintPriority = 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT';

export type ComplaintStatus =
  | 'OPEN'
  | 'ASSIGNED'
  | 'IN_PROGRESS'
  | 'RESOLVED'
  | 'CLOSED';

export type InvoiceStatus =
  | 'PENDING'
  | 'PARTIALLY_PAID'
  | 'PAID'
  | 'OVERDUE'
  | 'CANCELLED';

export type PaymentMethod = 'CASH' | 'UPI' | 'CARD' | 'BANK_TRANSFER';

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

export interface User {
  id: number;
  fullName: string;
  email: string;
  phoneNumber?: string;
  role: RoleType;
  hostelId?: number | null;
  hostelName?: string | null;
  mustChangePassword?: boolean;
}

export interface AuthResponse {
  accessToken: string;
  tokenType: string;
  expiresIn: number;
  user: User;
}

export interface Hostel {
  id: number;
  code: string;
  name: string;
  address?: string;
  city?: string;
  state?: string;
  postalCode?: string;
  contactEmail?: string;
  contactPhone?: string;
  status: string;
  createdAt: string;
}

export interface HostelBlock {
  id: number;
  hostelId: number;
  name: string;
  totalFloors: number;
  genderType: 'MALE' | 'FEMALE' | 'COED';
  createdAt: string;
}

export interface Room {
  id: number;
  hostelId: number;
  blockId: number;
  blockName?: string;
  roomNumber: string;
  floor: number;
  capacity: number;
  roomType: string;
  monthlyRent: number;
  occupiedBedsCount?: number;
  availableBedsCount?: number;
}

export interface Bed {
  id: number;
  hostelId: number;
  roomId: number;
  roomNumber?: string;
  bedLabel: string;
  status: BedStatus;
}

export interface StudentProfile {
  studentId: number;
  userId: number;
  fullName: string;
  email: string;
  phoneNumber: string;
  admissionNumber: string;
  collegeName?: string;
  department?: string;
  yearOfStudy?: number;
  guardianName?: string;
  guardianPhone?: string;
  guardianRelation?: string;
  emergencyContact?: string;
  permanentAddress?: string;
  bloodGroup?: string;
  hostelId: number;
  bedId?: number;
  bedLabel?: string;
  roomId?: number;
  roomNumber?: string;
  blockName?: string;
  monthlyRent?: number;
  allocationStatus?: AllocationStatus;
}

export interface LeaveRequest {
  id: number;
  hostelId: number;
  hostelName: string;
  studentId: number;
  studentName: string;
  admissionNumber: string;
  studentPhone: string;
  roomNumber?: string;
  blockName?: string;
  bedLabel?: string;
  leaveType: LeaveType;
  departureTime: string;
  expectedReturnTime: string;
  actualReturnTime?: string | null;
  reason: string;
  status: LeaveStatus;
  approvedByName?: string | null;
  rejectionReason?: string | null;
  createdAt: string;
}

export interface Complaint {
  id: number;
  hostelId: number;
  hostelName: string;
  studentId: number;
  studentName: string;
  admissionNumber: string;
  studentPhone: string;
  roomNumber?: string;
  blockName?: string;
  category: string;
  title: string;
  description: string;
  priority: ComplaintPriority;
  status: ComplaintStatus;
  assignedToName?: string | null;
  assignedToPhone?: string | null;
  resolutionNotes?: string | null;
  resolvedAt?: string | null;
  createdAt: string;
}

export interface Payment {
  id: number;
  receiptNumber: string;
  invoiceId: number;
  invoiceNumber: string;
  amount: number;
  paymentMethod: PaymentMethod;
  transactionReference?: string;
  paymentDate: string;
  notes?: string;
}

export interface Invoice {
  id: number;
  hostelId: number;
  studentId: number;
  studentName: string;
  admissionNumber: string;
  roomNumber?: string;
  blockName?: string;
  invoiceNumber: string;
  title: string;
  amount: number;
  paidAmount: number;
  balanceAmount: number;
  dueDate: string;
  status: InvoiceStatus;
  payments: Payment[];
  createdAt: string;
}

export interface HostelDashboardStats {
  hostelId: number;
  hostelName: string;
  totalBlocks: number;
  totalRooms: number;
  totalBeds: number;
  occupiedBeds: number;
  availableBeds: number;
  maintenanceBeds: number;
  occupancyRatePercentage: number;
  totalStudents: number;
  pendingLeavesCount: number;
  approvedActiveLeavesCount: number;
  openComplaintsCount: number;
  inProgressComplaintsCount: number;
  totalInvoicedAmount: number;
  totalPaidAmount: number;
  totalPendingDueAmount: number;
}

export interface SuperAdminDashboardStats {
  totalHostels: number;
  activeHostels: number;
  totalStudentsPlatform: number;
  totalBedsPlatform: number;
  totalOccupiedBedsPlatform: number;
  platformOccupancyRate: number;
  totalInvoicedPlatform: number;
  totalRevenueCollectedPlatform: number;
  totalPendingDuePlatform: number;
  totalOpenComplaintsPlatform: number;
  totalActiveLeavesPlatform: number;
}

export interface StudentDashboardStats {
  studentId: number;
  fullName: string;
  admissionNumber: string;
  hostelName: string;
  blockName?: string;
  roomNumber?: string;
  bedLabel?: string;
  allocationStartDate?: string;
  pendingInvoicesCount: number;
  totalPendingDues: number;
  totalLeavesApplied: number;
  hasActiveLeave: boolean;
  activeLeaveStatus: string;
  openComplaintsCount: number;
}
