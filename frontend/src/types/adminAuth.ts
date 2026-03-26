export interface AdminCurrentUser {
  userId: number
  username: string
  nickname: string
  superAdmin: boolean
  roleKeys: string[]
  permKeys: string[]
}

export interface AdminMenuTree {
  menuId: number
  parentId: number
  menuName: string
  menuType: string
  routePath: string
  componentPath: string
  permKey: string
  icon: string
  sortNo: number
  children: AdminMenuTree[]
}

export interface AdminLoginResult {
  accessToken: string
  tokenType: string
  expiresIn: number
  userInfo: AdminCurrentUser
}

export interface ApiResponse<T> {
  code: number
  msg: string
  data: T
}
