<template>
  <div class="api-list">
    <el-card shadow="never">
      <div slot="header" class="list-header">
        <span>接口设计</span>
        <el-button type="primary" size="small" icon="el-icon-plus" @click="goCreate">新建接口</el-button>
      </div>

      <div class="filter-bar">
        <el-input v-model="keyword" placeholder="服务码/中英文名称" size="small" style="width:240px" clearable @clear="fetchList" @keyup.enter.native="fetchList"></el-input>
        <el-select v-model="statusFilter" placeholder="状态" size="small" style="width:140px;margin-left:8px" clearable @change="fetchList">
          <el-option label="草稿" value="DRAFT"></el-option>
          <el-option label="待审核" value="PENDING"></el-option>
          <el-option label="已发布" value="PUBLISHED"></el-option>
          <el-option label="已驳回" value="REJECTED"></el-option>
        </el-select>
        <el-button size="small" type="primary" icon="el-icon-search" @click="fetchList">搜索</el-button>
      </div>

      <el-table :data="list" style="margin-top:12px" v-loading="loading" size="small">
        <el-table-column prop="serviceCode" label="服务码" width="120"></el-table-column>
        <el-table-column prop="serviceCnName" label="服务名称" width="180"></el-table-column>
        <el-table-column prop="serviceVersion" label="版本" width="80"></el-table-column>
        <el-table-column prop="protocol" label="协议" width="100"></el-table-column>
        <el-table-column prop="systemId" label="所属系统" width="120"></el-table-column>
        <el-table-column label="状态" width="90">
          <template slot-scope="scope">
            <el-tag :type="statusType(scope.row.status)" size="mini">{{ statusLabel(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="updatedTime" label="更新时间" width="160"></el-table-column>
        <el-table-column label="操作" width="200">
          <template slot-scope="scope">
            <el-button type="text" size="mini" @click="goEdit(scope.row.id)">编辑</el-button>
            <el-button type="text" size="mini" @click="goHistory(scope.row.id)">版本</el-button>
            <el-button type="text" size="mini" @click="doExport(scope.row)">导出</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        style="margin-top:16px;text-align:right"
        background
        layout="total, sizes, prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page="pageNum"
        :page-sizes="[10, 20, 50]"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </el-card>
  </div>
</template>

<script>
import request from '@/utils/request';

export default {
  name: 'ApiList',
  data() {
    return {
      keyword: '',
      statusFilter: '',
      list: [],
      loading: false,
      pageNum: 1,
      pageSize: 10,
      total: 0
    }
  },
  created() { this.fetchList() },
  methods: {
    async fetchList() {
      this.loading = true
      try {
        const params = { pageNum: this.pageNum, pageSize: this.pageSize }
        if (this.keyword) params.keyword = this.keyword
        if (this.statusFilter) params.status = this.statusFilter
        const res = await request.get('/apis', { params })
        if (res.data && res.data.records) {
          this.list = res.data.records
          this.total = res.data.total
        } else {
          this.list = res.data || []
          this.total = this.list.length
        }
      } finally {
        this.loading = false
      }
    },
    handlePageChange(page) {
      this.pageNum = page
      this.fetchList()
    },
    handleSizeChange(size) {
      this.pageSize = size
      this.pageNum = 1
      this.fetchList()
    },
    statusLabel(s) {
      const m = { DRAFT: '草稿', PENDING: '待审核', PUBLISHED: '已发布', REJECTED: '已驳回' }
      return m[s] || s
    },
    statusType(s) {
      const m = { DRAFT: 'info', PENDING: 'warning', PUBLISHED: 'success', REJECTED: 'danger' }
      return m[s] || 'info'
    },
    goCreate() { this.$router.push('/apis/create') },
    goEdit(id) { this.$router.push(`/apis/${id}/edit`) },
    goHistory(id) { this.$router.push(`/apis/${id}/history`) },
    async doExport(row) {
      try {
        const res = await request.get(`/apis/${row.id}/export`, { responseType: 'blob' })
        const url = window.URL.createObjectURL(new Blob([res.data]))
        const a = document.createElement('a')
        a.href = url
        a.download = `${row.serviceEnName || '接口'}_导出.xlsx`
        a.click()
        window.URL.revokeObjectURL(url)
      } catch (e) {
        this.$message.error('导出失败')
      }
    }
  }
}
</script>

<style scoped>
.list-header { display:flex; justify-content:space-between; align-items:center }
.filter-bar { margin-top:12px }
</style>
