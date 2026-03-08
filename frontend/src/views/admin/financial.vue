<template>
  <div class="financial-container">
    <!-- 日期选择器 -->
    <el-card class="date-card">
      <el-form :inline="true" class="date-form">
        <el-form-item label="统计类型">
          <el-radio-group v-model="statisticsType" @change="handleTypeChange">
            <el-radio-button label="month">月度统计</el-radio-button>
            <el-radio-button label="year">年度统计</el-radio-button>
            <el-radio-button label="custom">自定义</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="statisticsType === 'custom'" label="日期范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="yyyy-MM-dd"
            @change="loadStatistics"
          />
        </el-form-item>
        <el-form-item v-else-if="statisticsType === 'month'" label="选择月份">
          <el-date-picker
            v-model="selectedMonth"
            type="month"
            placeholder="选择月份"
            value-format="yyyy-MM"
            @change="handleMonthChange"
          />
        </el-form-item>
        <el-form-item v-else label="选择年份">
          <el-date-picker
            v-model="selectedYear"
            type="year"
            placeholder="选择年份"
            value-format="yyyy"
            @change="handleYearChange"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-refresh" @click="loadStatistics">刷新</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="statistics-cards">
      <el-col :span="6">
        <el-card class="stat-card income-card">
          <div class="stat-icon">
            <i class="el-icon-wallet"></i>
          </div>
          <div class="stat-content">
            <div class="stat-label">总收入</div>
            <div class="stat-value">¥{{ formatMoney(statistics.totalIncome) }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card expense-card">
          <div class="stat-icon">
            <i class="el-icon-shopping-cart-2"></i>
          </div>
          <div class="stat-content">
            <div class="stat-label">总支出</div>
            <div class="stat-value">¥{{ formatMoney(statistics.totalExpense) }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card profit-card">
          <div class="stat-icon">
            <i class="el-icon-coin"></i>
          </div>
          <div class="stat-content">
            <div class="stat-label">净收益</div>
            <div class="stat-value" :class="{ negative: statistics.netProfit < 0 }">
              ¥{{ formatMoney(statistics.netProfit) }}
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card rate-card">
          <div class="stat-icon">
            <i class="el-icon-data-line"></i>
          </div>
          <div class="stat-content">
            <div class="stat-label">利润率</div>
            <div class="stat-value">{{ profitRate }}%</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 收入明细 -->
    <el-row :gutter="20" class="detail-cards">
      <el-col :span="8">
        <el-card class="detail-card">
          <div slot="header" class="card-header">
            <span>收入明细</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">挂号费收入</span>
            <span class="detail-value income-text">¥{{ formatMoney(statistics.registrationIncome) }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">检查费收入</span>
            <span class="detail-value income-text">¥{{ formatMoney(statistics.examinationIncome) }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">药费收入</span>
            <span class="detail-value income-text">¥{{ formatMoney(statistics.medicineIncome) }}</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="detail-card">
          <div slot="header" class="card-header">
            <span>支出明细</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">药品采购支出</span>
            <span class="detail-value expense-text">¥{{ formatMoney(statistics.medicinePurchaseExpense) }}</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="detail-card">
          <div slot="header" class="card-header">
            <span>收支对比</span>
          </div>
          <div id="pieChart" style="width: 100%; height: 250px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 趋势图表 -->
    <el-row :gutter="20" class="chart-cards">
      <el-col :span="24">
        <el-card class="chart-card">
          <div slot="header" class="card-header">
            <span>收支趋势</span>
          </div>
          <div id="trendChart" style="width: 100%; height: 400px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { getFinancialStatistics } from '@/api/admin'
import * as echarts from 'echarts'

export default {
  name: 'Financial',
  data() {
    return {
      loading: false,
      statisticsType: 'month',
      dateRange: [],
      selectedMonth: '',
      selectedYear: '',
      statistics: {
        totalIncome: 0,
        totalExpense: 0,
        netProfit: 0,
        registrationIncome: 0,
        examinationIncome: 0,
        medicineIncome: 0,
        medicinePurchaseExpense: 0,
        incomeTrend: [],
        expenseTrend: [],
        incomeByCategory: [],
        expenseByCategory: []
      },
      pieChart: null,
      trendChart: null
    }
  },
  computed: {
    profitRate() {
      if (this.statistics.totalIncome === 0) {
        return '0.00'
      }
      const rate = (this.statistics.netProfit / this.statistics.totalIncome) * 100
      return rate.toFixed(2)
    }
  },
  created() {
    // 默认显示当前月份
    const now = new Date()
    this.selectedMonth = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`
    this.handleMonthChange()
  },
  mounted() {
    this.initCharts()
  },
  beforeDestroy() {
    if (this.pieChart) {
      this.pieChart.dispose()
    }
    if (this.trendChart) {
      this.trendChart.dispose()
    }
  },
  methods: {
    // 加载统计数据
    async loadStatistics() {
      try {
        this.loading = true
        let startDate, endDate

        if (this.statisticsType === 'custom') {
          if (!this.dateRange || this.dateRange.length !== 2) {
            this.$message.warning('请选择日期范围')
            return
          }
          startDate = this.dateRange[0]
          endDate = this.dateRange[1]
        } else if (this.statisticsType === 'month') {
          const [year, month] = this.selectedMonth.split('-')
          const lastDay = new Date(year, month, 0).getDate()
          startDate = `${year}-${month}-01`
          endDate = `${year}-${month}-${lastDay}`
        } else {
          startDate = `${this.selectedYear}-01-01`
          endDate = `${this.selectedYear}-12-31`
        }

        const params = {
          startDate,
          endDate,
          type: this.statisticsType
        }

        const res = await getFinancialStatistics(params)
        this.statistics = res.data

        // 更新图表
        this.$nextTick(() => {
          this.updatePieChart()
          this.updateTrendChart()
        })
      } catch (error) {
        console.error('加载统计数据失败：', error)
      } finally {
        this.loading = false
      }
    },

    // 统计类型改变
    handleTypeChange() {
      if (this.statisticsType === 'month') {
        this.handleMonthChange()
      } else if (this.statisticsType === 'year') {
        const now = new Date()
        this.selectedYear = String(now.getFullYear())
        this.handleYearChange()
      }
    },

    // 月份改变
    handleMonthChange() {
      if (this.selectedMonth) {
        this.loadStatistics()
      }
    },

    // 年份改变
    handleYearChange() {
      if (this.selectedYear) {
        this.loadStatistics()
      }
    },

    // 格式化金额
    formatMoney(value) {
      if (!value) return '0.00'
      return Number(value).toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
    },

    // 初始化图表
    initCharts() {
      this.pieChart = echarts.init(document.getElementById('pieChart'))
      this.trendChart = echarts.init(document.getElementById('trendChart'))

      // 监听窗口大小变化
      window.addEventListener('resize', () => {
        this.pieChart && this.pieChart.resize()
        this.trendChart && this.trendChart.resize()
      })
    },

    // 更新饼图
    updatePieChart() {
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b}: ¥{c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left',
          data: ['收入', '支出']
        },
        series: [
          {
            name: '收支对比',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            label: {
              show: false,
              position: 'center'
            },
            emphasis: {
              label: {
                show: true,
                fontSize: '20',
                fontWeight: 'bold'
              }
            },
            labelLine: {
              show: false
            },
            data: [
              { value: this.statistics.totalIncome, name: '收入', itemStyle: { color: '#67C23A' } },
              { value: this.statistics.totalExpense, name: '支出', itemStyle: { color: '#F56C6C' } }
            ]
          }
        ]
      }
      this.pieChart.setOption(option)
    },

    // 更新趋势图
    updateTrendChart() {
      // 合并收入和支出的日期
      const dateSet = new Set()
      this.statistics.incomeTrend.forEach(item => dateSet.add(item.date))
      this.statistics.expenseTrend.forEach(item => dateSet.add(item.date))
      const dates = Array.from(dateSet).sort()

      // 构建收入和支出数据
      const incomeMap = new Map(this.statistics.incomeTrend.map(item => [item.date, item.amount]))
      const expenseMap = new Map(this.statistics.expenseTrend.map(item => [item.date, item.amount]))

      const incomeData = dates.map(date => incomeMap.get(date) || 0)
      const expenseData = dates.map(date => expenseMap.get(date) || 0)

      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'cross'
          }
        },
        legend: {
          data: ['收入', '支出']
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: dates
        },
        yAxis: {
          type: 'value',
          axisLabel: {
            formatter: '¥{value}'
          }
        },
        series: [
          {
            name: '收入',
            type: 'line',
            smooth: true,
            data: incomeData,
            itemStyle: { color: '#67C23A' },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
                { offset: 1, color: 'rgba(103, 194, 58, 0.1)' }
              ])
            }
          },
          {
            name: '支出',
            type: 'line',
            smooth: true,
            data: expenseData,
            itemStyle: { color: '#F56C6C' },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(245, 108, 108, 0.3)' },
                { offset: 1, color: 'rgba(245, 108, 108, 0.1)' }
              ])
            }
          }
        ]
      }
      this.trendChart.setOption(option)
    }
  }
}
</script>

<style lang="scss" scoped>
.financial-container {
  padding: 20px;

  .date-card {
    margin-bottom: 20px;

    .date-form {
      .el-form-item {
        margin-bottom: 0;
      }
    }
  }

  .statistics-cards {
    margin-bottom: 20px;

    .stat-card {
      display: flex;
      align-items: center;
      padding: 20px;
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        transform: translateY(-5px);
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
      }

      .stat-icon {
        font-size: 48px;
        margin-right: 20px;
        width: 60px;
        text-align: center;
      }

      .stat-content {
        flex: 1;

        .stat-label {
          font-size: 14px;
          color: #909399;
          margin-bottom: 8px;
        }

        .stat-value {
          font-size: 24px;
          font-weight: bold;

          &.negative {
            color: #F56C6C;
          }
        }
      }

      &.income-card {
        .stat-icon {
          color: #67C23A;
        }
        .stat-value {
          color: #67C23A;
        }
      }

      &.expense-card {
        .stat-icon {
          color: #F56C6C;
        }
        .stat-value {
          color: #F56C6C;
        }
      }

      &.profit-card {
        .stat-icon {
          color: #409EFF;
        }
        .stat-value {
          color: #409EFF;
        }
      }

      &.rate-card {
        .stat-icon {
          color: #E6A23C;
        }
        .stat-value {
          color: #E6A23C;
        }
      }
    }
  }

  .detail-cards {
    margin-bottom: 20px;

    .detail-card {
      .card-header {
        font-weight: bold;
      }

      .detail-item {
        display: flex;
        justify-content: space-between;
        padding: 12px 0;
        border-bottom: 1px solid #EBEEF5;

        &:last-child {
          border-bottom: none;
        }

        .detail-label {
          color: #606266;
        }

        .detail-value {
          font-weight: bold;

          &.income-text {
            color: #67C23A;
          }

          &.expense-text {
            color: #F56C6C;
          }
        }
      }
    }
  }

  .chart-cards {
    .chart-card {
      .card-header {
        font-weight: bold;
      }
    }
  }
}
</style>
