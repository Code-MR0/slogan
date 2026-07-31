<template>
  <el-container class="layout">
    <!-- 侧栏 -->
    <el-aside :width="isCollapse ? '64px' : '200px'" class="aside">
      <div class="logo" @click="goHome">
        <span v-if="!isCollapse">📋 设计平台</span>
        <span v-else>📋</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        router
      >
        <el-menu-item index="/home">
          <i class="el-icon-s-home"></i>
          <span slot="title">工作台</span>
        </el-menu-item>

        <!-- 标准数据项 — 所有人可见 -->
        <el-menu-item index="/data-items">
          <i class="el-icon-s-data"></i>
          <span slot="title">标准数据项</span>
        </el-menu-item>

        <!-- 表设计 — developer / admin -->
        <el-menu-item v-if="canDesign" index="/tables">
          <i class="el-icon-s-grid"></i>
          <span slot="title">表设计</span>
        </el-menu-item>

        <!-- 接口设计 — developer -->
        <el-menu-item v-if="canDesign" index="/apis">
          <i class="el-icon-connection"></i>
          <span slot="title">接口设计</span>
        </el-menu-item>

        <!-- 审核中心 — reviewer -->
        <el-menu-item v-if="canReview" index="/review">
          <i class="el-icon-s-check"></i>
          <span slot="title">审核中心</span>
        </el-menu-item>

        <!-- 用户管理 — admin -->
        <el-menu-item v-if="canAdmin" index="/users">
          <i class="el-icon-s-custom"></i>
          <span slot="title">用户管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <!-- 头部 -->
      <el-header class="header">
        <div class="header-left">
          <i
            :class="isCollapse ? 'el-icon-s-unfold' : 'el-icon-s-fold'"
            class="collapse-btn"
            @click="isCollapse = !isCollapse"
          ></i>
          <span class="title">{{ pageTitle }}</span>
        </div>
        <div class="header-right">
          <!-- 角色切换（多角色用户才显示） -->
          <el-dropdown v-if="userRoles.length > 1" @command="handleSwitchRole" trigger="click">
            <span class="role-tag">
              <el-tag size="small" type="warning">{{ roleLabel }}</el-tag>
              <i class="el-icon-arrow-down el-icon--right"></i>
            </span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item
                v-for="r in userRoles"
                :key="r"
                :command="r"
                :class="{ 'is-active': r === currentRole }"
              >
                {{ roleMap[r] || r }}
                <i v-if="r === currentRole" class="el-icon-check"></i>
              </el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
          <span v-else class="role-tag">
            <el-tag size="small" type="warning">{{ roleLabel }}</el-tag>
          </span>
          <span class="user-name">{{ userName }}</span>
          <el-button type="text" @click="handleLogout">退出</el-button>
        </div>
      </el-header>

      <!-- 内容区 -->
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
import request from '@/utils/request';

const roleMap = {
  admin: '管理员',
  developer: '开发工程师',
  reviewer: '审核员'
};

export default {
  name: 'MainLayout',
  data() {
    return {
      isCollapse: false,
      roleMap
    };
  },
  computed: {
    userName() {
      const user = this.$store.getters.user;
      return user ? user.name || user.username : '';
    },
    userRoles() {
      return this.$store.getters.userRoles;
    },
    currentRole() {
      return this.$store.getters.currentRole;
    },
    roleLabel() {
      return roleMap[this.currentRole] || this.currentRole;
    },
    canAdmin() {
      return this.$store.getters.canAdmin;
    },
    canDesign() {
      return this.$store.getters.canDesign;
    },
    canReview() {
      return this.$store.getters.canReview;
    },
    activeMenu() {
      return this.$route.path;
    },
    pageTitle() {
      return this.$route.meta.title || '工作台';
    }
  },
  methods: {
    goHome() {
      this.$router.push('/home');
    },
    handleSwitchRole(role) {
      if (role === this.currentRole) return;
      request.post('/auth/switch-role', { role }).then(res => {
        const data = res.data;
        this.$store.commit('SET_TOKEN', data.token);
        this.$store.commit('SET_CURRENT_ROLE', data.currentRole);
        const user = this.$store.getters.user;
        if (user) {
          user.currentRole = data.currentRole;
          this.$store.commit('SET_USER', user);
        }
        this.$message.success(`已切换为 ${roleMap[role] || role}`);
        this.$router.push('/home');
      });
    },
    handleLogout() {
      this.$confirm('确定退出登录?', '提示', { type: 'warning' }).then(() => {
        this.$store.commit('LOGOUT');
        this.$router.push('/login');
      }).catch(() => {});
    }
  }
};
</script>

<style scoped>
.layout { height: 100vh; }
.aside { background-color: #304156; overflow-y: auto; transition: width 0.3s; }
.logo { height: 60px; line-height: 60px; text-align: center; color: #fff; font-size: 16px; font-weight: bold; cursor: pointer; border-bottom: 1px solid rgba(255,255,255,0.1); overflow: hidden; white-space: nowrap; }
.logo span { padding: 0 10px; }
.header { background: #fff; border-bottom: 1px solid #e6e6e6; display: flex; align-items: center; justify-content: space-between; height: 60px; padding: 0 20px; }
.header-left { display: flex; align-items: center; }
.collapse-btn { font-size: 20px; cursor: pointer; color: #606266; margin-right: 16px; }
.collapse-btn:hover { color: #409EFF; }
.title { font-size: 16px; font-weight: 500; color: #303133; }
.header-right { display: flex; align-items: center; gap: 12px; }
.role-tag { cursor: pointer; }
.user-name { color: #606266; }
.main { background: #f0f2f5; min-height: calc(100vh - 60px); overflow-y: auto; }
.el-menu { border-right: none; }
</style>
