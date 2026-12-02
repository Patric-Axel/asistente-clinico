import { api } from '../../api';
import AsyncView from '../../components/AsyncView';
import { useAsync } from '../../hooks/useAsync';

export default function PatientDoctorsPage() {
  const state = useAsync(() => api.doctors.list(), []);
  return (
    <section>
      <h1>Doctores</h1>
      <AsyncView state={state}>
        {(doctors) => (
          <ul className="cards">
            {doctors.map((d) => (
              <li key={d.id} className="card">
                <strong>{d.fullName}</strong>
                <span className="muted">{d.specialty}</span>
              </li>
            ))}
          </ul>
        )}
      </AsyncView>
    </section>
  );
}
