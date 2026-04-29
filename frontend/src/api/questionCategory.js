import request from '@/utils/request'

export function getCategoryTree() {
  return request({
    url: '/question/category/tree',
    method: 'get'
  })
}

export function getCategoryList() {
  return request({
    url: '/question/category/list',
    method: 'get'
  })
}

export function getCategory(id) {
  return request({
    url: `/question/category/${id}`,
    method: 'get'
  })
}

export function createCategory(data) {
  return request({
    url: '/question/category',
    method: 'post',
    data
  })
}

export function updateCategory(data) {
  return request({
    url: '/question/category',
    method: 'put',
    data
  })
}

export function deleteCategory(id, cascade = false) {
  return request({
    url: `/question/category/${id}`,
    method: 'delete',
    params: { cascade }
  })
}

export function getChildren(id) {
  return request({
    url: `/question/category/${id}/children`,
    method: 'get'
  })
}

export function hasQuestions(id) {
  return request({
    url: `/question/category/${id}/has-questions`,
    method: 'get'
  })
}

export function updateSort(id, sort) {
  return request({
    url: '/question/category/sort',
    method: 'put',
    params: { id, sort }
  })
}

export function moveCategory(id, newParentId) {
  return request({
    url: '/question/category/move',
    method: 'put',
    params: { id, newParentId }
  })
}

export function moveWithPosition(sourceId, targetId, position) {
  return request({
    url: '/question/category/move-position',
    method: 'put',
    params: { sourceId, targetId, position }
  })
}
