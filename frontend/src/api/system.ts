import request from '@/utils/request'

// 用户管理
export function getUserPage(params: any) {
  return request.get('/system/user/page', { params })
}

export function getUserList() {
  return request.get('/system/user/list')
}

export function addUser(data: any, roleId?: number) {
  return request.post('/system/user', data, { params: { roleId } })
}

export function updateUser(data: any, roleId?: number) {
  return request.put('/system/user', data, { params: { roleId } })
}

export function deleteUser(id: number) {
  return request.delete(`/system/user/${id}`)
}

export function updateUserStatus(id: number, status: number) {
  return request.put(`/system/user/${id}/status`, null, { params: { status } })
}

// 角色管理
export function getRoleList() {
  return request.get('/system/role/list')
}

export function addRole(data: any, permissionIds?: number[]) {
  // 将 permissionIds 作为查询参数传递，处理数组格式
  const params = new URLSearchParams()
  if (permissionIds && permissionIds.length > 0) {
    permissionIds.forEach(id => params.append('permissionIds', String(id)))
  }
  return request.post('/system/role', data, { params })
}

export function updateRole(data: any, permissionIds?: number[]) {
  // 将 permissionIds 作为查询参数传递，处理数组格式
  const params = new URLSearchParams()
  if (permissionIds && permissionIds.length > 0) {
    permissionIds.forEach(id => params.append('permissionIds', String(id)))
  }
  return request.put('/system/role', data, { params })
}

export function deleteRole(id: number) {
  return request.delete(`/system/role/${id}`)
}

export function getRolePermissions(id: number) {
  return request.get(`/system/role/${id}/permissions`)
}

// 菜单管理
export function getMenuTree() {
  return request.get('/system/menu/tree')
}

export function getMenuList() {
  return request.get('/system/menu/list')
}

export function addMenu(data: any) {
  return request.post('/system/menu', data)
}

export function updateMenu(data: any) {
  return request.put('/system/menu', data)
}

export function deleteMenu(id: number) {
  return request.delete(`/system/menu/${id}`)
}
