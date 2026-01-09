import request from '@/utils/request'

export function getProjectPage(params: any) {
  return request.get('/project/page', { params })
}

export function getMyProjects() {
  return request.get('/project/my')
}

export function getProjectDetail(id: number) {
  return request.get(`/project/${id}`)
}

export function createProject(data: any) {
  return request.post('/project', data)
}

export function updateProject(data: any) {
  return request.put('/project', data)
}

export function deleteProject(id: number) {
  return request.delete(`/project/${id}`)
}

export function getProjectMembers(id: number) {
  return request.get(`/project/${id}/members`)
}

export function addProjectMember(id: number, userId: number, role?: string) {
  return request.post(`/project/${id}/members`, null, { params: { userId, role } })
}

export function removeProjectMember(id: number, userId: number) {
  return request.delete(`/project/${id}/members/${userId}`)
}
