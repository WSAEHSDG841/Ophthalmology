import request from '@/utils/request'

/**
 * ==================== 科室管理相关接口 ====================
 */

// 获取科室列表
export function getDepartmentList() {
  return request({
    url: '/department/list',
    method: 'get'
  })
}

// 创建科室
export function createDepartment(data) {
  return request({
    url: '/department',
    method: 'post',
    data
  })
}

// 更新科室
export function updateDepartment(id, data) {
  return request({
    url: `/department/${id}`,
    method: 'put',
    data
  })
}

// 删除科室
export function deleteDepartment(id) {
  return request({
    url: `/department/${id}`,
    method: 'delete'
  })
}

/**
 * ==================== 医生信息管理相关接口 ====================
 */

// 获取医生列表
export function getDoctorList(deptId) {
  return request({
    url: '/doctor-info/list',
    method: 'get',
    params: { deptId }
  })
}

// 创建医生信息
export function createDoctor(data) {
  return request({
    url: '/doctor-info',
    method: 'post',
    data
  })
}

// 更新医生信息
export function updateDoctor(id, data) {
  return request({
    url: `/doctor-info/${id}`,
    method: 'put',
    data
  })
}

// 删除医生信息
export function deleteDoctor(id) {
  return request({
    url: `/doctor-info/${id}`,
    method: 'delete'
  })
}

/**
 * ==================== 检查项目字典相关接口 ====================
 */

// 获取检查项目列表
export function getExamItemList() {
  return request({
    url: '/exam-item/list',
    method: 'get'
  })
}

// 创建检查项目
export function createExamItem(data) {
  return request({
    url: '/exam-item',
    method: 'post',
    data
  })
}

// 更新检查项目
export function updateExamItem(id, data) {
  return request({
    url: `/exam-item/${id}`,
    method: 'put',
    data
  })
}

// 删除检查项目
export function deleteExamItem(id) {
  return request({
    url: `/exam-item/${id}`,
    method: 'delete'
  })
}

/**
 * ==================== 药品管理相关接口 ====================
 */

// 获取药品列表
export function getMedicineList() {
  return request({
    url: '/medicine/list',
    method: 'get'
  })
}

// 创建药品
export function createMedicine(data) {
  return request({
    url: '/medicine',
    method: 'post',
    data
  })
}

// 更新药品
export function updateMedicine(id, data) {
  return request({
    url: `/medicine/${id}`,
    method: 'put',
    data
  })
}

// 删除药品
export function deleteMedicine(id) {
  return request({
    url: `/medicine/${id}`,
    method: 'delete'
  })
}
