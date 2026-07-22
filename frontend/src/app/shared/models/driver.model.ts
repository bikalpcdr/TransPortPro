export type DriverStatus = 'AVAILABLE' | 'BUSY' | 'OFFLINE' | 'ON_TRIP';
export type DriverVerificationStatus = 'PENDING' | 'VERIFIED' | 'REJECTED';
export type VehicleType = 'BIKE' | 'CAR' | 'VAN' | 'TRUCK' | 'MINI_TRUCK';
export type FuelType = 'PETROL' | 'DIESEL' | 'ELECTRIC' | 'CNG';

export interface Driver {
  id: number;
  userId: number;
  firstName: string;
  lastName: string;
  email: string;
  phone: string;
  driverLicenseNumber: string;
  licenseExpiryDate: string;
  licenseVerified: boolean;
  verificationStatus: DriverVerificationStatus;
  status: DriverStatus;
  currentLatitude: number;
  currentLongitude: number;
  lastLocationUpdate: string;
  totalDeliveries: number;
  totalEarnings: number;
  rating: number;
  totalRatings: number;
  acceptanceRate: number;
  completionRate: number;
  vehicleType: VehicleType;
  vehicleRegistration: string;
  vehicleCapacityKg: number;
  fuelType: FuelType;
  vehicleModel: string;
  vehicleColor: string;
  createdAt: string;
}
