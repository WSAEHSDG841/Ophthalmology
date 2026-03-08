import request from '@/utils/request'

/**
 * 院长管理端 API
 */

// ==================== 员工管理 ====================

/**
 * 分页查询员工列表
 * @param {Object} params - 查询参数
 * @param {number} params.current - 当前页
 * @param {number} params.size - 每页大小
 * @param {string} params.keyword - 关键词
 * @param {number} params.roleType - 角色类型
 * @param {number} params.status - 状态
 */
export function getEmployeePage(params) {
  return request({
    url: '/employee/page',
    method: 'get',
    params
  })
}

/**
 * 根据ID查询员工详情
 * @param {number} userId - 用户ID
 */
export function getEmployeeById(userId) {
  return request({
    url: `/employee/${userId}`,
    method: 'get'
  })
}

/**
 * 添加员工
 * @param {Object} data - 员工信息
 */
export function addEmployee(data) {
  return request({
    url: '/employee',
    method: 'post',
    data
  })
}

/**
 * 更新员工信息
 * @param {number} userId - 用户ID
 * @param {Object} data - 员工信息
 */
export function updateEmployee(userId, data) {
  return request({
    url: `/employee/${userId}`,
    method: 'put',
    data
  })
}

/**
 * 删除员工
 * @param {number} userId - 用户ID
 */
export function deleteEmployee(userId) {
  return request({
    url: `/employee/${userId}`,
    method: 'delete'
  })
}

/**
 * 启用/禁用员工
 * @param {number} userId - 用户ID
 * @param {number} status - 状态：0-禁用，1-启用
 */
export function updateEmployeeStatus(userId, status) {
  return request({
    url: `/employee/${userId}/status`,
    method: 'put',
    params: { status }
  })
}

// ==================== 科室管理 ====================

/**
 * 分页查询科室列表
 * @param {Object} params - 查询参数
 * @param {number} params.current - 当前页
 * @param {number} params.size - 每页大小
 */
export function getDepartmentPage(params) {
  return request({
    url: '/department/page',
    method: 'get',
    params
  })
}

/**
 * 根据ID查询科室详情
 * @param {number} deptId - 科室ID
 */
export function getDepartmentById(deptId) {
  return request({
    url: `/department/${deptId}`,
    method: 'get'
  })
}

/**
 * 添加科室
 * @param {Object} data - 科室信息
 */
export function addDepartment(data) {
  return request({
    url: '/department',
    method: 'post',
    data
  })
}

/**
 * 更新科室信息
 * @param {Object} data - 科室信息
 */
export function updateDepartment(data) {
  return request({
    url: '/department',
    method: 'put',
    data
  })
}

/**
 * 删除科室
 * @param {number} deptId - 科室ID
 */
export function deleteDepartment(deptId) {
  return request({
    url: `/department/${deptId}`,
    method: 'delete'
  })
}

/**
 * 注销科室
 * @param {number} deptId - 科室ID
 */
export function deactivateDepartment(deptId) {
  return request({
    url: `/department/${deptId}/deactivate`,
    method: 'put'
  })
}

/**
 * 启用科室
 * @param {number} deptId - 科室ID
 */
export function activateDepartment(deptId) {
  return request({
    url: `/department/${deptId}/activate`,
    method: 'put'
  })
}

/**
 * 获取科室下的医生数量
 * @param {number} deptId - 科室ID
 */
export function getDoctorCountByDeptId(deptId) {
  return request({
    url: `/department/${deptId}/doctor-count`,
    method: 'get'
  })
}

// ==================== 患者管理 ====================

/**
 * 分页查询患者列表
 * @param {Object} params - 查询参数
 * @param {number} params.current - 当前页
 * @param {number} params.size - 每页大小
 * @param {string} params.keyword - 关键词
 * @param {number} params.status - 状态
 */
export function getPatientPage(params) {
  return request({
    url: '/patient/page',
    method: 'get',
    params
  })
}

/**
 * 根据ID查询患者详情
 * @param {number} patientId - 患者ID
 */
export function getPatientById(patientId) {
  return request({
    url: `/patient/${patientId}`,
    method: 'get'
  })
}

/**
 * 查询患者的诊疗记录
 * @param {number} patientId - 患者ID
 * @param {Object} params - 查询参数
 * @param {number} params.current - 当前页
 * @param {number} params.size - 每页大小
 */
export function getPatientMedicalRecords(patientId, params) {
  return request({
    url: `/patient/${patientId}/medical-records`,
    method: 'get',
    params
  })
}

/**
 * 删除诊疗记录
 * @param {number} recordId - 记录ID
 */
export function deleteMedicalRecord(recordId) {
  return request({
    url: `/patient/medical-record/${recordId}`,
    method: 'delete'
  })
}

// ==================== 药品管理 ====================

/**
 * 分页查询药品列表
 * @param {Object} params - 查询参数
 * @param {number} params.current - 当前页
 * @param {number} params.size - 每页大小
 * @param {string} params.keyword - 关键词
 * @param {number} params.status - 状态
 * @param {string} params.stockStatus - 库存状态：normal-正常，warning-预警，out-缺货
 */
export function getMedicinePage(params) {
  return request({
    url: '/admin/medicine/page',
    method: 'get',
    params
  })
}

/**
 * 根据ID查询药品详情
 * @param {number} medicineId - 药品ID
 */
export function getMedicineById(medicineId) {
  return request({
    url: `/admin/medicine/${medicineId}`,
    method: 'get'
  })
}

/**
 * 药品入库
 * @param {Object} data - 入库信息
 */
export function medicineStockIn(data) {
  return request({
    url: '/admin/medicine/stock-in',
    method: 'post',
    data
  })
}

/**
 * 分页查询药品入库记录
 * @param {Object} params - 查询参数
 * @param {number} params.current - 当前页
 * @param {number} params.size - 每页大小
 * @param {number} params.medicineId - 药品ID（可选）
 * @param {string} params.startDate - 开始日期（可选）
 * @param {string} params.endDate - 结束日期（可选）
 */
export function getMedicineStockInPage(params) {
  return request({
    url: '/admin/medicine/stock-in/page',
    method: 'get',
    params
  })
}

/**
 * 分页查询药品售卖明细
 * @param {Object} params - 查询参数
 * @param {number} params.current - 当前页
 * @param {number} params.size - 每页大小
 * @param {number} params.medicineId - 药品ID（可选）
 * @param {string} params.startDate - 开始日期（可选）
 * @param {string} params.endDate - 结束日期（可选）
 */
export function getMedicineSalesPage(params) {
  return request({
    url: '/admin/medicine/sales/page',
    method: 'get',
    params
  })
}

// ==================== 收支管理 ====================

/**
 * 获取财务统计数据
 * @param {Object} params - 查询参数
 * @param {string} params.startDate - 开始日期 (yyyy-MM-dd)
 * @param {string} params.endDate - 结束日期 (yyyy-MM-dd)
 * @param {string} params.type - 统计类型：month-月度，year-年度
 */
export function getFinancialStatistics(params) {
  return request({
    url: '/admin/financial/statistics',
    method: 'get',
    params
  })
}
