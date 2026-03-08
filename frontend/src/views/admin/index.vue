<template>
  <div class="admin-container">
    <el-container>
      <!-- 侧边栏 -->
      <el-aside width="200px" class="sidebar">
        <div class="logo">
          <h2>院长管理端</h2>
        </div>
        <el-menu
          :default-active="activeMenu"
          class="sidebar-menu"
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
          router
        >
          <el-menu-item index="/admin/employees">
            <i class="el-icon-user"></i>
            <span slot="title">员工管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/departments">
            <i class="el-icon-office-building"></i>
            <span slot="title">科室管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/patients">
            <i class="el-icon-user-solid"></i>
            <span slot="title">患者管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/medicines">
            <i class="el-icon-box"></i>
            <span slot="title">药品管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/financial">
            <i class="el-icon-coin"></i>
            <span slot="title">收支管理</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <!-- 主内容区 -->
      <el-container>
        <!-- 顶部导航栏 -->
        <el-header class="header">
          <div class="header-left">
            <span class="welcome">欢迎您，{{ userInfo.realName }}</span>
          </div>
          <div class="header-right">
            <el-dropdown @command="handleCommand">
              <span class="user-dropdown">
                <i class="el-icon-user-solid"></i>
                {{ userInfo.username }}
                <i class="el-icon-arrow-down el-icon--right"></i>
              </span>
              <el-dropdown-menu slot="dropdown">
                <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </el-dropdown>
          </div>
        </el-header>

        <!-- 内容区 -->
        <el-main class="main-content">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'

export default {
  name: 'Admin',
  computed: {
    ...mapGetters(['userInfo']),
    activeMenu() {
      return this.$route.path
    }
  },
  created() {
    // 如果访问的是 /admin，默认跳转到员工管理
    if (this.$route.path === '/admin' || this.$route.path === '/admin/') {
      this.$router.replace('/admin/employees')
    }
  },
  methods: {
    handleCommand(command) {
      if (command === 'logout') {
        this.$confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$store.dispatch('logout')
          this.$router.push('/login')
          this.$message.success('退出成功')
        }).catch(() => {})
      } else if (command === 'profile') {
        this.$message.info('个人信息功能开发中')
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.admin-container {
  height: 100vh;
  overflow: hidden;

  .el-container {
    height: 100%;
  }

  .sidebar {
    background-color: #304156;
    height: 100vh;
    overflow-y: auto;

    .logo {
      height: 60px;
      line-height: 60px;
      text-align: center;
      background-color: #2b3a4a;
      color: #fff;
      font-size: 18px;
      font-weight: bold;

      h2 {
        margin: 0;
        font-size: 18px;
      }
    }

    .sidebar-menu {
      border-right: none;

      .el-menu-item {
        &:hover {
          background-color: #263445 !important;
        }

        i {
          margin-right: 8px;
        }
      }
    }
  }

  .header {
    background-color: #fff;
    box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 0 20px;

    .header-left {
      .welcome {
        font-size: 16px;
        color: #333;
      }
    }

    .header-right {
      .user-dropdown {
        cursor: pointer;
        color: #333;
        font-size: 14px;

        &:hover {
          color: #409EFF;
        }

        i {
          margin-left: 5px;
        }
      }
    }
  }

  .main-content {
    background-color: #f0f2f5;
    overflow-y: auto;
  }
}

// 滚动条样式
.sidebar::-webkit-scrollbar {
  width: 6px;
}

.sidebar::-webkit-scrollbar-thumb {
  background-color: rgba(255, 255, 255, 0.2);
  border-radius: 3px;
}

.sidebar::-webkit-scrollbar-track {
  background-color: transparent;
}
</style>
