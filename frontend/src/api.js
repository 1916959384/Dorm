import axios from 'axios'

const service = axios.create({
  baseURL: '/api',
  timeout: 10000
})

service.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

export async function request(url, method = 'GET', data = null, params = null) {
  const response = await service({
    url,
    method,
    data,
    params
  })
  if (response.data.code !== 0) {
    throw new Error(response.data.message)
  }
  return response.data.data
}
