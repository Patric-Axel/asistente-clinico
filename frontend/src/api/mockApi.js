import { ApiError, getAccessToken } from './httpClient';
import { createMockJwt, decodeJwt } from '../auth/jwt';

// API simulada con datos en memoria para desarrollar el frontend sin backend.

let delayMs = 250;
export function setMockDelay(ms) {
  delayMs = ms;
}
const wait = () => new Promise((resolve) => setTimeout(resolve, delayMs));

// La persistencia de esta credencial solo simula el refresh token del backend.
const SESSION_KEY = 'mock_refresh_session';

const DAYS = ['SUNDAY', 'MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY'];
const pad = (n) => String(n).padStart(2, '0');
const toLocalIso = (d) =>
  `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;
const parseIso = (text) => new Date(text); // sin offset: se interpreta como hora local
const minutesOf = (hhmm) => Number(hhmm.slice(0, 2)) * 60 + Number(hhmm.slice(3, 5));

function nextWeekday(dayIndex, hour) {
  const d = new Date();
  d.setHours(hour, 0, 0, 0);
  do {
    d.setDate(d.getDate() + 1);
  } while (d.getDay() !== dayIndex || d.getTime() - Date.now() < 3 * 24 * 3600 * 1000);
  return d;
}

function createDb() {
  const seedStart = nextWeekday(1, 9); // próximo lunes a las 09:00, con más de 3 días de anticipación
  return {
    users: [
      { id: 1, email: 'paciente@demo.com', password: 'Clave123*', role: 'PACIENTE' },
      { id: 2, email: 'recepcion@demo.com', password: 'Clave123*', role: 'RECEPCIONISTA' },
      { id: 3, email: 'maria@demo.com', password: 'Clave123*', role: 'PACIENTE' },
    ],
    patients: [
      { id: 1, userId: 1, dni: '12345678', firstName: 'Juan', lastName: 'Perez', phone: '999888777' },
      { id: 2, userId: 3, dni: '87654321', firstName: 'Maria', lastName: 'Lopez', phone: '988777666' },
    ],
    doctors: [
      {
        id: 1, firstName: 'Carlos', lastName: 'Mendoza', specialty: 'Cardiologia', active: true,
        schedules: [
          { dayOfWeek: 'MONDAY', startTime: '08:00', endTime: '12:00' },
          { dayOfWeek: 'WEDNESDAY', startTime: '08:00', endTime: '12:00' },
        ],
      },
      {
        id: 2, firstName: 'Ana', lastName: 'Torres', specialty: 'Dermatologia', active: true,
        schedules: [
          { dayOfWeek: 'TUESDAY', startTime: '09:00', endTime: '13:00' },
          { dayOfWeek: 'THURSDAY', startTime: '09:00', endTime: '13:00' },
        ],
      },
    ],
    appointments: [
      {
        id: 100, patientId: 1, doctorId: 1, status: 'CONFIRMADA',
        startAt: toLocalIso(seedStart), endAt: toLocalIso(new Date(seedStart.getTime() + 45 * 60000)),
        expiresAt: null, createdAt: toLocalIso(new Date()), confirmedAt: toLocalIso(new Date()), cancelledAt: null,
      },
    ],
    nextIds: { user: 4, patient: 3, doctor: 3, appointment: 101 },
  };
}

let db = createDb();
export function resetMockDb() {
  db = createDb();
}

// ---------- utilidades ----------
const fullName = (p) => `${p.firstName} ${p.lastName}`;

function currentUser() {
  const token = getAccessToken();
  const claims = token ? decodeJwt(token) : null;
  if (!claims || claims.exp * 1000 < Date.now()) {
    throw new ApiError(401, 'UNAUTHENTICATED', 'Token inválido o expirado');
  }
  const user = db.users.find((u) => u.id === Number(claims.sub));
  if (!user) throw new ApiError(401, 'UNAUTHENTICATED', 'Token inválido o expirado');
  return user;
}

function requireRole(role) {
  const user = currentUser();
  if (user.role !== role) throw new ApiError(403, 'ACCESS_DENIED', 'No tiene permisos para acceder al recurso');
  return user;
}

const patientOf = (user) => db.patients.find((p) => p.userId === user.id);

function validation(details) {
  return new ApiError(400, 'VALIDATION_ERROR', 'Los datos enviados no son válidos.', details);
}

function paginate(items, { page = 0, size = 20 } = {}) {
  const p = Number(page), s = Number(size);
  return {
    content: items.slice(p * s, p * s + s),
    page: p,
    size: s,
    totalElements: items.length,
    totalPages: Math.max(1, Math.ceil(items.length / s)),
  };
}

const isOccupying = (a, now) => a.status === 'CONFIRMADA' || (a.status === 'RESERVADA' && parseIso(a.expiresAt) > now);

function expireStale(now = new Date()) {
  db.appointments.forEach((a) => {
    if (a.status === 'RESERVADA' && parseIso(a.expiresAt) <= now) a.status = 'EXPIRADA';
  });
}

function ownAppointment(user, id) {
  expireStale();
  const patient = patientOf(user);
  const appt = db.appointments.find((a) => a.id === Number(id) && a.patientId === patient?.id);
  if (!appt) throw new ApiError(404, 'APPOINTMENT_NOT_FOUND', 'Cita no encontrada');
  return appt;
}

function scheduleFor(doctor, date) {
  return doctor.schedules.find((s) => s.dayOfWeek === DAYS[date.getDay()]);
}

function findActiveDoctor(id) {
  const doctor = db.doctors.find((d) => d.id === Number(id));
  if (!doctor) throw new ApiError(404, 'DOCTOR_NOT_FOUND', 'Doctor no encontrado');
  if (!doctor.active) throw new ApiError(409, 'DOCTOR_INACTIVE', 'El doctor está inactivo');
  return doctor;
}

const summary = (a) => ({
  appointmentId: a.id, status: a.status, doctorId: a.doctorId, startAt: a.startAt, endAt: a.endAt,
});

// ---------- API ----------
export const mockApi = {
  auth: {
    async register(data) {
      await wait();
      const details = [];
      if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(data.email ?? '')) details.push({ field: 'email', message: 'Correo no válido.' });
      if (!/^[0-9]{8}$/.test(data.dni ?? '')) details.push({ field: 'dni', message: 'Debe tener exactamente 8 dígitos.' });
      if (!data.first_name?.trim() || data.first_name.length > 80) details.push({ field: 'first_name', message: 'Es obligatorio y no puede superar 80 caracteres.' });
      if (!data.last_name?.trim() || data.last_name.length > 80) details.push({ field: 'last_name', message: 'Es obligatorio y no puede superar 80 caracteres.' });
      if (!/^(?=.*[0-9])[0-9+() -]{7,20}$/.test(data.phone ?? '')) details.push({ field: 'phone', message: 'Debe ser un celular válido.' });
      if ((data.password ?? '').length < 8 || data.password.length > 72) details.push({ field: 'password', message: 'Debe tener entre 8 y 72 caracteres.' });
      if (!data.confirm_password || data.confirm_password !== data.password) details.push({ field: 'confirm_password', message: 'Debe coincidir con la contraseña.' });
      if (details.length) throw validation(details);
      if (db.users.some((u) => u.email === data.email)) throw new ApiError(409, 'EMAIL_ALREADY_EXISTS', 'El correo ya está registrado');
      if (db.patients.some((p) => p.dni === data.dni)) throw new ApiError(409, 'DNI_ALREADY_EXISTS', 'El DNI ya está registrado');
      const user = { id: db.nextIds.user++, email: data.email, password: data.password, role: 'PACIENTE' };
      db.users.push(user);
      db.patients.push({
        id: db.nextIds.patient++, userId: user.id, dni: data.dni,
        firstName: data.first_name, lastName: data.last_name, phone: data.phone,
      });
      return { userId: user.id, email: user.email, role: 'PACIENTE' };
    },
    async login({ email, password }) {
      await wait();
      const user = db.users.find((u) => u.email === email && u.password === password);
      if (!user) throw new ApiError(401, 'INVALID_CREDENTIALS', 'Correo o contraseña incorrectos.');
      const refreshToken = `mock-refresh-${user.id}`;
      localStorage.setItem(SESSION_KEY, refreshToken);
      return { accessToken: createMockJwt({ sub: user.id, role: user.role }), refreshToken, tokenType: 'Bearer', expiresIn: 900, role: user.role, userId: user.id };
    },
    async refresh(refreshToken) {
      await wait();
      const storedToken = localStorage.getItem(SESSION_KEY);
      const userId = Number(storedToken?.replace('mock-refresh-', ''));
      const user = storedToken === refreshToken && userId ? db.users.find((u) => u.id === userId) : null;
      if (!user) throw new ApiError(401, 'REFRESH_TOKEN_INVALID', 'Sesión no válida o vencida.');
      return { accessToken: createMockJwt({ sub: user.id, role: user.role }), expiresIn: 900 };
    },
    async logout(refreshToken) {
      await wait();
      if (localStorage.getItem(SESSION_KEY) === refreshToken) localStorage.removeItem(SESSION_KEY);
      return null;
    },
    getStoredRefreshToken: () => localStorage.getItem(SESSION_KEY),
    clearStoredRefreshToken: () => localStorage.removeItem(SESSION_KEY),
  },

  patients: {
    async me() {
      await wait();
      const user = requireRole('PACIENTE');
      const p = patientOf(user);
      if (!p) throw new ApiError(404, 'PATIENT_NOT_FOUND', 'Paciente no encontrado');
      return { id: p.id, dni: p.dni, firstName: p.firstName, lastName: p.lastName, phone: p.phone, email: user.email, role: user.role };
    },
    async byDni(dni) {
      await wait();
      const user = currentUser();
      const p = db.patients.find((x) => x.dni === dni);
      if (user.role === 'PACIENTE' && p?.userId !== user.id) throw new ApiError(403, 'ACCESS_DENIED', 'No tiene permisos para acceder al recurso');
      if (!p) throw new ApiError(404, 'PATIENT_NOT_FOUND', 'Paciente no encontrado');
      const owner = db.users.find((u) => u.id === p.userId);
      return { id: p.id, dni: p.dni, firstName: p.firstName, lastName: p.lastName, phone: p.phone, email: owner.email };
    },
  },

  doctors: {
    async list() {
      await wait();
      requireRole('PACIENTE');
      return db.doctors.filter((d) => d.active).map((d) => ({ id: d.id, fullName: fullName(d), specialty: d.specialty }));
    },
  },

  assistant: {
    async sendMessages(messages) {
      await wait();
      requireRole('PACIENTE');
      const latest = messages.at(-1)?.content ?? '';
      if (/doctor|doctores|especialista/i.test(latest)) {
        return { response: `Doctores disponibles: ${db.doctors.filter((doctor) => doctor.active).map((doctor) => `${fullName(doctor)} (${doctor.specialty})`).join(', ')}.` };
      }
      return { response: 'Puedo ayudarte a consultar doctores disponibles. La gestión de citas todavía no está habilitada en esta integración.' };
    },
  },

  appointments: {
    async availability(doctorId, date) {
      await wait();
      requireRole('PACIENTE');
      if (!/^\d{4}-\d{2}-\d{2}$/.test(date ?? '')) throw validation([{ field: 'date', message: 'Formato AAAA-MM-DD.' }]);
      const doctor = findActiveDoctor(doctorId);
      const day = parseIso(`${date}T00:00:00`);
      const schedule = scheduleFor(doctor, day);
      const now = new Date();
      const slots = [];
      if (schedule) {
        for (let m = minutesOf(schedule.startTime); m + 45 <= minutesOf(schedule.endTime); m += 60) {
          const start = new Date(day); start.setHours(0, m, 0, 0);
          const end = new Date(start.getTime() + 45 * 60000);
          const busy = db.appointments.some((a) => a.doctorId === doctor.id && a.startAt === toLocalIso(start) && isOccupying(a, now));
          if (start > now && !busy) slots.push({ startAt: toLocalIso(start), endAt: toLocalIso(end) });
        }
      }
      return { doctorId: doctor.id, date, availableSlots: slots };
    },

    async reserve(doctorId, startAt) {
      await wait();
      const user = requireRole('PACIENTE');
      const patient = patientOf(user);
      const start = parseIso(startAt);
      const now = new Date();
      if (Number.isNaN(start.getTime()) || start.getMinutes() !== 0 || start.getSeconds() !== 0 || start <= now) {
        throw new ApiError(422, 'INVALID_SLOT', 'La hora no es válida.');
      }
      const doctor = findActiveDoctor(doctorId);
      const schedule = scheduleFor(doctor, start);
      const startMin = start.getHours() * 60;
      if (!schedule || startMin < minutesOf(schedule.startTime) || startMin + 45 > minutesOf(schedule.endTime)) {
        throw new ApiError(422, 'INVALID_SLOT', 'La hora no está dentro del horario del doctor.');
      }
      expireStale(now);
      const key = toLocalIso(start);
      if (db.appointments.some((a) => a.doctorId === doctor.id && a.startAt === key && isOccupying(a, now))) {
        throw new ApiError(409, 'SLOT_UNAVAILABLE', 'El horario ya no está disponible.');
      }
      if (db.appointments.some((a) => a.patientId === patient.id && a.startAt === key && isOccupying(a, now))) {
        throw new ApiError(409, 'PATIENT_SLOT_CONFLICT', 'Ya tienes una cita o reserva en ese horario.');
      }
      const appt = {
        id: db.nextIds.appointment++, patientId: patient.id, doctorId: doctor.id, status: 'RESERVADA',
        startAt: key, endAt: toLocalIso(new Date(start.getTime() + 45 * 60000)),
        expiresAt: toLocalIso(new Date(now.getTime() + 5 * 60000)), createdAt: toLocalIso(now), confirmedAt: null, cancelledAt: null,
      };
      db.appointments.push(appt);
      return { ...summary(appt), expiresAt: appt.expiresAt };
    },

    async confirm(id) {
      await wait();
      const appt = ownAppointment(requireRole('PACIENTE'), id);
      if (appt.status === 'EXPIRADA') throw new ApiError(409, 'RESERVATION_EXPIRED', 'La reserva venció.');
      if (appt.status !== 'RESERVADA') throw new ApiError(409, 'INVALID_STATE_TRANSITION', 'La cita no está en estado RESERVADA.');
      appt.status = 'CONFIRMADA';
      appt.confirmedAt = toLocalIso(new Date());
      return { ...summary(appt), confirmedAt: appt.confirmedAt };
    },

    async release(id) {
      await wait();
      const appt = ownAppointment(requireRole('PACIENTE'), id);
      if (appt.status !== 'RESERVADA') throw new ApiError(409, 'INVALID_STATE_TRANSITION', 'La reserva ya no está en estado RESERVADA.');
      appt.status = 'CANCELADA';
      appt.cancelledAt = toLocalIso(new Date());
      return { appointmentId: appt.id, status: appt.status, message: 'Horario liberado correctamente' };
    },

    async get(id) {
      await wait();
      const user = requireRole('PACIENTE');
      const appt = ownAppointment(user, id);
      const doctor = db.doctors.find((d) => d.id === appt.doctorId);
      const patient = patientOf(user);
      return {
        appointmentId: appt.id,
        patient: { id: patient.id, fullName: fullName(patient) },
        doctor: { id: doctor.id, fullName: fullName(doctor), specialty: doctor.specialty },
        startAt: appt.startAt, endAt: appt.endAt, status: appt.status, expiresAt: appt.expiresAt,
        createdAt: appt.createdAt, confirmedAt: appt.confirmedAt, cancelledAt: appt.cancelledAt,
      };
    },

    async cancel(id, reason) {
      await wait();
      const appt = ownAppointment(requireRole('PACIENTE'), id);
      if (appt.status !== 'CONFIRMADA') throw new ApiError(409, 'INVALID_STATE_TRANSITION', 'Solo se pueden cancelar citas confirmadas.');
      if (parseIso(appt.startAt).getTime() - Date.now() < 24 * 3600 * 1000) {
        throw new ApiError(409, 'CANCELLATION_TOO_LATE', 'Solo se puede cancelar con 24 horas de anticipación.');
      }
      appt.status = 'CANCELADA';
      appt.cancelledAt = toLocalIso(new Date());
      appt.cancellationReason = reason ?? null;
      return { appointmentId: appt.id, status: appt.status, cancelledAt: appt.cancelledAt, message: 'Cita cancelada correctamente' };
    },
  },

  admin: {
    async listPatients(params = {}) {
      await wait();
      requireRole('RECEPCIONISTA');
      const items = db.patients.filter((p) => !params.dni || p.dni === params.dni)
        .map((p) => ({ id: p.id, dni: p.dni, firstName: p.firstName, lastName: p.lastName, phone: p.phone }));
      return paginate(items, params);
    },

    async listAppointments(params = {}) {
      await wait();
      requireRole('RECEPCIONISTA');
      expireStale();
      const items = db.appointments
        .filter((a) => (!params.doctorId || a.doctorId === Number(params.doctorId))
          && (!params.patientId || a.patientId === Number(params.patientId))
          && (!params.status || a.status === params.status))
        .sort((a, b) => b.startAt.localeCompare(a.startAt))
        .map((a) => ({
          appointmentId: a.id,
          patient: fullName(db.patients.find((p) => p.id === a.patientId)),
          doctor: fullName(db.doctors.find((d) => d.id === a.doctorId)),
          status: a.status, startAt: a.startAt, endAt: a.endAt,
        }));
      return paginate(items, params);
    },

    async listDoctors(params = {}) {
      await wait();
      requireRole('RECEPCIONISTA');
      const wantActive = params.active === undefined ? true : String(params.active) === 'true';
      const items = db.doctors.filter((d) => d.active === wantActive).map((d) => ({
        doctorId: d.id, fullName: fullName(d), specialty: d.specialty, active: d.active, schedules: d.schedules,
      }));
      return paginate(items, params);
    },

    async createDoctor(data) {
      await wait();
      requireRole('RECEPCIONISTA');
      const details = [];
      ['firstName', 'lastName', 'specialty'].forEach((f) => {
        if (!data[f]?.trim() || data[f].length > 80) details.push({ field: f, message: 'Obligatorio, máximo 80 caracteres.' });
      });
      const schedules = data.schedules ?? [];
      if (!schedules.length) details.push({ field: 'schedules', message: 'Debe tener al menos un horario.' });
      const days = new Set();
      schedules.forEach((s, i) => {
        if (!DAYS.includes(s.dayOfWeek) || days.has(s.dayOfWeek)) details.push({ field: `schedules[${i}].dayOfWeek`, message: 'Día no válido o repetido.' });
        days.add(s.dayOfWeek);
        if (!(s.startTime >= '08:00' && s.endTime <= '18:00' && minutesOf(s.endTime ?? '00:00') - minutesOf(s.startTime ?? '00:00') >= 45)) {
          details.push({ field: `schedules[${i}]`, message: 'El horario debe estar entre 08:00 y 18:00 y permitir una consulta de 45 minutos.' });
        }
      });
      if (details.length) throw validation(details);
      const doctor = {
        id: db.nextIds.doctor++, firstName: data.firstName, lastName: data.lastName, specialty: data.specialty, active: true,
        schedules: schedules.map(({ dayOfWeek, startTime, endTime }) => ({ dayOfWeek, startTime, endTime })),
      };
      db.doctors.push(doctor);
      return { doctorId: doctor.id, fullName: fullName(doctor), specialty: doctor.specialty, active: true, schedules: doctor.schedules };
    },
  },
};
