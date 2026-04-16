import request from '@/utils/request'

/**
 * 创建支付订单（获取支付二维码）
 */
export function createPayment(data) {
  return request({
    url: '/payment/create',
    method: 'post',
    data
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
 * 模拟支付成功（仅测试用）
 */
export function mockPaySuccess(paymentNo) {
  return request({
    url: `/payment/mock/success/${paymentNo}`,
    method: 'post'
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
