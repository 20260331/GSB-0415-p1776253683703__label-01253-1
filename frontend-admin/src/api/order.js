import request from '@/utils/request'

/**
 * 获取订单列表
 */
export function getOrderList(params) {
  return request({
    url: '/order/list',
    method: 'get',
    params
  })
}

/**
 * 获取订单详情
 */
export function getOrderById(id) {
  return request({
    url: `/order/detail/${id}`,
    method: 'get'
  })
}

/**
 * 创建订单
 */
export function createOrder(data) {
  return request({
    url: '/order/create',
    method: 'post',
    data
  })
}

/**
 * 支付订单
 */
export function payOrder(id, data) {
  return request({
    url: `/order/pay/${id}`,
    method: 'post',
    data
  })
}

/**
 * 取消订单
 */
export function cancelOrder(id) {
  return request({
    url: `/order/cancel/${id}`,
    method: 'put'
  })
}

/**
 * 归还车辆
 */
export function returnVehicle(id) {
  return request({
    url: `/order/return/${id}`,
    method: 'put'
  })
}

/**
 * 审核订单（通过）
 */
export function approveOrder(id) {
  return request({
    url: `/order/approve/${id}`,
    method: 'put'
  })
}

/**
 * 订单统计
 */
export function getOrderStatistics() {
  return request({
    url: '/order/statistics',
    method: 'get'
  })
}

/**
 * 获取订单趋势（最近7天）
 */
export function getOrderTrend() {
  return request({
    url: '/order/trend',
    method: 'get'
  })
}

/**
 * 获取分类订单统计
 */
export function getCategoryOrderStats() {
  return request({
    url: '/order/categoryStats',
    method: 'get'
  })
}

/**
 * 根据订单ID获取评价
 */
export function getReviewByOrderId(orderId) {
  return request({
    url: `/review/order/${orderId}`,
    method: 'get'
  })
}
