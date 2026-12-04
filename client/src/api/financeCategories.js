import { request } from './http'

const BASE_URL = '/api/v1/finance/categories'

const call = (path = '', options = {}) => request(BASE_URL, path, options)

export const financeCategoriesApi = {
  list: () => call(),
  get: (id) => call(`/${id}`),
  create: (category) => call('', { method: 'POST', body: JSON.stringify(category) }),
  update: (id, category) => call(`/${id}`, { method: 'PUT', body: JSON.stringify(category) }),
  remove: (id) => call(`/${id}`, { method: 'DELETE' }),
}
