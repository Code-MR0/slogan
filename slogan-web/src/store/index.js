import Vue from 'vue';
import Vuex from 'vuex';

Vue.use(Vuex);

export default new Vuex.Store({
  state: {
    token: localStorage.getItem('token') || '',
    user: JSON.parse(localStorage.getItem('user') || 'null'),
    currentRole: localStorage.getItem('currentRole') || ''
  },
  mutations: {
    SET_TOKEN(state, token) {
      state.token = token;
      localStorage.setItem('token', token);
    },
    SET_USER(state, user) {
      state.user = user;
      localStorage.setItem('user', JSON.stringify(user));
    },
    SET_CURRENT_ROLE(state, role) {
      state.currentRole = role;
      localStorage.setItem('currentRole', role);
    },
    LOGOUT(state) {
      state.token = '';
      state.user = null;
      state.currentRole = '';
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      localStorage.removeItem('currentRole');
    }
  },
  getters: {
    isLoggedIn: state => !!state.token,
    user: state => state.user,
    currentRole: state => state.currentRole,
    canAdmin: state => state.currentRole === 'admin',
    canDesign: state => state.currentRole === 'developer' || state.currentRole === 'admin',
    canReview: state => state.currentRole === 'reviewer',
    userRoles: state => {
      if (state.user && state.user.roles) return state.user.roles;
      return [];
    }
  }
});
