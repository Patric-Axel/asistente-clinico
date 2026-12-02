import { USE_MOCKS } from '../config';
import { realApi } from './realApi';
import { mockApi } from './mockApi';

// Las pantallas importan `api` y no saben si hablan con el backend real o con datos simulados.
export const api = USE_MOCKS ? mockApi : realApi;
