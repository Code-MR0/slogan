<template>
  <div class="review-center">
    <el-card>
      <div slot="header" class="card-header">
        <span>审核中心 — 待审核列表</span>
      </div>

      <el-table :data="pendingList" stripe border v-loading="loading">
        <el-table-column prop="tableCode" label="库表编号" width="130"></el-table-column>
        <el-table-column prop="tableEnName" label="表英文名" width="150"></el-table-column>
        <el-table-column prop="tableCnName" label="表中文名" min-width="150"></el-table-column>
        <el-table-column prop="dbType" label="数据库类型" width="100"></el-table-column>
        <el-table-column prop="updatedTime" label="提交时间" width="160"></el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template slot-scope="scope">
            <el-button type="success" size="small" icon="el-icon-check" @click="approve(scope.row)">通过</el-button>
            <el-button type="danger" size="small" icon="el-icon-close" @click="reject(scope.row)">驳回</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 审核通过确认弹窗 -->
    <el-dialog title="审核通过" :visible.sync="approveVisible" width="450px">
      <p>确定审核通过表 <strong>{{ currentItem.tableCnName }}</strong> ({{ currentItem.tableCode }})？</p>
      <el-input
        v-model="approveComment"
        type="textarea"
        :rows="3"
        placeholder="审核意见（选填）"
      ></el-input>
      <div slot="footer">
        <el-button @click="approveVisible = false">取消</el-button>
        <el-button type="success" @click="doApprove" :loading="submitting">确认通过</el-button>
      </div>
    </el-dialog>

    <!-- 审核驳回弹窗 -->
    <el-dialog title="审核驳回" :visible.sync="rejectVisible" width="450px">
      <p>驳回表 <strong>{{ currentItem.tableCnName }}</strong> ({{ currentItem.tableCode }})，请填写驳回理由：</p>
      <el-input
        v-model="rejectComment"
        type="textarea"
        :rows="4"
        placeholder="驳回理由（必填）"
      ></el-input>
      <div slot="footer">
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" @click="doReject" :loading="submitting" :disabled="!rejectComment.trim()">确认驳回</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/utils/request';

export default {
  name: 'ReviewCenter',
  data() {
    return {
      pendingList: [],
      loading: false,
      submitting: false,
      approveVisible: false,
      rejectVisible: false,
      currentItem: {},
      approveComment: '',
      rejectComment: ''
    };
  },
  created() {
    this.fetchPending();
  },
  methods: {
    fetchPending() {
      this.loading = true;
      request.get('/review/pending').then(res => {
        this.pendingList = res.data || [];
      }).finally(() => { this.loading = false; });
    },
    approve(row) {
      this.currentItem = row;
      this.approveComment = '';
      this.approveVisible = true;
    },
    doApprove() {
      this.submitting = true;
      request.post(`/review/${this.currentItem.id}/approve`, null, {
        params: { comment: this.approveComment }
      }).then(() => {
        this.$message.success('审核通过，已生成新版本');
        this.approveVisible = false;
        this.fetchPending();
      }).finally(() => { this.submitting = false; });
    },
    reject(row) {
      this.currentItem = row;
      this.rejectComment = '';
      this.rejectVisible = true;
    },
    doReject() {
      if (!this.rejectComment.trim()) {
        this.$message.warning('请填写驳回理由');
        return;
      }
      this.submitting = true;
      request.post(`/review/${this.currentItem.id}/reject`, null, {
        params: { comment: this.rejectComment }
      }).then(() => {
        this.$message.success('已驳回');
        this.rejectVisible = false;
        this.fetchPending();
      }).finally(() => { this.submitting = false; });
    }
  }
};
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
