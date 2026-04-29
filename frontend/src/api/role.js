import request from '@/utils/request'

export function getRolePage(params) {
  return request({
    url: '/role/page',
    method: 'get',
    params
  })
}

export function getRoleList() {
  return request({
    url: '/role/list',
    method: 'get'
  })
}

export function getRole(id) {
  return request({
    url: `/role/${id}`,
    method: 'get'
  })
}

export function createRole(data) {
  return request({
    url: '/role',
    method: 'post',
    data
  })
}

export function updateRole(data) {
  return request({
    url: '/role',
    method: 'put',
    data
  })
}

export function deleteRole(id) {
  return request({
    url: `/role/${id}`,
    method: 'delete'
  })
}

export function getRoleMenuIds(id) {
  return request({
    url: `/role/${id}/menu-ids`,
    method: 'get'
  })
}

export function assignPermission(data) {
  return request({
    url: '/role/assign-permission',
    method: 'post',
    data
  })
}
