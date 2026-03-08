<template>
  <div class="technician-layout">
    <!-- 侧边栏 -->
    <el-aside width="200px" class="sidebar">
      <div class="logo">
        <h3>技师工作台</h3>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        router
      >
        <el-menu-item index="/technician/examinations">
          <i class="el-icon-document"></i>
          <span slot="title">检查管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 主内容区 -->
    <el-container class="main-container">
      <!-- 顶部导航栏 -->
      <el-header class="header">
        <div class="header-content">
          <span class="title">博爱眼科患者诊疗管理系统 - 技师端</span>
          <div class="user-info">
            <el-dropdown @command="handleCommand">
              <span class="user-name">
                技师 <i class="el-icon-arrow-down"></i>
              </span>
              <el-dropdown-menu slot="dropdown">
                <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </el-dropdown>
          </div>
        </div>
      </el-header>

      <!-- 内容区域 -->
      <el-main class="content">
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<script>
export default {
  name: 'TechnicianLayout',
  computed: {
    activeMenu() {
      return this.$route.path
    }
  },
  mounted() {
    // 默认跳转到检查管理页面
    if (this.$route.path === '/technician' || this.$route.path === '/technician/') {
      this.$router.replace('/technician/examinations')
    }
  },
  methods: {
    handleCommand(command) {
      if (command === 'logout') {
        this.handleLogout()
      } else if (command === 'profile') {
        this.$message.info('个人信息功能开发中')
      }
    },
    async handleLogout() {
      try {
        // 清除本地存储
        this.$store.dispatch('user/logout')
        this.$message.success('退出成功')
        this.$router.push('/login')
      } catch (error) {
        console.error('退出失败：', error)
        this.$message.error('退出失败')
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.technician-layout {
  display: flex;
  height: 100vh;
  background-color: #f0f2f5;

  .sidebar {
    background-color: #304156;
    box-shadow: 2px 0 6px rgba(0, 21, 41, 0.35);

    .logo {
      height: 60px;
      display: flex;
      align-items: center;
      justify-content: center;
      background-color: #2b3a4a;

      h3 {
        color: #fff;
        margin: 0;
        font-size: 18px;
      }
    }

    .sidebar-menu {
      border-right: none;
    }
  }

  .main-container {
    flex: 1;
    display: flex;
    flex-direction: column;

    .header {
      background-color: #fff;
      box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
      padding: 0 20px;

      .header-content {
        display: flex;
        justify-content: space-between;
        align-items: center;
        height: 100%;

        .title {
          font-size: 18px;
          font-weight: 500;
          color: #333;
        }

        .user-info {
          .user-name {
            cursor: pointer;
            color: #606266;

            &:hover {
              color: #409EFF;
            }
          }
        }
      }
    }

    .content {
      flex: 1;
      overflow-y: auto;
      background-color: #f0f2f5;
    }
  }
}
</style>
