export interface PageResponse<T> {
  total: number
  records: T[]
}

export interface CategoryListItem {
  id: number
  code: string
  name: string
  sortNo: number
  status: number
  remark: string
}

export interface CategoryQueryPayload {
  keyword?: string
  status?: number
  pageNo?: number
  pageSize?: number
}

export interface CategorySavePayload {
  id: number | null
  code: string
  name: string
  sortNo: number
  status: number
  remark: string
}
