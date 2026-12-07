import { USE_MOCKS } from '../config';
import { ApiError } from './httpClient';
import { realApi } from './realApi';
import { mockApi } from './mockApi';

const notImplemented = (feature) => () => Promise.reject(new ApiError(
  501,
  'FEATURE_NOT_IMPLEMENTED',
  `La integración de ${feature} con el backend aún no está disponible.`,
));

const backendApi = {
  ...realApi,
  assistant: realApi.assistant,
  patients: {
    me: notImplemented('el perfil del paciente'),
    byDni: notImplemented('la consulta de pacientes por DNI'),
  },
  appointments: {
    availability: notImplemented('la disponibilidad de citas'),
    reserve: notImplemented('la reserva de citas'),
    confirm: notImplemented('la confirmación de citas'),
    release: notImplemented('la liberación de reservas'),
    get: notImplemented('la consulta de citas'),
    cancel: notImplemented('la cancelación de citas'),
  },
  admin: {
    ...realApi.admin,
    listPatients: notImplemented('el listado administrativo de pacientes'),
    listAppointments: notImplemented('el listado administrativo de citas'),
  },
};

// Las pantallas mantienen una interfaz común; el modo real solo activa rutas existentes.
export function createApi(useMocks) {
  return useMocks ? mockApi : backendApi;
}

export const api = createApi(USE_MOCKS);
