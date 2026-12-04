import { request } from './http'

const BASE_URL = '/api/v1/finance/accounts'

const call = (path = '', options = {}) => request(BASE_URL, path, options)

export const financeAccountsApi = {
  list: () => call(),
  get: (id) => call(`/${id}`),
  create: (account) => call('', { method: 'POST', body: JSON.stringify(account) }),
  update: (id, account) => call(`/${id}`, { method: 'PUT', body: JSON.stringify(account) }),
  remove: (id) => call(`/${id}`, { method: 'DELETE' }),
}
