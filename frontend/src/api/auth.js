import request from '@/utils/request'

export function getCaptcha() {
  return request({
    url: '/captcha/image',
    method: 'get'
  })
}

export function sendSmsCode(phone, type) {
  return request({
    url: '/captcha/sms',
    method: 'post',
    data: {
      phone,
      type
    }
  })
}

export function login(data) {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

export function phoneLogin(data) {
  return request({
    url: '/auth/phone-login',
    method: 'post',
    data
  })
}

export function register(data) {
  return request({
    url: '/auth/register',
    method: 'post',
    data
  })
}

export function resetPassword(data) {
  return request({
    url: '/auth/reset-password',
    method: 'post',
    data
  })
}

export function getUserInfo() {
  return request({
    url: '/auth/user-info',
    method: 'get'
  })
}

export function logout() {
  return request({
    url: '/auth/logout',
    method: 'post'
  })
}
