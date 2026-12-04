import { api } from '../../api';
import AsyncView from '../../components/AsyncView';
import { useAsync } from '../../hooks/useAsync';

export default function PatientDoctorsPage() {
  const state = useAsync(() => api.doctors.list(), []);
  return (
    <section className="page-stack">
      <div className="page-heading">
        <div>
          <p className="eyebrow">ATENCIÓN MÉDICA</p>
          <h1>Doctores</h1>
          <p className="page-description">Conoce a los especialistas disponibles para acompañarte.</p>
        </div>
        <span className="heading-illustration doctor-illustration" aria-hidden="true">✚</span>
      </div>
      <AsyncView state={state}>
        {(doctors) => doctors.length ? (
          <ul className="doctor-grid">
            {doctors.map((doctor) => (
              <li key={doctor.id} className="doctor-card">
                <div className="doctor-avatar" aria-hidden="true">{doctor.fullName.split(' ').slice(0, 2).map((part) => part[0]).join('')}</div>
                <div className="doctor-info"><h2>{doctor.fullName}</h2><span className="specialty-pill">{doctor.specialty}</span></div>
                <p className="doctor-caption">Especialista disponible</p>
              </li>
            ))}
          </ul>
        ) : <div className="empty-state"><span aria-hidden="true">✚</span><h2>Pronto habrá especialistas disponibles</h2><p>Vuelve a consultar más adelante.</p></div>}
      </AsyncView>
    </section>
  );
}
