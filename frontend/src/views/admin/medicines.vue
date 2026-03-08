<template>
  <div class="medicines-container">
    <el-tabs v-model="activeTab" type="border-card">
      <!-- 药品列表 -->
      <el-tab-pane label="药品列表" name="list">
        <!-- 搜索栏 -->
        <el-card class="search-card">
          <el-form :inline="true" :model="searchForm" class="search-form">
            <el-form-item label="关键词">
              <el-input
                v-model="searchForm.keyword"
                placeholder="药品名称/编码"
                clearable
                @clear="handleSearch"
              />
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="searchForm.status" placeholder="全部" clearable @clear="handleSearch">
                <el-option label="启用" :value="1" />
                <el-option label="停用" :value="0" />
              </el-select>
            </el-form-item>
            <el-form-item label="库存状态">
              <el-select v-model="searchForm.stockStatus" placeholder="全部" clearable @clear="handleSearch">
                <el-option label="正常" value="normal" />
                <el-option label="预警" value="warning" />
                <el-option label="缺货" value="out" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
              <el-button icon="el-icon-refresh" @click="handleReset">重置</el-button>
              <el-button type="success" icon="el-icon-plus" @click="handleStockIn">药品入库</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 药品列表 -->
        <el-card class="table-card">
          <el-table
            v-loading="loading"
            :data="medicineList"
            border
            stripe
            style="width: 100%"
          >
            <el-table-column prop="medicineId" label="ID" width="80" />
            <el-table-column prop="medicineCode" label="药品编码" width="120" />
            <el-table-column prop="medicineName" label="药品名称" min-width="150" />
            <el-table-column prop="medicineType" label="类型" width="120" />
            <el-table-column prop="specification" label="规格" width="100" />
            <el-table-column prop="unit" label="单位" width="80" />
            <el-table-column prop="price" label="单价(元)" width="100" align="right">
              <template slot-scope="scope">
                ¥{{ scope.row.price }}
              </template>
            </el-table-column>
            <el-table-column prop="stockQuantity" label="库存" width="100" align="center">
              <template slot-scope="scope">
                <el-tag
                  :type="getStockTagType(scope.row.stockStatus)"
                  size="small"
                >
                  {{ scope.row.stockQuantity }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="stockStatus" label="库存状态" width="100">
              <template slot-scope="scope">
                <el-tag
                  :type="getStockTagType(scope.row.stockStatus)"
                  size="small"
                >
                  {{ scope.row.stockStatus }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="manufacturer" label="生产厂家" min-width="120" show-overflow-tooltip />
            <el-table-column prop="status" label="状态" width="80">
              <template slot-scope="scope">
                <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'" size="small">
                  {{ scope.row.statusName }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" fixed="right">
              <template slot-scope="scope">
                <el-button size="mini" type="primary" @click="handleViewDetail(scope.row)">详情</el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <el-pagination
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
            :current-page="pagination.current"
            :page-sizes="[10, 20, 50, 100]"
            :page-size="pagination.size"
            :total="pagination.total"
            layout="total, sizes, prev, pager, next, jumper"
            style="margin-top: 20px; text-align: right"
          />
        </el-card>
      </el-tab-pane>

      <!-- 入库记录 -->
      <el-tab-pane label="入库记录" name="stockIn">
        <!-- 搜索栏 -->
        <el-card class="search-card">
          <el-form :inline="true" :model="stockInSearchForm" class="search-form">
            <el-form-item label="药品">
              <el-select
                v-model="stockInSearchForm.medicineId"
                placeholder="全部"
                clearable
                filterable
                @clear="handleStockInSearch"
              >
                <el-option
                  v-for="item in medicineList"
                  :key="item.medicineId"
                  :label="item.medicineName"
                  :value="item.medicineId"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="日期范围">
              <el-date-picker
                v-model="stockInDateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="yyyy-MM-dd"
                @change="handleStockInSearch"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" icon="el-icon-search" @click="handleStockInSearch">搜索</el-button>
              <el-button icon="el-icon-refresh" @click="handleStockInReset">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 入库记录列表 -->
        <el-card class="table-card">
          <el-table
            v-loading="stockInLoading"
            :data="stockInList"
            border
            stripe
            style="width: 100%"
          >
            <el-table-column prop="stockInNo" label="入库单号" width="180" />
            <el-table-column prop="medicineName" label="药品名称" min-width="150" />
            <el-table-column prop="specification" label="规格" width="100" />
            <el-table-column prop="quantity" label="入库数量" width="100" align="center" />
            <el-table-column prop="unitPrice" label="入库单价" width="100" align="right">
              <template slot-scope="scope">
                ¥{{ scope.row.unitPrice }}
              </template>
            </el-table-column>
            <el-table-column prop="totalAmount" label="入库总额" width="120" align="right">
              <template slot-scope="scope">
                <span style="color: #67C23A; font-weight: bold">¥{{ scope.row.totalAmount }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="supplier" label="供应商" min-width="120" show-overflow-tooltip />
            <el-table-column prop="batchNo" label="批次号" width="120" />
            <el-table-column prop="operatorName" label="操作员" width="100" />
            <el-table-column prop="stockInTime" label="入库时间" width="180" />
          </el-table>

          <!-- 分页 -->
          <el-pagination
            @size-change="handleStockInSizeChange"
            @current-change="handleStockInCurrentChange"
            :current-page="stockInPagination.current"
            :page-sizes="[10, 20, 50, 100]"
            :page-size="stockInPagination.size"
            :total="stockInPagination.total"
            layout="total, sizes, prev, pager, next, jumper"
            style="margin-top: 20px; text-align: right"
          />
        </el-card>
      </el-tab-pane>

      <!-- 售卖明细 -->
      <el-tab-pane label="售卖明细" name="sales">
        <!-- 搜索栏 -->
        <el-card class="search-card">
          <el-form :inline="true" :model="salesSearchForm" class="search-form">
            <el-form-item label="药品">
              <el-select
                v-model="salesSearchForm.medicineId"
                placeholder="全部"
                clearable
                filterable
                @clear="handleSalesSearch"
              >
                <el-option
                  v-for="item in medicineList"
                  :key="item.medicineId"
                  :label="item.medicineName"
                  :value="item.medicineId"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="日期范围">
              <el-date-picker
                v-model="salesDateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="yyyy-MM-dd"
                @change="handleSalesSearch"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" icon="el-icon-search" @click="handleSalesSearch">搜索</el-button>
              <el-button icon="el-icon-refresh" @click="handleSalesReset">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 售卖明细列表 -->
        <el-card class="table-card">
          <el-table
            v-loading="salesLoading"
            :data="salesList"
            border
            stripe
            style="width: 100%"
          >
            <el-table-column prop="detailId" label="明细ID" width="100" />
            <el-table-column prop="medicineName" label="药品名称" min-width="150" />
            <el-table-column prop="specification" label="规格" width="100" />
            <el-table-column prop="quantity" label="数量" width="80" align="center" />
            <el-table-column prop="unitPrice" label="单价" width="100" align="right">
              <template slot-scope="scope">
                ¥{{ scope.row.unitPrice }}
              </template>
            </el-table-column>
            <el-table-column prop="totalPrice" label="小计" width="120" align="right">
              <template slot-scope="scope">
                <span style="color: #E6A23C; font-weight: bold">¥{{ scope.row.totalPrice }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="dosage" label="用法用量" min-width="120" show-overflow-tooltip />
            <el-table-column prop="frequency" label="用药频率" width="100" />
            <el-table-column prop="duration" label="用药时长" width="100" />
            <el-table-column prop="createTime" label="售卖时间" width="180" />
          </el-table>

          <!-- 分页 -->
          <el-pagination
            @size-change="handleSalesSizeChange"
            @current-change="handleSalesCurrentChange"
            :current-page="salesPagination.current"
            :page-sizes="[10, 20, 50, 100]"
            :page-size="salesPagination.size"
            :total="salesPagination.total"
            layout="total, sizes, prev, pager, next, jumper"
            style="margin-top: 20px; text-align: right"
          />
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 药品详情对话框 -->
    <el-dialog
      title="药品详情"
      :visible.sync="detailDialogVisible"
      width="700px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="药品ID">{{ medicineDetail.medicineId }}</el-descriptions-item>
        <el-descriptions-item label="药品编码">{{ medicineDetail.medicineCode }}</el-descriptions-item>
        <el-descriptions-item label="药品名称">{{ medicineDetail.medicineName }}</el-descriptions-item>
        <el-descriptions-item label="药品类型">{{ medicineDetail.medicineType }}</el-descriptions-item>
        <el-descriptions-item label="规格">{{ medicineDetail.specification }}</el-descriptions-item>
        <el-descriptions-item label="单位">{{ medicineDetail.unit }}</el-descriptions-item>
        <el-descriptions-item label="单价">¥{{ medicineDetail.price }}</el-descriptions-item>
        <el-descriptions-item label="库存数量">
          <el-tag :type="getStockTagType(medicineDetail.stockStatus)" size="small">
            {{ medicineDetail.stockQuantity }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="预警数量">{{ medicineDetail.warningQuantity }}</el-descriptions-item>
        <el-descriptions-item label="库存状态">
          <el-tag :type="getStockTagType(medicineDetail.stockStatus)" size="small">
            {{ medicineDetail.stockStatus }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="生产厂家" :span="2">{{ medicineDetail.manufacturer }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="medicineDetail.status === 1 ? 'success' : 'danger'" size="small">
            {{ medicineDetail.statusName }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ medicineDetail.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 药品入库对话框 -->
    <el-dialog
      title="药品入库"
      :visible.sync="stockInDialogVisible"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="stockInForm"
        :model="stockInForm"
        :rules="stockInRules"
        label-width="100px"
      >
        <el-form-item label="药品" prop="medicineId">
          <el-select
            v-model="stockInForm.medicineId"
            placeholder="请选择药品"
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="item in medicineList"
              :key="item.medicineId"
              :label="`${item.medicineName} (${item.specification})`"
              :value="item.medicineId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="入库数量" prop="quantity">
          <el-input-number
            v-model="stockInForm.quantity"
            :min="1"
            :max="999999"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="入库单价" prop="unitPrice">
          <el-input-number
            v-model="stockInForm.unitPrice"
            :precision="2"
            :min="0.01"
            :max="999999"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="供应商">
          <el-input v-model="stockInForm.supplier" placeholder="请输入供应商名称" />
        </el-form-item>
        <el-form-item label="批次号">
          <el-input v-model="stockInForm.batchNo" placeholder="请输入批次号" />
        </el-form-item>
        <el-form-item label="生产日期">
          <el-date-picker
            v-model="stockInForm.productionDate"
            type="date"
            placeholder="选择生产日期"
            value-format="yyyy-MM-dd"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="有效期至">
          <el-date-picker
            v-model="stockInForm.expiryDate"
            type="date"
            placeholder="选择有效期"
            value-format="yyyy-MM-dd"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="stockInForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注信息"
          />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="stockInDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleStockInSubmit">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  getMedicinePage,
  getMedicineById,
  medicineStockIn,
  getMedicineStockInPage,
  getMedicineSalesPage
} from '@/api/admin'

export default {
  name: 'Medicines',
  data() {
    return {
      activeTab: 'list',
      loading: false,
      stockInLoading: false,
      salesLoading: false,
      searchForm: {
        keyword: '',
        status: null,
        stockStatus: null
      },
      stockInSearchForm: {
        medicineId: null
      },
      salesSearchForm: {
        medicineId: null
      },
      stockInDateRange: [],
      salesDateRange: [],
      pagination: {
        current: 1,
        size: 10,
        total: 0
      },
      stockInPagination: {
        current: 1,
        size: 10,
        total: 0
      },
      salesPagination: {
        current: 1,
        size: 10,
        total: 0
      },
      medicineList: [],
      stockInList: [],
      salesList: [],
      detailDialogVisible: false,
      stockInDialogVisible: false,
      medicineDetail: {},
      stockInForm: {
        medicineId: null,
        quantity: 1,
        unitPrice: 0,
        supplier: '',
        batchNo: '',
        productionDate: '',
        expiryDate: '',
        remark: ''
      },
      stockInRules: {
        medicineId: [
          { required: true, message: '请选择药品', trigger: 'change' }
        ],
        quantity: [
          { required: true, message: '请输入入库数量', trigger: 'blur' }
        ],
        unitPrice: [
          { required: true, message: '请输入入库单价', trigger: 'blur' }
        ]
      }
    }
  },
  created() {
    this.loadMedicineList()
  },
  methods: {
    // 加载药品列表
    async loadMedicineList() {
      try {
        this.loading = true
        const params = {
          current: this.pagination.current,
          size: this.pagination.size,
          ...this.searchForm
        }
        const res = await getMedicinePage(params)
        this.medicineList = res.data.records
        this.pagination.total = res.data.total
      } catch (error) {
        console.error('加载药品列表失败：', error)
      } finally {
        this.loading = false
      }
    },

    // 搜索
    handleSearch() {
      this.pagination.current = 1
      this.loadMedicineList()
    },

    // 重置
    handleReset() {
      this.searchForm = {
        keyword: '',
        status: null,
        stockStatus: null
      }
      this.handleSearch()
    },

    // 分页大小改变
    handleSizeChange(size) {
      this.pagination.size = size
      this.loadMedicineList()
    },

    // 当前页改变
    handleCurrentChange(current) {
      this.pagination.current = current
      this.loadMedicineList()
    },

    // 查看药品详情
    async handleViewDetail(row) {
      try {
        const res = await getMedicineById(row.medicineId)
        this.medicineDetail = res.data
        this.detailDialogVisible = true
      } catch (error) {
        console.error('加载药品详情失败：', error)
      }
    },

    // 打开入库对话框
    handleStockIn() {
      this.stockInForm = {
        medicineId: null,
        quantity: 1,
        unitPrice: 0,
        supplier: '',
        batchNo: '',
        productionDate: '',
        expiryDate: '',
        remark: ''
      }
      this.stockInDialogVisible = true
      this.$nextTick(() => {
        this.$refs.stockInForm.clearValidate()
      })
    },

    // 提交入库
    handleStockInSubmit() {
      this.$refs.stockInForm.validate(async (valid) => {
        if (valid) {
          try {
            await medicineStockIn(this.stockInForm)
            this.$message.success('入库成功')
            this.stockInDialogVisible = false
            this.loadMedicineList()
            // 如果当前在入库记录tab，刷新入库记录
            if (this.activeTab === 'stockIn') {
              this.loadStockInList()
            }
          } catch (error) {
            console.error('入库失败：', error)
          }
        }
      })
    },

    // 加载入库记录
    async loadStockInList() {
      try {
        this.stockInLoading = true
        const params = {
          current: this.stockInPagination.current,
          size: this.stockInPagination.size,
          ...this.stockInSearchForm
        }
        if (this.stockInDateRange && this.stockInDateRange.length === 2) {
          params.startDate = this.stockInDateRange[0]
          params.endDate = this.stockInDateRange[1]
        }
        const res = await getMedicineStockInPage(params)
        this.stockInList = res.data.records
        this.stockInPagination.total = res.data.total
      } catch (error) {
        console.error('加载入库记录失败：', error)
      } finally {
        this.stockInLoading = false
      }
    },

    // 入库记录搜索
    handleStockInSearch() {
      this.stockInPagination.current = 1
      this.loadStockInList()
    },

    // 入库记录重置
    handleStockInReset() {
      this.stockInSearchForm = {
        medicineId: null
      }
      this.stockInDateRange = []
      this.handleStockInSearch()
    },

    // 入库记录分页大小改变
    handleStockInSizeChange(size) {
      this.stockInPagination.size = size
      this.loadStockInList()
    },

    // 入库记录当前页改变
    handleStockInCurrentChange(current) {
      this.stockInPagination.current = current
      this.loadStockInList()
    },

    // 加载售卖明细
    async loadSalesList() {
      try {
        this.salesLoading = true
        const params = {
          current: this.salesPagination.current,
          size: this.salesPagination.size,
          ...this.salesSearchForm
        }
        if (this.salesDateRange && this.salesDateRange.length === 2) {
          params.startDate = this.salesDateRange[0]
          params.endDate = this.salesDateRange[1]
        }
        const res = await getMedicineSalesPage(params)
        this.salesList = res.data.records
        this.salesPagination.total = res.data.total
      } catch (error) {
        console.error('加载售卖明细失败：', error)
      } finally {
        this.salesLoading = false
      }
    },

    // 售卖明细搜索
    handleSalesSearch() {
      this.salesPagination.current = 1
      this.loadSalesList()
    },

    // 售卖明细重置
    handleSalesReset() {
      this.salesSearchForm = {
        medicineId: null
      }
      this.salesDateRange = []
      this.handleSalesSearch()
    },

    // 售卖明细分页大小改变
    handleSalesSizeChange(size) {
      this.salesPagination.size = size
      this.loadSalesList()
    },

    // 售卖明细当前页改变
    handleSalesCurrentChange(current) {
      this.salesPagination.current = current
      this.loadSalesList()
    },

    // 获取库存状态标签类型
    getStockTagType(stockStatus) {
      if (stockStatus === '正常') return 'success'
      if (stockStatus === '预警') return 'warning'
      if (stockStatus === '缺货') return 'danger'
      return 'info'
    }
  },
  watch: {
    activeTab(val) {
      if (val === 'stockIn') {
        this.loadStockInList()
      } else if (val === 'sales') {
        this.loadSalesList()
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.medicines-container {
  padding: 20px;

  .search-card {
    margin-bottom: 20px;
  }

  .search-form {
    .el-form-item {
      margin-bottom: 0;
    }
  }

  .table-card {
    .el-table {
      margin-bottom: 20px;
    }
  }
}
</style>
