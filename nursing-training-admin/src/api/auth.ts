import http from './index'
import type { ApiResponse, LoginParams, LoginResult, UserInfo, RouterVO } from './types'

export function login(data: LoginParams) {
  return http.post<ApiResponse<LoginResult>>('/api/v1/auth/login', data)
}

export function logout() {
  return http.post('/api/v1/auth/logout')
}

export function getUserInfo() {
  return http.get<ApiResponse<UserInfo>>('/api/v1/auth/userinfo')
}

export function getRouters() {
  return http.get<ApiResponse<RouterVO[]>>('/api/v1/auth/routers')
}
