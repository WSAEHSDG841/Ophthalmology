<template>
  <div class="examination-page">
    <h3>开具检查申请</h3>

    <!-- 已就诊患者列表 -->
    <el-card>
      <div slot="header">
        <span>已就诊患者列表</span>
      </div>
      <el-table :data="appointmentList" border stripe v-loading="loading">
        <el-table-column prop="appointmentNo" label="预约号" width="180" />
        <el-table-column prop="patientName" label="患者姓名" width="100" />
        <el-table-column prop="appointmentDate" label="就诊日期" width="120" />
        <el-table-column prop="symptomDesc" label="症状描述" min-width="200" />
        <el-table-column label="操作" width="120" fixed="right">
          <template slot-scope="scope">
            <el-button
              v-if="!scope.row.hasExam"
              type="primary"
              size="small"
              @click="handleOpenDialog(scope.row)"
            >
              开具检查
            </el-button>
            <el-tag v-else type="success" size="small">已开具</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 开具检查对话框 -->
    <el-dialog
      title="开具检查申请"
      :visible.sync="dialogVisible"
      width="50%"
      :close-on-click-modal="false"
    >
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="患者姓名">
          <el-input v-model="currentAppointment.patientName" disabled />
        </el-form-item>
        <el-form-item label="预约号">
          <el-input v-model="currentAppointment.appointmentNo" disabled />
        </el-form-item>
        <el-form-item label="检查项目" prop="examItemId">
          <el-select v-model="form.examItemId" placeholder="请选择检查项目" style="width: 100%">
            <el-option
              v-for="item in examItems"
              :key="item.itemId"
              :label="`${item.itemName} - ¥${item.price}`"
              :value="item.itemId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="临床诊断" prop="clinicalDiagnosis">
          <el-input v-model="form.clinicalDiagnosis" type="textarea" :rows="3" placeholder="请输入临床诊断" />
        </el-form-item>
        <el-form-item label="检查目的" prop="examPurpose">
          <el-input v-model="form.examPurpose" type="textarea" :rows="3" placeholder="请输入检查目的" />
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
import { getMyAppointments, createExamApplication } from '@/api/doctor'
import { getExamItemList } from '@/api/basic'

export default {
  name: 'DoctorExamination',
  data() {
    return {
      loading: false,
      appointmentList: [],
      dialogVisible: false,
      submitting: false,
      currentAppointment: {},
      examItems: [],
      form: {
        examItemId: null,
        clinicalDiagnosis: '',
        examPurpose: ''
      },
      rules: {
        examItemId: [{ required: true, message: '请选择检查项目', trigger: 'change' }],
        clinicalDiagnosis: [{ required: true, message: '请输入临床诊断', trigger: 'blur' }],
        examPurpose: [{ required: true, message: '请输入检查目的', trigger: 'blur' }]
      }
    }
  },
  mounted() {
    this.loadAppointments()
    this.loadExamItems()
  },
  methods: {
    async loadAppointments() {
      try {
        this.loading = true
        const res = await getMyAppointments()
        // 只显示已就诊的患者
        this.appointmentList = res.data.filter(item => item.status === 2)
      } catch (error) {
        console.error('加载预约列表失败：', error)
      } finally {
        this.loading = false
      }
    },
    async loadExamItems() {
      try {
        const res = await getExamItemList()
        this.examItems = res.data
      } catch (error) {
        console.error('加载检查项目失败：', error)
      }
    },
    handleOpenDialog(row) {
      this.currentAppointment = row
      this.dialogVisible = true
      this.resetForm()
    },
    resetForm() {
      this.form = {
        examItemId: null,
        clinicalDiagnosis: '',
        examPurpose: ''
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
            await createExamApplication({
              appointmentId: this.currentAppointment.appointmentId,
              patientId: this.currentAppointment.patientId,
              ...this.form
            })
            this.$message.success('检查申请提交成功')
            this.dialogVisible = false
            this.loadAppointments()
          } catch (error) {
            console.error('提交检查申请失败：', error)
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
.examination-page {
  padding: 20px;

  h3 {
    margin-bottom: 20px;
  }
}
</style>
