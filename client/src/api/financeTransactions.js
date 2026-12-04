import { request } from './http'

const BASE_URL = '/api/v1/finance/transactions'

function queryString(params = {}) {
  const search = new URLSearchParams()
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') search.set(key, value)
  })
  const qs = search.toString()
  return qs ? `?${qs}` : ''
}

const call = (path = '', options = {}) => request(BASE_URL, path, options)

export const financeTransactionsApi = {
  list: (params) => call(queryString(params)),
  get: (id) => call(`/${id}`),
  create: (transaction) => call('', { method: 'POST', body: JSON.stringify(transaction) }),
  update: (id, transaction) => call(`/${id}`, { method: 'PUT', body: JSON.stringify(transaction) }),
  remove: (id) => call(`/${id}`, { method: 'DELETE' }),
}
