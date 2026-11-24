import { request } from './http'

const BASE_URL = '/api/v1/tasks'

const call = (path = '', options = {}) => request(BASE_URL, path, options)

export const tasksApi = {
  list: () => call(),
  get: (id) => call(`/${id}`),
  create: (task) => call('', { method: 'POST', body: JSON.stringify(task) }),
  update: (id, task) => call(`/${id}`, { method: 'PUT', body: JSON.stringify(task) }),
  remove: (id) => call(`/${id}`, { method: 'DELETE' }),
}
