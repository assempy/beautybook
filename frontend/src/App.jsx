import { Route, Routes } from 'react-router-dom'
import Navbar from './components/Navbar.jsx'
import RequireAuth from './components/RequireAuth.jsx'
import CatalogPage from './pages/CatalogPage.jsx'
import HowItWorksPage from './pages/HowItWorksPage.jsx'
import LoginPage from './pages/LoginPage.jsx'
import RegisterPage from './pages/RegisterPage.jsx'
import MasterPage from './pages/MasterPage.jsx'
import BookingConfirmPage from './pages/BookingConfirmPage.jsx'
import MyBookingsPage from './pages/MyBookingsPage.jsx'
import NotificationsPage from './pages/NotificationsPage.jsx'
import BecomeMasterPage from './pages/BecomeMasterPage.jsx'
import NotFoundPage from './pages/NotFoundPage.jsx'
import DashboardPage from './pages/master/DashboardPage.jsx'
import SchedulePage from './pages/master/SchedulePage.jsx'
import ServicesPage from './pages/master/ServicesPage.jsx'
import MasterBookingsPage from './pages/master/MasterBookingsPage.jsx'
import ProfilePage from './pages/master/ProfilePage.jsx'
import AdminPage from './pages/admin/AdminPage.jsx'

function App() {
  return (
    <>
      <Navbar />
      <main className="page">
        <Routes>
          {/* public */}
          <Route path="/" element={<CatalogPage />} />
          <Route path="/how-it-works" element={<HowItWorksPage />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/masters/:slug" element={<MasterPage />} />

          {/* client */}
          <Route path="/book" element={<RequireAuth><BookingConfirmPage /></RequireAuth>} />
          <Route path="/my-bookings" element={<RequireAuth><MyBookingsPage /></RequireAuth>} />
          <Route path="/notifications" element={<RequireAuth><NotificationsPage /></RequireAuth>} />
          <Route path="/become-master" element={<RequireAuth><BecomeMasterPage /></RequireAuth>} />

          {/* master */}
          <Route path="/master/dashboard" element={<RequireAuth role="master"><DashboardPage /></RequireAuth>} />
          <Route path="/master/schedule" element={<RequireAuth role="master"><SchedulePage /></RequireAuth>} />
          <Route path="/master/services" element={<RequireAuth role="master"><ServicesPage /></RequireAuth>} />
          <Route path="/master/bookings" element={<RequireAuth role="master"><MasterBookingsPage /></RequireAuth>} />
          <Route path="/master/profile" element={<RequireAuth role="master"><ProfilePage /></RequireAuth>} />

          {/* admin */}
          <Route path="/admin" element={<RequireAuth role="admin"><AdminPage /></RequireAuth>} />

          <Route path="*" element={<NotFoundPage />} />
        </Routes>
      </main>
      <footer className="footer">BeautyBook · online booking for beauty professionals · Almaty</footer>
    </>
  )
}

export default App
