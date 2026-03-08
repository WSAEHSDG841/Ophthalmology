<template>
  <div class="examinations-container">
    <!-- 操作按钮 -->
    <el-card class="action-card">
      <el-button type="primary" icon="el-icon-refresh" @click="loadExaminations">刷新</el-button>
      <el-select v-model="queryStatus" placeholder="申请状态" clearable style="width: 150px; margin-left: 10px" @change="loadExaminations">
        <el-option label="待检查" :value="1" />
        <el-option label="检查中" :value="2" />
      </el-select>
    </el-card>

    <!-- 检查申请列表 -->
    <el-card class="table-card">
      <div slot="header">
        <span>检查申请列表</span>
      </div>
      <el-table
        v-loading="loading"
        :data="examinationList"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column prop="applicationNo" label="申请单号" width="180" />
        <el-table-column prop="patientName" label="患者姓名" width="120" />
        <el-table-column prop="examItemName" label="检查项目" width="150" />
        <el-table-column prop="doctorName" label="申请医生" width="120" />
        <el-table-column prop="clinicalDiagnosis" label="临床诊断" min-width="150" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="160" />
        <el-table-column label="操作" width="200" fixed="right">
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="primary"
              @click="handleViewDetail(scope.row)"
            >
              查看详情
            </el-button>
            <el-button
              v-if="scope.row.status === 1"
              size="mini"
              type="success"
              @click="handleStartExam(scope.row)"
            >
              开始检查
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

    <!-- 申请详情对话框 -->
    <el-dialog
      title="检查申请详情"
      :visible.sync="detailDialogVisible"
      width="700px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="申请单号">{{ currentItem.applicationNo }}</el-descriptions-item>
        <el-descriptions-item label="患者姓名">{{ currentItem.patientName }}</el-descriptions-item>
        <el-descriptions-item label="检查项目">{{ currentItem.examItemName }}</el-descriptions-item>
        <el-descriptions-item label="项目费用">¥{{ currentItem.examFee }}</el-descriptions-item>
        <el-descriptions-item label="申请医生">{{ currentItem.doctorName }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ currentItem.createTime }}</el-descriptions-item>
        <el-descriptions-item label="临床诊断" :span="2">{{ currentItem.clinicalDiagnosis }}</el-descriptions-item>
        <el-descriptions-item label="检查目的" :span="2">{{ currentItem.examPurpose }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentItem.status)" size="small">
            {{ getStatusText(currentItem.status) }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 检查报告对话框 -->
    <el-dialog
      title="录入检查报告"
      :visible.sync="reportDialogVisible"
      width="800px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="reportForm"
        :model="reportForm"
        :rules="reportRules"
        label-width="100px"
      >
        <el-form-item label="申请单号">
          <el-input v-model="currentItem.applicationNo" disabled />
        </el-form-item>
        <el-form-item label="患者姓名">
          <el-input v-model="currentItem.patientName" disabled />
        </el-form-item>
        <el-form-item label="检查项目">
          <el-input v-model="currentItem.examItemName" disabled />
        </el-form-item>
        <el-form-item label="临床诊断">
          <el-input v-model="currentItem.clinicalDiagnosis" type="textarea" :rows="2" disabled />
        </el-form-item>
        <el-form-item label="检查方法" prop="examMethod">
          <el-input
            v-model="reportForm.examMethod"
            placeholder="如：裂隙灯显微镜检查、眼底镜检查等"
          />
        </el-form-item>
        <el-form-item label="检查所见" prop="examFindings">
          <el-input
            v-model="reportForm.examFindings"
            type="textarea"
            :rows="6"
            placeholder="请详细描述检查过程中的观察结果和数据，如：眼压、视力、眼底情况等"
          />
        </el-form-item>
        <el-form-item label="检查结论" prop="conclusion">
          <el-input
            v-model="reportForm.conclusion"
            type="textarea"
            :rows="3"
            placeholder="请根据检查所见给出专业结论"
          />
        </el-form-item>
        <el-form-item label="建议">
          <el-input
            v-model="reportForm.suggestion"
            type="textarea"
            :rows="2"
            placeholder="给出进一步检查或治疗建议（选填）"
          />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="reportDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveReport">保存草稿</el-button>
        <el-button type="success" @click="handleSubmitReport">提交报告</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getPendingExaminations, getApplicationDetail, createExamReport, submitExamReport } from '@/api/technician'

