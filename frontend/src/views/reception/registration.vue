<template>
  <div class="registration-container">
    <!-- 操作按钮 -->
    <el-card class="action-card">
      <el-button type="primary" icon="el-icon-plus" @click="handleNewRegistration">现场挂号</el-button>
      <el-button icon="el-icon-refresh" @click="loadAppointments">刷新</el-button>
    </el-card>

    <!-- 预约列表 -->
    <el-card class="table-card">
      <el-table
        v-loading="loading"
        :data="appointmentList"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column prop="appointmentNo" label="预约号" width="180" />
        <el-table-column prop="patientName" label="患者姓名" width="120" />
        <el-table-column prop="appointmentDate" label="预约日期" width="120" />
        <el-table-column prop="appointmentTime" label="预约时段" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template slot-scope="scope">
            <el-button
              v-if="scope.row.status === 1"
              size="mini"
              type="success"
              @click="handleConfirm(scope.row)"
            >
              确认就诊
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="pagination.current"
        :page-sizes="[10, 20, 50]"
        :page-size="pagination.size"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next"
        style="margin-top: 20px; text-align: right"
      />
    </el-card>

    <!-- 挂号对话框 -->
    <el-dialog
      title="现场挂号"
      :visible.sync="dialogVisible"
      width="600px"
    >
      <el-form
        ref="form"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="患者" prop="patientId">
          <el-input-group>
            <el-select v-model="form.patientId" filterable placeholder="请选择患者" style="width: calc(100% - 100px)">
              <el-option
                v-for="patient in patientList"
                :key="patient.patientId"
                :label="`${patient.realName} (${patient.phone})`"
                :value="patient.patientId"
              />
            </el-select>
            <el-button type="primary" @click="handleAddPatient">新增患者</el-button>
          </el-input-group>
        </el-form-item>
        <el-form-item label="科室" prop="deptId">
          <el-select v-model="form.deptId" placeholder="请选择科室" style="width: 100%" @change="handleDeptChange">
            <el-option
              v-for="dept in deptList"
              :key="dept.deptId"
              :label="dept.deptName"
              :value="dept.deptId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="医生" prop="doctorId">
          <el-select v-model="form.doctorId" filterable placeholder="请选择医生" style="width: 100%">
            <el-option
              v-for="doctor in doctorList"
              :key="doctor.doctorId"
              :label="`${doctor.realName} - ${doctor.title}`"
              :value="doctor.doctorId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="预约日期" prop="appointmentDate">
          <el-date-picker
            v-model="form.appointmentDate"
            type="date"
            placeholder="选择日期"
            value-format="yyyy-MM-dd"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="预约时段" prop="appointmentTime">
          <el-select v-model="form.appointmentTime" placeholder="请选择" style="width: 100%">
            <el-option label="上午 08:00-09:00" value="08:00-09:00" />
            <el-option label="上午 09:00-10:00" value="09:00-10:00" />
            <el-option label="上午 10:00-11:00" value="10:00-11:00" />
            <el-option label="下午 14:00-15:00" value="14:00-15:00" />
            <el-option label="下午 15:00-16:00" value="15:00-16:00" />
            <el-option label="下午 16:00-17:00" value="16:00-17:00" />
          </el-select>
        </el-form-item>
        <el-form-item label="症状描述">
          <el-input v-model="form.symptomDesc" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>

    <!-- 新增患者对话框 -->
    <el-dialog
      title="新增患者"
      :visible.sync="patientDialogVisible"
      width="500px"
    >
      <el-form
        ref="patientForm"
        :model="patientForm"
        :rules="patientRules"
        label-width="100px"
      >
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="patientForm.realName" placeholder="请输入患者姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="patientForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="身份证号" prop="idCard">
          <el-input v-model="patientForm.idCard" placeholder="请输入身份证号" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="patientForm.gender">
            <el-radio :label="1">男</el-radio>
            <el-radio :label="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="patientForm.username" placeholder="用于登录系统" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="patientForm.password" type="password" placeholder="初始密码" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="patientDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSavePatient">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getAppointments, createRegistration, updateAppointmentStatus, registerPatient } from '@/api/reception'
import { getPatientPage } from '@/api/patient'
import { getDepartmentList } from '@/api/department'
import { getDoctorList } from '@/api/doctor'

