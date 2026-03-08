<template>
  <div class="token-test">
    <h2>Token 调试页面</h2>

    <el-card class="box-card">
      <div slot="header">
        <span>当前 Token 状态</span>
      </div>
      <div>
        <p><strong>Store Token:</strong></p>
        <el-input type="textarea" :value="storeToken" :rows="3" readonly></el-input>

        <p style="margin-top: 20px"><strong>Cookie Token:</strong></p>
        <el-input type="textarea" :value="cookieToken" :rows="3" readonly></el-input>

        <p style="margin-top: 20px"><strong>用户信息:</strong></p>
        <el-input type="textarea" :value="userInfoStr" :rows="5" readonly></el-input>
      </div>
    </el-card>

    <el-card class="box-card" style="margin-top: 20px">
      <div slot="header">
        <span>测试请求</span>
      </div>
      <div>
        <el-button type="primary" @click="testRequest">发送测试请求</el-button>
        <el-button @click="clearToken">清除 Token</el-button>

        <p style="margin-top: 20px"><strong>请求结果:</strong></p>
        <el-input type="textarea" :value="requestResult" :rows="10" readonly></el-input>
      </div>
    </el-card>
  </div>
</template>

<script>
import Cookies from 'js-cookie'
import request from '@/utils/request'

export default {
  name: 'TokenTest',
  data() {
    return {
      requestResult: '点击"发送测试请求"按钮查看结果'
    }
  },
  computed: {
    storeToken() {
      return this.$store.getters.token || '(空)'
    },
    cookieToken() {
      return Cookies.get('token') || '(空)'
    },
    userInfoStr() {
      return JSON.stringify(this.$store.getters.userInfo, null, 2)
    }
  },
  methods: {
    async testRequest() {
      try {
        this.requestResult = '正在发送请求...'

        // 测试一个需要认证的接口
        const res = await request({
          url: '/admin/employees',
          method: 'get'
        })

        this.requestResult = JSON.stringify(res, null, 2)
      } catch (error) {
        this.requestResult = `请求失败:\n${JSON.stringify({
          message: error.message,
          response: error.response ? error.response.data : null,
          stack: error.stack
        }, null, 2)}`
      }
    },
    clearToken() {
      this.$store.dispatch('user/logout')
      this.$message.success('Token 已清除')
    }
  }
}
</script>

<style lang="scss" scoped>
.token-test {
  padding: 20px;

  .box-card {
    max-width: 800px;
  }

  p {
    margin: 10px 0 5px 0;
    font-weight: bold;
  }
}
</style>
