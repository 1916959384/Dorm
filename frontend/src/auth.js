export function getToken() {
  return localStorage.getItem('token') || ''
}

export function getUser() {
  const raw = localStorage.getItem('user')
  if (!raw) {
    return null
  }
  try {
    return JSON.parse(raw)
  } catch (e) {
    return null
  }
}

export function saveAuth(data) {
  localStorage.setItem('token', data.token)
  localStorage.setItem(
    'user',
    JSON.stringify({
      userId: data.userId,
      username: data.username,
      role: data.role
    })
  )
}

export function clearAuth() {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
}

export function routeByRole(role) {
  if (role === 'STUDENT') {
    return '/student/index'
  }
  if (role === 'DORM_MANAGER') {
    return '/dorm/audit'
  }
  if (role === 'REPAIRMAN') {
    return '/repairman/pending'
  }
  if (role === 'ADMIN') {
    return '/admin/users'
  }
  return '/login'
}
