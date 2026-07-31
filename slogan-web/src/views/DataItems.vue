<template>
  <div class="data-items-page">
    <el-tabs v-model="activeTab" type="border-card">
      <!-- ==================== 数据项 Tab ==================== -->
      <el-tab-pane label="数据项" name="items">
        <el-row :gutter="16" style="height: calc(100vh - 200px)">
          <!-- 左侧分类树 -->
          <el-col :span="5">
            <el-card class="tree-card" shadow="never">
              <div slot="header" class="card-header">
                <span>分类导航</span>
              </div>
              <el-input
                v-model="treeFilter"
                placeholder="筛选分类..."
                size="small"
                clearable
                style="margin-bottom:8px"
              ></el-input>
              <el-tree
                ref="tree"
                :data="filteredTree"
                :props="{ children: 'children', label: 'label' }"
                :filter-node-method="filterNode"
                highlight-current
                node-key="label"
                @node-click="onTreeClick"
              ></el-tree>
            </el-card>
          </el-col>

          <!-- 右侧表格 -->
          <el-col :span="19">
            <el-card shadow="never" style="height:100%">
              <div slot="header" class="card-header">
                <span>数据项列表</span>
                <div>
                  <el-button
                    v-if="canAdmin"
                    size="small"
                    type="primary"
                    icon="el-icon-upload2"
                    @click="showItemImport = true"
                  >导入数据项</el-button>
                </div>
              </div>

              <!-- 搜索栏 -->
              <el-form :inline="true" size="small" style="margin-bottom:12px">
                <el-form-item label="名称">
                  <el-input v-model="itemSearch.keyword" placeholder="中/英文模糊搜索" clearable @clear="searchItems"></el-input>
                </el-form-item>
                <el-form-item label="编号">
                  <el-input v-model="itemSearch.itemCode" placeholder="精确查找" clearable @clear="searchItems"></el-input>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" icon="el-icon-search" @click="searchItems">搜索</el-button>
                </el-form-item>
              </el-form>

              <!-- 表格 -->
              <el-table :data="items" stripe border v-loading="itemLoading" height="calc(100vh - 420px)" highlight-current-row @row-click="onItemRowClick">
                <el-table-column prop="itemCode" label="编号" width="100"></el-table-column>
                <el-table-column prop="enShortName" label="英文简称" width="130"></el-table-column>
                <el-table-column prop="cnName" label="中文名称" min-width="150"></el-table-column>
                <el-table-column prop="dataCategory" label="数据类别" width="90"></el-table-column>
                <el-table-column prop="majorClass" label="信息大类" width="100"></el-table-column>
                <el-table-column prop="minorClass" label="信息小类" width="100"></el-table-column>
                <el-table-column prop="oracleFormat" label="Oracle格式" width="110"></el-table-column>
                <el-table-column prop="mysqlFormat" label="MySQL格式" width="110"></el-table-column>
                <el-table-column label="操作" width="80">
                  <template slot-scope="scope">
                    <el-button type="text" size="small" icon="el-icon-view" @click.stop="showDetail(scope.row)">详情</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>

      <!-- ==================== 码值 Tab ==================== -->
      <el-tab-pane label="码值" name="codes">
        <el-card shadow="never">
          <div slot="header" class="card-header">
            <span>码值管理</span>
            <div>
              <el-button
                v-if="canAdmin"
                size="small"
                type="primary"
                icon="el-icon-upload2"
                @click="showCodeImport = true"
              >导入码值</el-button>
            </div>
          </div>

          <!-- 搜索栏 -->
          <el-form :inline="true" size="small" style="margin-bottom:12px">
            <el-form-item label="域名称">
              <el-input v-model="codeSearch.domainName" placeholder="模糊搜索" clearable></el-input>
            </el-form-item>
            <el-form-item label="代码取值">
              <el-input v-model="codeSearch.codeValue" placeholder="模糊搜索" clearable></el-input>
            </el-form-item>
            <el-form-item label="代码名称">
              <el-input v-model="codeSearch.codeName" placeholder="模糊搜索" clearable></el-input>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" icon="el-icon-search" @click="searchCodes">搜索</el-button>
            </el-form-item>
          </el-form>

          <el-table :data="codes" stripe border v-loading="codeLoading" height="calc(100vh - 350px)">
            <el-table-column prop="domainCode" label="域编号" width="100"></el-table-column>
            <el-table-column prop="domainCnName" label="域中文名称" width="150"></el-table-column>
            <el-table-column prop="codeValue" label="代码取值" width="120"></el-table-column>
            <el-table-column prop="codeCnName" label="代码中文名称" min-width="180"></el-table-column>
            <el-table-column prop="codeEnShort" label="英文简称" width="100"></el-table-column>
            <el-table-column prop="codeEnTranslation" label="英文翻译" min-width="180"></el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- ==================== 数据项详情弹窗 ==================== -->
    <el-dialog
      title="数据项详情"
      :visible.sync="detailVisible"
      width="700px"
    >
      <el-descriptions v-if="currentItem" :column="2" border size="small">
        <el-descriptions-item label="数据项编号">{{ currentItem.itemCode }}</el-descriptions-item>
        <el-descriptions-item label="英文简称">{{ currentItem.enShortName }}</el-descriptions-item>
        <el-descriptions-item label="中文名称">{{ currentItem.cnName }}</el-descriptions-item>
        <el-descriptions-item label="英文名称">{{ currentItem.enName }}</el-descriptions-item>
        <el-descriptions-item label="信息大类">{{ currentItem.majorClass }}</el-descriptions-item>
        <el-descriptions-item label="信息小类">{{ currentItem.minorClass }}</el-descriptions-item>
        <el-descriptions-item label="数据类别">{{ currentItem.dataCategory }}</el-descriptions-item>
        <el-descriptions-item label="数据格式">{{ currentItem.dataFormat }}</el-descriptions-item>
        <el-descriptions-item label="有效域值">{{ currentItem.validDomainValue }}</el-descriptions-item>
        <el-descriptions-item label="域编号">{{ currentItem.domainCode }}</el-descriptions-item>
        <el-descriptions-item label="域中文名">{{ currentItem.domainCnName }}</el-descriptions-item>
        <el-descriptions-item label="Oracle格式">{{ currentItem.oracleFormat }}</el-descriptions-item>
        <el-descriptions-item label="MySQL格式">{{ currentItem.mysqlFormat }}</el-descriptions-item>
        <el-descriptions-item label="Java类型">{{ currentItem.javaFormat }}</el-descriptions-item>
        <el-descriptions-item label="报文数据类型">{{ currentItem.xmlDataType }}</el-descriptions-item>
        <el-descriptions-item label="报文数据长度">{{ currentItem.xmlDataLength }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ currentItem.status === 'Y' ? '有效' : '停用' }}</el-descriptions-item>
        <el-descriptions-item label="业务定义" :span="2">{{ currentItem.businessDefinition }}</el-descriptions-item>
      </el-descriptions>

      <!-- 关联码值 -->
      <el-divider v-if="currentItem && currentItem.domainCode">关联码值列表</el-divider>
      <el-table v-if="currentItem && currentItem.domainCode" :data="detailCodeValues" border size="small" max-height="250">
        <el-table-column prop="codeValue" label="代码取值" width="120"></el-table-column>
        <el-table-column prop="codeCnName" label="代码中文名称" min-width="180"></el-table-column>
        <el-table-column prop="codeEnShort" label="英文简称" width="100"></el-table-column>
      </el-table>
    </el-dialog>

    <!-- ==================== 导入数据项弹窗 ==================== -->
    <el-dialog
      title="导入标准数据项"
      :visible.sync="showItemImport"
      width="500px"
    >
      <el-upload
        ref="itemUpload"
        :action="uploadUrl + '/data-items/import'"
        :headers="uploadHeaders"
        :on-success="onItemImportSuccess"
        :on-error="onImportError"
        :before-upload="beforeUpload"
        accept=".xlsx"
        drag
      >
        <i class="el-icon-upload"></i>
        <div class="el-upload__text">将 Excel 文件拖到此处，或<em>点击上传</em></div>
        <div class="el-upload__tip" slot="tip">仅支持 .xlsx 格式，导入策略为全量覆盖</div>
      </el-upload>
    </el-dialog>

    <!-- ==================== 导入码值弹窗 ==================== -->
    <el-dialog
      title="导入码值"
      :visible.sync="showCodeImport"
      width="500px"
    >
      <el-upload
        ref="codeUpload"
        :action="uploadUrl + '/code-values/import'"
        :headers="uploadHeaders"
        :on-success="onCodeImportSuccess"
        :on-error="onImportError"
        :before-upload="beforeUpload"
        accept=".xlsx"
        drag
      >
        <i class="el-icon-upload"></i>
        <div class="el-upload__text">将 Excel 文件拖到此处，或<em>点击上传</em></div>
        <div class="el-upload__tip" slot="tip">仅支持 .xlsx 格式</div>
      </el-upload>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/utils/request';

