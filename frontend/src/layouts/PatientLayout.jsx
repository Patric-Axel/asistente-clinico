import AppLayout from './AppLayout';

const LINKS = [
  { to: '/paciente/chat', label: 'Asistente' },
  { to: '/paciente/doctores', label: 'Doctores' },
  { to: '/paciente/perfil', label: 'Mi perfil' },
];

export default function PatientLayout() {
  return <AppLayout title="Portal del paciente" links={LINKS} />;
}
