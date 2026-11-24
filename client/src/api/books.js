import { request } from './http'

const BASE_URL = '/api/v1/books'

const call = (path = '', options = {}) => request(BASE_URL, path, options)

export const booksApi = {
  list: () => call(),
  create: (book) => call('', { method: 'POST', body: JSON.stringify(book) }),
  update: (book) => call('', { method: 'PUT', body: JSON.stringify(book) }),
  remove: (id) => call(`/${id}`, { method: 'DELETE' }),
}
