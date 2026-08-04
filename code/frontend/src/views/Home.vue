<template>
  <div class="home">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">标准数据项</div>
          <div class="stat-value">{{ stats.dataItems }}</div>
          <div class="stat-sub">个标准字段</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">表设计</div>
          <div class="stat-value">{{ stats.tables }}</div>
          <div class="stat-sub">张表</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">待审核(表)</div>
          <div class="stat-value" style="color:#E6A23C">{{ stats.pending }}</div>
          <div class="stat-sub">张表待审核</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">接口设计</div>
          <div class="stat-value">{{ stats.apis }}</div>
          <div class="stat-sub">个接口</div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">接口待审核</div>
          <div class="stat-value" style="color:#E6A23C">{{ stats.pendingApis }}</div>
          <div class="stat-sub">个接口待审核</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top:20px">
      <h4>🔧 快捷操作</h4>
      <div style="margin-top:12px;display:flex;gap:12px">
        <el-button v-if="canDesign" type="primary" icon="el-icon-plus" @click="$router.push('/tables/create')">
          新建表设计
        </el-button>
        <el-button v-if="canDesign" icon="el-icon-document" @click="$router.push('/tables')">
          浏览表设计
        </el-button>
        <el-button v-if="canDesign" type="success" icon="el-icon-plus" @click="$router.push('/apis/create')">
          新建接口设计
        </el-button>
        <el-button v-if="canDesign" icon="el-icon-s-grid" @click="$router.push('/apis')">
          浏览接口设计
        </el-button>
        <el-button icon="el-icon-s-data" @click="$router.push('/data-items')">
          浏览标准数据项
        </el-button>
        <el-button v-if="canReview" type="warning" icon="el-icon-s-check" @click="$router.push('/review')">
          审核中心
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script>
import request from '@/utils/request';

export default {
  name: 'Home',
  data() {
    return {
      stats: { dataItems: '-', tables: '-', pending: '-', apis: '-', pendingApis: '-' }
    };
  },
  computed: {
    canDesign() { return this.$store.getters.canDesign; },
    canReview() { return this.$store.getters.canReview; }
  },
  created() {
    this.fetchStats();
  },
  methods: {
    fetchStats() {
      request.get('/home/stats').then(res => {
        if (res.data) this.stats = res.data;
      }).catch(() => {});
    }
  }
};
</script>

<style scoped>
.stat-card { text-align: center; }
.stat-label { font-size: 14px; color: #909399; }
.stat-value { font-size: 32px; font-weight: bold; color: #303133; margin: 8px 0; }
.stat-sub { font-size: 12px; color: #909399; }
</style>
