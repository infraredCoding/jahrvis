import { request } from './http'

const BASE_URL = '/api/v1/finance/budgets'

function queryString(params = {}) {
  const search = new URLSearchParams()
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') search.set(key, value)
  })
  const qs = search.toString()
  return qs ? `?${qs}` : ''
}

const call = (path = '', options = {}) => request(BASE_URL, path, options)

export const financeBudgetsApi = {
  list: (params) => call(queryString(params)),
  get: (id, params) => call(`/${id}${queryString(params)}`),
  create: (budget) => call('', { method: 'POST', body: JSON.stringify(budget) }),
  update: (id, budget) => call(`/${id}`, { method: 'PUT', body: JSON.stringify(budget) }),
  remove: (id) => call(`/${id}`, { method: 'DELETE' }),
  carryForward: (id, periodStart) =>
    call(`/${id}/carry-forward${queryString({ periodStart })}`, { method: 'POST' }),
}