export default {
  name: 'DataItems',
  data() {
    return {
      activeTab: 'items',

      // 分类树
      treeData: [],
      treeFilter: '',

      // 数据项搜索
      itemSearch: { keyword: '', itemCode: '' },
      items: [],
      itemLoading: false,
      selectedMajor: '',
      selectedMinor: '',

      // 详情
      detailVisible: false,
      currentItem: null,
      detailCodeValues: [],

      // 码值搜索
      codeSearch: { domainName: '', codeValue: '', codeName: '' },
      codes: [],
      codeLoading: false,

      // 导入
      showItemImport: false,
      showCodeImport: false
    };
  },
  computed: {
    canAdmin() { return this.$store.getters.canAdmin; },
    uploadUrl() { return '/api'; },
    uploadHeaders() {
      return { Authorization: 'Bearer ' + this.$store.state.token };
    },
    filteredTree() {
      if (!this.treeFilter) return this.treeData;
      return this.filterTreeData(this.treeData, this.treeFilter);
    }
  },
  created() {
    this.loadCategoryTree();
    this.searchItems();
  },
  watch: {
    activeTab(val) {
      if (val === 'codes') this.searchCodes();
    }
  },
  methods: {
    // ---- 分类树 ----
    loadCategoryTree() {
      request.get('/data-items/category-tree').then(res => {
        this.treeData = res.data || [];
      });
    },
    filterTreeData(nodes, keyword) {
      return nodes.filter(node => {
        if (node.label.includes(keyword)) return true;
        if (node.children && node.children.length) {
          node.children = this.filterTreeData(node.children, keyword);
          return node.children.length > 0;
        }
        return false;
      });
    },
    onTreeClick(data) {
      if (data.type === 'minor') {
        this.selectedMajor = data.majorClass;
        this.selectedMinor = data.minorClass;
        this.loadByCategory(data.majorClass, data.minorClass);
      } else if (data.type === 'major') {
        this.selectedMajor = data.label;
        this.selectedMinor = '';
        this.loadByCategory(data.label, '');
      }
    },

    // ---- 数据项搜索 ----
    searchItems() {
      this.itemLoading = true;
      const params = { ...this.itemSearch };
      if (this.selectedMajor) params.majorClass = this.selectedMajor;
      if (this.selectedMinor) params.minorClass = this.selectedMinor;
      request.get('/data-items/search', { params }).then(res => {
        this.items = res.data || [];
      }).finally(() => { this.itemLoading = false; });
    },
    loadByCategory(major, minor) {
      this.itemSearch = { keyword: '', itemCode: '' };
      this.itemLoading = true;
      request.get('/data-items/search', { params: { majorClass: major, minorClass: minor || '' } }).then(res => {
        this.items = res.data || [];
      }).finally(() => { this.itemLoading = false; });
    },
    onItemRowClick(row) {
      this.showDetail(row);
    },

    // ---- 详情 ----
    showDetail(row) {
      this.currentItem = row;
      this.detailVisible = true;
      this.detailCodeValues = [];
      if (row.domainCode) {
        request.get(`/data-items/${row.id}/code-values`).then(res => {
          this.detailCodeValues = res.data || [];
        });
      }
    },

    // ---- 码值搜索 ----
    searchCodes() {
      this.codeLoading = true;
      request.get('/code-values/search', { params: this.codeSearch }).then(res => {
        this.codes = res.data || [];
      }).finally(() => { this.codeLoading = false; });
    },

    // ---- 导入 ----
    beforeUpload(file) {
      const isXlsx = file.name.endsWith('.xlsx');
      if (!isXlsx) {
        this.$message.error('仅支持 .xlsx 格式');
        return false;
      }
      return true;
    },
    onItemImportSuccess(res) {
      if (res.code === 200) {
        const d = res.data;
        this.$message.success(`导入完成！新增 ${d.added} 条，更新 ${d.updated} 条，停用 ${d.deactivated} 条`);
        if (d.errorCount > 0) {
          this.$alert(d.errors.slice(0, 10).join('\n'), '导入错误详情', { type: 'warning' });
        }
        this.showItemImport = false;
        this.loadCategoryTree();
        this.searchItems();
      } else {
        this.$message.error(res.message);
      }
    },
    onCodeImportSuccess(res) {
      if (res.code === 200) {
        const d = res.data;
        this.$message.success(`导入完成！新增 ${d.added} 条，更新 ${d.updated} 条`);
        if (d.errorCount > 0) {
          this.$alert(d.errors.slice(0, 10).join('\n'), '导入错误详情', { type: 'warning' });
        }
        this.showCodeImport = false;
        this.searchCodes();
      } else {
        this.$message.error(res.message);
      }
    },
    onImportError() {
      this.$message.error('导入失败，请检查文件格式');
    }
  }
};
</script>

<style scoped>
.data-items-page { height: 100%; }
.tree-card { height: calc(100vh - 260px); overflow-y: auto; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
