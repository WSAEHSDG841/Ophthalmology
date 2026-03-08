import request from '@/utils/request'

/**
 * ==================== 患者管理相关接口 ====================
 */

// 分页查询患者列表
export function getPatientPage(params) {
  return request({
    url: '/patient/page',
    method: 'get',
    params
  })
}

/**
 * ==================== 预约挂号相关接口 ====================
 */

// 创建预约
export function createAppointment(data) {
  return request({
    url: '/appointment',
    method: 'post',
    data
  })
}

// 查询我的预约列表
export function getMyAppointments() {
  return request({
    url: '/appointment/my',
    method: 'get'
  })
}

// 根据ID查询预约详情
export function getAppointmentById(id) {
  return request({
    url: `/appointment/${id}`,
    method: 'get'
  })
}

// 取消预约
export function cancelAppointment(id) {
  return request({
    url: `/appointment/${id}/cancel`,
    method: 'put'
  })
}

/**
 * ==================== 诊疗记录相关接口 ====================
 */

// 查询我的病历列表
export function getMyMedicalRecords() {
  return request({
    url: '/medical-record/my',
    method: 'get'
  })
}

// 查询我的检查报告列表
export function getMyExamReports() {
  return request({
    url: '/medical-record/exam-reports',
    method: 'get'
  })
}

// 查询我的处方列表
export function getMyPrescriptions() {
  return request({
    url: '/medical-record/prescriptions',
    method: 'get'
  })
}

/**
 * ==================== 缴费相关接口 ====================
 */

// 查询待缴费项目
export function getPendingPayments() {
  return request({
    url: '/payment/pending',
    method: 'get'
  })
}

// 查询缴费历史
export function getPaymentHistory() {
  return request({
    url: '/payment/history',
    method: 'get'
  })
}

// 创建缴费
export function createPayment(data) {
  return request({
    url: '/payment/pay',
    method: 'post',
    params: data
  })
}
