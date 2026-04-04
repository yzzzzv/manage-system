
import request from '@/utils/request'

export function getUnreadCount() {
  return request.get('/notice/unread-count')
}

export function getNotices(params?: { type?: number; isRead?: number }) {
  return request.get('/notice/list', { params })
}

export function markAsRead(id: number) {
  return request.put(`/notice/${id}/read`)
}

export function markAllAsRead() {
  return request.put('/notice/read-all')
}
