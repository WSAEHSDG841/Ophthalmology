import request from '@/utils/request'

// 获取科室列表
export function getDepartmentList() {
  return request({
    url: '/department/list',
    method: 'get'
  })
}
