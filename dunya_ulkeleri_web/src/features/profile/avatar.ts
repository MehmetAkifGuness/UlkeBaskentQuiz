export function presetAvatarUrl(id?: number | null) {
  const valid = typeof id === 'number' && Number.isInteger(id) && id >= 1 && id <= 15;
  return import.meta.env.BASE_URL + 'assets/avatars/avatar_' + (valid ? id : 1) + '.png';
}
