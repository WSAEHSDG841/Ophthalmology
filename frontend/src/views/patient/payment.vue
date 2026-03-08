<template>
  <div class="payment-page">
    <h3>在线缴费</h3>

    <el-tabs v-model="activeTab" type="card">
      <!-- 待缴费项目 -->
      <el-tab-pane label="待缴费项目" name="pending">
        <el-card>
          <el-table :data="pendingPayments" border stripe>
            <el-table-column prop="itemTypeName" label="类型" width="100" />
            <el-table-column prop="itemName" label="项目名称" width="200" />
            <el-table-column prop="itemDesc" label="描述" min-width="200" />
            <el-table-column prop="relatedNo" label="单号" width="180" />
            <el-table-column prop="amount" label="金额" width="100">
              <template slot-scope="scope">
                <span style="color: #F56C6C; font-weight: bold">¥{{ scope.row.amount }}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150">
              <template slot-scope="scope">
                <el-button type="primary" size="small" @click="handlePay(scope.row)">
                  立即缴费
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="pendingPayments.length === 0" description="暂无待缴费项目" />
        </el-card>
      </el-tab-pane>

      <!-- 缴费历史 -->
      <el-tab-pane label="缴费历史" name="history">
        <el-card>
          <el-table :data="paymentHistory" border stripe>
            <el-table-column prop="paymentNo" label="缴费单号" width="180" />
            <el-table-column prop="paymentTypeName" label="类型" width="100" />
            <el-table-column prop="relatedNo" label="关联单号" width="180" />
            <el-table-column prop="amount" label="金额" width="100">
              <template slot-scope="scope">
                ¥{{ scope.row.amount }}
              </template>
            </el-table-column>
            <el-table-column prop="paymentMethodName" label="支付方式" width="100" />
            <el-table-column prop="paymentStatus" label="状态" width="100">
              <template slot-scope="scope">
                <el-tag :type="scope.row.paymentStatus === 1 ? 'success' : 'danger'">
                  {{ scope.row.paymentStatus === 1 ? '已支付' : '已退款' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="paymentTime" label="缴费时间" width="160" />
          </el-table>
          <el-empty v-if="paymentHistory.length === 0" description="暂无缴费记录" />
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 支付对话框 -->
    <el-dialog title="选择支付方式" :visible.sync="payDialogVisible" width="500px">
      <div v-if="currentPayment">
        <el-descriptions :column="1" border class="mb-20">
          <el-descriptions-item label="项目名称">{{ currentPayment.itemName }}</el-descriptions-item>
          <el-descriptions-item label="金额">
            <span style="color: #F56C6C; font-size: 18px; font-weight: bold">
              ¥{{ currentPayment.amount }}
            </span>
          </el-descriptions-item>
        </el-descriptions>

        <el-form label-width="100px">
          <el-form-item label="支付方式">
            <el-radio-group v-model="paymentMethod">
              <el-radio :label="1" border>现金</el-radio>
              <el-radio :label="2" border>支付宝</el-radio>
              <el-radio :label="3" border>微信</el-radio>
              <el-radio :label="4" border>银行卡</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>
      </div>
      <span slot="footer">
        <el-button @click="payDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="payLoading" @click="confirmPay">
          确认支付
        </el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { getPendingPayments, getPaymentHistory, createPayment } from '@/api/patient'

export default {
  name: 'PatientPayment',
  data() {
    return {
      activeTab: 'pending',
      pendingPayments: [],
      paymentHistory: [],
      payDialogVisible: false,
      currentPayment: null,
      paymentMethod: 3,
      payLoading: false
    }
  },
  created() {
    this.loadData()
  },
  methods: {
    async loadData() {
      await this.loadPendingPayments()
      await this.loadPaymentHistory()
    },
    async loadPendingPayments() {
      try {
        const res = await getPendingPayments()
        this.pendingPayments = res.data
      } catch (error) {
        console.error('加载待缴费项目失败：', error)
      }
    },
    async loadPaymentHistory() {
      try {
        const res = await getPaymentHistory()
        this.paymentHistory = res.data
      } catch (error) {
        console.error('加载缴费历史失败：', error)
      }
    },
    handlePay(row) {
      this.currentPayment = row
      this.paymentMethod = 3
      this.payDialogVisible = true
    },
    async confirmPay() {
      try {
        this.payLoading = true
        await createPayment({
          itemId: this.currentPayment.itemId,
          itemType: this.currentPayment.itemType,
          paymentMethod: this.paymentMethod
        })
        this.$message.success('支付成功')
        this.payDialogVisible = false
        this.loadData()
      } catch (error) {
        console.error('支付失败：', error)
      } finally {
        this.payLoading = false
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.payment-page {
  padding: 20px;

  h3 {
    margin-bottom: 20px;
  }
}
</style>
