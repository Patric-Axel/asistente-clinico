import { Navigate, Route, Routes } from 'react-router-dom';
import { HOME_BY_ROLE, useAuth } from '../auth/AuthContext';
import ProtectedRoute from './ProtectedRoute';
import PatientLayout from '../layouts/PatientLayout';
import ReceptionLayout from '../layouts/ReceptionLayout';
import LoginPage from '../pages/LoginPage';
import RegisterPage from '../pages/RegisterPage';
import ForbiddenPage from '../pages/ForbiddenPage';
import NotFoundPage from '../pages/NotFoundPage';
import ChatPage from '../pages/patient/ChatPage';
import PatientDoctorsPage from '../pages/patient/DoctorsPage';
import ProfilePage from '../pages/patient/ProfilePage';
import DoctorsAdminPage from '../pages/reception/DoctorsAdminPage';
import PatientsAdminPage from '../pages/reception/PatientsAdminPage';
import AppointmentsAdminPage from '../pages/reception/AppointmentsAdminPage';

/** Redirige "/" a la interfaz que corresponde al rol (o al login si no hay sesión). */
function HomeRedirect() {
  const { status, role } = useAuth();
  if (status === 'loading') return <p className="muted centered" role="status">Cargando…</p>;
  return <Navigate to={HOME_BY_ROLE[role] ?? '/login'} replace />;
}

export default function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<HomeRedirect />} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/registro" element={<RegisterPage />} />
      <Route path="/403" element={<ForbiddenPage />} />

      <Route element={<ProtectedRoute roles={['PACIENTE']} />}>
        <Route path="/paciente" element={<PatientLayout />}>
          <Route index element={<Navigate to="chat" replace />} />
          <Route path="chat" element={<ChatPage />} />
          <Route path="doctores" element={<PatientDoctorsPage />} />
          <Route path="perfil" element={<ProfilePage />} />
        </Route>
      </Route>

      <Route element={<ProtectedRoute roles={['RECEPCIONISTA']} />}>
        <Route path="/recepcion" element={<ReceptionLayout />}>
          <Route index element={<Navigate to="doctores" replace />} />
          <Route path="doctores" element={<DoctorsAdminPage />} />
          <Route path="pacientes" element={<PatientsAdminPage />} />
          <Route path="citas" element={<AppointmentsAdminPage />} />
        </Route>
      </Route>

      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  );
}
