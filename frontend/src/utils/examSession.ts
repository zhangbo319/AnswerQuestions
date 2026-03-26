import type { CurrentSheetData, ExamSessionCache, StartExamData } from '../types/exam'

const STORAGE_KEY = 'feishu-exam-session'

export function writeExamSessionCache(session: ExamSessionCache) {
  sessionStorage.setItem(STORAGE_KEY, JSON.stringify(session))
}

export function readExamSessionCache(): ExamSessionCache | null {
  const raw = sessionStorage.getItem(STORAGE_KEY)
  if (!raw) {
    return null
  }
  try {
    return JSON.parse(raw) as ExamSessionCache
  } catch {
    return null
  }
}

export function clearExamSessionCache() {
  sessionStorage.removeItem(STORAGE_KEY)
}

export function toExamCache(
  sessionCode: string,
  data: StartExamData | CurrentSheetData,
  paperName?: string,
  currentIndex?: number,
  answers?: Record<number, string[]>,
): ExamSessionCache {
  return {
    sessionCode,
    sheetId: data.sheetId,
    paperName,
    sheetStatus: 'sheetStatus' in data ? data.sheetStatus : 'answering',
    currentIndex,
    answers,
  }
}
