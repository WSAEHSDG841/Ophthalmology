<template>
  <div class="prescription-page">
    <h3>开具处方</h3>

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
              v-if="!scope.row.hasPrescription"
              type="primary"
              size="small"
              @click="handleOpenDialog(scope.row)"
            >
              开具处方
            </el-button>
            <el-tag v-else type="success" size="small">已开具</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 开具处方对话框 -->
    <el-dialog
      title="开具处方"
      :visible.sync="dialogVisible"
      width="80%"
      :close-on-click-modal="false"
    >
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="患者姓名">
          <el-input v-model="currentAppointment.patientName" disabled />
        </el-form-item>
        <el-form-item label="预约号">
          <el-input v-model="currentAppointment.appointmentNo" disabled />
        </el-form-item>
        <el-form-item label="诊断" prop="diagnosis">
          <el-input v-model="form.diagnosis" type="textarea" :rows="2" placeholder="请输入诊断结果" />
        </el-form-item>
        <el-form-item label="处方明细" required>
          <el-button type="primary" size="small" icon="el-icon-plus" @click="handleAddMedicine">
            添加药品
          </el-button>
          <el-table :data="form.details" border stripe class="mt-10">
            <el-table-column label="药品名称" min-width="150">
              <template slot-scope="scope">
                <el-select v-model="scope.row.medicineId" filterable placeholder="请选择药品" style="width: 100%" @change="handleMedicineChange(scope.$index)">
                  <el-option v-for="medicine in medicines" :key="medicine.medicineId" :label="medicine.medicineName" :value="medicine.medicineId" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="规格" width="120">
              <template slot-scope="scope">
                {{ getMedicineSpec(scope.row.medicineId) }}
              </template>
            </el-table-column>
            <el-table-column label="单价" width="100">
              <template slot-scope="scope">
                ¥{{ getMedicinePrice(scope.row.medicineId) }}
              </template>
            </el-table-column>
            <el-table-column label="库存" width="100">
              <template slot-scope="scope">
                <span :style="{ color: getMedicineStock(scope.row.medicineId) > 0 ? '#67C23A' : '#F56C6C' }">
                  {{ getMedicineStock(scope.row.medicineId) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="数量" width="120">
              <template slot-scope="scope">
                <el-input-number v-model="scope.row.quantity" :min="1" :max="getMedicineStock(scope.row.medicineId)" size="small" @change="calculateSubtotal" />
              </template>
            </el-table-column>
            <el-table-column label="小计" width="100">
              <template slot-scope="scope">
                ¥{{ calculateRowSubtotal(scope.row) }}
              </template>
            </el-table-column>
            <el-table-column label="用法用量" min-width="200">
              <template slot-scope="scope">
                <el-input v-model="scope.row.dosage" placeholder="如：每日3次，每次1片" size="small" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80" fixed="right">
              <template slot-scope="scope">
                <el-button type="danger" size="mini" icon="el-icon-delete" @click="handleDeleteMedicine(scope.$index)" />
              </template>
            </el-table-column>
          </el-table>
          <div v-if="form.details.length === 0" class="empty-tip">
            暂无药品，请点击"添加药品"按钮
          </div>
        </el-form-item>
        <el-form-item label="处方总金额">
          <span style="color: #F56C6C; font-size: 18px; font-weight: bold">
            ¥{{ totalAmount }}
          </span>
        </el-form-item>
        <el-form-item label="用药注意事项">
          <el-input v-model="form.notes" type="textarea" :rows="3" placeholder="请输入用药注意事项（选填）" />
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
import { getMyAppointments, createPrescription } from '@/api/doctor'
import { getMedicineList } from '@/api/basic'

export default {
  name: 'DoctorPrescription',
  data() {
    return {
      loading: false,
      appointmentList: [],
      dialogVisible: false,
      submitting: false,
      currentAppointment: {},
      medicines: [],
      form: {
        diagnosis: '',
        notes: '',
        details: []
      },
      rules: {
        diagnosis: [{ required: true, message: '请输入诊断结果', trigger: 'blur' }]
      }
    }
  },
  computed: {
    totalAmount() {
      return this.form.details.reduce((sum, item) => {
        return sum + parseFloat(this.calculateRowSubtotal(item))
      }, 0).toFixed(2)
    }
  },
  mounted() {
    this.loadAppointments()
    this.loadMedicines()
  },
  methods: {
    async loadAppointments() {
      try {
        this.loading = true
        const res = await getMyAppointments()
        this.appointmentList = res.data.filter(item => item.status === 2)
      } catch (error) {
        console.error('加载预约列表失败：', error)
      } finally {
        this.loading = false
      }
    },
    async loadMedicines() {
      try {
        const res = await getMedicineList()
        this.medicines = res.data
      } catch (error) {
        console.error('加载药品列表失败：', error)
      }
    },
    handleOpenDialog(row) {
      this.currentAppointment = row
      this.dialogVisible = true
      this.resetForm()
    },
    resetForm() {
      this.form = {
        diagnosis: '',
        notes: '',
        details: []
      }
      this.$nextTick(() => {
        this.$refs.form && this.$refs.form.clearValidate()
      })
    },
    handleAddMedicine() {
      this.form.details.push({
        medicineId: null,
        quantity: 1,
        dosage: ''
      })
    },
    handleDeleteMedicine(index) {
      this.form.details.splice(index, 1)
    },
    handleMedicineChange(index) {
      const detail = this.form.details[index]
      const medicine = this.medicines.find(m => m.medicineId === detail.medicineId)
      if (medicine && medicine.stock < detail.quantity) {
        detail.quantity = medicine.stock
        this.$message.warning(`库存不足，已自动调整数量为${medicine.stock}`)
      }
    },
    calculateSubtotal() {
      this.$forceUpdate()
    },
    calculateRowSubtotal(row) {
      if (!row.medicineId || !row.quantity) return 0
      const medicine = this.medicines.find(m => m.medicineId === row.medicineId)
      if (!medicine) return 0
      return (medicine.price * row.quantity).toFixed(2)
    },
    getMedicineSpec(medicineId) {
      const medicine = this.medicines.find(m => m.medicineId === medicineId)
      return medicine ? medicine.spec : '-'
    },
    getMedicinePrice(medicineId) {
      const medicine = this.medicines.find(m => m.medicineId === medicineId)
      return medicine ? medicine.price : 0
    },
    getMedicineStock(medicineId) {
      const medicine = this.medicines.find(m => m.medicineId === medicineId)
      return medicine ? medicine.stock : 0
    },
    handleSubmit() {
      this.$refs.form.validate(async valid => {
        if (!valid) return

        if (this.form.details.length === 0) {
          this.$message.warning('请至少添加一个药品')
          return
        }

        for (const detail of this.form.details) {
          if (!detail.medicineId) {
            this.$message.warning('请选择药品')
            return
          }
          if (!detail.quantity || detail.quantity <= 0) {
            this.$message.warning('请输入正确的药品数量')
            return
          }
          if (!detail.dosage) {
            this.$message.warning('请输入用法用量')
            return
          }
          const medicine = this.medicines.find(m => m.medicineId === detail.medicineId)
          if (medicine && medicine.stock < detail.quantity) {
            this.$message.error(`${medicine.medicineName} 库存不足`)
            return
          }
        }

        try {
          this.submitting = true
          await createPrescription({
            appointmentId: this.currentAppointment.appointmentId,
            patientId: this.currentAppointment.patientId,
            ...this.form
          })
          this.$message.success('处方提交成功')
          this.dialogVisible = false
          this.loadAppointments()
        } catch (error) {
          console.error('提交处方失败：', error)
        } finally {
          this.submitting = false
        }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.prescription-page {
  padding: 20px;

  h3 {
    margin-bottom: 20px;
  }

  .mt-10 {
    margin-top: 10px;
  }

  .empty-tip {
    text-align: center;
    padding: 20px;
    color: #909399;
    background-color: #f5f7fa;
    border: 1px dashed #dcdfe6;
    border-radius: 4px;
    margin-top: 10px;
  }
}
</style>