export default {
  name: 'Registration',
  data() {
    return {
      loading: false,
      dialogVisible: false,
      patientDialogVisible: false,
      appointmentList: [],
      patientList: [],
      deptList: [],
      doctorList: [],
      pagination: {
        current: 1,
        size: 10,
        total: 0
      },
      form: {
        patientId: null,
        doctorId: null,
        deptId: null,
        appointmentDate: '',
        appointmentTime: '',
        symptomDesc: '',
        appointmentType: 2 // 2-现场挂号
      },
      rules: {
        patientId: [{ required: true, message: '请选择患者', trigger: 'change' }],
        doctorId: [{ required: true, message: '请选择医生', trigger: 'change' }],
        deptId: [{ required: true, message: '请选择科室', trigger: 'change' }],
        appointmentDate: [{ required: true, message: '请选择预约日期', trigger: 'change' }],
        appointmentTime: [{ required: true, message: '请选择预约时段', trigger: 'change' }]
      },
      patientForm: {
        realName: '',
        phone: '',
        idCard: '',
        gender: 1,
        username: '',
        password: ''
      },
      patientRules: {
        realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
        phone: [
          { required: true, message: '请输入手机号', trigger: 'blur' },
          { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
        ],
        gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.loadAppointments()
    this.loadPatients()
    this.loadDepartments()
  },
  methods: {
    async loadAppointments() {
      try {
        this.loading = true
        const params = {
          current: this.pagination.current,
          size: this.pagination.size
        }
        const res = await getAppointments(params)
        this.appointmentList = res.data.records
        this.pagination.total = res.data.total
      } catch (error) {
        console.error('加载预约列表失败：', error)
      } finally {
        this.loading = false
      }
    },

    async loadPatients() {
      try {
        const res = await getPatientPage({ current: 1, size: 1000 })
        this.patientList = res.data.records
      } catch (error) {
        console.error('加载患者列表失败：', error)
      }
    },

    async loadDepartments() {
      try {
        const res = await getDepartmentList()
        this.deptList = res.data
      } catch (error) {
        console.error('加载科室列表失败：', error)
      }
    },

    async loadDoctors(deptId) {
      try {
        const res = await getDoctorList(deptId)
        this.doctorList = res.data
      } catch (error) {
        console.error('加载医生列表失败：', error)
      }
    },

    handleDeptChange(deptId) {
      this.form.doctorId = null
      if (deptId) {
        this.loadDoctors(deptId)
      }
    },

    handleAddPatient() {
      this.patientForm = {
        realName: '',
        phone: '',
        idCard: '',
        gender: 1,
        username: '',
        password: ''
      }
      this.patientDialogVisible = true
      this.$nextTick(() => {
        this.$refs.patientForm.clearValidate()
      })
    },

    handleSavePatient() {
      this.$refs.patientForm.validate(async (valid) => {
        if (valid) {
          try {
            await registerPatient(this.patientForm)
            this.$message.success('患者添加成功')
            this.patientDialogVisible = false
            await this.loadPatients()
          } catch (error) {
            console.error('添加患者失败：', error)
            this.$message.error(error.response?.data?.message || '添加患者失败')
          }
        }
      })
    },

    handleNewRegistration() {
      this.form = {
        patientId: null,
        doctorId: null,
        deptId: null,
        appointmentDate: '',
        appointmentTime: '',
        symptomDesc: '',
        appointmentType: 2
      }
      this.doctorList = []
      this.dialogVisible = true
      this.$nextTick(() => {
        this.$refs.form.clearValidate()
      })
    },

    handleSubmit() {
      this.$refs.form.validate(async (valid) => {
        if (valid) {
          try {
            await createRegistration(this.form)
            this.$message.success('挂号成功')
            this.dialogVisible = false
            this.loadAppointments()
          } catch (error) {
            console.error('挂号失败：', error)
          }
        }
      })
    },

    handleConfirm(row) {
      this.$confirm('确认患者已到诊？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await updateAppointmentStatus(row.appointmentId, 2)
          this.$message.success('确认成功')
          this.loadAppointments()
        } catch (error) {
          console.error('确认失败：', error)
        }
      }).catch(() => {})
    },

    handleSizeChange(size) {
      this.pagination.size = size
      this.loadAppointments()
    },

    handleCurrentChange(current) {
      this.pagination.current = current
      this.loadAppointments()
    },

    getStatusType(status) {
      const map = { 1: 'warning', 2: 'success', 3: 'info', 4: 'danger' }
      return map[status] || 'info'
    },

    getStatusText(status) {
      const map = { 1: '待就诊', 2: '已就诊', 3: '已取消', 4: '已过期' }
      return map[status] || '未知'
    }
  }
}
</script>

<style lang="scss" scoped>
.registration-container {
  padding: 20px;

  .action-card {
    margin-bottom: 20px;
  }
}
</style>
