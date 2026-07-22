import {Routes} from '@angular/router';

export const BOOKING_ROUTES: Routes = [
  {path: '', loadComponent: () => import('./booking-list.component').then(m => m.BookingListComponent)},
  {path: 'new', loadComponent: () => import('./new-booking.component').then(m => m.NewBookingComponent)}
];
