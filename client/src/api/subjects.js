import { request } from './http'

const BASE_URL = '/api/v1/subjects'

const call = (path = '', options = {}) => request(BASE_URL, path, options)

export const subjectsApi = {
  list: () => call(),
  get: (id) => call(`/${id}`),
  create: (subject) => call('', { method: 'POST', body: JSON.stringify(subject) }),
  update: (id, subject) => call(`/${id}`, { method: 'PUT', body: JSON.stringify(subject) }),
  remove: (id) => call(`/${id}`, { method: 'DELETE' }),
}
