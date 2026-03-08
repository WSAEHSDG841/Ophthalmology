<template>
  <div class="base-data-test">
    <h2>基础数据管理测试页面</h2>

    <!-- 科室列表 -->
    <el-card class="box-card mt-20">
      <div slot="header" class="clearfix">
        <span>科室列表</span>
        <el-button style="float: right; padding: 3px 0" type="text" @click="loadDepartments">刷新</el-button>
      </div>
      <el-table :data="departments" border stripe>
        <el-table-column prop="deptId" label="科室ID" width="80" />
        <el-table-column prop="deptCode" label="科室编码" width="120" />
        <el-table-column prop="deptName" label="科室名称" width="150" />
        <el-table-column prop="description" label="科室描述" />
        <el-table-column prop="status" label="状态" width="80">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '正常' : '注销' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 医生列表 -->
    <el-card class="box-card mt-20">
      <div slot="header" class="clearfix">
        <span>医生列表</span>
        <el-select v-model="selectedDeptId" placeholder="选择科室" size="small" style="width: 150px; margin-left: 20px" @change="loadDoctors">
          <el-option label="全部科室" :value="null" />
          <el-option
            v-for="dept in departments"
            :key="dept.deptId"
            :label="dept.deptName"
            :value="dept.deptId"
          />
        </el-select>
        <el-button style="float: right; padding: 3px 0" type="text" @click="loadDoctors">刷新</el-button>
      </div>
      <el-table :data="doctors" border stripe>
        <el-table-column prop="doctorId" label="医生ID" width="80" />
        <el-table-column prop="realName" label="姓名" width="100" />
        <el-table-column prop="deptName" label="科室" width="120" />
        <el-table-column prop="title" label="职称" width="120" />
        <el-table-column prop="specialty" label="专长" />
        <el-table-column prop="consultationFee" label="挂号费" width="100">
          <template slot-scope="scope">
            ¥{{ scope.row.consultationFee }}
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="120" />
      </el-table>
    </el-card>

    <!-- 检查项目列表 -->
    <el-card class="box-card mt-20">
      <div slot="header" class="clearfix">
        <span>检查项目列表</span>
        <el-button style="float: right; padding: 3px 0" type="text" @click="loadExamItems">刷新</el-button>
      </div>
      <el-table :data="examItems" border stripe>
        <el-table-column prop="itemId" label="项目ID" width="80" />
        <el-table-column prop="itemCode" label="项目编码" width="120" />
        <el-table-column prop="itemName" label="项目名称" width="150" />
        <el-table-column prop="itemCategory" label="项目分类" width="120" />
        <el-table-column prop="price" label="价格" width="100">
          <template slot-scope="scope">
            ¥{{ scope.row.price }}
          </template>
        </el-table-column>
        <el-table-column prop="description" label="项目说明" />
        <el-table-column prop="status" label="状态" width="80">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 药品列表 -->
    <el-card class="box-card mt-20">
      <div slot="header" class="clearfix">
        <span>药品列表</span>
        <el-input
          v-model="medicineKeyword"
          placeholder="搜索药品"
          size="small"
          style="width: 200px; margin-left: 20px"
          @keyup.enter.native="searchMedicines"
        >
          <el-button slot="append" icon="el-icon-search" @click="searchMedicines" />
        </el-input>
        <el-button style="float: right; padding: 3px 0" type="text" @click="loadMedicines">刷新</el-button>
      </div>
      <el-table :data="medicines" border stripe>
        <el-table-column prop="medicineId" label="药品ID" width="80" />
        <el-table-column prop="medicineCode" label="药品编码" width="120" />
        <el-table-column prop="medicineName" label="药品名称" width="200" />
        <el-table-column prop="medicineType" label="药品类型" width="120" />
        <el-table-column prop="specification" label="规格" width="100" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="price" label="单价" width="100">
          <template slot-scope="scope">
            ¥{{ scope.row.price }}
          </template>
        </el-table-column>
        <el-table-column prop="stockQuantity" label="库存" width="80">
          <template slot-scope="scope">
            <el-tag :type="scope.row.stockQuantity < scope.row.warningQuantity ? 'danger' : 'success'">
              {{ scope.row.stockQuantity }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="manufacturer" label="生产厂家" />
      </el-table>
    </el-card>
  </div>
</template>

<script>
import {
  getDepartmentList,
  getDoctorList,
  getExamItemList,
  getMedicineList,
  searchMedicines as searchMedicinesApi
} from '@/api/common'

export default {
  name: 'BaseDataTest',
  data() {
    return {
      departments: [],
      doctors: [],
      examItems: [],
      medicines: [],
      selectedDeptId: null,
      medicineKeyword: ''
    }
  },
  created() {
    this.loadAllData()
  },
  methods: {
    async loadAllData() {
      await this.loadDepartments()
      await this.loadDoctors()
      await this.loadExamItems()
      await this.loadMedicines()
    },
    async loadDepartments() {
      try {
        const res = await getDepartmentList()
        this.departments = res.data
        this.$message.success(`加载了 ${this.departments.length} 个科室`)
      } catch (error) {
        console.error('加载科室失败：', error)
      }
    },
    async loadDoctors() {
      try {
        const params = this.selectedDeptId ? { deptId: this.selectedDeptId } : {}
        const res = await getDoctorList(params)
        this.doctors = res.data
        this.$message.success(`加载了 ${this.doctors.length} 位医生`)
      } catch (error) {
        console.error('加载医生失败：', error)
      }
    },
    async loadExamItems() {
      try {
        const res = await getExamItemList()
        this.examItems = res.data
        this.$message.success(`加载了 ${this.examItems.length} 个检查项目`)
      } catch (error) {
        console.error('加载检查项目失败：', error)
      }
    },
    async loadMedicines() {
      try {
        const res = await getMedicineList()
        this.medicines = res.data
        this.$message.success(`加载了 ${this.medicines.length} 种药品`)
      } catch (error) {
        console.error('加载药品失败：', error)
      }
    },
    async searchMedicines() {
      if (!this.medicineKeyword) {
        this.loadMedicines()
        return
      }
      try {
        const res = await searchMedicinesApi(this.medicineKeyword)
        this.medicines = res.data
        this.$message.success(`找到 ${this.medicines.length} 种药品`)
      } catch (error) {
        console.error('搜索药品失败：', error)
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.base-data-test {
  padding: 20px;

  h2 {
    margin-bottom: 20px;
  }

  .box-card {
    margin-bottom: 20px;
  }
}
</style>
