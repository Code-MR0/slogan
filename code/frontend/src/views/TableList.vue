<template>
  <div class="table-list">
    <el-card>
      <div slot="header" class="card-header">
        <span>表设计列表</span>
        <el-button type="primary" size="small" icon="el-icon-plus" @click="$router.push('/tables/create')">
          新建表
        </el-button>
      </div>

      <!-- 搜索栏 -->
      <el-form :inline="true" size="small" style="margin-bottom:12px">
        <el-form-item label="搜索">
          <el-input
            v-model="searchKeyword"
            placeholder="表名/编号"
            clearable
            @keyup.enter.native="fetchList"
            @clear="fetchList"
          ></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchStatus" clearable placeholder="全部" @change="fetchList">
            <el-option label="草稿" value="DRAFT"></el-option>
            <el-option label="待审核" value="PENDING"></el-option>
            <el-option label="已发布" value="PUBLISHED"></el-option>
            <el-option label="已驳回" value="REJECTED"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="fetchList">搜索</el-button>
        </el-form-item>
      </el-form>

      <!-- 表格 -->
      <el-table :data="tables" stripe border v-loading="loading" @row-click="goEdit">
        <el-table-column prop="tableCode" label="库表编号" width="130"></el-table-column>
        <el-table-column prop="tableEnName" label="表英文名" width="150"></el-table-column>
        <el-table-column prop="tableCnName" label="表中文名" min-width="150"></el-table-column>
        <el-table-column prop="dbType" label="数据库类型" width="100"></el-table-column>
        <el-table-column label="状态" width="90">
          <template slot-scope="scope">
            <el-tag :type="statusType(scope.row.status)" size="small">{{ statusLabel(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="version" label="版本" width="80"></el-table-column>
        <el-table-column prop="updatedTime" label="更新时间" width="160"></el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" size="small" icon="el-icon-edit" @click.stop="goEdit(scope.row)">编辑</el-button>
            <el-button
              v-if="scope.row.status === 'DRAFT' || scope.row.status === 'REJECTED'"
              type="text" size="small" icon="el-icon-s-promotion"
              @click.stop="submitReview(scope.row)"
            >提交审核</el-button>
            <el-button type="text" size="small" icon="el-icon-document" @click.stop="showDDL(scope.row)">DDL</el-button>
            <el-button type="text" size="small" icon="el-icon-download" @click.stop="exportTable(scope.row)">导出</el-button>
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

    <!-- DDL 预览弹窗 -->
    <el-dialog title="DDL 预览" :visible.sync="ddlVisible" width="700px">
      <el-form inline size="small">
        <el-form-item label="数据库类型">
          <el-radio-group v-model="ddlDbType" @change="loadDDL">
            <el-radio-button label="MYSQL">MySQL</el-radio-button>
            <el-radio-button label="ORACLE">Oracle</el-radio-button>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <pre class="ddl-code"><code>{{ ddlContent }}</code></pre>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/utils/request';

const statusMap = { DRAFT: '草稿', PENDING: '待审核', PUBLISHED: '已发布', REJECTED: '已驳回' };
const statusTypeMap = { DRAFT: 'info', PENDING: 'warning', PUBLISHED: 'success', REJECTED: 'danger' };

export default {
  name: 'TableList',
  data() {
    return {
      searchKeyword: '',
      searchStatus: '',
      tables: [],
      loading: false,
      ddlVisible: false,
      ddlDbType: 'MYSQL',
      ddlContent: '',
      ddlDesignId: null,
      // 分页
      pageNum: 1,
      pageSize: 10,
      total: 0
    };
  },
  created() {
    this.fetchList();
  },
  methods: {
    fetchList() {
      this.loading = true;
      const params = { pageNum: this.pageNum, pageSize: this.pageSize };
      if (this.searchKeyword) params.keyword = this.searchKeyword;
      if (this.searchStatus) params.status = this.searchStatus;
      request.get('/tables', { params }).then(res => {
        // 兼容两种格式: 分页返回 { records, total }, 全量返回数组
        if (res.data && res.data.records) {
          this.tables = res.data.records;
          this.total = res.data.total;
        } else {
          this.tables = res.data || [];
          this.total = this.tables.length;
        }
      }).finally(() => { this.loading = false; });
    },
    handlePageChange(page) {
      this.pageNum = page;
      this.fetchList();
    },
    handleSizeChange(size) {
      this.pageSize = size;
      this.pageNum = 1;
      this.fetchList();
    },
    statusLabel(s) { return statusMap[s] || s; },
    statusType(s) { return statusTypeMap[s] || 'info'; },
    goEdit(row) {
      this.$router.push(`/tables/${row.id}/edit`);
    },
    submitReview(row) {
      this.$confirm(`确定将表「${row.tableCnName}」提交审核？提交后将不可编辑。`, '确认提交', { type: 'warning' })
        .then(() => {
          request.post(`/tables/${row.id}/submit-review`).then(() => {
            this.$message.success('已提交审核');
            this.fetchList();
          });
        }).catch(() => {});
    },
    showDDL(row) {
      this.ddlDesignId = row.id;
      this.ddlDbType = row.dbType || 'MYSQL';
      this.ddlVisible = true;
      this.loadDDL();
    },
    loadDDL() {
      if (!this.ddlDesignId) return;
      request.get(`/tables/${this.ddlDesignId}/ddl`, { params: { dbType: this.ddlDbType } }).then(res => {
        this.ddlContent = res.data || '';
      });
    },
    exportTable(row) {
      window.open(`/api/tables/${row.id}/export`, '_blank');
    }
  }
};
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
.ddl-code { background: #1e1e1e; color: #d4d4d4; padding: 16px; border-radius: 4px; overflow-x: auto; white-space: pre; font-size: 13px; line-height: 1.5; max-height: 400px; }
.ddl-code code { font-family: Consolas, Monaco, 'Courier New', monospace; }
</style>
