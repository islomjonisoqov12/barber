import { Route, Routes, useLocation } from 'react-router-dom'
import BottomNav from './components/BottomNav'
import EmptyState from './components/EmptyState'
import PendingReviewPrompt from './components/PendingReviewPrompt'
import AdminStatsPage from './pages/admin/AdminStatsPage'
import { useCurrentUser } from './hooks/useCurrentUser'
import AnnouncePage from './pages/barber/AnnouncePage'
import CameraPage from './pages/barber/CameraPage'
import CameraSetupPage from './pages/barber/CameraSetupPage'
import PanelPage from './pages/barber/PanelPage'
import RegisterPage from './pages/barber/RegisterPage'
import ServicesPage from './pages/barber/ServicesPage'
import SettingsPage from './pages/barber/SettingsPage'
import SettingsSectionPage from './pages/barber/SettingsSectionPage'
import StatsPage from './pages/barber/StatsPage'
import BarberProfilePage from './pages/client/BarberProfilePage'
import BookingDetailsPage from './pages/client/BookingDetailsPage'
import BookingPage from './pages/client/BookingPage'
import FollowsPage from './pages/client/FollowsPage'
import GroupBookingPage from './pages/client/GroupBookingPage'
import GroupDetailsPage from './pages/client/GroupDetailsPage'
import GroupJoinPage from './pages/client/GroupJoinPage'
import MapPage from './pages/client/MapPage'
import MyBookingsPage from './pages/client/MyBookingsPage'
import MyQueuePage from './pages/client/MyQueuePage'
import PaymentPage from './pages/client/PaymentPage'
import ReschedulePage from './pages/client/ReschedulePage'
import ReviewPage from './pages/client/ReviewPage'
import VoicePage from './pages/client/VoicePage'
import GenderPage from './pages/onboarding/GenderPage'
import PhonePage from './pages/onboarding/PhonePage'
import RolePage from './pages/onboarding/RolePage'
import { useStartParam } from './telegram/useStartParam'
import { isInsideTelegram } from './telegram/webApp'
import type { User } from './types'

export default function App() {
  // The camera page runs on a spare phone, usually in a plain browser, and signs in with its link token
  if (useLocation().pathname === '/camera') return <CameraPage />
  if (!isInsideTelegram) {
    return <EmptyState text="Iltimos, ilovani Telegram orqali oching" />
  }
  return <AuthorizedApp />
}

function AuthorizedApp() {
  const { user, setUser, failed } = useCurrentUser()

  if (failed) return <EmptyState text="Ma'lumotlarni yuklab bo'lmadi" />
  if (!user) return <EmptyState text="Yuklanmoqda..." />
  if (!user.phoneVerified) return <PhonePage onVerified={setUser} />
  if (!user.role) return <RolePage onSaved={setUser} />
  if (user.role === 'CLIENT' && !user.gender) return <GenderPage onSaved={setUser} />
  if (user.role === 'BARBER' && !user.hasBarberProfile) return <RegisterPage onDone={setUser} />

  if (user.role === 'CLIENT') return <ClientRoutes user={user} onUserChange={setUser} />
  if (user.role === 'BARBER') return <BarberRoutes user={user} />
  return <AdminStatsPage />
}

function ClientRoutes({ user, onUserChange }: { user: User; onUserChange: (user: User) => void }) {
  useStartParam()
  return (
    <>
      <PendingReviewPrompt />
      <Routes>
        <Route path="/barbers/:id" element={<BarberProfilePage user={user} />} />
        <Route path="/barbers/:id/book" element={<BookingPage />} />
        <Route path="/barbers/:id/group" element={<GroupBookingPage />} />
        <Route path="/group/:id" element={<GroupDetailsPage />} />
        <Route path="/group/join/:code" element={<GroupJoinPage />} />
        <Route path="/pay/:bookingId" element={<PaymentPage />} />
        <Route path="/bookings" element={<MyBookingsPage user={user} onUserChange={onUserChange} />} />
        <Route path="/bookings/:id" element={<BookingDetailsPage />} />
        <Route path="/bookings/:id/reschedule" element={<ReschedulePage />} />
        <Route path="/queue/:barberId" element={<MyQueuePage />} />
        <Route path="/follows" element={<FollowsPage />} />
        <Route path="/review/:bookingId" element={<ReviewPage />} />
        <Route path="/voice" element={<VoicePage />} />
        <Route path="*" element={<MapPage user={user} onUserChange={onUserChange} />} />
      </Routes>
      <BottomNav />
    </>
  )
}

function BarberRoutes({ user }: { user: User }) {
  return (
    <Routes>
      <Route path="/barbers/:id" element={<BarberProfilePage user={user} />} />
      <Route path="/announce" element={<AnnouncePage />} />
      <Route path="/stats" element={<StatsPage />} />
      <Route path="/camera-setup" element={<CameraSetupPage />} />
      <Route path="/services" element={<ServicesPage />} />
      <Route path="/settings" element={<SettingsPage />} />
      <Route path="/settings/:section" element={<SettingsSectionPage />} />
      <Route path="*" element={<PanelPage />} />
    </Routes>
  )
}
