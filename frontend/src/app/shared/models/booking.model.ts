export type BookingStatus = 'PENDING' | 'CONFIRMED' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';
export type BookingPriority = 'LOW' | 'NORMAL' | 'HIGH' | 'URGENT';
export type PaymentMethod = 'CASH' | 'CARD' | 'WALLET' | 'UPI';
export type PaymentStatus = 'PENDING' | 'PAID' | 'FAILED' | 'REFUNDED';

export interface Booking {
  id: number;
  userId: number;
  driverId: number;
  goodsDescription: string;
  goodsCategory: string;
  weightKg: number;
  quantity: number;
  isFragile: boolean;
  pickupAddress: string;
  pickupLatitude: number;
  pickupLongitude: number;
  dropAddress: string;
  dropLatitude: number;
  dropLongitude: number;
  status: BookingStatus;
  priority: BookingPriority;
  estimatedDistanceKm: number;
  estimatedDurationMinutes: number;
  estimatedPrice: number;
  finalPrice: number;
  paymentStatus: PaymentStatus;
  paymentMethod: PaymentMethod;
  otp: string;
  userRating: number;
  driverRating: number;
  trackingUrl: string;
  driverAssignedAt: string;
  actualPickupTime: string;
  actualDeliveryTime: string;
  completedAt: string;
  createdAt: string;
}

export interface CreateBookingRequest {
  goodsDescription: string;
  goodsCategory?: string;
  weightKg?: number;
  quantity?: number;
  isFragile?: boolean;
  isFlammable?: boolean;
  requiresColdStorage?: boolean;
  specialInstructions?: string;
  pickupAddress: string;
  pickupLatitude: number;
  pickupLongitude: number;
  pickupLandmark?: string;
  pickupContactName?: string;
  pickupContactPhone?: string;
  dropAddress: string;
  dropLatitude: number;
  dropLongitude: number;
  dropLandmark?: string;
  dropContactName?: string;
  dropContactPhone?: string;
  priority?: BookingPriority;
  paymentMethod?: PaymentMethod;
}
