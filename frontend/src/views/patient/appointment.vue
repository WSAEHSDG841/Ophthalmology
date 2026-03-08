<template>
  <div class="appointment-page">
    <h3>在线预约挂号</h3>

    <el-card class="form-card">
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <!-- 选择科室 -->
        <el-form-item label="选择科室" prop="deptId">
          <el-select
            v-model="form.deptId"
            placeholder="请选择科室"
            style="width: 100%"
            @change="handleDeptChange"
          >
            <el-option
              v-for="dept in departments"
              :key="dept.deptId"
              :label="dept.deptName"
              :value="dept.deptId"
            >
              <span>{{ dept.deptName }}</span>
              <span style="color: #8492a6; font-size: 13px; margin-left: 10px">
                {{ dept.description }}
              </span>
            </el-option>
          </el-select>
        </el-form-item>

        <!-- 选择医生 -->
        <el-form-item label="选择医生" prop="doctorId">
          <el-select
            v-model="form.doctorId"
            placeholder="请先选择科室"
            style="width: 100%"
            :disabled="!form.deptId"
          >
            <el-option
              v-for="doctor in doctors"
              :key="doctor.doctorId"
              :label="doctor.realName"
              :value="doctor.doctorId"
            >
              <div style="display: flex; justify-content: space-between">
                <span>{{ doctor.realName }} - {{ doctor.title }}</span>
                <span style="color: #F56C6C">¥{{ doctor.consultationFee }}</span>
              </div>
              <div style="font-size: 12px; color: #909399">
                {{ doctor.specialty }}
              </div>
            </el-option>
          </el-select>
        </el-form-item>

        <!-- 选择日期 -->
        <el-form-item label="预约日期" prop="appointmentDate">
          <el-date-picker
            v-model="form.appointmentDate"
            type="date"
            placeholder="选择日期"
            style="width: 100%"
            :picker-options="datePickerOptions"
            value-format="yyyy-MM-dd"
          />
        </el-form-item>

        <!-- 选择时段 -->
        <el-form-item label="预约时段" prop="appointmentTime">
          <el-radio-group v-model="form.appointmentTime">
            <el-radio
              v-for="time in timeSlots"
              :key="time"
              :label="time"
              border
              style="margin: 5px"
            >
              {{ time }}
            </el-radio>
          </el-radio-group>
        </el-form-item>

        <!-- 症状描述 -->
        <el-form-item label="症状描述" prop="symptomDesc">
          <el-input
            v-model="form.symptomDesc"
            type="textarea"
            :rows="4"
            placeholder="请简要描述您的症状"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <!-- 提交按钮 -->
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="submitForm">
            提交预约
          </el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 我的预约列表 -->
    <el-card class="list-card mt-20">
      <div slot="header" class="clearfix">
        <span>我的预约</span>
        <el-button style="float: right; padding: 3px 0" type="text" @click="loadMyAppointments">
          刷新
        </el-button>
      </div>

      <el-table :data="appointments" border stripe>
        <el-table-column prop="appointmentNo" label="预约号" width="180" />
        <el-table-column prop="deptName" label="科室" width="120" />
        <el-table-column prop="doctorName" label="医生" width="100" />
        <el-table-column prop="appointmentDate" label="预约日期" width="120" />
        <el-table-column prop="appointmentTime" label="预约时段" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="registerTime" label="挂号时间" width="160" />
        <el-table-column label="操作" width="100">
          <template slot-scope="scope">
            <el-button
              v-if="scope.row.status === 1"
              type="text"
              size="small"
              @click="handleCancel(scope.row)"
            >
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
import { getDepartmentList, getDoctorList } from '@/api/common'
import { createAppointment, getMyAppointments, cancelAppointment } from '@/api/patient'

export default {
  name: 'PatientAppointment',
  data() {
    return {
      form: {
        deptId: null,
        doctorId: null,
        appointmentDate: '',
        appointmentTime: '',
        symptomDesc: ''
      },
      rules: {
        deptId: [{ required: true, message: '请选择科室', trigger: 'change' }],
        doctorId: [{ required: true, message: '请选择医生', trigger: 'change' }],
        appointmentDate: [{ required: true, message: '请选择预约日期', trigger: 'change' }],
        appointmentTime: [{ required: true, message: '请选择预约时段', trigger: 'change' }]
      },
      departments: [],
      doctors: [],
      appointments: [],
      loading: false,
      // 时间段选项
      timeSlots: [
        '08:00-08:30',
        '08:30-09:00',
        '09:00-09:30',
        '09:30-10:00',
        '10:00-10:30',
        '10:30-11:00',
        '14:00-14:30',
        '14:30-15:00',
        '15:00-15:30',
        '15:30-16:00',
        '16:00-16:30',
        '16:30-17:00'
      ],
      // 日期选择器配置
      datePickerOptions: {
        disabledDate(time) {
          // 只能选择今天及以后的日期，且不超过30天
          const today = new Date()
          today.setHours(0, 0, 0, 0)
          const maxDate = new Date()
          maxDate.setDate(maxDate.getDate() + 30)
          return time.getTime() < today.getTime() || time.getTime() > maxDate.getTime()
        }
      }
    }
  },
  created() {
    this.loadDepartments()
    this.loadMyAppointments()
  },
  methods: {
    async loadDepartments() {
      try {
        const res = await getDepartmentList()
        this.departments = res.data
      } catch (error) {
        console.error('加载科室失败：', error)
      }
    },
    async handleDeptChange() {
      this.form.doctorId = null
      this.doctors = []
      if (this.form.deptId) {
        try {
          const res = await getDoctorList({ deptId: this.form.deptId })
          this.doctors = res.data
        } catch (error) {
          console.error('加载医生失败：', error)
        }
      }
    },
    async loadMyAppointments() {
      try {
        const res = await getMyAppointments()
        this.appointments = res.data
      } catch (error) {
        console.error('加载预约列表失败：', error)
      }
    },
    submitForm() {
      this.$refs.form.validate(async valid => {
        if (valid) {
          try {
            this.loading = true
            await createAppointment(this.form)
            this.$message.success('预约成功')
            this.resetForm()
            this.loadMyAppointments()
          } catch (error) {
            console.error('预约失败：', error)
          } finally {
            this.loading = false
          }
        }
      })
    },
    resetForm() {
      this.$refs.form.resetFields()
      this.doctors = []
    },
    handleCancel(row) {
      this.$confirm('确定要取消该预约吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await cancelAppointment(row.appointmentId)
          this.$message.success('取消成功')
          this.loadMyAppointments()
        } catch (error) {
          console.error('取消失败：', error)
        }
      }).catch(() => {})
    },
    getStatusType(status) {
      const typeMap = {
        1: 'warning',
        2: 'success',
        3: 'info',
        4: 'danger'
      }
      return typeMap[status] || 'info'
    },
    getStatusText(status) {
      const textMap = {
        1: '待就诊',
        2: '已就诊',
        3: '已取消',
        4: '已过期'
      }
      return textMap[status] || '未知'
    }
  }
}
</script>

<style lang="scss" scoped>
.appointment-page {
  padding: 20px;

  h3 {
    margin-bottom: 20px;
  }

  .form-card {
    max-width: 800px;
  }

  .list-card {
    margin-top: 20px;
  }
}
</style>
