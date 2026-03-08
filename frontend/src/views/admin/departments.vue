<template>
  <div class="departments-container">
    <!-- 操作栏 -->
    <el-card class="action-card">
      <el-button type="success" icon="el-icon-plus" @click="handleAdd">新增科室</el-button>
      <el-button icon="el-icon-refresh" @click="loadDepartmentList">刷新</el-button>
    </el-card>

    <!-- 科室列表 -->
    <el-card class="table-card">
      <el-table
        v-loading="loading"
        :data="departmentList"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column prop="deptId" label="ID" width="80" />
        <el-table-column prop="deptCode" label="科室编码" width="120" />
        <el-table-column prop="deptName" label="科室名称" width="150" />
        <el-table-column prop="description" label="科室描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="doctorCount" label="医生数量" width="100" align="center">
          <template slot-scope="scope">
            <el-tag type="info" size="small">{{ scope.row.doctorCount || 0 }} 人</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'" size="small">
              {{ scope.row.status === 1 ? '正常' : '已注销' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="280" fixed="right">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button
              v-if="scope.row.status === 1"
              size="mini"
              type="warning"
              @click="handleDeactivate(scope.row)"
            >
              注销
            </el-button>
            <el-button
              v-else
              size="mini"
              type="success"
              @click="handleActivate(scope.row)"
            >
              启用
            </el-button>
            <el-button
              size="mini"
              type="danger"
              @click="handleDelete(scope.row)"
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
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="departmentForm"
        :model="departmentForm"
        :rules="departmentRules"
        label-width="100px"
      >
        <el-form-item label="科室编码" prop="deptCode">
          <el-input v-model="departmentForm.deptCode" placeholder="如：DEPT001" />
        </el-form-item>
        <el-form-item label="科室名称" prop="deptName">
          <el-input v-model="departmentForm.deptName" placeholder="如：眼科门诊" />
        </el-form-item>
        <el-form-item label="科室描述">
          <el-input
            v-model="departmentForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入科室描述"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="departmentForm.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">注销</el-radio>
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
import {
  getDepartmentPage,
  addDepartment,
  updateDepartment,
  deleteDepartment,
  deactivateDepartment,
  activateDepartment,
  getDoctorCountByDeptId
} from '@/api/admin'

export default {
  name: 'Departments',
  data() {
    return {
      loading: false,
      submitLoading: false,
      pagination: {
        current: 1,
        size: 10,
        total: 0
      },
      departmentList: [],
      dialogVisible: false,
      dialogTitle: '新增科室',
      isEdit: false,
      departmentForm: {
        deptCode: '',
        deptName: '',
        description: '',
        status: 1
      },
      departmentRules: {
        deptCode: [
          { required: true, message: '请输入科室编码', trigger: 'blur' },
          { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
        ],
        deptName: [
          { required: true, message: '请输入科室名称', trigger: 'blur' },
          { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
        ]
      }
    }
  },
  created() {
    this.loadDepartmentList()
  },
  methods: {
    // 加载科室列表
    async loadDepartmentList() {
      try {
        this.loading = true
        const params = {
          current: this.pagination.current,
          size: this.pagination.size
        }
        const res = await getDepartmentPage(params)
        this.departmentList = res.data.records
        this.pagination.total = res.data.total

        // 加载每个科室的医生数量
        for (const dept of this.departmentList) {
          this.loadDoctorCount(dept)
        }
      } catch (error) {
        console.error('加载科室列表失败：', error)
      } finally {
        this.loading = false
      }
    },

    // 加载科室医生数量
    async loadDoctorCount(dept) {
      try {
        const res = await getDoctorCountByDeptId(dept.deptId)
        this.$set(dept, 'doctorCount', res.data)
      } catch (error) {
        console.error('加载医生数量失败：', error)
      }
    },

    // 分页大小改变
    handleSizeChange(size) {
      this.pagination.size = size
      this.loadDepartmentList()
    },

    // 当前页改变
    handleCurrentChange(current) {
      this.pagination.current = current
      this.loadDepartmentList()
    },

    // 新增科室
    handleAdd() {
      this.dialogTitle = '新增科室'
      this.isEdit = false
      this.resetForm()
      this.dialogVisible = true
    },

    // 编辑科室
    handleEdit(row) {
      this.dialogTitle = '编辑科室'
      this.isEdit = true
      this.departmentForm = {
        deptId: row.deptId,
        deptCode: row.deptCode,
        deptName: row.deptName,
        description: row.description,
        status: row.status
      }
      this.dialogVisible = true
    },

    // 提交表单
    handleSubmit() {
      this.$refs.departmentForm.validate(async valid => {
        if (valid) {
          try {
            this.submitLoading = true
            if (this.isEdit) {
              await updateDepartment(this.departmentForm)
              this.$message.success('更新成功')
            } else {
              await addDepartment(this.departmentForm)
              this.$message.success('新增成功')
            }
            this.dialogVisible = false
            this.loadDepartmentList()
          } catch (error) {
            console.error('提交失败：', error)
          } finally {
            this.submitLoading = false
          }
        }
      })
    },

    // 注销科室
    handleDeactivate(row) {
      if (row.doctorCount > 0) {
        this.$message.warning(`该科室下还有 ${row.doctorCount} 名医生，无法注销`)
        return
      }

      this.$confirm('确定要注销该科室吗？注销后可以重新启用。', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await deactivateDepartment(row.deptId)
          this.$message.success('注销成功')
          this.loadDepartmentList()
        } catch (error) {
          console.error('注销失败：', error)
        }
      }).catch(() => {})
    },

    // 启用科室
    handleActivate(row) {
      this.$confirm('确定要启用该科室吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'success'
      }).then(async () => {
        try {
          await activateDepartment(row.deptId)
          this.$message.success('启用成功')
          this.loadDepartmentList()
        } catch (error) {
          console.error('启用失败：', error)
        }
      }).catch(() => {})
    },

    // 删除科室
    handleDelete(row) {
      if (row.doctorCount > 0) {
        this.$message.warning(`该科室下还有 ${row.doctorCount} 名医生，无法删除`)
        return
      }

      this.$confirm('确定要删除该科室吗？删除后不可恢复！', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'error'
      }).then(async () => {
        try {
          await deleteDepartment(row.deptId)
          this.$message.success('删除成功')
          this.loadDepartmentList()
        } catch (error) {
          console.error('删除失败：', error)
        }
      }).catch(() => {})
    },

    // 重置表单
    resetForm() {
      this.departmentForm = {
        deptCode: '',
        deptName: '',
        description: '',
        status: 1
      }
      if (this.$refs.departmentForm) {
        this.$refs.departmentForm.clearValidate()
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.departments-container {
  padding: 20px;

  .action-card {
    margin-bottom: 20px;
  }

  .table-card {
    .el-table {
      margin-bottom: 20px;
    }
  }
}
</style>
