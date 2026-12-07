import { http } from './httpClient';

// Cliente del backend real. Los nombres de campos siguen backend/Contratos_Rest.md.
const normalizeSchedule = (schedule) => ({
  id: schedule.id,
  dayOfWeek: schedule.day_of_week ?? schedule.dayOfWeek,
  startTime: schedule.start_time ?? schedule.startTime,
  endTime: schedule.end_time ?? schedule.endTime,
  consultationDuration: schedule.consultation_duration ?? schedule.consultationDuration,
  slotInterval: schedule.slot_interval ?? schedule.slotInterval,
  active: schedule.active,
});

const normalizeDoctor = (doctor) => ({
  doctorId: doctor.id ?? doctor.doctor_id ?? doctor.doctorId,
  fullName: `${doctor.first_name ?? doctor.firstName} ${doctor.last_name ?? doctor.lastName}`.trim(),
  specialty: doctor.specialty,
  active: doctor.active,
  schedules: (doctor.schedules ?? []).map(normalizeSchedule),
  createdAt: doctor.created_at ?? doctor.createdAt,
});

const normalizePage = (page, mapContent) => ({
  content: (page.content ?? []).map(mapContent),
  page: page.page,
  size: page.size,
  totalElements: page.total_elements ?? page.totalElements,
  totalPages: page.total_pages ?? page.totalPages,
});

const normalizePatient = (patient) => ({
  id: patient.id,
  dni: patient.dni,
  firstName: patient.first_name ?? patient.firstName,
  lastName: patient.last_name ?? patient.lastName,
  phone: patient.phone,
  ...(patient.email !== undefined ? { email: patient.email } : {}),
  createdAt: patient.created_at ?? patient.createdAt,
});

const normalizeAppointment = (appointment) => {
  const displayName = (person) => typeof person === 'string'
    ? person
    : `${person?.first_name ?? person?.firstName ?? ''} ${person?.last_name ?? person?.lastName ?? ''}`.trim();

  return {
    appointmentId: appointment.appointment_id ?? appointment.id ?? appointment.appointmentId,
    patient: displayName(appointment.patient),
    doctor: displayName(appointment.doctor),
    status: appointment.status,
    startAt: appointment.start_at ?? appointment.startAt,
    endAt: appointment.end_at ?? appointment.endAt,
    createdAt: appointment.created_at ?? appointment.createdAt,
  };
};

const toBackendParams = (params = {}) => Object.fromEntries(
  Object.entries(params).map(([key, value]) => [
    ({ doctorId: 'doctor_id', patientId: 'patient_id', dateFrom: 'date_from' })[key] ?? key,
    value,
  ]),
);

export const realApi = {
  auth: {
    register: (data) => http.post('/auth/register', { body: data, auth: false }),
    async login(credentials) {
      const data = await http.post('/auth/login', { body: credentials, auth: false });
      return {
        accessToken: data.access_token,
        expiresIn: data.expires_in,
        role: data.user?.role,
        userId: data.user?.id,
        refreshToken: data.refresh_token,
      };
    },
    // El contrato REST recibe el refresh token en el cuerpo de estas solicitudes.
    refresh: async (refreshToken) => {
      const data = await http.post('/auth/refresh', { body: { refresh_token: refreshToken }, auth: false });
      return { accessToken: data.access_token, expiresIn: data.expires_in };
    },
    logout: (refreshToken) => http.post('/auth/logout', { body: { refresh_token: refreshToken } }),
    getStoredRefreshToken: () => null,
    clearStoredRefreshToken: () => {},
  },
  patients: {
    async me() {
      return normalizePatient(await http.get('/patients/me'));
    },
    async byDni(dni) {
      const data = await http.get(`/patients/dni/${dni}`);
      return data.patient ? { ...data, patient: normalizePatient(data.patient) } : data;
    },
  },
  doctors: {
    async list() {
      const data = await http.get('/doctors');
      return (data.doctors ?? []).map((doctor) => {
        const normalized = normalizeDoctor(doctor);
        return { id: normalized.doctorId, fullName: normalized.fullName, specialty: normalized.specialty, schedules: normalized.schedules };
      });
    },
  },
  assistant: {
    sendMessages: (messages) => http.post('/assistant/messages', { body: { messages } }),
  },
  appointments: {
    availability: (doctorId, date) => http.get('/appointments/availability', { params: { doctor_id: doctorId, date } }),
    reserve: (doctorId, startAt) => http.post('/appointments/reservations', {
      body: { doctor_id: doctorId, date: startAt.slice(0, 10), time: startAt.slice(11, 16) },
    }),
    confirm: (id) => http.post(`/appointments/reservations/${id}/confirm`),
    release: (id) => http.delete(`/appointments/reservations/${id}`),
    get: (id) => http.get(`/appointments/${id}`),
    cancel: (id) => http.patch(`/appointments/${id}/cancel`),
  },
  admin: {
    async listPatients(params) {
      const data = await http.get('/admin/patients', { params: toBackendParams(params) });
      return normalizePage(data, normalizePatient);
    },
    async listAppointments(params) {
      const data = await http.get('/admin/appointments', { params: toBackendParams(params) });
      return normalizePage(data, normalizeAppointment);
    },
    async listDoctors(params) {
      const data = await http.get('/admin/doctors', { params });
      return normalizePage(data, normalizeDoctor);
    },
    async createDoctor(data) {
      const response = await http.post('/admin/doctors', {
        body: {
          first_name: data.firstName,
          last_name: data.lastName,
          specialty: data.specialty,
          schedules: (data.schedules ?? []).map((schedule) => ({
            day_of_week: schedule.dayOfWeek,
            start_time: schedule.startTime,
            end_time: schedule.endTime,
          })),
        },
      });
      return normalizeDoctor(response);
    },
  },
};
