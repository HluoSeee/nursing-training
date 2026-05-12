export interface ApiResponse<T = unknown> {
  code: number
  message: string
  data: T
  timestamp: number
}

export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

export interface LoginParams {
  username: string
  password: string
}

export interface UserInfo {
  id: number
  username: string
  nickname: string
  avatar: string
  roles: string[]
  permissions: string[]
}

export interface LoginResult {
  token: string
  userInfo: UserInfo
}

export interface RouterVO {
  id: number
  parentId: number
  name: string
  path: string
  component: string
  redirect?: string
  meta: {
    title: string
    icon: string
    hidden: boolean
    alwaysShow: boolean
  }
  children?: RouterVO[]
}
