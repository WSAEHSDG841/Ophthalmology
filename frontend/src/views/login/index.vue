<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <h2>博爱眼科患者诊疗管理系统</h2>
        <p>Ophthalmology Management System</p>
      </div>
      <el-form ref="loginForm" :model="loginForm" :rules="loginRules" class="login-form">
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            prefix-icon="el-icon-user"
            clearable
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="el-icon-lock"
            show-password
            @keyup.enter.native="handleLogin"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            :loading="loading"
            class="login-button"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
      </el-form>
      <div class="quick-login">
        <div class="quick-login-buttons">
          <el-button size="small" @click="quickLogin('admin')">院长</el-button>
          <el-button size="small" @click="quickLogin('doctor1')">医生</el-button>
          <el-button size="small" @click="quickLogin('patient1')">患者</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { login } from '@/api/auth'

export default {
  name: 'Login',
  data() {
    return {
      loginForm: {
        username: '',
        password: ''
      },
      loginRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' }
        ]
      },
      loading: false
    }
  },
  methods: {
    handleLogin() {
      this.$refs.loginForm.validate(async valid => {
        if (valid) {
          try {
            this.loading = true
            // 调用登录接口
            const res = await login(this.loginForm)

            // 保存 Token 和用户信息
            this.$store.dispatch('user/login', {
              token: res.data.token,
              userInfo: res.data.userInfo
            })

            this.$message.success('登录成功')

            // 根据角色类型跳转到不同页面
            const roleType = res.data.userInfo.roleType
            const routeMap = {
              1: '/patient/appointment',
              2: '/doctor/patients',
              3: '/technician/examinations',
              4: '/reception/registration',
              5: '/admin/employees'
            }

            this.$router.push(routeMap[roleType] || '/')
          } catch (error) {
            console.error('登录失败：', error)
          } finally {
            this.loading = false
          }
        }
      })
    },
    async quickLogin(username) {
      // 保留按钮但不再自动填充账号密码或直接登录
      this.$message.info('请手动输入账号密码后登录')
    }
  }
}
</script>

<style lang="scss" scoped>
.login-container {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  justify-content: center;
  align-items: center;

  .login-box {
    width: 450px;
    padding: 40px;
    background: #fff;
    border-radius: 10px;
    box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);

    .login-header {
      text-align: center;
      margin-bottom: 40px;

      h2 {
        font-size: 24px;
        color: #303133;
        margin-bottom: 10px;
      }

      p {
        font-size: 14px;
        color: #909399;
      }
    }

    .login-form {
      .login-button {
        width: 100%;
        margin-top: 10px;
      }
    }

    .quick-login {
      margin-top: 20px;
      padding-top: 10px;
      border-top: 1px solid #ebeef5;

      .quick-login-buttons {
        display: flex;
        justify-content: space-between;
        gap: 8px;
      }
    }
  }
}
</style>
