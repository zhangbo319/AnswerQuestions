export interface H5EntryCache {
  sessionCode: string
  sheetId: number
  name?: string
  mobile?: string
  deadlineTime?: string
}

const STORAGE_KEY = 'h5-trial-entry'

export function readH5EntryCache(): H5EntryCache | null {
  const cached = sessionStorage.getItem(STORAGE_KEY)
  if (!cached) {
    return null
  }
  try {
    return JSON.parse(cached) as H5EntryCache
  } catch {
    return null
  }
}

export function writeH5EntryCache(cache: H5EntryCache) {
  sessionStorage.setItem(STORAGE_KEY, JSON.stringify(cache))
}

export function clearH5EntryCache() {
  sessionStorage.removeItem(STORAGE_KEY)
}