export default {
  name: 'Examinations',
  data() {
    return {
      loading: false,
      queryStatus: null,
      examinationList: [],
      pagination: {
        current: 1,
        size: 10,
        total: 0
      },
      detailDialogVisible: false,
      reportDialogVisible: false,
      currentItem: {},
      reportForm: {
        applicationId: null,
        examMethod: '',
        examFindings: '',
        conclusion: '',
        suggestion: ''
      },
      reportRules: {
        examMethod: [{ required: true, message: '请输入检查方法', trigger: 'blur' }],
        examFindings: [{ required: true, message: '请输入检查所见', trigger: 'blur' }],
        conclusion: [{ required: true, message: '请输入检查结论', trigger: 'blur' }]
      },
      currentReportId: null
    }
  },
  created() {
    this.loadExaminations()
  },
  methods: {
    async loadExaminations() {
      try {
        this.loading = true
        const params = {
          current: this.pagination.current,
          size: this.pagination.size
        }
        if (this.queryStatus !== null) {
          params.status = this.queryStatus
        }
        const res = await getPendingExaminations(params)
        this.examinationList = res.data.records || []
        this.pagination.total = res.data.total || 0
      } catch (error) {
        console.error('加载检查申请列表失败：', error)
        this.$message.error('加载检查申请列表失败')
      } finally {
        this.loading = false
      }
    },

    async handleViewDetail(row) {
      try {
        const res = await getApplicationDetail(row.applicationId)
        this.currentItem = res.data
        this.detailDialogVisible = true
      } catch (error) {
        console.error('查询申请详情失败：', error)
        this.$message.error('查询申请详情失败')
      }
    },

    handleStartExam(row) {
      this.currentItem = row
      this.reportForm = {
        applicationId: row.applicationId,
        examFindings: '',
        conclusion: ''
      }
      this.currentReportId = null
      this.reportDialogVisible = true
      this.$nextTick(() => {
        this.$refs.reportForm.clearValidate()
      })
    },

    handleSaveReport() {
      this.$refs.reportForm.validate(async (valid) => {
        if (valid) {
          try {
            const res = await createExamReport(this.reportForm)
            this.currentReportId = res.data.reportId
            this.$message.success('报告保存成功')
            this.reportDialogVisible = false
            this.loadExaminations()
          } catch (error) {
            console.error('保存报告失败：', error)
            this.$message.error('保存报告失败')
          }
        }
      })
    },

    handleSubmitReport() {
      this.$refs.reportForm.validate(async (valid) => {
        if (valid) {
          try {
            // 如果还没有保存过，先创建报告
            if (!this.currentReportId) {
              const res = await createExamReport(this.reportForm)
              this.currentReportId = res.data.reportId
            }

            // 提交报告
            await submitExamReport(this.currentReportId)
            this.$message.success('报告提交成功')
            this.reportDialogVisible = false
            this.loadExaminations()
          } catch (error) {
            console.error('提交报告失败：', error)
            this.$message.error('提交报告失败')
          }
        }
      })
    },

    handleSizeChange(size) {
      this.pagination.size = size
      this.loadExaminations()
    },

    handleCurrentChange(current) {
      this.pagination.current = current
      this.loadExaminations()
    },

    getStatusType(status) {
      const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
      return map[status] || 'info'
    },

    getStatusText(status) {
      const map = { 0: '待缴费', 1: '待检查', 2: '检查中', 3: '已完成' }
      return map[status] || '未知'
    }
  }
}
</script>

<style lang="scss" scoped>
.examinations-container {
  padding: 20px;

  .action-card {
    margin-bottom: 20px;
  }
}
</style>
