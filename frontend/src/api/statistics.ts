import request from '@/utils/request'

export function getDashboardData() {
  return request.get('/statistics/dashboard')
}

export function getProjectStatus() {
  return request.get('/statistics/project-status')
}

export function getTaskStatus() {
  return request.get('/statistics/task-status')
}

export function getMemberTasks() {
  return request.get('/statistics/member-tasks')
}

export function getRecentProjects() {
  return request.get('/statistics/recent-projects')
}
