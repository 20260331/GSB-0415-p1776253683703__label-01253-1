import request from '@/utils/request'

/**
 * 获取支付列表
 */
export function getPaymentList(params) {
  return request({
    url: '/payment/list',
    method: 'get',
    params
  })
}

/**
 * 获取支付统计
 */
export function getPaymentStats() {
  return request({
    url: '/payment/stats',
    method: 'get'
  })
}

/**
 * 查询支付状态
 */
export function queryPaymentStatus(paymentNo) {
  return request({
    url: `/payment/status/${paymentNo}`,
    method: 'get'
  })
}

/**
 * 申请退款
 */
export function refundPayment(data) {
  return request({
    url: '/payment/refund',
    method: 'post',
    data
  })
}

/**
 * 获取支付配置
 */
export function getPaymentConfig() {
  return request({
    url: '/payment/config',
    method: 'get'
  })
}

/**
 * 保存支付配置
 */
export function savePaymentConfig(data) {
  return request({
    url: '/payment/config',
    method: 'post',
    data
  })
}

/**
 * 测试支付连接
 */
export function testPaymentConnection(data) {
  return request({
    url: '/payment/config/test',
    method: 'post',
    data
  })
}
