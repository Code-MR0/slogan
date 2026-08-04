<template>
  <div class="api-edit">
    <!-- 顶部操作栏 -->
    <div class="edit-header">
      <el-button icon="el-icon-arrow-left" size="small" @click="goBack">返回列表</el-button>
      <span class="edit-title">{{ isCreate ? '新建接口设计' : '编辑接口设计 — ' + basic.serviceCnName }}</span>
      <div>
        <el-button size="small" icon="el-icon-download" @click="doExport" :disabled="isCreate">导出</el-button>
        <el-button type="primary" size="small" icon="el-icon-check" @click="handleSave" :loading="saving">保存</el-button>
      </div>
    </div>

    <!-- 基本信息 -->
    <el-card shadow="never" style="margin-bottom:12px">
      <el-form :model="basic" ref="basicForm" inline size="small">
        <el-form-item label="服务码" prop="serviceCode" required>
          <el-input v-model="basic.serviceCode" placeholder="9位唯一标识" style="width:140px" :disabled="!isCreate"></el-input>
        </el-form-item>
        <el-form-item label="服务中文名" prop="serviceCnName" required>
          <el-input v-model="basic.serviceCnName" placeholder="中文名称" style="width:160px"></el-input>
        </el-form-item>
        <el-form-item label="服务英文名" prop="serviceEnName" required>
          <el-input v-model="basic.serviceEnName" placeholder="英文名称" style="width:160px"></el-input>
        </el-form-item>
        <el-form-item label="服务版本">
          <el-input v-model="basic.serviceVersion" placeholder="版本号" style="width:100px"></el-input>
        </el-form-item>
        <el-form-item label="所属组件">
          <el-input v-model="basic.componentCode" placeholder="组件" style="width:140px"></el-input>
        </el-form-item>
        <el-form-item label="服务类别">
          <el-select v-model="basic.serviceCategory" style="width:120px">
            <el-option label="组件服务" value="组件服务"></el-option>
            <el-option label="代理服务" value="代理服务"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="通讯协议">
          <el-select v-model="basic.protocol" style="width:120px">
            <el-option label="HTTP" value="HTTP"></el-option>
            <el-option label="TUXEDO" value="TUXEDO"></el-option>
            <el-option label="TCP/IP" value="TCP/IP"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="服务优先级">
          <el-input-number v-model="basic.priority" :min="1" :max="99" style="width:100px"></el-input-number>
        </el-form-item>
        <el-form-item label="流量控制">
          <el-input-number v-model="basic.flowControl" :min="0" style="width:100px"></el-input-number>
        </el-form-item>
        <el-form-item label="可冲正">
          <el-switch v-model="basic.reversible" active-value="Y" inactive-value="N"></el-switch>
        </el-form-item>
        <el-form-item label="可用状态">
          <el-switch v-model="basic.available" active-value="Y" inactive-value="N"></el-switch>
        </el-form-item>
        <br/>
        <el-form-item label="描述" style="width:100%">
          <el-input v-model="basic.description" type="textarea" :rows="2" placeholder="服务信息描述"></el-input>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 请求/响应报文设计 -->
    <el-tabs v-model="activeTab">
      <el-tab-pane label="请求报文" name="REQUEST">
        <message-designer
          :designId="designId"
          messageType="REQUEST"
          :status="basic.status"
          :apiService="apiService"
          ref="reqDesigner"
        />
      </el-tab-pane>
      <el-tab-pane label="响应报文" name="RESPONSE">
        <message-designer
          :designId="designId"
          messageType="RESPONSE"
          :status="basic.status"
          :apiService="apiService"
          ref="respDesigner"
        />
      </el-tab-pane>
      <el-tab-pane label="操作历史" name="HISTORY">
        <el-table :data="operationLogs" size="small" v-loading="logsLoading">
          <el-table-column prop="operationType" label="操作类型" width="110"></el-table-column>
          <el-table-column prop="operatorId" label="操作人ID" width="100"></el-table-column>
          <el-table-column prop="operationDesc" label="说明"></el-table-column>
          <el-table-column prop="operatedTime" label="时间" width="170"></el-table-column>
        </el-table>
        <p v-if="!logsLoading && operationLogs.length === 0" style="color:#909399;text-align:center;padding:20px">
          暂无操作记录
        </p>
      </el-tab-pane>
    </el-tabs>

    <!-- 底部提交审核 -->
    <div style="margin-top:12px;text-align:right" v-if="!isCreate">
      <el-button type="warning" size="small" icon="el-icon-s-promotion"
        @click="submitReview"
        :disabled="basic.status !== 'DRAFT' && basic.status !== 'REJECTED'"
        :loading="submitting">
        提交审核
      </el-button>
    </div>
  </div>
