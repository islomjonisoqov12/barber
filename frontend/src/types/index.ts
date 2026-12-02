export type Role = 'CLIENT' | 'BARBER' | 'ADMIN'
export type Gender = 'MALE' | 'FEMALE'
export type BarberType = 'BARBERSHOP' | 'SALON'

export interface User {
  id: number
  firstName: string
  lastName: string | null
  username: string | null
  phone: string | null
  phoneVerified: boolean
  role: Role | null
  gender: Gender | null
  smartReminders: boolean
  hasBarberProfile: boolean
}

export interface BarberProfileSave {
  type: BarberType
  displayName: string
  bio: string
  experienceYears: number | null
  address: string
  lat: number | null
  lng: number | null
  homeServiceEnabled: boolean
  homeServiceExtraPrice: number | null
  homeServiceRadiusKm: number | null
  depositPercent: number
  groupBookingEnabled: boolean
}

export interface BarberProfile extends BarberProfileSave {
  holidayModeUntil: string | null
  id: number
  photoUrl: string | null
  avgServiceMinutes: number
  workingNow: boolean
  ratingAvg: number | null
  ratingCount: number
}

export interface BarberServiceSave {
  name: string
  price: number
  durationMinutes: number
  active?: boolean
}

export interface BarberService extends BarberServiceSave {
  id: number
  active: boolean
}

export interface PortfolioPhoto {
  id: number
  url: string
}

export interface BarberShort {
  id: number
  displayName: string
  photoUrl: string | null
  ratingAvg: number | null
  ratingCount: number
}

export interface NearbyBarber extends BarberShort {
  lat: number
  lng: number
  address: string
  distanceKm: number
  queueCount: number
  waitMinutes: number
  workingNow: boolean
  openNow: boolean
  homeServiceEnabled: boolean
  homeServiceExtraPrice: number | null
  freeSlots: string[]
  nextFreeSlot: string | null
  live: boolean
}

export interface NearbyQuery {
  lat: number
  lng: number
  radiusKm: number
  homeService?: boolean
  openNow?: boolean
  minRating?: number
}

export interface ApiErrorBody {
  status: number
  message: string
  timestamp: string
}

export interface BarberDetails extends BarberProfile {
  queueCount: number
  waitMinutes: number
  following: boolean
  own: boolean
}

export type SlotStatus = 'FREE' | 'BUSY' | 'DAY_OFF'

export interface Slot {
  time: string
  status: SlotStatus
}

export interface UserShort {
  id: number
  firstName: string
  username: string | null
}

export interface Review {
  id: number
  replyId: number | null
  rating: number | null
  text: string | null
  photoUrl: string | null
  createdDate: string
  byBarber: boolean
  author: UserShort
  replyCount: number
}

export type AnnouncementType = 'DAY_OFF' | 'INFO' | 'DISCOUNT'

export interface Announcement {
  id: number
  barber: BarberShort
  type: AnnouncementType
  text: string
  offFrom: string | null
  offTo: string | null
  createdDate: string
}

export type QueueStatus = 'WAITING' | 'IN_SERVICE' | 'DONE'

export interface QueueEntry {
  id: number
  position: number
  status: QueueStatus
  source: 'APP' | 'WALKIN'
  client: UserShort | null
  bookingId: number | null
  startedAt: string | null
}

export interface Queue {
  barberId: number
  barberName: string
  lat: number | null
  lng: number | null
  workingNow: boolean
  avgServiceMinutes: number
  size: number
  ahead: number
  waitMinutes: number
  myStatus: QueueStatus | null
  entries: QueueEntry[] | null
}

export type BookingType = 'IN_SHOP' | 'HOME'

export type BookingStatus =
  | 'PENDING_PAYMENT'
  | 'CONFIRMED'
  | 'CHECKED_IN'
  | 'DONE'
  | 'CANCELLED_BY_CLIENT'
  | 'CANCELLED_BY_BARBER'
  | 'NO_SHOW'

export interface BookingSave {
  barberId: number
  serviceId: number
  startTime: string
  type: BookingType
  homeAddress?: string
  homeLat?: number
  homeLng?: number
}

export interface Booking {
  id: number
  barber: BarberShort
  client: UserShort
  serviceId: number
  serviceName: string
  barberLat: number | null
  barberLng: number | null
  type: BookingType
  homeAddress: string | null
  startTime: string
  endTime: string
  totalPrice: number
  depositAmount: number
  status: BookingStatus
  checkinCode: string
  paymentUrl: string | null
  refundOnCancel: boolean | null
  reviewId: number | null
  /** Set in the client's booking list */
  rating: number | null
  canReview: boolean | null
}

export type PaymentProvider = 'CLICK' | 'PAYME'

export interface AnnouncementSave {
  type: AnnouncementType
  text: string
  offFrom?: string
  offTo?: string
}

export interface ReviewSave {
  bookingId?: number
  rating?: number
  text?: string
}

export interface DayCount {
  date: string
  count: number
}

export interface BarberStats {
  bookings: number
  revenue: number
  cancelled: number
  noShow: number
  walkIns: number
  ratingAvg: number | null
  ratingCount: number
  followers: number
  daily: DayCount[]
  followersDaily: DayCount[]
  heatmap: { dayOfWeek: number; hour: number; count: number }[]
  quietHours: number[]
  holidayInsight: HolidayInsight | null
}

export interface AdminStats {
  users: number
  clients: number
  barbers: number
  bookings: number
  daily: DayCount[]
}

export interface Paged<T> {
  content: T[]
  page: { size: number; number: number; totalElements: number; totalPages: number }
}

export interface LiveView {
  imageUrl: string | null
  peopleCount: number | null
  queueCount: number
  aiCounted: boolean
  updatedAt: string | null
  live: boolean
}

export interface WorkingDay {
  /** 1 = Monday ... 7 = Sunday */
  dayOfWeek: number
  open: boolean
  openTime: string | null
  closeTime: string | null
  breakFrom: string | null
  breakTo: string | null
}

export type BarberStatus = 'OPEN' | 'CLOSED' | 'DAY_OFF'

export interface FollowedBarber extends BarberShort {
  distanceKm: number | null
  status: BarberStatus
  queueCount: number
  lastAnnouncement: string | null
  notify: boolean
}

export interface RebookSuggestion {
  id: number
  clientName: string
  barberName: string
  serviceName: string
  suggestedTime: string
}

export interface VoiceBooking {
  transcript: string
  barber: BarberShort | null
  barberOptions: BarberShort[] | null
  serviceId: number | null
  serviceName: string | null
  price: number | null
  requestedTime: string | null
  startTime: string | null
  alternatives: string[] | null
}

export type GroupBookingStatus = 'OPEN' | 'FULL' | 'CANCELLED'

export interface GroupBookingSave {
  barberId: number
  serviceId: number
  title?: string
  date: string
  startTime: string
  seatsCount: number
  placeType: BookingType
  homeAddress?: string
}

export interface GroupBooking {
  id: number
  title: string | null
  barber: BarberShort
  organizer: UserShort
  serviceName: string
  date: string
  startTime: string
  placeType: BookingType
  homeAddress: string | null
  seatsCount: number
  inviteLink: string
  status: GroupBookingStatus
  totalPrice: number
  unpaidDeposit: number
  own: boolean
  seats: Booking[]
}

export interface Holiday {
  id: number
  name: string
  date: string
}

export interface HolidayInsight {
  holidayName: string
  holidayDate: string
  lastYearDate: string | null
  lastYearBookings: number | null
  usualWeekBookings: number | null
}
