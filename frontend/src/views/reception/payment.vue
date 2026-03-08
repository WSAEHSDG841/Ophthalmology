<template>
  <div class="payment-container">
    <!-- 查询患者 -->
    <el-card class="search-card">
      <el-form :inline="true" class="search-form">
        <el-form-item label="患者">
          <el-select v-model="patientId" filterable placeholder="请选择患者" style="width: 300px">
            <el-option
              v-for="patient in patientList"
              :key="patient.patientId"
              :label="`${patient.realName} (${patient.phone})`"
              :value="patient.patientId"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">查询</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 待缴费项目 -->
    <el-card class="table-card">
      <div slot="header">
        <span>待缴费项目</span>
      </div>
      <el-table
        v-loading="loading"
        :data="paymentList"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column prop="relatedNo" label="单号" width="180" />
        <el-table-column prop="itemTypeName" label="费用类型" width="120">
          <template slot-scope="scope">
            <el-tag :type="getTypeColor(scope.row.itemType)" size="small">
              {{ scope.row.itemTypeName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="itemName" label="项目名称" min-width="150" />
        <el-table-column prop="itemDesc" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="amount" label="金额" width="120" align="right">
          <template slot-scope="scope">
            <span style="color: #E6A23C; font-weight: bold">¥{{ scope.row.amount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="primary"
              @click="handlePay(scope.row)"
            >
              收费
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="paymentList.length === 0" description="暂无待缴费项目" />
    </el-card>

    <!-- 收费对话框 -->
    <el-dialog
      title="收费结算"
      :visible.sync="dialogVisible"
      width="500px"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="单号">{{ currentItem.relatedNo }}</el-descriptions-item>
        <el-descriptions-item label="费用类型">{{ currentItem.itemTypeName }}</el-descriptions-item>
        <el-descriptions-item label="项目名称">{{ currentItem.itemName }}</el-descriptions-item>
        <el-descriptions-item label="应收金额">
          <span style="color: #E6A23C; font-weight: bold; font-size: 18px">¥{{ currentItem.amount }}</span>
        </el-descriptions-item>
      </el-descriptions>
      <el-form :model="paymentForm" label-width="100px" style="margin-top: 20px">
        <el-form-item label="支付方式">
          <el-select v-model="paymentForm.paymentMethod" placeholder="请选择" style="width: 100%">
            <el-option label="现金" :value="1" />
            <el-option label="支付宝" :value="2" />
            <el-option label="微信" :value="3" />
            <el-option label="银行卡" :value="4" />
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmPay">确认收费</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getPendingPaymentsByPatientId, createPaymentByReception } from '@/api/reception'
import { getPatientPage } from '@/api/patient'

export default {
  name: 'Payment',
  data() {
    return {
      loading: false,
      patientId: null,
      patientList: [],
      paymentList: [],
      dialogVisible: false,
      currentItem: {},
      paymentForm: {
        paymentMethod: 1
      }
    }
  },
  created() {
    this.loadPatients()
  },
  methods: {
    async loadPatients() {
      try {
        const res = await getPatientPage({ current: 1, size: 1000 })
        this.patientList = res.data.records
      } catch (error) {
        console.error('加载患者列表失败：', error)
      }
    },

    async handleSearch() {
      if (!this.patientId) {
        this.$message.warning('请选择患者')
        return
      }
      try {
        this.loading = true
        const res = await getPendingPaymentsByPatientId(this.patientId)
        this.paymentList = res.data || []
      } catch (error) {
        console.error('查询失败：', error)
        this.$message.error('查询失败')
      } finally {
        this.loading = false
      }
    },

    handlePay(row) {
      this.currentItem = row
      this.paymentForm = {
        paymentMethod: 1
      }
      this.dialogVisible = true
    },

    async handleConfirmPay() {
      try {
        await createPaymentByReception(
          this.patientId,
          this.currentItem.itemId,
          this.currentItem.itemType,
          this.paymentForm.paymentMethod
        )
        this.$message.success('收费成功')
        this.dialogVisible = false
        this.handleSearch()
      } catch (error) {
        console.error('收费失败：', error)
        this.$message.error('收费失败')
      }
    },

    getTypeColor(type) {
      const map = { 1: 'warning', 2: 'primary', 3: 'success' }
      return map[type] || 'info'
    }
  }
}
</script>

<style lang="scss" scoped>
.payment-container {
  padding: 20px;

  .search-card {
    margin-bottom: 20px;

    .search-form {
      .el-form-item {
        margin-bottom: 0;
      }
    }
  }
}
</style>
