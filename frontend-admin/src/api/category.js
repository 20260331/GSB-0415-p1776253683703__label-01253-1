import request from '@/utils/request'

/**
 * 获取所有分类（下拉选择用）
 */
export function getAllCategories() {
  return request({
    url: '/category/all',
    method: 'get'
  })
}

/**
 * 获取分类列表（分页）
 */
export function getCategoryList(params) {
  return request({
    url: '/category/list',
    method: 'get',
    params
  })
}

/**
 * 获取分类详情
 */
export function getCategoryById(id) {
  return request({
    url: `/category/${id}`,
    method: 'get'
  })
}

/**
 * 添加分类
 */
export function addCategory(data) {
  return request({
    url: '/category/add',
    method: 'post',
    data
  })
}

/**
 * 更新分类
 */
export function updateCategory(data) {
  return request({
    url: '/category/update',
    method: 'put',
    data
  })
}

/**
 * 删除分类
 */
export function deleteCategory(id) {
  return request({
    url: `/category/delete/${id}`,
    method: 'delete'
  })
}
