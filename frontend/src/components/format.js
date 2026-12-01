export function formatDateTime(iso) {
  if (!iso) return '—';
  return new Date(iso).toLocaleString('es-PE', { dateStyle: 'medium', timeStyle: 'short' });
}

export const DAY_LABELS = {
  MONDAY: 'Lun', TUESDAY: 'Mar', WEDNESDAY: 'Mié', THURSDAY: 'Jue', FRIDAY: 'Vie', SATURDAY: 'Sáb', SUNDAY: 'Dom',
};

export function formatSchedules(schedules = []) {
  return schedules.map((s) => `${DAY_LABELS[s.dayOfWeek] ?? s.dayOfWeek} ${s.startTime}–${s.endTime}`).join(' · ');
}