</template>

<script>
import request from '@/utils/request';
import MessageDesigner from './MessageDesigner.vue'

export default {
  name: 'ApiEdit',
  components: { MessageDesigner },
  data() {
    return {
      designId: null,
      isCreate: true,
      activeTab: 'REQUEST',
      saving: false,
      submitting: false,
      basic: {
        serviceCode: '', serviceCnName: '', serviceEnName: '', serviceVersion: '',
        componentCode: '', serviceCategory: '组件服务', protocol: 'HTTP',
        priority: 1, flowControl: 100, reversible: 'N', available: 'Y',
        description: '', status: 'DRAFT'
      },
      // 操作历史 (Task 11)
      operationLogs: [],
      logsLoading: false
    }
  },
  watch: {
    activeTab(val) {
      if (val === 'HISTORY' && this.designId) this.loadOperationLogs()
    }
  },
  computed: {
    apiService() { return this }
  },
  async created() {
    const id = this.$route.params.id
    if (id) {
      this.isCreate = false
      this.designId = Number(id)
      await this.loadDesign()
    }
  },
  methods: {
    // ---- 操作历史 (Task 11) ----
    loadOperationLogs() {
      this.logsLoading = true
      request.get('/operations', {
        params: { targetType: 'API', targetId: this.designId }
      }).then(res => {
        this.operationLogs = (res.data && res.data.records) ? res.data.records : (res.data || [])
      }).catch(() => {
        this.operationLogs = []
      }).finally(() => { this.logsLoading = false })
    },
    async loadDesign() {
      try {
        const res = await request.get(`/apis/${this.designId}`)
        const d = res.data.design
        Object.assign(this.basic, d)
      } catch (e) {
        this.$message.error('加载接口失败')
      }
    },
    async handleSave() {
      this.saving = true
      try {
        if (this.isCreate) {
          const res = await request.post('/apis', this.basic)
          this.designId = res.data.id
          this.isCreate = false
          this.$message.success('创建成功')
          this.$router.replace(`/apis/${this.designId}/edit`)
        } else {
          const payload = {}
          Object.keys(this.basic).forEach(k => {
            if (k !== 'serviceCode' && k !== 'status') payload[k] = this.basic[k]
          })
          await request.put(`/apis/${this.designId}`, payload)
          this.$message.success('保存成功')
        }
        await this.loadDesign()
      } catch (e) {
        this.$message.error(e.response?.data?.message || '保存失败')
      } finally {
        this.saving = false
      }
    },
    async submitReview() {
      try {
        await this.$confirm('提交审核后不可编辑，确认提交？', '提交审核', { type: 'warning' })
      } catch (e) { return }
      this.submitting = true
      try {
        await request.post(`/apis/${this.designId}/submit`)
        this.$message.success('已提交审核')
        await this.loadDesign()
      } catch (e) {
        this.$message.error(e.response?.data?.message || '提交失败')
      } finally { this.submitting = false }
    },
    goBack() { this.$router.push('/apis') },
    async doExport() {
      try {
        const res = await request.get(`/apis/${this.designId}/export`, { responseType: 'blob' })
        const url = window.URL.createObjectURL(new Blob([res.data]))
        const a = document.createElement('a')
        a.href = url
        a.download = `${this.basic.serviceEnName || '接口'}_导出.xlsx`
        a.click()
        window.URL.revokeObjectURL(url)
      } catch (e) { this.$message.error('导出失败') }
    }
  }
}
</script>

<style scoped>
.edit-header { display:flex; justify-content:space-between; align-items:center; margin-bottom:12px }
.edit-title { font-size:16px; font-weight:bold }
</style>
