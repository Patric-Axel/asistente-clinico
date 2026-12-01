import AppLayout from './AppLayout';

const LINKS = [
  { to: '/recepcion/doctores', label: 'Doctores' },
  { to: '/recepcion/pacientes', label: 'Pacientes' },
  { to: '/recepcion/citas', label: 'Citas' },
];

export default function ReceptionLayout() {
  return <AppLayout title="Recepción" links={LINKS} />;
}
