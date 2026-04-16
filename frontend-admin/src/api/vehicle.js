import request from '@/utils/request'

/**
 * 获取车辆列表
 */
export function getVehicleList(params) {
  return request({
    url: '/vehicle/list',
    method: 'get',
    params
  })
}

/**
 * 获取车辆详情
 */
export function getVehicleById(id) {
  return request({
    url: `/vehicle/${id}`,
    method: 'get'
  })
}

/**
 * 添加车辆
 */
export function addVehicle(data) {
  return request({
    url: '/vehicle/add',
    method: 'post',
    data
  })
}

/**
 * 更新车辆信息
 */
export function updateVehicle(data) {
  return request({
    url: '/vehicle/update',
    method: 'put',
    data
  })
}

/**
 * 删除车辆
 */
export function deleteVehicle(id) {
  return request({
    url: `/vehicle/delete/${id}`,
    method: 'delete'
  })
}

/**
 * 更新车辆状态
 */
export function updateVehicleStatus(id, status) {
  return request({
    url: '/vehicle/updateStatus',
    method: 'put',
    params: { id, status }
  })
}

/**
 * 获取车辆分类列表
 */
export function getCategoryList() {
  return request({
    url: '/vehicle/category/list',
    method: 'get'
  })
}

/**
 * 上传图片
 */
export function uploadImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/file/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
