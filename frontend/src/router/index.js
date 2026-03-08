import Vue from 'vue'
import VueRouter from 'vue-router'
import store from '@/store'
import { Message } from 'element-ui'

Vue.use(VueRouter)

/**
 * 路由配置
 */
const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', requireAuth: false }
  },
  {
    path: '/base-data-test',
    name: 'BaseDataTest',
    component: () => import('@/views/common/base-data-test.vue'),
    meta: { title: '基础数据测试', requireAuth: true }
  },
  {
    path: '/token-test',
    name: 'TokenTest',
    component: () => import('@/views/common/token-test.vue'),
    meta: { title: 'Token 调试', requireAuth: false }
  },
  {
    path: '/patient',
    name: 'Patient',
    component: () => import('@/views/patient/index.vue'),
    meta: { title: '患者端', requireAuth: true, role: 1 },
    children: [
      {
        path: 'appointment',
        name: 'PatientAppointment',
        component: () => import('@/views/patient/appointment.vue'),
        meta: { title: '在线预约', requireAuth: true, role: 1 }
      },
      {
        path: 'records',
        name: 'PatientRecords',
        component: () => import('@/views/patient/records.vue'),
        meta: { title: '诊疗记录', requireAuth: true, role: 1 }
      },
      {
        path: 'payment',
        name: 'PatientPayment',
        component: () => import('@/views/patient/payment.vue'),
        meta: { title: '在线缴费', requireAuth: true, role: 1 }
      }
    ]
  },
  {
    path: '/doctor',
    name: 'Doctor',
    component: () => import('@/views/doctor/index.vue'),
    meta: { title: '医生端', requireAuth: true, role: 2 },
    children: [
      {
        path: 'patients',
        name: 'DoctorPatients',
        component: () => import('@/views/doctor/patients.vue'),
        meta: { title: '患者管理', requireAuth: true, role: 2 }
      },
      {
        path: 'examination',
        name: 'DoctorExamination',
        component: () => import('@/views/doctor/examination.vue'),
        meta: { title: '检查开具', requireAuth: true, role: 2 }
      },
      {
        path: 'prescription',
        name: 'DoctorPrescription',
        component: () => import('@/views/doctor/prescription.vue'),
        meta: { title: '处方开具', requireAuth: true, role: 2 }
      }
    ]
  },
  {
    path: '/technician',
    name: 'Technician',
    component: () => import('@/views/technician/index.vue'),
    meta: { title: '检查技师端', requireAuth: true, role: 3 },
    children: [
      {
        path: 'examinations',
        name: 'TechnicianExaminations',
        component: () => import('@/views/technician/examinations.vue'),
        meta: { title: '检查管理', requireAuth: true, role: 3 }
      }
    ]
  },
  {
    path: '/reception',
    name: 'Reception',
    component: () => import('@/views/reception/index.vue'),
    meta: { title: '前台管理端', requireAuth: true, role: 4 },
    children: [
      {
        path: 'registration',
        name: 'ReceptionRegistration',
        component: () => import('@/views/reception/registration.vue'),
        meta: { title: '挂号分诊', requireAuth: true, role: 4 }
      },
      {
        path: 'payment',
        name: 'ReceptionPayment',
        component: () => import('@/views/reception/payment.vue'),
        meta: { title: '收费结算', requireAuth: true, role: 4 }
      },
      {
        path: 'medicine',
        name: 'ReceptionMedicine',
        component: () => import('@/views/reception/medicine.vue'),
        meta: { title: '取药服务', requireAuth: true, role: 4 }
      }
    ]
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('@/views/admin/index.vue'),
    meta: { title: '院长管理端', requireAuth: true, role: 5 },
    children: [
      {
        path: 'employees',
        name: 'AdminEmployees',
        component: () => import('@/views/admin/employees.vue'),
        meta: { title: '员工管理', requireAuth: true, role: 5 }
      },
      {
        path: 'departments',
        name: 'AdminDepartments',
        component: () => import('@/views/admin/departments.vue'),
        meta: { title: '科室管理', requireAuth: true, role: 5 }
      },
      {
        path: 'patients',
        name: 'AdminPatients',
        component: () => import('@/views/admin/patients.vue'),
        meta: { title: '患者管理', requireAuth: true, role: 5 }
      },
      {
        path: 'medicines',
        name: 'AdminMedicines',
        component: () => import('@/views/admin/medicines.vue'),
        meta: { title: '药品管理', requireAuth: true, role: 5 }
      },
      {
        path: 'financial',
        name: 'AdminFinancial',
        component: () => import('@/views/admin/financial.vue'),
        meta: { title: '收支管理', requireAuth: true, role: 5 }
      }
    ]
  },
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('@/views/common/404.vue'),
    meta: { title: '404', requireAuth: false }
  },
  {
    path: '*',
    redirect: '/404'
  }
]

const router = new VueRouter({
  mode: 'hash',
  base: process.env.BASE_URL,
  routes
})

/**
 * 解决 Vue Router 重复导航警告
 */
const originalPush = VueRouter.prototype.push
const originalReplace = VueRouter.prototype.replace

VueRouter.prototype.push = function push(location, onResolve, onReject) {
  if (onResolve || onReject) {
    return originalPush.call(this, location, onResolve, onReject)
  }
  return originalPush.call(this, location).catch(err => {
    if (err.name !== 'NavigationDuplicated') {
      return Promise.reject(err)
    }
  })
}

VueRouter.prototype.replace = function replace(location, onResolve, onReject) {
  if (onResolve || onReject) {
    return originalReplace.call(this, location, onResolve, onReject)
  }
  return originalReplace.call(this, location).catch(err => {
    if (err.name !== 'NavigationDuplicated') {
      return Promise.reject(err)
    }
  })
}

/**
 * 路由守卫
 */
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 博爱眼科` : '博爱眼科患者诊疗管理系统'

  // 判断是否需要登录
  if (to.meta.requireAuth) {
    const token = store.getters.token
    const userInfo = store.getters.userInfo

    if (!token) {
      Message.warning('请先登录')
      next('/login')
      return
    }

    // 判断角色权限
    if (to.meta.role && userInfo && userInfo.roleType !== to.meta.role) {
      Message.error('您没有权限访问该页面')
      next(false)
      return
    }

    next()
  } else {
    next()
  }
})

export default router
