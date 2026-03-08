<template>
  <div class="medicine-container">
    <!-- 操作按钮 -->
    <el-card class="action-card">
      <el-button type="primary" icon="el-icon-refresh" @click="loadPrescriptions">刷新</el-button>
    </el-card>

    <!-- 待取药处方列表 -->
    <el-card class="table-card">
      <div slot="header">
        <span>待取药处方列表</span>
      </div>
      <el-table
        v-loading="loading"
        :data="prescriptionList"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column prop="prescriptionNo" label="处方号" width="180" />
        <el-table-column prop="patientName" label="患者姓名" width="120" />
        <el-table-column prop="doctorName" label="医生" width="100" />
        <el-table-column prop="diagnosis" label="诊断" min-width="150" show-overflow-tooltip />
        <el-table-column label="药品数量" width="100" align="center">
          <template slot-scope="scope">
            <el-tag type="info" size="small">{{ scope.row.details ? scope.row.details.length : 0 }} 种</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="总金额" width="120" align="right">
          <template slot-scope="scope">
            <span style="color: #67C23A; font-weight: bold">¥{{ scope.row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="开方时间" width="160" />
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
              @click="handleDispense(scope.row)"
            >
              发药
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="prescriptionList.length === 0" description="暂无待取药处方" />
    </el-card>

    <!-- 处方详情对话框 -->
    <el-dialog
      title="处方详情"
      :visible.sync="detailDialogVisible"
      width="800px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="处方号">{{ currentItem.prescriptionNo }}</el-descriptions-item>
        <el-descriptions-item label="患者姓名">{{ currentItem.patientName }}</el-descriptions-item>
        <el-descriptions-item label="医生">{{ currentItem.doctorName }}</el-descriptions-item>
        <el-descriptions-item label="开方时间">{{ currentItem.createTime }}</el-descriptions-item>
        <el-descriptions-item label="诊断" :span="2">{{ currentItem.diagnosis }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentItem.status)" size="small">
            {{ getStatusText(currentItem.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="总金额">
          <span style="color: #67C23A; font-weight: bold">¥{{ currentItem.totalAmount }}</span>
        </el-descriptions-item>
      </el-descriptions>

      <div style="margin-top: 20px">
        <h4>药品明细</h4>
        <el-table
          :data="currentItem.details"
          border
          stripe
          style="width: 100%"
        >
          <el-table-column prop="medicineName" label="药品名称" min-width="150" />
          <el-table-column prop="medicineSpec" label="规格" width="120" />
          <el-table-column prop="quantity" label="数量" width="80" align="center" />
          <el-table-column prop="unitPrice" label="单价" width="100" align="right">
            <template slot-scope="scope">
              ¥{{ scope.row.unitPrice }}
            </template>
          </el-table-column>
          <el-table-column prop="subtotal" label="小计" width="100" align="right">
            <template slot-scope="scope">
              ¥{{ scope.row.subtotal }}
            </template>
          </el-table-column>
          <el-table-column prop="dosage" label="用法用量" min-width="200" />
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getPendingDispensePrescriptions, dispensePrescription } from '@/api/reception'

export default {
  name: 'Medicine',
  data() {
    return {
      loading: false,
      prescriptionList: [],
      detailDialogVisible: false,
      currentItem: {}
    }
  },
  created() {
    this.loadPrescriptions()
  },
  methods: {
    async loadPrescriptions() {
      try {
        this.loading = true
        const res = await getPendingDispensePrescriptions()
        this.prescriptionList = res.data || []
      } catch (error) {
        console.error('加载处方列表失败：', error)
        this.$message.error('加载处方列表失败')
      } finally {
        this.loading = false
      }
    },

    handleViewDetail(row) {
      this.currentItem = row
      this.detailDialogVisible = true
    },

    handleDispense(row) {
      this.$confirm('确认已发药？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await dispensePrescription(row.prescriptionId)
          this.$message.success('发药成功')
          this.loadPrescriptions()
        } catch (error) {
          console.error('发药失败：', error)
          this.$message.error('发药失败')
        }
      }).catch(() => {})
    },

    getStatusType(status) {
      const map = { 0: 'warning', 1: 'primary', 2: 'success' }
      return map[status] || 'info'
    },

    getStatusText(status) {
      const map = { 0: '待缴费', 1: '待取药', 2: '已取药' }
      return map[status] || '未知'
    }
  }
}
</script>

<style lang="scss" scoped>
.medicine-container {
  padding: 20px;

  .action-card {
    margin-bottom: 20px;
  }
}
</style>
