import request from '@/utils/request'

export function getQuestionPage(params) {
  return request({
    url: '/question/page',
    method: 'get',
    params
  })
}

export function getQuestion(id) {
  return request({
    url: `/question/${id}`,
    method: 'get'
  })
}

export function createQuestion(data) {
  return request({
    url: '/question',
    method: 'post',
    data
  })
}

export function updateQuestion(data) {
  return request({
    url: '/question',
    method: 'put',
    data
  })
}

export function deleteQuestion(id) {
  return request({
    url: `/question/${id}`,
    method: 'delete'
  })
}

export function batchDeleteQuestions(ids) {
  return request({
    url: '/question/batch',
    method: 'delete',
    data: ids
  })
}

export function updateQuestionStatus(id, status) {
  return request({
    url: '/question/status',
    method: 'put',
    params: { id, status }
  })
}

export function exportQuestions(params) {
  return request({
    url: '/question/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

export function importQuestions(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/question/import',
    method: 'post',
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    data: formData
  })
}

export function downloadTemplate() {
  return request({
    url: '/question/template',
    method: 'get',
    responseType: 'blob'
  })
}
