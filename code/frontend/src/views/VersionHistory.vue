<template>
  <div class="version-history">
    <div class="header">
      <el-button icon="el-icon-arrow-left" size="small" @click="goBack">返回</el-button>
      <span class="title">版本管理 — {{ entityName }}</span>
    </div>

    <el-row :gutter="16">
      <!-- 左侧：版本列表 -->
      <el-col :span="8">
        <el-card shadow="never">
          <div slot="header">历史版本</div>
          <el-table :data="versions" size="small" highlight-current-row @current-change="selectVersion" v-loading="loadingVersions">
            <el-table-column prop="version" label="版本" width="80"></el-table-column>
            <el-table-column prop="createdTime" label="时间" width="160"></el-table-column>
            <el-table-column label="操作" width="60">
              <template slot-scope="scope">
                <el-button type="text" size="mini" @click="doRollback(scope.row)">回滚</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <!-- 右侧：版本详情 或 Diff -->
      <el-col :span="16">
        <el-tabs v-model="rightTab">
          <el-tab-pane label="详情" name="detail">
            <el-card shadow="never" v-if="selectedVersion">
              <div slot="header">版本 {{ selectedVersion.version }}</div>
              <pre style="white-space:pre-wrap;font-size:12px;max-height:400px;overflow:auto">{{ selectedVersion.snapshotJson }}</pre>
            </el-card>
            <el-card shadow="never" v-else>
              <p style="color:#909399">选择一个版本查看详情，或选择两个版本进行对比</p>
            </el-card>
          </el-tab-pane>
          <el-tab-pane label="Diff 对比" name="diff">
            <div style="margin-bottom:8px">
              <el-select v-model="diffVer1" placeholder="版本A" size="small" style="width:120px">
                <el-option v-for="v in versions" :key="v.id" :label="v.version" :value="v.id"></el-option>
              </el-select>
              <span style="margin:0 8px">vs</span>
              <el-select v-model="diffVer2" placeholder="版本B" size="small" style="width:120px">
                <el-option v-for="v in versions" :key="v.id" :label="v.version" :value="v.id"></el-option>
              </el-select>
              <el-button size="small" type="primary" @click="doDiff" :loading="diffLoading" style="margin-left:8px">对比</el-button>
            </div>
            <el-card shadow="never" v-if="diffResult">
              <div v-if="diffResult.added && diffResult.added.length > 0">
                <h4 style="color:#67C23A">新增字段 ({{ diffResult.added.length }})</h4>
                <div v-for="f in diffResult.added" :key="'a'+f.fieldEnName" style="padding:4px;background:#f0f9eb;margin-bottom:2px">
                  + {{ f.fieldEnName }} ({{ f.fieldCnName }}) — {{ f.dataFormat }}
                </div>
              </div>
              <div v-if="diffResult.removed && diffResult.removed.length > 0" style="margin-top:12px">
                <h4 style="color:#F56C6C">删除字段 ({{ diffResult.removed.length }})</h4>
                <div v-for="f in diffResult.removed" :key="'r'+f.fieldEnName" style="padding:4px;background:#fef0f0;margin-bottom:2px">
                  - {{ f.fieldEnName }} ({{ f.fieldCnName }}) — {{ f.dataFormat }}
                </div>
              </div>
              <div v-if="diffResult.modified && diffResult.modified.length > 0" style="margin-top:12px">
                <h4 style="color:#E6A23C">修改字段 ({{ diffResult.modified.length }})</h4>
                <div v-for="m in diffResult.modified" :key="'m'+m.fieldEnName" style="padding:4px;background:#fdf6ec;margin-bottom:2px">
                  ~ {{ m.fieldEnName }}:
                  <span style="color:#F56C6C;text-decoration:line-through">{{ JSON.stringify(m.before) }}</span>
                  →
                  <span style="color:#67C23A">{{ JSON.stringify(m.after) }}</span>
                </div>
              </div>
              <p v-if="(!diffResult.added || diffResult.added.length === 0) && (!diffResult.removed || diffResult.removed.length === 0) && (!diffResult.modified || diffResult.modified.length === 0)" style="color:#909399">
                两个版本无差异
              </p>
            </el-card>
          </el-tab-pane>
        </el-tabs>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import request from '@/utils/request';

export default {
  name: 'VersionHistory',
  data() {
    return {
      entityType: null,
      entityId: null,
      entityName: '',
      versions: [],
      loadingVersions: false,
      selectedVersion: null,
      rightTab: 'detail',
      diffVer1: null,
      diffVer2: null,
      diffResult: null,
      diffLoading: false
    }
  },
  computed: {
    apiPrefix() {
      return this.entityType === 'api' ? '/apis' : '/tables'
    }
  },
  async created() {
    this.entityType = this.$route.path.includes('/apis/') ? 'api' : 'table'
    this.entityId = Number(this.$route.params.id)
    await this.loadBasic()
    await this.loadVersions()
  },
  async loadBasic() {
    try {
      const res = await request.get(`${this.apiPrefix}/${this.entityId}`)
      const d = res.data
      if (d.design) {
        this.entityName = d.design.serviceCnName || d.design.serviceEnName || String(this.entityId)
      } else {
        this.entityName = this.entityType === 'api' ? '接口' : '表'
      }
    } catch (e) {}
  },
  async loadVersions() {
    this.loadingVersions = true
    try {
      const res = await request.get(`${this.apiPrefix}/${this.entityId}/versions`)
      this.versions = res.data || []
    } finally { this.loadingVersions = false }
  },
  selectVersion(v) { this.selectedVersion = v },
  async doRollback(version) {
    try {
      await this.$confirm(`确认回滚到版本 ${version.version}？将生成新版本号。`, '回滚确认', { type: 'warning' })
    } catch (e) { return }
    try {
      // 后端端点: POST /api/apis/{id}/versions/{versionId}/rollback (Task 5 新增)
      await request.post(`${this.apiPrefix}/${this.entityId}/versions/${version.id}/rollback`)
      this.$message.success('回滚成功')
      await this.loadVersions()
    } catch (e) {
      this.$message.error(e.response?.data?.message || '回滚失败')
    }
  },
  async doDiff() {
    if (!this.diffVer1 || !this.diffVer2) { this.$message.warning('请选择两个版本'); return }
    this.diffLoading = true
    try {
      const res = await request.get(`${this.apiPrefix}/${this.entityId}/versions/diff`, {
        params: { v1: this.diffVer1, v2: this.diffVer2 }
      })
      this.diffResult = res.data
    } catch (e) { this.$message.error('对比失败') }
    finally { this.diffLoading = false }
  },
  goBack() { this.$router.back() }
}
</script>

<style scoped>
.header { display:flex; align-items:center; gap:12px; margin-bottom:16px }
.title { font-size:16px; font-weight:bold }
</style>
