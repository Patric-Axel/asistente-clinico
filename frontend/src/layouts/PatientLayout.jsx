import AppLayout from './AppLayout';

const LINKS = [
  { to: '/paciente/chat', label: 'Asistente', icon: '✦' },
  { to: '/paciente/doctores', label: 'Doctores', icon: '✚' },
  { to: '/paciente/perfil', label: 'Mi perfil', icon: '◉' },
];

export default function PatientLayout() {
  return <AppLayout title="Portal del paciente" links={LINKS} />;
}
