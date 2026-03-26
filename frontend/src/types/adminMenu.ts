export interface AdminMenuListItem {
  id: number
  parentId: number
  menuName: string
  menuType: string
  routePath: string
  componentPath: string
  permKey: string
  icon: string
  visible: number
  status: number
  sortNo: number
  children: AdminMenuListItem[]
}

export interface AdminMenuDetail {
  id: number
  parentId: number
  menuName: string
  menuType: string
  routePath: string
  componentPath: string
  permKey: string
  icon: string
  visible: number
  status: number
  sortNo: number
}

export interface AdminMenuSavePayload {
  id: number | null
  parentId: number
  menuName: string
  menuType: string
  routePath: string
  componentPath: string
  permKey: string
  icon: string
  visible: number
  status: number
  sortNo: number
}
