import axios from 'axios';
import { MessageBox } from 'element-ui';

const request = axios.create({
  baseURL: '/api',
  timeout: 30000
});

// 请求拦截器 — 注入 JWT token
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token;
    }
    return config;
  },
  error => Promise.reject(error)
);

// 响应拦截器 — 统一错误处理
request.interceptors.response.use(
  response => {
    const res = response.data;
    if (res.code !== 200) {
      MessageBox.alert(res.message || '请求失败', '提示', { type: 'error' });
      return Promise.reject(new Error(res.message));
    }
    return res;
  },
  error => {
    if (error.response) {
      if (error.response.status === 401) {
        localStorage.removeItem('token');
        localStorage.removeItem('user');
        window.location.href = '/login';
      } else {
        MessageBox.alert('网络异常，请稍后重试', '提示', { type: 'error' });
      }
    }
    return Promise.reject(error);
  }
);

export default request;
