import request from '@/utils/request'

/**
 * 获取操作日志列表
 */
export function getLogList(params) {
  return request({
    url: '/log/list',
    method: 'get',
    params
  })
}

/**
 * 清空日志
 */
export function clearLogs() {
  return request({
    url: '/log/clear',
    method: 'delete'
  })
}
