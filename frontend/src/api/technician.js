import request from '@/utils/request'

/**
 * 技师端 API
 */

// ==================== 检查管理 ====================

/**
 * 分页查询待检查申请列表
 * @param {Object} params - 查询参数
 */
export function getPendingExaminations(params) {
  return request({
    url: '/technician/examinations',
    method: 'get',
    params
  })
}

/**
 * 查询检查申请详情
 * @param {number} applicationId - 申请ID
 */
export function getApplicationDetail(applicationId) {
  return request({
    url: `/technician/examinations/${applicationId}`,
    method: 'get'
  })
}

/**
 * 创建检查报告
 * @param {Object} data - 报告数据
 */
export function createExamReport(data) {
  return request({
    url: '/technician/reports',
    method: 'post',
    data
  })
}

/**
 * 提交检查报告
 * @param {number} reportId - 报告ID
 */
export function submitExamReport(reportId) {
  return request({
    url: `/technician/reports/${reportId}/submit`,
    method: 'put'
  })
}
