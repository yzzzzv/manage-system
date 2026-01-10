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

// 工时统计相关API
export function getWorkHoursOverview() {
  return request.get('/statistics/work-hours/overview')
}

export function getWorkHoursByMember() {
  return request.get('/statistics/work-hours/by-member')
}

export function getWorkHoursByProject() {
  return request.get('/statistics/work-hours/by-project')
}
