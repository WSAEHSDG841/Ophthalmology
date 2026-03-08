<template>
  <div class="patients-page">
    <h3>患者管理</h3>

    <!-- 预约患者列表 -->
    <el-card>
      <div slot="header">
        <span>预约患者列表</span>
      </div>
      <el-table :data="appointmentList" border stripe v-loading="loading">
        <el-table-column prop="appointmentNo" label="预约号" width="180" />
        <el-table-column prop="patientName" label="患者姓名" width="100" />
        <el-table-column prop="appointmentDate" label="预约日期" width="120" />
        <el-table-column prop="appointmentTime" label="预约时段" width="120" />
        <el-table-column prop="symptomDesc" label="症状描述" min-width="200" />
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'warning' : 'success'">
              {{ scope.row.status === 1 ? '待就诊' : '已就诊' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template slot-scope="scope">
            <el-button
              v-if="scope.row.status === 1"
              type="primary"
              size="small"
              @click="handleConsultation(scope.row)"
            >
              接诊
            </el-button>
            <el-button
              v-else
              type="info"
              size="small"
              disabled
            >
              已接诊
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 接诊对话框 -->
    <el-dialog
      title="创建病历"
      :visible.sync="dialogVisible"
      width="60%"
      :close-on-click-modal="false"
    >
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="患者姓名">
          <el-input v-model="currentAppointment.patientName" disabled />
        </el-form-item>
        <el-form-item label="预约号">
          <el-input v-model="currentAppointment.appointmentNo" disabled />
        </el-form-item>
        <el-form-item label="主诉" prop="chiefComplaint">
          <el-input v-model="form.chiefComplaint" type="textarea" :rows="2" placeholder="请输入患者主诉" />
        </el-form-item>
        <el-form-item label="现病史" prop="presentIllness">
          <el-input v-model="form.presentIllness" type="textarea" :rows="3" placeholder="请输入现病史" />
        </el-form-item>
        <el-form-item label="体格检查" prop="physicalExam">
          <el-input v-model="form.physicalExam" type="textarea" :rows="3" placeholder="请输入体格检查结果" />
        </el-form-item>
        <el-form-item label="诊断" prop="diagnosis">
          <el-input v-model="form.diagnosis" type="textarea" :rows="2" placeholder="请输入诊断结果" />
        </el-form-item>
        <el-form-item label="治疗方案" prop="treatmentPlan">
          <el-input v-model="form.treatmentPlan" type="textarea" :rows="3" placeholder="请输入治疗方案" />
        </el-form-item>
        <el-form-item label="医嘱" prop="doctorAdvice">
          <el-input v-model="form.doctorAdvice" type="textarea" :rows="2" placeholder="请输入医嘱" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">提交</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { getMyAppointments, createMedicalRecord } from '@/api/doctor'

export default {
  name: 'DoctorPatients',
  data() {
    return {
      loading: false,
      appointmentList: [],
      dialogVisible: false,
      submitting: false,
      currentAppointment: {},
      form: {
        chiefComplaint: '',
        presentIllness: '',
        physicalExam: '',
        diagnosis: '',
        treatmentPlan: '',
        doctorAdvice: ''
      },
      rules: {
        chiefComplaint: [{ required: true, message: '请输入主诉', trigger: 'blur' }],
        diagnosis: [{ required: true, message: '请输入诊断', trigger: 'blur' }]
      }
    }
  },
  mounted() {
    this.loadAppointments()
  },
  methods: {
    async loadAppointments() {
      try {
        this.loading = true
        const res = await getMyAppointments()
        this.appointmentList = res.data
      } catch (error) {
        console.error('加载预约列表失败：', error)
      } finally {
        this.loading = false
      }
    },
    handleConsultation(row) {
      this.currentAppointment = row
      this.dialogVisible = true
      this.resetForm()
    },
    resetForm() {
      this.form = {
        chiefComplaint: '',
        presentIllness: '',
        physicalExam: '',
        diagnosis: '',
        treatmentPlan: '',
        doctorAdvice: ''
      }
      this.$nextTick(() => {
        this.$refs.form && this.$refs.form.clearValidate()
      })
    },
    handleSubmit() {
      this.$refs.form.validate(async valid => {
        if (valid) {
          try {
            this.submitting = true
            await createMedicalRecord({
              appointmentId: this.currentAppointment.appointmentId,
              ...this.form
            })
            this.$message.success('病历创建成功')
            this.dialogVisible = false
            this.loadAppointments()
          } catch (error) {
            console.error('创建病历失败：', error)
          } finally {
            this.submitting = false
          }
        }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.patients-page {
  padding: 20px;

  h3 {
    margin-bottom: 20px;
  }
}
</style>
