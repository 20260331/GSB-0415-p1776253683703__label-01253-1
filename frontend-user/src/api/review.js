import request from '@/utils/request'

/** 获取评价列表 */
export function getReviewList(params) {
  return request({
    url: '/review/list',
    method: 'get',
    params
  })
}

/** 添加评价 */
export function addReview(data) {
  return request({
    url: '/review/add',
    method: 'post',
    data
  })
}

/** 检查订单是否已评价 */
export function checkReviewed(orderId) {
  return request({
    url: `/review/check/${orderId}`,
    method: 'get'
  })
}

/** 获取车辆评价统计 */
export function getVehicleReviewStats(vehicleId) {
  return request({
    url: `/review/stats/${vehicleId}`,
    method: 'get'
  })
}
