import request from '@/utils/request'

export function getTaskPage(params: any) {
  return request.get('/task/page', { params })
}

export function getMyTasks(status?: number) {
  return request.get('/task/my', { params: { status } })
}

export function getBoardData(projectId: number) {
  return request.get(`/task/board/${projectId}`)
}

export function getTaskDetail(id: number) {
  return request.get(`/task/${id}`)
}

export function createTask(data: any) {
  return request.post('/task', data)
}

export function updateTask(data: any) {
  return request.put('/task', data)
}

export function deleteTask(id: number) {
  return request.delete(`/task/${id}`)
}

export function updateTaskStatus(id: number, status: number) {
  return request.put(`/task/${id}/status`, null, { params: { status } })
}

export function getTaskComments(id: number) {
  return request.get(`/task/${id}/comments`)
}

export function addTaskComment(id: number, content: string) {
  return request.post(`/task/${id}/comments`, { content })
}

export function getMyBoardData() {
  return request.get('/task/my-board')
}
