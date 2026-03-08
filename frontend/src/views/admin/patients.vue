<template>
  <div class="patients-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="姓名/用户名/手机号"
            clearable
            @clear="handleSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable @clear="handleSearch">
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
          <el-button icon="el-icon-refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 患者列表 -->
    <el-card class="table-card">
      <el-table
        v-loading="loading"
        :data="patientList"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column prop="patientId" label="ID" width="80" />
        <el-table-column prop="realName" label="姓名" width="100" />
        <el-table-column prop="genderName" label="性别" width="80" />
        <el-table-column prop="age" label="年龄" width="80" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="idCard" label="身份证号" width="180" />
        <el-table-column prop="visitCount" label="就诊次数" width="100" align="center">
          <template slot-scope="scope">
            <el-tag type="info" size="small">{{ scope.row.visitCount || 0 }} 次</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastVisitTime" label="最后就诊时间" width="180" />
        <el-table-column prop="status" label="状态" width="80">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'" size="small">
              {{ scope.row.statusName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" @click="handleViewDetail(scope.row)">详情</el-button>
            <el-button size="mini" type="warning" @click="handleViewRecords(scope.row)">诊疗记录</el-button>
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

    <!-- 患者详情对话框 -->
    <el-dialog
      title="患者详情"
      :visible.sync="detailDialogVisible"
      width="700px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="患者ID">{{ patientDetail.patientId }}</el-descriptions-item>
        <el-descriptions-item label="用户名">{{ patientDetail.username }}</el-descriptions-item>
        <el-descriptions-item label="真实姓名">{{ patientDetail.realName }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ patientDetail.genderName }}</el-descriptions-item>
        <el-descriptions-item label="出生日期">{{ patientDetail.birthDate }}</el-descriptions-item>
        <el-descriptions-item label="年龄">{{ patientDetail.age }} 岁</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ patientDetail.phone }}</el-descriptions-item>
        <el-descriptions-item label="身份证号">{{ patientDetail.idCard }}</el-descriptions-item>
        <el-descriptions-item label="地址" :span="2">{{ patientDetail.address || '未填写' }}</el-descriptions-item>
        <el-descriptions-item label="就诊次数">{{ patientDetail.visitCount || 0 }} 次</el-descriptions-item>
        <el-descriptions-item label="最后就诊时间">{{ patientDetail.lastVisitTime || '无' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="patientDetail.status === 1 ? 'success' : 'danger'" size="small">
            {{ patientDetail.statusName }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="注册时间">{{ patientDetail.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 诊疗记录对话框 -->
    <el-dialog
      title="诊疗记录"
      :visible.sync="recordsDialogVisible"
      width="1000px"
      :close-on-click-modal="false"
    >
      <div class="patient-info">
        <span><strong>患者：</strong>{{ currentPatient.realName }}</span>
        <span style="margin-left: 20px"><strong>手机号：</strong>{{ currentPatient.phone }}</span>
        <span style="margin-left: 20px"><strong>就诊次数：</strong>{{ currentPatient.visitCount || 0 }} 次</span>
      </div>

      <el-table
        v-loading="recordsLoading"
        :data="medicalRecordList"
        border
        stripe
        style="width: 100%; margin-top: 20px"
      >
        <el-table-column prop="recordId" label="记录ID" width="80" />
        <el-table-column prop="visitTime" label="就诊时间" width="180" />
        <el-table-column prop="chiefComplaint" label="主诉" min-width="150" show-overflow-tooltip />
        <el-table-column prop="diagnosis" label="诊断" min-width="150" show-overflow-tooltip />
        <el-table-column prop="treatmentPlan" label="治疗方案" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="100" fixed="right">
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="danger"
              @click="handleDeleteRecord(scope.row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        @size-change="handleRecordSizeChange"
        @current-change="handleRecordCurrentChange"
        :current-page="recordPagination.current"
        :page-sizes="[5, 10, 20, 50]"
        :page-size="recordPagination.size"
        :total="recordPagination.total"
        layout="total, sizes, prev, pager, next"
        style="margin-top: 20px; text-align: right"
      />
    </el-dialog>
  </div>
</template>

<script>
import {
  getPatientPage,
  getPatientById,
  getPatientMedicalRecords,
  deleteMedicalRecord
} from '@/api/admin'

export default {
  name: 'Patients',
  data() {
    return {
      loading: false,
      recordsLoading: false,
      searchForm: {
        keyword: '',
        status: null
      },
      pagination: {
        current: 1,
        size: 10,
        total: 0
      },
      recordPagination: {
        current: 1,
        size: 10,
        total: 0
      },
      patientList: [],
      medicalRecordList: [],
      detailDialogVisible: false,
      recordsDialogVisible: false,
      patientDetail: {},
      currentPatient: {}
    }
  },
  created() {
    this.loadPatientList()
  },
  methods: {
    // 加载患者列表
    async loadPatientList() {
      try {
        this.loading = true
        const params = {
          current: this.pagination.current,
          size: this.pagination.size,
          ...this.searchForm
        }
        const res = await getPatientPage(params)
        this.patientList = res.data.records
        this.pagination.total = res.data.total
      } catch (error) {
        console.error('加载患者列表失败：', error)
      } finally {
        this.loading = false
      }
    },

    // 搜索
    handleSearch() {
      this.pagination.current = 1
      this.loadPatientList()
    },

    // 重置
    handleReset() {
      this.searchForm = {
        keyword: '',
        status: null
      }
      this.handleSearch()
    },

    // 分页大小改变
    handleSizeChange(size) {
      this.pagination.size = size
      this.loadPatientList()
    },

    // 当前页改变
    handleCurrentChange(current) {
      this.pagination.current = current
      this.loadPatientList()
    },

    // 查看患者详情
    async handleViewDetail(row) {
      try {
        const res = await getPatientById(row.patientId)
        this.patientDetail = res.data
        this.detailDialogVisible = true
      } catch (error) {
        console.error('加载患者详情失败：', error)
      }
    },

    // 查看诊疗记录
    async handleViewRecords(row) {
      this.currentPatient = row
      this.recordPagination.current = 1
      this.recordsDialogVisible = true
      this.loadMedicalRecords()
    },

    // 加载诊疗记录
    async loadMedicalRecords() {
      try {
        this.recordsLoading = true
        const params = {
          current: this.recordPagination.current,
          size: this.recordPagination.size
        }
        const res = await getPatientMedicalRecords(this.currentPatient.patientId, params)
        this.medicalRecordList = res.data.records
        this.recordPagination.total = res.data.total
      } catch (error) {
        console.error('加载诊疗记录失败：', error)
      } finally {
        this.recordsLoading = false
      }
    },

    // 诊疗记录分页大小改变
    handleRecordSizeChange(size) {
      this.recordPagination.size = size
      this.loadMedicalRecords()
    },

    // 诊疗记录当前页改变
    handleRecordCurrentChange(current) {
      this.recordPagination.current = current
      this.loadMedicalRecords()
    },

    // 删除诊疗记录
    handleDeleteRecord(row) {
      this.$confirm('确定要删除该诊疗记录吗？删除后不可恢复！', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'error'
      }).then(async () => {
        try {
          await deleteMedicalRecord(row.recordId)
          this.$message.success('删除成功')
          this.loadMedicalRecords()
          // 刷新患者列表（更新就诊次数）
          this.loadPatientList()
        } catch (error) {
          console.error('删除失败：', error)
        }
      }).catch(() => {})
    }
  }
}
</script>

<style lang="scss" scoped>
.patients-container {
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

  .patient-info {
    padding: 10px;
    background-color: #f5f7fa;
    border-radius: 4px;
    margin-bottom: 10px;
  }
}
</style>
