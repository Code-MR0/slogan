<template>
  <div class="login-container">
    <div class="login-card">
      <h2>数据库与接口设计平台</h2>
      <el-form ref="loginForm" :model="form" :rules="rules" label-position="top">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" prefix-icon="el-icon-user"></el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" prefix-icon="el-icon-lock" @keyup.enter.native="handleLogin"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleLogin" style="width:100%" :loading="loading">登 录</el-button>
        </el-form-item>
      </el-form>
      <p class="hint">模拟账号：admin / zhangsan / lisi / reviewer / superuser · 密码 123456</p>
    </div>
  </div>
</template>

<script>
import request from '@/utils/request';

export default {
  name: 'Login',
  data() {
    return {
      form: { username: '', password: '' },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
      },
      loading: false
    };
  },
  methods: {
    handleLogin() {
      this.$refs.loginForm.validate(valid => {
        if (!valid) return;
        this.loading = true;
        request.post('/auth/login', this.form)
          .then(res => {
            const data = res.data;
            this.$store.commit('SET_TOKEN', data.token);
            this.$store.commit('SET_USER', {
              userId: data.userId,
              username: data.username,
              name: data.name,
              systemId: data.systemId,
              roles: data.roles,
              currentRole: data.currentRole
            });
            this.$store.commit('SET_CURRENT_ROLE', data.currentRole);
            this.$router.push('/home');
          })
          .catch(() => {
            this.loading = false;
          })
          .finally(() => {
            this.loading = false;
          });
      });
    }
  }
};
</script>

<style scoped>
.login-container { display: flex; align-items: center; justify-content: center; height: 100vh; background: linear-gradient(135deg, #304156 0%, #409EFF 100%); }
.login-card { width: 400px; background: #fff; border-radius: 8px; padding: 40px; box-shadow: 0 8px 32px rgba(0,0,0,0.2); }
.login-card h2 { text-align: center; margin-bottom: 30px; color: #303133; font-size: 22px; }
.hint { text-align: center; color: #909399; font-size: 12px; margin-top: 16px; }
</style>
