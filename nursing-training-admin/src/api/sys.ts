import http from './index'
import type { ApiResponse, PageResult } from './types'

// User
export interface SysUser {
  id: number; username: string; nickname: string; avatar: string
  email: string; phone: string; status: number; createTime: string
}

export function getUserPage(params: Record<string, unknown>) {
  return http.get<ApiResponse<PageResult<SysUser>>>('/api/v1/sys/user/page', { params })
}
export function getUserDetail(id: number) {
  return http.get<ApiResponse<{ user: SysUser; roleIds: number[] }>>(`/api/v1/sys/user/${id}`)
}
export function createUser(data: Record<string, unknown>) {
  return http.post('/api/v1/sys/user', data)
}
export function updateUser(id: number, data: Record<string, unknown>) {
  return http.put(`/api/v1/sys/user/${id}`, data)
}
export function deleteUser(id: number) {
  return http.delete(`/api/v1/sys/user/${id}`)
}
export function updateUserStatus(id: number, status: number) {
  return http.put(`/api/v1/sys/user/${id}/status?status=${status}`)
}
export function resetPassword(id: number) {
  return http.put(`/api/v1/sys/user/${id}/password`)
}

// Role
export interface SysRole {
  id: number; roleName: string; roleCode: string; description: string
  sortOrder: number; status: number; createTime: string
}

export function getRolePage(params: Record<string, unknown>) {
  return http.get<ApiResponse<PageResult<SysRole>>>('/api/v1/sys/role/page', { params })
}
export function getAllRoles() {
  return http.get<ApiResponse<SysRole[]>>('/api/v1/sys/role/all')
}
export function createRole(data: Record<string, unknown>) {
  return http.post('/api/v1/sys/role', data)
}
export function updateRole(id: number, data: Record<string, unknown>) {
  return http.put(`/api/v1/sys/role/${id}`, data)
}
export function deleteRole(id: number) {
  return http.delete(`/api/v1/sys/role/${id}`)
}
export function getRoleMenus(id: number) {
  return http.get<ApiResponse<number[]>>(`/api/v1/sys/role/${id}/menus`)
}
export function assignRoleMenus(id: number, menuIds: number[]) {
  return http.put(`/api/v1/sys/role/${id}/menus`, menuIds)
}

// Menu
export interface SysMenu {
  id: number; parentId: number; menuName: string; menuType: number
  path: string; component: string; icon: string; permission: string
  sortOrder: number; visible: number; status: number; children?: SysMenu[]
}

export function getMenuTree() {
  return http.get<ApiResponse<SysMenu[]>>('/api/v1/sys/menu/tree')
}
export function createMenu(data: Record<string, unknown>) {
  return http.post('/api/v1/sys/menu', data)
}
export function updateMenu(id: number, data: Record<string, unknown>) {
  return http.put(`/api/v1/sys/menu/${id}`, data)
}
export function deleteMenu(id: number) {
  return http.delete(`/api/v1/sys/menu/${id}`)
}
