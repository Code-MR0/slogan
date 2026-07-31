<template>
  <div class="message-designer">
    <!-- 工具栏 -->
    <div class="toolbar">
      <el-button size="mini" type="primary" icon="el-icon-plus" @click="showAddDialog(null)">添加字段</el-button>
      <el-button size="mini" @click="showRefTableDialog">引用表字段</el-button>
      <el-button size="mini" type="danger" icon="el-icon-delete" :disabled="!selectedId" @click="doDelete">删除选中</el-button>
    </div>

    <!-- 字段树表格 -->
    <el-table :data="treeRows" size="small" row-key="id" v-loading="loading"
      default-expand-all
      :tree-props="{children: 'children', hasChildren: 'hasChildren'}"
      @row-click="selectRow"
      highlight-current-row
      style="margin-top:8px">
      <el-table-column label="#" width="50">
        <template slot-scope="scope">{{ scope.row.sortOrder }}</template>
      </el-table-column>
      <el-table-column label="项目名称" prop="fieldEnName" width="150"></el-table-column>
      <el-table-column label="中文名称" prop="fieldCnName" width="150"></el-table-column>
      <el-table-column label="类型" width="80">
        <template slot-scope="scope">
          <el-tag :type="typeTag(scope.row.fieldType)" size="mini">{{ scope.row.fieldType }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="数据项" prop="itemCode" width="120"></el-table-column>
      <el-table-column label="数据类型" prop="xmlDataType" width="100"></el-table-column>
      <el-table-column label="长度" prop="xmlDataLength" width="60"></el-table-column>
      <el-table-column label="必须" prop="isRequired" width="50"></el-table-column>
      <el-table-column label="操作" width="200">
        <template slot-scope="scope">
          <el-button type="text" size="mini" @click.stop="moveField(scope.row, 'up')">↑</el-button>
          <el-button type="text" size="mini" @click.stop="moveField(scope.row, 'down')">↓</el-button>
          <el-button type="text" size="mini" @click.stop="moveField(scope.row, 'promote')">←←</el-button>
          <el-button type="text" size="mini" @click.stop="moveField(scope.row, 'demote')">→→</el-button>
          <template v-if="scope.row.fieldType === 'ARRAY' || scope.row.fieldType === 'OBJECT'">
            <el-button type="text" size="mini" @click.stop="showAddDialog(scope.row)">+子</el-button>
          </template>
          <el-button type="text" size="mini" style="color:#F56C6C" @click.stop="doDeleteField(scope.row)">删</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 添加字段对话框 -->
    <el-dialog title="添加字段" :visible.sync="addDialogVisible" width="550px">
      <el-form size="small" label-width="80px">
        <el-form-item label="父节点">
          <span v-if="parentNode">{{ parentNode.fieldEnName || '根节点' }}</span>
          <span v-else>根节点 (Root)</span>
        </el-form-item>
        <el-form-item label="字段类型">
          <el-select v-model="addFieldType" @change="onTypeChange" style="width:100%">
            <el-option label="单值 (Scalar)" value="SCALAR"></el-option>
            <el-option label="数组 (Array)" value="ARRAY"></el-option>
            <el-option label="对象 (Object)" value="OBJECT"></el-option>
          </el-select>
        </el-form-item>

        <template v-if="addFieldType === 'SCALAR'">
          <el-form-item label="数据项搜索">
            <el-input v-model="itemSearch" placeholder="名称模糊搜索" style="width:60%"></el-input>
            <el-button size="small" @click="searchItems">搜索</el-button>
          </el-form-item>
          <el-form-item label="选择数据项">
            <el-table :data="searchedItems" size="mini" height="200" @selection-change="onItemsSelected" @row-click="toggleItemRow" ref="itemTable">
              <el-table-column type="selection" width="40"></el-table-column>
              <el-table-column prop="itemCode" label="编号" width="100"></el-table-column>
              <el-table-column prop="cnName" label="名称" width="180"></el-table-column>
              <el-table-column prop="mysqlFormat" label="格式" width="100"></el-table-column>
            </el-table>
          </el-form-item>
        </template>

        <template v-if="addFieldType === 'ARRAY' || addFieldType === 'OBJECT'">
          <el-form-item label="英文名" required>
            <el-input v-model="addFieldEnName" placeholder="字段英文名"></el-input>
          </el-form-item>
          <el-form-item label="中文名" required>
            <el-input v-model="addFieldCnName" placeholder="字段中文名"></el-input>
          </el-form-item>
        </template>

        <el-form-item label="是否必须">
          <el-switch v-model="addIsRequired" active-value="Y" inactive-value="N"></el-switch>
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button size="small" @click="addDialogVisible = false">取消</el-button>
        <el-button size="small" type="primary" @click="doAddFields" :loading="adding">确认添加</el-button>
      </span>
    </el-dialog>

    <!-- 引用表字段对话框 -->
    <el-dialog title="引用已发布表的字段" :visible.sync="refTableDialogVisible" width="550px">
      <el-select v-model="refTableId" placeholder="选择已发布的表" size="small" style="width:100%" @change="loadTableFields">
        <el-option v-for="t in publishedTables" :key="t.id" :label="t.tableCnName + ' (' + t.tableEnName + ')'" :value="t.id"></el-option>
      </el-select>
      <el-table :data="tableFields" size="mini" height="250" style="margin-top:8px" @selection-change="onTableFieldsSelected" ref="refFieldTable">
        <el-table-column type="selection" width="40"></el-table-column>
        <el-table-column prop="fieldEnName" label="字段名" width="160"></el-table-column>
        <el-table-column prop="fieldCnName" label="中文名" width="160"></el-table-column>
        <el-table-column prop="dataFormat" label="格式" width="100"></el-table-column>
      </el-table>
      <span slot="footer">
        <el-button size="small" @click="refTableDialogVisible = false">取消</el-button>
        <el-button size="small" type="primary" @click="doRefTableFields" :loading="adding">确认引用</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'MessageDesigner',
  props: { designId: Number, messageType: String, status: String },
  data() {
    return {
      fields: [],
      loading: false,
      selectedId: null,
      addDialogVisible: false,
      parentNode: null,
      addFieldType: 'SCALAR',
      itemSearch: '',
      searchedItems: [],
      selectedItems: [],
      addFieldEnName: '',
      addFieldCnName: '',
      addIsRequired: 'N',
      adding: false,
      refTableDialogVisible: false,
      publishedTables: [],
      refTableId: null,
      tableFields: [],
      selectedTableFields: []
    }
  },
  computed: {
    treeRows() {
      return this.buildTree(this.fields, null)
    },
    canEdit() { return this.status === 'DRAFT' || this.status === 'REJECTED' }
  },
  watch: {
    designId() { if (this.designId) this.loadFields() }
  },
  created() { if (this.designId) this.loadFields() },
  methods: {
    async loadFields() {
      this.loading = true
      try {
        const res = await this.$http.get(`/api/apis/${this.designId}/fields`, { params: { messageType: this.messageType } })
        this.fields = (res.data.data && res.data.data.flat) || []
      } finally { this.loading = false }
    },
    buildTree(list, parentId) {
      const result = []
      list.filter(f => f.parentId === parentId).sort((a, b) => (a.sortOrder || 0) - (b.sortOrder || 0)).forEach(f => {
        const children = this.buildTree(list, f.id)
        const node = { ...f, children, hasChildren: children.length > 0 }
        result.push(node)
      })
      return result
    },
    selectRow(row) { this.selectedId = row.id },
    typeTag(t) {
      const m = { SCALAR: '', ARRAY: 'warning', OBJECT: 'success' }; return m[t] || 'info'
    },
    showAddDialog(parent) {
      this.parentNode = parent
      this.addFieldType = 'SCALAR'
      this.searchedItems = []
      this.selectedItems = []
      this.itemSearch = ''
      this.addFieldEnName = ''
      this.addFieldCnName = ''
      this.addIsRequired = 'N'
      this.addDialogVisible = true
    },
    onTypeChange() { this.selectedItems = []; this.searchedItems = [] },
    async searchItems() {
      try {
        if (!this.itemSearch) { this.searchedItems = []; return }
        const res = await this.$http.get('/api/data-items', { params: { keyword: this.itemSearch, pageSize: 20 } })
        this.searchedItems = (res.data.data && res.data.data.records) || []
      } catch (e) { this.$message.error('搜索数据项失败') }
    },
    onItemsSelected(items) { this.selectedItems = items },
    toggleItemRow(row) { this.$refs.itemTable.toggleRowSelection(row) },
    async doAddFields() {
      if (this.addFieldType === 'ARRAY' || this.addFieldType === 'OBJECT') {
        if (!this.addFieldEnName || !this.addFieldCnName) {
          this.$message.warning('请输入字段名'); return
        }
      }
      this.adding = true
      try {
        const payload = []
        if (this.addFieldType === 'SCALAR') {
          if (this.selectedItems.length === 0) { this.$message.warning('请选择数据项'); this.adding = false; return }
          for (const item of this.selectedItems) {
            payload.push({
              parentId: this.parentNode ? this.parentNode.id : null,
              messageType: this.messageType,
              fieldType: 'SCALAR',
              itemCode: item.itemCode,
              isRequired: this.addIsRequired
            })
          }
        } else {
          payload.push({
            parentId: this.parentNode ? this.parentNode.id : null,
            messageType: this.messageType,
            fieldType: this.addFieldType,
            fieldEnName: this.addFieldEnName,
            fieldCnName: this.addFieldCnName,
            isRequired: this.addIsRequired
          })
        }
        await this.$http.post(`/api/apis/${this.designId}/fields`, payload)
        this.$message.success(`已添加 ${payload.length} 个字段`)
        this.addDialogVisible = false
        await this.loadFields()
      } catch (e) {
        this.$message.error(e.response?.data?.message || '添加失败')
      } finally { this.adding = false }
    },
    async moveField(field, direction) {
      try {
        await this.$http.put(`/api/apis/${this.designId}/fields/${field.id}/move?direction=${direction}`)
        await this.loadFields()
      } catch (e) { this.$message.error(e.response?.data?.message || '移动失败') }
    },
    async doDeleteField(field) {
      try {
        await this.$confirm(`确认删除字段 "${field.fieldEnName}"？其子字段将一并删除。`, '删除确认', { type: 'warning' })
      } catch (e) { return }
      try {
        await this.$http.delete(`/api/apis/${this.designId}/fields/${field.id}`)
        this.$message.success('已删除')
        await this.loadFields()
      } catch (e) { this.$message.error('删除失败') }
    },
    doDelete() {
      if (this.selectedId) {
        const f = this.fields.find(x => x.id === this.selectedId)
        if (f) this.doDeleteField(f)
      }
    },
    async showRefTableDialog() {
      this.refTableDialogVisible = true
      this.refTableId = null
      this.tableFields = []
      try {
        const res = await this.$http.get('/api/tables', { params: { status: 'PUBLISHED' } })
        this.publishedTables = res.data.data || []
      } catch (e) { this.$message.error('加载表列表失败') }
    },
    async loadTableFields() {
      if (!this.refTableId) return
      try {
        const res = await this.$http.get(`/api/tables/${this.refTableId}/fields`)
        this.tableFields = res.data.data || []
      } catch (e) { this.$message.error('加载表字段失败') }
    },
    onTableFieldsSelected(items) { this.selectedTableFields = items },
    async doRefTableFields() {
      if (this.selectedTableFields.length === 0) { this.$message.warning('请选择字段'); return }
      this.adding = true
      try {
        const payload = this.selectedTableFields.map(f => ({
          parentId: null,
          messageType: this.messageType,
          fieldType: 'SCALAR',
          itemCode: f.itemCode,
          sourceTableId: this.refTableId,
          isRequired: 'N'
        }))
        await this.$http.post(`/api/apis/${this.designId}/fields`, payload)
        this.$message.success(`已引用 ${payload.length} 个字段`)
        this.refTableDialogVisible = false
        await this.loadFields()
      } catch (e) {
        this.$message.error(e.response?.data?.message || '引用失败')
      } finally { this.adding = false }
    }
  }
}
</script>

<style scoped>
.toolbar { display:flex; gap:8px }
</style>
