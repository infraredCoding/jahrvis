async function request(baseUrl, path = '', options = {}) {
  let response

  try {
    response = await fetch(`${baseUrl}${path}`, {
      ...options,
      headers: {
        'Content-Type': 'application/json',
        ...options.headers,
      },
    })
  } catch {
    throw new Error('Connection lost. Is the archive server running?')
  }

  if (!response.ok) {
    let message = null
    try {
      const body = await response.json()
      if (body && typeof body.message === 'string' && body.message) {
        message = body.message
      }
    } catch {
      // No structured error payload — fall back to the status-based message.
    }

    if (message) throw new Error(message)
    if (response.status === 404) {
      throw new Error('Record not found.')
    }
    throw new Error(`Archive rejected the request (${response.status}).`)
  }

  if (response.status === 204) {
    return null
  }

  return response.json()
}

export { request }
