import request from '@/utils/request'

/**
 * ==================== 科室相关接口 ====================
 */

// 获取科室列表
export function getDepartmentList() {
  return request({
    url: '/department/list',
    method: 'get'
  })
}

// 分页查询科室
export function getDepartmentPage(params) {
  return request({
    url: '/department/page',
    method: 'get',
    params
  })
}

// 根据ID查询科室
export function getDepartmentById(id) {
  return request({
    url: `/department/${id}`,
    method: 'get'
  })
}

/**
 * ==================== 医生相关接口 ====================
 */

// 获取医生列表
export function getDoctorList(params) {
  return request({
    url: '/doctor/list',
    method: 'get',
    params
  })
}

// 根据ID查询医生详情
export function getDoctorById(id) {
  return request({
    url: `/doctor/${id}`,
    method: 'get'
  })
}

/**
 * ==================== 检查项目相关接口 ====================
 */

// 获取检查项目列表
export function getExamItemList() {
  return request({
    url: '/exam-item/list',
    method: 'get'
  })
}

// 分页查询检查项目
export function getExamItemPage(params) {
  return request({
    url: '/exam-item/page',
    method: 'get',
    params
  })
}

// 根据ID查询检查项目
export function getExamItemById(id) {
  return request({
    url: `/exam-item/${id}`,
    method: 'get'
  })
}

/**
 * ==================== 药品相关接口 ====================
 */

// 获取药品列表
export function getMedicineList() {
  return request({
    url: '/medicine/list',
    method: 'get'
  })
}

// 搜索药品
export function searchMedicines(keyword) {
  return request({
    url: '/medicine/search',
    method: 'get',
    params: { keyword }
  })
}

// 分页查询药品
export function getMedicinePage(params) {
  return request({
    url: '/medicine/page',
    method: 'get',
    params
  })
}

// 根据ID查询药品
export function getMedicineById(id) {
  return request({
    url: `/medicine/${id}`,
    method: 'get'
  })
}
