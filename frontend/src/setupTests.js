import '@testing-library/jest-dom/vitest';
import { setMockDelay, resetMockDb } from './api/mockApi';

setMockDelay(0);

beforeEach(() => {
  localStorage.clear();
  resetMockDb();
});
