<template>
  <div class="user-management">
    <el-card>
      <div slot="header" class="card-header">
        <span>用户管理</span>
        <el-button type="primary" size="small" icon="el-icon-plus" @click="openCreate">新增用户</el-button>
      </div>

      <el-table :data="users" stripe border v-loading="loading" style="width:100%">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="username" label="用户名" width="150"></el-table-column>
        <el-table-column prop="name" label="姓名" width="120"></el-table-column>
        <el-table-column prop="systemId" label="所属系统" width="120"></el-table-column>
        <el-table-column label="角色" width="200">
          <template slot-scope="scope">
            <el-tag
              v-for="r in (scope.row.roles || '').split(',').filter(s=>s)"
              :key="r"
              size="small"
              style="margin-right:4px"
            >{{ roleMap[r] || r }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template slot-scope="scope">
            <el-tag :type="scope.row.enabled ? 'success' : 'danger'" size="small">
              {{ scope.row.enabled ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="170">
          <template slot-scope="scope">{{ scope.row.createdTime }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="150">
          <template slot-scope="scope">
            <el-button type="text" size="small" @click="openEdit(scope.row)">编辑</el-button>
            <el-popconfirm title="确定删除该用户？" @confirm="handleDelete(scope.row.id)">
              <el-button slot="reference" type="text" size="small" style="color:#F56C6C">删除</el-button>
            </el-popconfirm>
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

    <!-- 新增/编辑用户弹窗 -->
    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="500px"
      @close="resetForm"
    >
      <el-form ref="userForm" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" :disabled="isEdit" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item :label="isEdit ? '新密码' : '密码'" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            :placeholder="isEdit ? '留空则不修改密码' : '请输入密码'"
          ></el-input>
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名"></el-input>
        </el-form-item>
        <el-form-item label="所属系统" prop="systemId">
          <el-input v-model="form.systemId" placeholder="如: N-CIMP、SYS_ADMIN"></el-input>
        </el-form-item>
        <el-form-item label="角色" prop="roles">
          <el-checkbox-group v-model="form.roles">
            <el-checkbox label="admin">管理员/架构师</el-checkbox>
            <el-checkbox label="developer">开发工程师</el-checkbox>
            <el-checkbox label="reviewer">审核员</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="默认角色" prop="defaultRole">
          <el-select v-model="form.defaultRole" placeholder="请选择默认角色">
            <el-option
              v-for="r in form.roles"
              :key="r"
              :label="roleMap[r]"
              :value="r"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item v-if="isEdit" label="状态">
          <el-switch v-model="form.enabled" active-text="启用" inactive-text="禁用"></el-switch>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/utils/request';

const roleMap = {
  admin: '管理员',
  developer: '开发工程师',
  reviewer: '审核员'
};

export default {
  name: 'UserManagement',
  data() {
    return {
      roleMap,
      users: [],
      loading: false,
      dialogVisible: false,
      dialogTitle: '',
      isEdit: false,
      editId: null,
      submitting: false,
      form: {
        username: '',
        password: '',
        name: '',
        systemId: '',
        roles: [],
        defaultRole: '',
        enabled: true
      },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
        systemId: [{ required: true, message: '请输入所属系统', trigger: 'blur' }],
        roles: [{ type: 'array', required: true, message: '请选择至少一个角色', trigger: 'change' }]
      },
      pageNum: 1,
      pageSize: 10,
      total: 0
    };
  },
  created() {
    this.fetchUsers();
  },
  methods: {
    fetchUsers() {
      this.loading = true;
      request.get('/users', { params: { pageNum: this.pageNum, pageSize: this.pageSize } }).then(res => {
        if (res.data && res.data.records) {
          this.users = res.data.records;
          this.total = res.data.total;
        } else {
          this.users = res.data || [];
          this.total = this.users.length;
        }
      }).finally(() => {
        this.loading = false;
      });
    },
    handlePageChange(page) {
      this.pageNum = page;
      this.fetchUsers();
    },
    handleSizeChange(size) {
      this.pageSize = size;
      this.pageNum = 1;
      this.fetchUsers();
    },
    openCreate() {
      this.dialogTitle = '新增用户';
      this.isEdit = false;
      this.dialogVisible = true;
    },
    openEdit(row) {
      this.dialogTitle = '编辑用户';
      this.isEdit = true;
      this.editId = row.id;
      this.form = {
        username: row.username,
        password: '',
        name: row.name || '',
        systemId: row.systemId || '',
        roles: (row.roles || '').split(',').filter(s => s),
        defaultRole: row.defaultRole || '',
        enabled: row.enabled
      };
      this.dialogVisible = true;
    },
    resetForm() {
      this.editId = null;
      this.form = {
        username: '',
        password: '',
        name: '',
        systemId: '',
        roles: [],
        defaultRole: '',
        enabled: true
      };
      if (this.$refs.userForm) {
        this.$refs.userForm.resetFields();
      }
    },
    handleSubmit() {
      this.$refs.userForm.validate(valid => {
        if (!valid) return;

        if (!this.isEdit && !this.form.password) {
          this.$message.warning('密码不能为空');
          return;
        }

        this.submitting = true;
        const data = { ...this.form };
        if (this.isEdit && !data.password) {
          delete data.password;
        }

        const api = this.isEdit
          ? request.put(`/users/${this.editId}`, data)
          : request.post('/users', data);

        api.then(() => {
          this.$message.success(this.isEdit ? '更新成功' : '创建成功');
          this.dialogVisible = false;
          this.fetchUsers();
        }).finally(() => {
          this.submitting = false;
        });
      });
    },
    handleDelete(id) {
      request.delete(`/users/${id}`).then(() => {
        this.$message.success('删除成功');
        this.fetchUsers();
      });
    }
  }
};
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
