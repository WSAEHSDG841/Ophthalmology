<template>
  <div class="employees-container">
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
        <el-form-item label="角色类型">
          <el-select v-model="searchForm.roleType" placeholder="全部" clearable @clear="handleSearch">
            <el-option label="医生" :value="2" />
            <el-option label="检查技师" :value="3" />
            <el-option label="前台" :value="4" />
            <el-option label="院长" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable @clear="handleSearch">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
          <el-button icon="el-icon-refresh" @click="handleReset">重置</el-button>
          <el-button type="success" icon="el-icon-plus" @click="handleAdd">添加员工</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 员工列表 -->
    <el-card class="table-card">
      <el-table
        v-loading="loading"
        :data="employeeList"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column prop="userId" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="姓名" width="100" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="roleTypeName" label="角色" width="100" />
        <el-table-column prop="deptName" label="科室" width="120" />
        <el-table-column prop="title" label="职称" width="120" />
        <el-table-column prop="specialty" label="专长" min-width="150" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="80">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'" size="small">
              {{ scope.row.statusName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button
              size="mini"
              :type="scope.row.status === 1 ? 'warning' : 'success'"
              @click="handleToggleStatus(scope.row)"
            >
              {{ scope.row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button
              size="mini"
              type="danger"
              @click="handleDelete(scope.row)"
              :disabled="scope.row.roleType === 5"
            >
              删除
            </el-button>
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

    <!-- 添加/编辑对话框 -->
    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="800px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="employeeForm"
        :model="employeeForm"
        :rules="employeeRules"
        label-width="120px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="employeeForm.username" :disabled="isEdit" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="密码" :prop="isEdit ? '' : 'password'">
              <el-input
                v-model="employeeForm.password"
                type="password"
                :placeholder="isEdit ? '不修改请留空' : '请输入密码'"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="employeeForm.realName" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="employeeForm.phone" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="角色类型" prop="roleType">
              <el-select v-model="employeeForm.roleType" placeholder="请选择" style="width: 100%" @change="handleRoleChange">
                <el-option label="医生" :value="2" />
                <el-option label="检查技师" :value="3" />
                <el-option label="前台" :value="4" />
                <el-option label="院长" :value="5" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别">
              <el-radio-group v-model="employeeForm.gender">
                <el-radio :label="1">男</el-radio>
                <el-radio :label="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="身份证号">
              <el-input v-model="employeeForm.idCard" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出生日期">
              <el-date-picker
                v-model="employeeForm.birthDate"
                type="date"
                placeholder="选择日期"
                value-format="yyyy-MM-dd"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="地址">
          <el-input v-model="employeeForm.address" />
        </el-form-item>

        <!-- 医生专属字段 -->
        <div v-if="employeeForm.roleType === 2">
          <el-divider content-position="left">医生信息</el-divider>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="所属科室" prop="deptId">
                <el-select v-model="employeeForm.deptId" placeholder="请选择" style="width: 100%">
                  <el-option
                    v-for="dept in departmentList"
                    :key="dept.deptId"
                    :label="dept.deptName"
                    :value="dept.deptId"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="职称">
                <el-input v-model="employeeForm.title" placeholder="如：主任医师" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="挂号费">
                <el-input-number
                  v-model="employeeForm.consultationFee"
                  :min="0"
                  :precision="2"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="每日最大预约数">
                <el-input-number
                  v-model="employeeForm.maxAppointments"
                  :min="1"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="专长描述">
            <el-input
              v-model="employeeForm.specialty"
              type="textarea"
              :rows="2"
              placeholder="如：白内障、青光眼诊疗"
            />
          </el-form-item>

          <el-form-item label="出诊时间">
            <el-input
              v-model="employeeForm.workSchedule"
              type="textarea"
              :rows="2"
              placeholder='如：{"周一":"上午","周三":"全天"}'
            />
          </el-form-item>
        </div>

        <el-form-item label="状态">
          <el-radio-group v-model="employeeForm.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getEmployeePage, addEmployee, updateEmployee, deleteEmployee, updateEmployeeStatus } from '@/api/admin'
import { getDepartmentList } from '@/api/common'

export default {
  name: 'Employees',
  data() {
    return {
      loading: false,
      submitLoading: false,
      searchForm: {
        keyword: '',
        roleType: null,
        status: null
      },
      pagination: {
        current: 1,
        size: 10,
        total: 0
      },
      employeeList: [],
      departmentList: [],
      dialogVisible: false,
      dialogTitle: '添加员工',
      isEdit: false,
      employeeForm: {
        username: '',
        password: '',
        realName: '',
        phone: '',
        idCard: '',
        gender: 1,
        birthDate: '',
        address: '',
        roleType: 2,
        status: 1,
        // 医生专属字段
        deptId: null,
        title: '',
        specialty: '',
        workSchedule: '',
        consultationFee: 50,
        maxAppointments: 50
      },
      employeeRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
        ],
        realName: [
          { required: true, message: '请输入真实姓名', trigger: 'blur' }
        ],
        phone: [
          { required: true, message: '请输入手机号', trigger: 'blur' },
          { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
        ],
        roleType: [
          { required: true, message: '请选择角色类型', trigger: 'change' }
        ],
        deptId: [
          { required: true, message: '请选择所属科室', trigger: 'change' }
        ]
      }
    }
  },
  created() {
    this.loadEmployeeList()
    this.loadDepartmentList()
  },
  methods: {
    // 加载员工列表
    async loadEmployeeList() {
      try {
        this.loading = true
        const params = {
          current: this.pagination.current,
          size: this.pagination.size,
          ...this.searchForm
        }
        const res = await getEmployeePage(params)
        this.employeeList = res.data.records
        this.pagination.total = res.data.total
      } catch (error) {
        console.error('加载员工列表失败：', error)
      } finally {
        this.loading = false
      }
    },

    // 加载科室列表
    async loadDepartmentList() {
      try {
        const res = await getDepartmentList()
        this.departmentList = res.data
      } catch (error) {
        console.error('加载科室列表失败：', error)
      }
    },

    // 搜索
    handleSearch() {
      this.pagination.current = 1
      this.loadEmployeeList()
    },

    // 重置
    handleReset() {
      this.searchForm = {
        keyword: '',
        roleType: null,
        status: null
      }
      this.handleSearch()
    },

    // 分页大小改变
    handleSizeChange(size) {
      this.pagination.size = size
      this.loadEmployeeList()
    },

    // 当前页改变
    handleCurrentChange(current) {
      this.pagination.current = current
      this.loadEmployeeList()
    },

    // 添加员工
    handleAdd() {
      this.dialogTitle = '添加员工'
      this.isEdit = false
      this.resetForm()
      this.dialogVisible = true
    },

    // 编辑员工
    handleEdit(row) {
      this.dialogTitle = '编辑员工'
      this.isEdit = true
      this.employeeForm = {
        userId: row.userId,
        username: row.username,
        password: '',
        realName: row.realName,
        phone: row.phone,
        idCard: row.idCard,
        gender: row.gender,
        birthDate: row.birthDate,
        address: row.address,
        roleType: row.roleType,
        status: row.status,
        deptId: row.deptId,
        title: row.title,
        specialty: row.specialty,
        workSchedule: row.workSchedule,
        consultationFee: row.consultationFee,
        maxAppointments: row.maxAppointments
      }
      this.dialogVisible = true
    },

    // 角色类型改变
    handleRoleChange(roleType) {
      // 如果不是医生，清空医生专属字段
      if (roleType !== 2) {
        this.employeeForm.deptId = null
        this.employeeForm.title = ''
        this.employeeForm.specialty = ''
        this.employeeForm.workSchedule = ''
        this.employeeForm.consultationFee = 50
        this.employeeForm.maxAppointments = 50
      }
    },

    // 提交表单
    handleSubmit() {
      this.$refs.employeeForm.validate(async valid => {
        if (valid) {
          try {
            this.submitLoading = true
            if (this.isEdit) {
              await updateEmployee(this.employeeForm.userId, this.employeeForm)
              this.$message.success('更新成功')
            } else {
              await addEmployee(this.employeeForm)
              this.$message.success('添加成功')
            }
            this.dialogVisible = false
            this.loadEmployeeList()
          } catch (error) {
            console.error('提交失败：', error)
          } finally {
            this.submitLoading = false
          }
        }
      })
    },

    // 启用/禁用员工
    handleToggleStatus(row) {
      const status = row.status === 1 ? 0 : 1
      const message = status === 1 ? '启用' : '禁用'
      this.$confirm(`确定要${message}该员工吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await updateEmployeeStatus(row.userId, status)
          this.$message.success(`${message}成功`)
          this.loadEmployeeList()
        } catch (error) {
          console.error(`${message}失败：`, error)
        }
      }).catch(() => {})
    },

    // 删除员工
    handleDelete(row) {
      this.$confirm('确定要删除该员工吗？删除后不可恢复！', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'error'
      }).then(async () => {
        try {
          await deleteEmployee(row.userId)
          this.$message.success('删除成功')
          this.loadEmployeeList()
        } catch (error) {
          console.error('删除失败：', error)
        }
      }).catch(() => {})
    },

    // 重置表单
    resetForm() {
      this.employeeForm = {
        username: '',
        password: '',
        realName: '',
        phone: '',
        idCard: '',
        gender: 1,
        birthDate: '',
        address: '',
        roleType: 2,
        status: 1,
        deptId: null,
        title: '',
        specialty: '',
        workSchedule: '',
        consultationFee: 50,
        maxAppointments: 50
      }
      if (this.$refs.employeeForm) {
        this.$refs.employeeForm.clearValidate()
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.employees-container {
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
