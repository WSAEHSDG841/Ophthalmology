import request from '@/utils/request'

/**
 * ==================== 医生列表相关接口 ====================
 */

// 获取医生列表
export function getDoctorList(deptId) {
  return request({
    url: '/doctor/list',
    method: 'get',
    params: { deptId }
  })
}

/**
 * ==================== 患者信息管理相关接口 ====================
 */

// 获取我的预约患者列表
export function getMyAppointments(params) {
  return request({
    url: '/doctor/appointments',
    method: 'get',
    params
  })
}

// 创建病历
export function createMedicalRecord(data) {
  return request({
    url: '/doctor/medical-record',
    method: 'post',
    data
  })
}

// 搜索患者（按姓名或预约号）
export function searchPatients(keyword) {
  return request({
    url: '/doctor/patients/search',
    method: 'get',
    params: { keyword }
  })
}

// 获取患者的预约记录
export function getPatientAppointments(patientId) {
  return request({
    url: `/doctor/patients/${patientId}/appointments`,
    method: 'get'
  })
}

// 获取患者的检查申请记录
export function getPatientExamApplications(patientId) {
  return request({
    url: `/doctor/patients/${patientId}/exam-applications`,
    method: 'get'
  })
}

// 获取患者的处方记录
export function getPatientPrescriptions(patientId) {
  return request({
    url: `/doctor/patients/${patientId}/prescriptions`,
    method: 'get'
  })
}

/**
 * ==================== 检查申请相关接口 ====================
 */

// 创建检查申请
export function createExamApplication(data) {
  return request({
    url: '/exam-application',
    method: 'post',
    data
  })
}

/**
 * ==================== 处方相关接口 ====================
 */

// 创建处方
export function createPrescription(data) {
  return request({
    url: '/prescription',
    method: 'post',
    data
  })
}

// 批量查询药品库存状态
export function getMedicinesStock(medicineIds) {
  return request({
    url: '/prescription/medicines/stock',
    method: 'get',
    params: { medicineIds }
  })
}
