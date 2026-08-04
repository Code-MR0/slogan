<template>
  <div class="table-edit">
    <!-- 顶部操作栏 -->
    <div class="edit-header">
      <el-button icon="el-icon-arrow-left" size="small" @click="goBack">返回列表</el-button>
      <span class="edit-title">{{ isCreate ? '新建表设计' : '编辑表设计 — ' + basic.tableCnName }}</span>
      <div>
        <el-button size="small" @click="previewDDL">DDL 预览</el-button>
        <el-button type="primary" size="small" icon="el-icon-check" @click="handleSave" :loading="saving">保存</el-button>
      </div>
    </div>

    <!-- 基本信息表单 -->
    <el-card shadow="never" style="margin-bottom:12px">
      <el-form :model="basic" :rules="basicRules" ref="basicForm" inline size="small">
        <el-form-item label="库表编号" prop="tableCode" required>
          <el-input v-model="basic.tableCode" placeholder="唯一标识" style="width:140px" :disabled="!isCreate"></el-input>
        </el-form-item>
        <el-form-item label="模式名">
          <el-input v-model="basic.schemaName" placeholder="Schema" style="width:120px"></el-input>
        </el-form-item>
        <el-form-item label="数据库类型" prop="dbType" required>
          <el-select v-model="basic.dbType" style="width:110px">
            <el-option label="MySQL" value="MYSQL"></el-option>
            <el-option label="Oracle" value="ORACLE"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="表英文名" prop="tableEnName" required>
          <el-input v-model="basic.tableEnName" placeholder="英文标识" style="width:160px"></el-input>
        </el-form-item>
        <el-form-item label="表中文名" prop="tableCnName" required>
          <el-input v-model="basic.tableCnName" placeholder="中文名称" style="width:160px"></el-input>
        </el-form-item>
        <el-form-item label="表注释">
          <el-input v-model="basic.tableComment" placeholder="业务说明" style="width:200px"></el-input>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 字段设计区：左右分栏 -->
    <div class="field-panel">
      <!-- 左侧：字段来源 -->
      <div class="left-panel">
        <el-tabs v-model="sourceTab">
          <el-tab-pane label="标准数据项" name="items">
            <div class="source-search">
              <el-input v-model="itemSearch.keyword" placeholder="中/英文" size="small" style="width:45%"></el-input>
              <el-input v-model="itemSearch.itemCode" placeholder="编号" size="small" style="width:35%"></el-input>
              <el-button size="small" type="primary" icon="el-icon-search" @click="searchDataItems">搜</el-button>
            </div>
            <el-table
              ref="sourceTable"
              :data="sourceItems"
              stripe
              size="small"
              height="calc(100vh - 560px)"
              @selection-change="onSourceSelect"
            >
              <el-table-column type="selection" width="40"></el-table-column>
              <el-table-column prop="itemCode" label="编号" width="80"></el-table-column>
              <el-table-column prop="enShortName" label="英文名" width="110"></el-table-column>
              <el-table-column prop="cnName" label="中文名" min-width="120"></el-table-column>
              <el-table-column prop="dataCategory" label="类别" width="70"></el-table-column>
            </el-table>
            <div style="margin-top:8px;text-align:center">
              <el-button type="primary" size="small" @click="addSelectedItems" :disabled="selectedSourceItems.length === 0">
                添加选中 → ({{ selectedSourceItems.length }})
              </el-button>
            </div>
          </el-tab-pane>

          <el-tab-pane label="存量表" name="existing">
            <div style="margin-bottom:8px">
              <el-select v-model="existingTableId" placeholder="选择已发布表" size="small" style="width:100%" @change="loadExistingTableFields" filterable>
                <el-option
                  v-for="t in publishedTables"
                  :key="t.id"
                  :label="t.tableCnName + ' (' + t.tableEnName + ')'"
                  :value="t.id"
                ></el-option>
              </el-select>
            </div>
            <el-table
              ref="existingTable"
              :data="existingFields"
              stripe
              size="small"
              height="calc(100vh - 600px)"
              @selection-change="onExistingSelect"
            >
              <el-table-column type="selection" width="40"></el-table-column>
              <el-table-column prop="fieldEnName" label="英文名" width="120"></el-table-column>
              <el-table-column prop="fieldCnName" label="中文名" min-width="120"></el-table-column>
              <el-table-column prop="dataFormat" label="格式" width="100"></el-table-column>
            </el-table>
            <div style="margin-top:8px;text-align:center">
              <el-button type="primary" size="small" @click="addExistingFields" :disabled="selectedExistingFields.length === 0">
                添加选中 → ({{ selectedExistingFields.length }})
              </el-button>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>

      <!-- 右侧：字段列表 -->
      <div class="right-panel">
        <div class="field-toolbar">
          <span class="field-count">{{ fields.length }} 个字段</span>
          <el-popconfirm title="确定清空全部字段？" @confirm="clearAllFields">
            <el-button slot="reference" size="mini" type="danger" plain>清空全部</el-button>
          </el-popconfirm>
        </div>
        <el-table :data="fields" stripe border size="small" height="calc(100vh - 560px)">
          <el-table-column label="#" width="45" align="center">
            <template slot-scope="scope">{{ scope.row.sortOrder }}</template>
          </el-table-column>
          <el-table-column prop="fieldEnName" label="英文名" width="120"></el-table-column>
          <el-table-column prop="fieldCnName" label="中文名" min-width="130"></el-table-column>
          <el-table-column prop="dataFormat" label="格式" width="110"></el-table-column>
          <el-table-column label="PK" width="55" align="center">
            <template slot-scope="scope">
              <el-checkbox
                v-model="scope.row.isPrimaryKey"
                :true-label="'Y'"
                :false-label="'N'"
                @change="updateField(scope.row)"
              ></el-checkbox>
            </template>
          </el-table-column>
          <el-table-column label="空" width="55" align="center">
            <template slot-scope="scope">
              <el-checkbox
                v-model="scope.row.isNullable"
                :true-label="'Y'"
                :false-label="'N'"
                @change="updateField(scope.row)"
              ></el-checkbox>
            </template>
          </el-table-column>
          <el-table-column label="默认值" width="100">
            <template slot-scope="scope">
              <el-input v-model="scope.row.defaultValue" size="mini" @blur="updateField(scope.row)"></el-input>
            </template>
          </el-table-column>
          <el-table-column label="备注" min-width="120">
            <template slot-scope="scope">
              <el-input v-model="scope.row.remark" size="mini" @blur="updateField(scope.row)"></el-input>
            </template>
          </el-table-column>
          <el-table-column label="域" width="45" align="center">
            <template slot-scope="scope">
              <el-popover
                v-if="scope.row.itemCode"
                placement="left"
                trigger="click"
                width="350"
                @show="loadCodeValues(scope.row)"
              >
                <el-table :data="scope.row._codeValues || []" size="mini" max-height="250">
                  <el-table-column prop="codeValue" label="取值" width="80"></el-table-column>
                  <el-table-column prop="codeCnName" label="说明"></el-table-column>
                </el-table>
                <el-button slot="reference" type="text" size="small" icon="el-icon-view"></el-button>
              </el-popover>
              <span v-else style="color:#ccc">—</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="110" fixed="right">
            <template slot-scope="scope">
              <el-button type="text" size="mini" icon="el-icon-top" @click="moveField(scope.row, 'up')"
                :disabled="scope.$index === 0"></el-button>
              <el-button type="text" size="mini" icon="el-icon-bottom" @click="moveField(scope.row, 'down')"
                :disabled="scope.$index === fields.length - 1"></el-button>
              <el-popconfirm title="确定删除此字段？" @confirm="deleteField(scope.row)">
                <el-button slot="reference" type="text" size="mini" icon="el-icon-delete" style="color:#F56C6C"></el-button>
              </el-popconfirm>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 索引配置区域 -->
      <el-divider style="margin-top:20px">索引配置</el-divider>
      <el-table :data="indexes" size="small" style="margin-top:12px">
        <el-table-column prop="indexName" label="索引名称" />
        <el-table-column label="类型" width="110">
          <template slot-scope="{ row }">
            <el-tag :type="row.indexType === 'UNIQUE' ? 'warning' : ''" size="mini">
              {{ row.indexType === 'UNIQUE' ? '唯一索引' : '普通索引' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="包含字段">
          <template slot-scope="{ row }">{{ indexFieldsLabel(row) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="60">
          <template slot-scope="{ row, $index }">
            <el-button type="text" icon="el-icon-delete" style="color:#F56C6C" @click="removeIndex($index)"></el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-button size="small" type="primary" style="margin-top:8px" @click="showIndexDialog = true">添加索引</el-button>

      <!-- 添加索引弹窗 -->
      <el-dialog title="添加索引" :visible.sync="showIndexDialog" width="500px" append-to-body>
        <el-form :model="indexForm" label-width="80px" size="small">
          <el-form-item label="索引名称">
            <el-input v-model="indexForm.indexName" placeholder="例如 idx_cst_id" />
          </el-form-item>
          <el-form-item label="索引类型">
            <el-select v-model="indexForm.indexType" style="width:100%">
              <el-option label="普通索引" value="NORMAL" />
              <el-option label="唯一索引" value="UNIQUE" />
            </el-select>
          </el-form-item>
          <el-form-item label="包含字段">
            <el-select v-model="indexForm.fields" multiple placeholder="选择表字段" style="width:100%">
              <el-option v-for="f in fields" :key="f.fieldEnName" :label="f.fieldEnName" :value="f.fieldEnName" />
            </el-select>
          </el-form-item>
        </el-form>
        <span slot="footer">
          <el-button size="small" @click="showIndexDialog = false">取消</el-button>
          <el-button size="small" type="primary" @click="addIndex">确定</el-button>
        </span>
      </el-dialog>
    </div>

    <!-- DDL 预览弹窗 -->
    <el-dialog title="DDL 预览" :visible.sync="ddlVisible" width="700px">
      <el-form inline size="small">
        <el-form-item label="数据库类型">
          <el-radio-group v-model="ddlDbType" @change="previewDDL">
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

export default {
  name: 'TableEdit',
  data() {
    return {
      isCreate: true,
      designId: null,
      saving: false,

      // 基本信息
      basic: {
        tableCode: '',
        schemaName: '',
        dbType: 'MYSQL',
        tableEnName: '',
        tableCnName: '',
        tableComment: ''
      },
      basicRules: {
        tableCode: [{ required: true, message: '请输入库表编号', trigger: 'blur' }],
        tableEnName: [{ required: true, message: '请输入表英文名', trigger: 'blur' }],
        tableCnName: [{ required: true, message: '请输入表中文名', trigger: 'blur' }],
        dbType: [{ required: true, message: '请选择数据库类型', trigger: 'change' }]
      },

      // 字段
      fields: [],

      // 索引
      indexes: [],
      showIndexDialog: false,
      indexForm: { indexName: '', indexType: 'NORMAL', fields: [] },

      // 左侧面板
      sourceTab: 'items',
      itemSearch: { keyword: '', itemCode: '' },
      sourceItems: [],
      selectedSourceItems: [],
      publishedTables: [],
      existingTableId: null,
      existingFields: [],
      selectedExistingFields: [],

      // DDL
      ddlVisible: false,
      ddlDbType: 'MYSQL',
      ddlContent: ''
    };
  },
  created() {
    const id = this.$route.params.id;
    if (id) {
      this.isCreate = false;
      this.designId = id;
      this.loadDesign(id);
    }
    this.loadPublishedTables();
  },
  methods: {
    goBack() { this.$router.push('/tables'); },

    // ---- 加载设计 ----
    loadDesign(id) {
      request.get(`/tables/${id}`).then(res => {
        const d = res.data.design;
        this.basic = {
          tableCode: d.tableCode,
          schemaName: d.schemaName,
          dbType: d.dbType,
          tableEnName: d.tableEnName,
          tableCnName: d.tableCnName,
          tableComment: d.tableComment,
          updatedTime: d.updatedTime  // F4: 记录 updatedTime 用于乐观锁
        };
        this.fields = (res.data.fields || []).map(f => ({
          ...f,
          isPrimaryKey: f.isPrimaryKey || 'N',
          isNullable: f.isNullable || 'Y',
          _codeValues: null
        }));
        // 加载索引列表
        request.get(`/tables/${id}/indexes`).then(indexRes => {
          this.indexes = indexRes.data || [];
        }).catch(() => {});
      });
    },

    // ---- 索引操作 ----
    indexFieldsLabel(row) {
      try {
        const arr = JSON.parse(row.fieldList || '[]');
        return arr.join(', ');
      } catch (e) {
        return row.fieldList || '';
      }
    },
    addIndex() {
      if (!this.indexForm.indexName || this.indexForm.fields.length === 0) {
        this.$message.warning('请填写索引名称并选择字段');
        return;
      }
      this.indexes.push({
        indexName: this.indexForm.indexName,
        indexType: this.indexForm.indexType,
        fieldList: JSON.stringify(this.indexForm.fields)
      });
      this.showIndexDialog = false;
      this.indexForm = { indexName: '', indexType: 'NORMAL', fields: [] };
    },
    removeIndex(index) {
      this.indexes.splice(index, 1);
    },

    // ---- 保存 ----
    handleSave() {
      this.$refs.basicForm.validate(valid => {
        if (!valid) return;
        this.saving = true;

        if (this.isCreate) {
          request.post('/tables', this.basic).then(res => {
            this.designId = res.data.id;
            this.isCreate = false;
            this.$message.success('创建成功，请添加字段');
            this.$router.replace(`/tables/${res.data.id}/edit`);
          }).finally(() => { this.saving = false; });
        } else {
          request.put(`/tables/${this.designId}`, this.basic).then(res => {
            this.$message.success('保存成功');
            // 保存成功后更新本地 updatedTime（乐观锁: 连续保存不误报）
            if (res.data && res.data.updatedTime) {
              this.basic.updatedTime = res.data.updatedTime;
            }
            // 保存索引（先删后插）— F6: 空数组也调接口（清空索引需删除旧数据）
            request.post(`/tables/${this.designId}/indexes`, this.indexes).then(() => {
            }).catch(() => {
              this.$message.error('索引保存失败');
            });
          }).catch(e => {
            // F4: 409 冲突提示
            if (e.response && e.response.status === 409) {
              this.$message.warning('数据已被他人更新，请刷新后重试');
              this.loadDesign(this.designId);
            } else {
              this.$message.error('保存失败');
            }
          }).finally(() => { this.saving = false; });
        }
      });
    },

    // ---- 数据项搜索 ----
    searchDataItems() {
      request.get('/data-items/search', { params: this.itemSearch }).then(res => {
        this.sourceItems = res.data || [];
      });
    },
    onSourceSelect(val) { this.selectedSourceItems = val; },
    addSelectedItems() {
      if (!this.designId) { this.$message.warning('请先保存基本信息'); return; }
      const fields = this.selectedSourceItems.map(item => ({
        itemCode: item.itemCode,
        fieldEnName: item.enShortName,
        fieldCnName: item.cnName,
        dataFormat: this.basic.dbType === 'ORACLE' ? item.oracleFormat : item.mysqlFormat,
        isPrimaryKey: 'N',
        isNullable: 'Y'
      }));
      request.post(`/tables/${this.designId}/fields`, fields).then(res => {
        this.fields = [...this.fields, ...(res.data || [])];
        this.$message.success(`已添加 ${res.data.length} 个字段`);
        this.$refs.sourceTable.clearSelection();
      });
    },

    // ---- 存量表 ----
    loadPublishedTables() {
      request.get('/tables', { params: { status: 'PUBLISHED' } }).then(res => {
        this.publishedTables = res.data || [];
      });
    },
    loadExistingTableFields(tableId) {
      if (!tableId) return;
      request.get(`/tables/${tableId}/fields`).then(res => {
        this.existingFields = res.data || [];
      });
    },
    onExistingSelect(val) { this.selectedExistingFields = val; },
    addExistingFields() {
      if (!this.designId) { this.$message.warning('请先保存基本信息'); return; }
      const fields = this.selectedExistingFields.map(f => ({
        itemCode: f.itemCode,
        fieldEnName: f.fieldEnName,
        fieldCnName: f.fieldCnName,
        dataFormat: f.dataFormat,
        isPrimaryKey: 'N',
        isNullable: 'Y'
      }));
      request.post(`/tables/${this.designId}/fields`, fields).then(res => {
        this.fields = [...this.fields, ...(res.data || [])];
        this.$message.success(`已添加 ${res.data.length} 个字段`);
        this.$refs.existingTable.clearSelection();
      });
    },

    // ---- 字段操作 ----
    updateField(field) {
      if (!this.designId) return;
      request.put(`/tables/${this.designId}/fields/${field.id}`, {
        isPrimaryKey: field.isPrimaryKey,
        isNullable: field.isNullable,
        defaultValue: field.defaultValue,
        remark: field.remark
      });
    },
    deleteField(field) {
      request.delete(`/tables/${this.designId}/fields/${field.id}`).then(() => {
        this.fields = this.fields.filter(f => f.id !== field.id);
        this.$message.success('已删除');
      });
    },
    moveField(field, dir) {
      request.put(`/tables/${this.designId}/fields/${field.id}/move?direction=${dir}`).then(() => {
        const idx = this.fields.findIndex(f => f.id === field.id);
        if (dir === 'up' && idx > 0) {
          [this.fields[idx], this.fields[idx - 1]] = [this.fields[idx - 1], this.fields[idx]];
        } else if (dir === 'down' && idx < this.fields.length - 1) {
          [this.fields[idx], this.fields[idx + 1]] = [this.fields[idx + 1], this.fields[idx]];
        }
        // 更新 sortOrder
        this.fields.forEach((f, i) => { f.sortOrder = i + 1; });
      });
    },
    clearAllFields() {
      Promise.all(this.fields.map(f => request.delete(`/tables/${this.designId}/fields/${f.id}`)))
        .then(() => {
          this.fields = [];
          this.$message.success('已清空');
        });
    },
    loadCodeValues(field) {
      if (!field.itemCode || field._codeValues) return;
      // 通过数据项查询码值
      request.get('/data-items/search', { params: { itemCode: field.itemCode } }).then(res => {
        const items = res.data || [];
        if (items.length > 0 && items[0].domainCode) {
          request.get('/code-values/by-domain', { params: { domainCode: items[0].domainCode } }).then(r => {
            this.$set(field, '_codeValues', r.data || []);
          });
        } else {
          this.$set(field, '_codeValues', []);
        }
      });
    },

    // ---- DDL ----
    previewDDL() {
      if (!this.designId) { this.$message.warning('请先保存基本信息'); return; }
      this.ddlDbType = this.basic.dbType || 'MYSQL';
      this.ddlVisible = true;
      request.get(`/tables/${this.designId}/ddl`, { params: { dbType: this.ddlDbType } }).then(res => {
        this.ddlContent = res.data || '';
      });
    }
  }
};
</script>

<style scoped>
.table-edit { padding: 12px 16px; }
.edit-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 12px; }
.edit-title { font-size: 16px; font-weight: 600; color: #303133; }
.field-panel { display: flex; gap: 12px; }
.left-panel { width: 38%; min-width: 340px; background: #fff; border: 1px solid #e4e7ed; border-radius: 4px; padding: 8px; }
.right-panel { flex: 1; background: #fff; border: 1px solid #e4e7ed; border-radius: 4px; padding: 8px; }
.source-search { display: flex; gap: 4px; margin-bottom: 8px; }
.field-toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.field-count { font-size: 13px; color: #909399; }
.ddl-code { background: #1e1e1e; color: #d4d4d4; padding: 16px; border-radius: 4px; overflow-x: auto; white-space: pre; font-size: 13px; line-height: 1.5; max-height: 400px; }
.ddl-code code { font-family: Consolas, Monaco, 'Courier New', monospace; }
</style>
