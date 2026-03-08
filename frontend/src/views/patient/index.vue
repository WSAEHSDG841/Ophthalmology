<template>
  <div class="patient-container">
    <el-container>
      <el-header>
        <div class="header-content">
          <h2>博爱眼科 - 患者端</h2>
          <div class="user-info">
            <span>{{ userInfo.realName }}</span>
            <el-button type="text" @click="handleLogout">退出</el-button>
          </div>
        </div>
      </el-header>
      <el-container>
        <el-aside width="200px">
          <el-menu :default-active="$route.path" router>
            <el-menu-item index="/patient/appointment">
              <i class="el-icon-date"></i>
              <span>在线预约</span>
            </el-menu-item>
            <el-menu-item index="/patient/records">
              <i class="el-icon-document"></i>
              <span>诊疗记录</span>
            </el-menu-item>
            <el-menu-item index="/patient/payment">
              <i class="el-icon-wallet"></i>
              <span>在线缴费</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
        <el-main>
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'
import { logout } from '@/api/auth'

export default {
  name: 'PatientLayout',
  computed: {
    ...mapGetters(['userInfo'])
  },
  methods: {
    async handleLogout() {
      try {
        await logout()
        this.$store.dispatch('user/logout')
        this.$message.success('退出成功')
        this.$router.push('/login')
      } catch (error) {
        console.error('退出失败：', error)
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.patient-container {
  width: 100%;
  height: 100%;

  .el-header {
    background-color: #409EFF;
    color: #fff;
    line-height: 60px;

    .header-content {
      display: flex;
      justify-content: space-between;
      align-items: center;

      h2 {
        margin: 0;
        font-size: 20px;
      }

      .user-info {
        span {
          margin-right: 15px;
        }

        .el-button {
          color: #fff;
        }
      }
    }
  }

  .el-aside {
    background-color: #f5f5f5;
  }

  .el-main {
    background-color: #fff;
  }
}
</style>
