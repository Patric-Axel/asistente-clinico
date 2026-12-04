import AppLayout from './AppLayout';

const LINKS = [
  { to: '/recepcion/doctores', label: 'Doctores', icon: '✚' },
  { to: '/recepcion/pacientes', label: 'Pacientes', icon: '◉' },
  { to: '/recepcion/citas', label: 'Citas', icon: '▦' },
];

export default function ReceptionLayout() {
  return <AppLayout title="Recepción" links={LINKS} />;
}
