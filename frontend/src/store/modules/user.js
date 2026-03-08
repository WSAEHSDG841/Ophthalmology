import Cookies from 'js-cookie'

const state = {
  token: Cookies.get('token') || '',
  userInfo: JSON.parse(localStorage.getItem('userInfo') || '{}')
}

const mutations = {
  SET_TOKEN(state, token) {
    state.token = token
    Cookies.set('token', token)
  },
  SET_USER_INFO(state, userInfo) {
    state.userInfo = userInfo
    localStorage.setItem('userInfo', JSON.stringify(userInfo))
  },
  CLEAR_USER(state) {
    state.token = ''
    state.userInfo = {}
    Cookies.remove('token')
    localStorage.removeItem('userInfo')
  }
}

const actions = {
  // 登录
  login({ commit }, data) {
    commit('SET_TOKEN', data.token)
    commit('SET_USER_INFO', data.userInfo)
  },
  // 登出
  logout({ commit }) {
    commit('CLEAR_USER')
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions
}
