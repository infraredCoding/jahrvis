import { request } from './http'

const BASE_URL = '/api/v1/shopping-items'

const call = (path = '', options = {}) => request(BASE_URL, path, options)

export const shoppingApi = {
  list: () => call(),
  get: (id) => call(`/${id}`),
  create: (item) => call('', { method: 'POST', body: JSON.stringify(item) }),
  update: (id, item) => call(`/${id}`, { method: 'PUT', body: JSON.stringify(item) }),
  remove: (id) => call(`/${id}`, { method: 'DELETE' }),
}
