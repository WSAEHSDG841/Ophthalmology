import request from '@/utils/request'

/**
 * 前台管理端 API
 */

// ==================== 挂号分诊 ====================

/**
 * 现场挂号
 * @param {Object} data - 挂号信息
 */
export function createRegistration(data) {
  return request({
    url: '/reception/registration',
    method: 'post',
    data
  })
}

/**
 * 分页查询预约列表
 * @param {Object} params - 查询参数
 */
export function getAppointments(params) {
  return request({
    url: '/reception/appointments',
    method: 'get',
    params
  })
}

/**
 * 更新预约状态
 * @param {number} id - 预约ID
 * @param {number} status - 新状态
 */
export function updateAppointmentStatus(id, status) {
  return request({
    url: `/reception/appointments/${id}/status`,
    method: 'put',
    params: { status }
  })
}

/**
 * 患者注册
 * @param {Object} data - 注册信息
 */
export function registerPatient(data) {
  return request({
    url: '/auth/register',
    method: 'post',
    data
  })
}

// ==================== 收费结算 ====================

/**
 * 查询待缴费项目
 * @param {number} patientId - 患者ID
 */
export function getPendingPayments(patientId) {
  return request({
    url: '/reception/pending-payments',
    method: 'get',
    params: { patientId }
  })
}

/**
 * 查询患者待缴费项目
 * @param {number} patientId - 患者ID
 */
export function getPendingPaymentsByPatientId(patientId) {
  return request({
    url: `/payment/pending/${patientId}`,
    method: 'get'
  })
}

/**
 * 前台收费
 * @param {number} patientId - 患者ID
 * @param {number} itemId - 项目ID
 * @param {number} itemType - 项目类型
 * @param {number} paymentMethod - 支付方式
 */
export function createPaymentByReception(patientId, itemId, itemType, paymentMethod) {
  return request({
    url: `/payment/pay/${patientId}`,
    method: 'post',
    params: { itemId, itemType, paymentMethod }
  })
}

// ==================== 取药服务 ====================

/**
 * 查询待取药处方（使用预约列表模拟）
 * @param {Object} params - 查询参数
 */
export function getPendingPrescriptions(params) {
  return request({
    url: '/reception/appointments',
    method: 'get',
    params
  })
}

/**
 * 查询已缴费待取药的处方列表
 */
export function getPendingDispensePrescriptions() {
  return request({
    url: '/prescription/pending-dispense',
    method: 'get'
  })
}

/**
 * 发药
 * @param {number} prescriptionId - 处方ID
 */
export function dispensePrescription(prescriptionId) {
  return request({
    url: `/prescription/${prescriptionId}/dispense`,
    method: 'put'
  })
}
