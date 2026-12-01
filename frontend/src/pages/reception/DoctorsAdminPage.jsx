import { api } from '../../api';
import AsyncView from '../../components/AsyncView';
import { formatSchedules } from '../../components/format';
import { useAsync } from '../../hooks/useAsync';

export default function DoctorsAdminPage() {
  // El formulario para registrar doctores se implementa en la semana 2 (tarea S2-11).
  const state = useAsync(() => api.admin.listDoctors(), []);
  return (
    <section>
      <h1>Doctores</h1>
      <AsyncView state={state}>
        {(page) => (
          <table>
            <thead><tr><th>Nombre</th><th>Especialidad</th><th>Horario</th></tr></thead>
            <tbody>
              {page.content.map((d) => (
                <tr key={d.doctorId}><td>{d.fullName}</td><td>{d.specialty}</td><td>{formatSchedules(d.schedules)}</td></tr>
              ))}
            </tbody>
          </table>
        )}
      </AsyncView>
    </section>
  );
}
