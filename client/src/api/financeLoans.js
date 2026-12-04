import { request } from './http'

const BASE_URL = '/api/v1/finance/loans'

const call = (path = '', options = {}) => request(BASE_URL, path, options)

export const financeLoansApi = {
  list: () => call(),
  get: (id) => call(`/${id}`),
  create: (loan) => call('', { method: 'POST', body: JSON.stringify(loan) }),
  update: (id, loan) => call(`/${id}`, { method: 'PUT', body: JSON.stringify(loan) }),
  remove: (id) => call(`/${id}`, { method: 'DELETE' }),
  listPayments: (loanId) => call(`/${loanId}/payments`),
  addPayment: (loanId, payment) =>
    call(`/${loanId}/payments`, { method: 'POST', body: JSON.stringify(payment) }),
  removePayment: (loanId, paymentId) => call(`/${loanId}/payments/${paymentId}`, { method: 'DELETE' }),
}
