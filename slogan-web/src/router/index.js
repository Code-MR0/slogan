import Vue from 'vue';
import VueRouter from 'vue-router';
import MainLayout from '@/views/MainLayout.vue';

Vue.use(VueRouter);

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', noAuth: true }
  },
  {
    path: '/',
    component: MainLayout,
    redirect: '/home',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/Home.vue'),
        meta: { title: '工作台' }
      },
      {
        path: 'data-items',
        name: 'DataItems',
        component: () => import('@/views/DataItems.vue'),
        meta: { title: '标准数据项' }
      },
      {
        path: 'tables',
        name: 'TableList',
        component: () => import('@/views/TableList.vue'),
        meta: { title: '表设计' }
      },
      {
        path: 'tables/create',
        name: 'TableCreate',
        component: () => import('@/views/TableEdit.vue'),
        meta: { title: '新建表' }
      },
      {
        path: 'tables/:id/edit',
        name: 'TableEdit',
        component: () => import('@/views/TableEdit.vue'),
        meta: { title: '编辑表设计' }
      },
      {
        path: 'apis',
        name: 'ApiList',
        component: () => import('@/views/ApiList.vue'),
        meta: { title: '接口设计' }
      },
      {
        path: 'apis/create',
        name: 'ApiCreate',
        component: () => import('@/views/ApiEdit.vue'),
        meta: { title: '新建接口' }
      },
      {
        path: 'apis/:id/edit',
        name: 'ApiEdit',
        component: () => import('@/views/ApiEdit.vue'),
        meta: { title: '编辑接口设计' }
      },
      {
        path: 'apis/:id/history',
        name: 'ApiHistory',
        component: () => import('@/views/VersionHistory.vue'),
        meta: { title: '接口版本管理' }
      },
      {
        path: 'tables/:id/history',
        name: 'TableHistory',
        component: () => import('@/views/VersionHistory.vue'),
        meta: { title: '表版本管理' }
      },
      {
        path: 'review',
        name: 'Review',
        component: () => import('@/views/ReviewCenter.vue'),
        meta: { title: '审核中心' }
      },
      {
        path: 'users',
        name: 'UserManagement',
        component: () => import('@/views/UserManagement.vue'),
        meta: { title: '用户管理' }
      }
    ]
  }
];

const router = new VueRouter({
  mode: 'history',
  base: '/',
  routes
});

// 路由守卫：未登录跳转登录页
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token');
  if (to.matched.some(r => r.meta.requiresAuth) && !token) {
    next('/login');
  } else if (to.path === '/login' && token) {
    next('/home');
  } else {
    next();
  }
});

export default router;
