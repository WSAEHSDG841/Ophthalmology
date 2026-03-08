<template>
  <div class="records-page">
    <h3>诊疗记录查询</h3>

    <el-tabs v-model="activeTab" type="card">
      <el-tab-pane label="病历记录" name="medical">
        <el-card>
          <el-table :data="medicalRecords" border stripe>
            <el-table-column prop="appointmentNo" label="预约号" width="180" />
            <el-table-column prop="deptName" label="科室" width="120" />
            <el-table-column prop="doctorName" label="医生" width="100" />
            <el-table-column prop="diagnosis" label="诊断结果" min-width="200" />
            <el-table-column prop="visitTime" label="就诊时间" width="160" />
            <el-table-column label="操作" width="100" fixed="right">
              <template slot-scope="scope">
                <el-button type="text" size="small" @click="viewMedicalDetail(scope.row)">查看详情</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="medicalRecords.length === 0" description="暂无病历记录" />
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="检查报告" name="exam">
        <el-card>
          <el-table :data="examReports" border stripe>
            <el-table-column prop="reportNo" label="报告编号" width="180" />
            <el-table-column prop="itemName" label="检查项目" width="150" />
            <el-table-column prop="conclusion" label="检查结论" min-width="200" />
            <el-table-column prop="examTime" label="检查时间" width="160" />
            <el-table-column label="操作" width="100" fixed="right">
              <template slot-scope="scope">
                <el-button type="text" size="small" @click="viewExamDetail(scope.row)">查看详情</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="examReports.length === 0" description="暂无检查报告" />
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="处方记录" name="prescription">
        <el-card>
          <el-table :data="prescriptions" border stripe>
            <el-table-column prop="prescriptionNo" label="处方编号" width="180" />
            <el-table-column prop="doctorName" label="医生" width="100" />
            <el-table-column prop="diagnosis" label="诊断" min-width="150" />
            <el-table-column prop="totalAmount" label="总金额" width="100">
              <template slot-scope="scope">
                ¥{{ scope.row.totalAmount }}
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="开方时间" width="160" />
            <el-table-column label="操作" width="100" fixed="right">
              <template slot-scope="scope">
                <el-button type="text" size="small" @click="viewPrescriptionDetail(scope.row)">查看详情</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="prescriptions.length === 0" description="暂无处方记录" />
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 病历详情对话框 -->
    <el-dialog title="病历详情" :visible.sync="medicalDialogVisible" width="60%">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="预约号">{{ currentMedical.appointmentNo }}</el-descriptions-item>
        <el-descriptions-item label="就诊时间">{{ currentMedical.visitTime }}</el-descriptions-item>
        <el-descriptions-item label="科室">{{ currentMedical.deptName }}</el-descriptions-item>
        <el-descriptions-item label="医生">{{ currentMedical.doctorName }}</el-descriptions-item>
        <el-descriptions-item label="主诉" :span="2">{{ currentMedical.chiefComplaint }}</el-descriptions-item>
        <el-descriptions-item label="现病史" :span="2">{{ currentMedical.presentIllness }}</el-descriptions-item>
        <el-descriptions-item label="诊断" :span="2">{{ currentMedical.diagnosis }}</el-descriptions-item>
        <el-descriptions-item label="治疗方案" :span="2">{{ currentMedical.treatmentPlan }}</el-descriptions-item>
        <el-descriptions-item label="医嘱" :span="2">{{ currentMedical.doctorAdvice }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 检查报告详情对话框 -->
    <el-dialog title="检查报告详情" :visible.sync="examDialogVisible" width="60%">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="报告编号">{{ currentExam.reportNo }}</el-descriptions-item>
        <el-descriptions-item label="检查时间">{{ currentExam.examTime }}</el-descriptions-item>
        <el-descriptions-item label="检查项目">{{ currentExam.itemName }}</el-descriptions-item>
        <el-descriptions-item label="项目费用">¥{{ currentExam.price }}</el-descriptions-item>
        <el-descriptions-item label="检查方法" :span="2">{{ currentExam.examMethod }}</el-descriptions-item>
        <el-descriptions-item label="检查所见" :span="2">{{ currentExam.examFindings }}</el-descriptions-item>
        <el-descriptions-item label="检查结论" :span="2">{{ currentExam.conclusion }}</el-descriptions-item>
        <el-descriptions-item label="建议" :span="2">{{ currentExam.suggestion || '无' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 处方详情对话框 -->
    <el-dialog title="处方详情" :visible.sync="prescriptionDialogVisible" width="70%">
      <el-descriptions :column="2" border class="mb-20">
        <el-descriptions-item label="处方编号">{{ currentPrescription.prescriptionNo }}</el-descriptions-item>
        <el-descriptions-item label="开方时间">{{ currentPrescription.createTime }}</el-descriptions-item>
        <el-descriptions-item label="医生">{{ currentPrescription.doctorName }}</el-descriptions-item>
        <el-descriptions-item label="诊断">{{ currentPrescription.diagnosis }}</el-descriptions-item>
      </el-descriptions>
      <div class="section-title">药品明细</div>
      <el-table :data="currentPrescription.details" border stripe>
        <el-table-column prop="medicineName" label="药品名称" width="150" />
        <el-table-column prop="spec" label="规格" width="120" />
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column prop="unitPrice" label="单价" width="100">
          <template slot-scope="scope">
            ¥{{ scope.row.unitPrice }}
          </template>
        </el-table-column>
        <el-table-column prop="totalPrice" label="小计" width="100">
          <template slot-scope="scope">
            ¥{{ scope.row.totalPrice }}
          </template>
        </el-table-column>
        <el-table-column prop="dosage" label="用法用量" min-width="200" />
      </el-table>
      <div class="total-amount">
        处方总金额：<span class="amount">¥{{ currentPrescription.totalAmount }}</span>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getMyMedicalRecords, getMyExamReports, getMyPrescriptions } from '@/api/patient'

export default {
  name: 'PatientRecords',
  data() {
    return {
      activeTab: 'medical',
      medicalRecords: [],
      examReports: [],
      prescriptions: [],
      medicalDialogVisible: false,
      examDialogVisible: false,
      prescriptionDialogVisible: false,
      currentMedical: {},
      currentExam: {},
      currentPrescription: {}
    }
  },
  created() {
    this.loadAllRecords()
  },
  methods: {
    async loadAllRecords() {
      try {
        const [medical, exam, prescription] = await Promise.all([
          getMyMedicalRecords(),
          getMyExamReports(),
          getMyPrescriptions()
        ])
        this.medicalRecords = medical.data
        this.examReports = exam.data
        this.prescriptions = prescription.data
      } catch (error) {
        console.error('加载记录失败：', error)
      }
    },
    viewMedicalDetail(row) {
      this.currentMedical = row
      this.medicalDialogVisible = true
    },
    viewExamDetail(row) {
      this.currentExam = row
      this.examDialogVisible = true
    },
    viewPrescriptionDetail(row) {
      this.currentPrescription = row
      this.prescriptionDialogVisible = true
    }
  }
}
</script>

<style lang="scss" scoped>
.records-page {
  padding: 20px;

  h3 {
    margin-bottom: 20px;
  }

  .mb-20 {
    margin-bottom: 20px;
  }

  .section-title {
    font-size: 14px;
    font-weight: bold;
    margin: 20px 0 10px;
  }

  .total-amount {
    text-align: right;
    margin-top: 20px;
    font-size: 16px;

    .amount {
      color: #F56C6C;
      font-size: 20px;
      font-weight: bold;
    }
  }
}
</style>
