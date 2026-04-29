import request from '@/utils/request'

export function getMenuTree() {
  return request({
    url: '/menu/tree',
    method: 'get'
  })
}

export function getUserMenus() {
  return request({
    url: '/menu/user',
    method: 'get'
  })
}

export function getUserPermissions() {
  return request({
    url: '/menu/permissions',
    method: 'get'
  })
}

export function getMenu(id) {
  return request({
    url: `/menu/${id}`,
    method: 'get'
  })
}

export function createMenu(data) {
  return request({
    url: '/menu',
    method: 'post',
    data
  })
}

export function updateMenu(data) {
  return request({
    url: '/menu',
    method: 'put',
    data
  })
}

export function deleteMenu(id) {
  return request({
    url: `/menu/${id}`,
    method: 'delete'
  })
}

export function getMenusByRoleId(roleId) {
  return request({
    url: `/menu/role/${roleId}`,
    method: 'get'
  })
}
