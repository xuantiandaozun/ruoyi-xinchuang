<template>
  <el-card class="page-card page-list" shadow="never">
    <div class="page-toolbar">
      <el-form :inline="true" class="page-toolbar__filters" @submit.prevent>
        <el-form-item label="账号">
          <el-input v-model="query.userName" placeholder="按账号查找" clearable @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="部门">
          <el-tree-select
            v-model="query.deptId"
            :data="depts"
            check-strictly
            clearable
            :render-after-expand="false"
            :props="{ label: 'deptName', value: 'deptId', children: 'children' }"
            placeholder="全部"
            style="width: 180px"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="正常" value="0" />
            <el-option label="停用" value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="search">查询</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <div class="page-toolbar__actions">
        <el-button v-hasPermi="'system:user:add'" type="primary" icon="Plus" @click="openCreate">新增</el-button>
      </div>
    </div>
    <div class="page-table">
      <el-table
        v-loading="loading"
        :data="rows"
        border
        height="100%"
        empty-text="还没有用户。可以新增一个可登录账号。"
      >
      <el-table-column prop="userName" label="账号" min-width="120" />
      <el-table-column prop="nickName" label="名称" min-width="120" />
      <el-table-column prop="deptName" label="部门" min-width="120">
        <template #default="{ row }">{{ row.deptName || "—" }}</template>
      </el-table-column>
      <el-table-column prop="phoneNumber" label="手机号" min-width="120">
        <template #default="{ row }">{{ row.phoneNumber || "—" }}</template>
      </el-table-column>
      <el-table-column prop="roleNames" label="角色" min-width="140">
        <template #default="{ row }">{{ row.roleNames || "—" }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === '0' ? 'success' : 'info'" size="small">
            {{ row.status === "0" ? "正常" : "停用" }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="170" />
      <el-table-column label="操作" width="280" fixed="right">
        <template #default="{ row }">
          <el-button v-hasPermi="'system:user:edit'" link type="primary" icon="Edit" @click="openEdit(row)">修改</el-button>
          <el-button v-hasPermi="'system:user:resetPwd'" link type="primary" icon="Key" @click="openReset(row)">重置口令</el-button>
          <el-button v-if="row.userId !== 1" v-hasPermi="'system:user:edit'" link type="primary" icon="Switch" @click="toggleStatus(row)">
            {{ row.status === "0" ? "停用" : "启用" }}
          </el-button>
          <el-button v-if="row.userId !== 1" v-hasPermi="'system:user:remove'" link type="danger" icon="Delete" @click="onRemove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    </div>
    <div class="pager">
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @current-change="load"
        @size-change="load"
      />
    </div>

    <el-dialog v-model="formVisible" :title="form.userId ? '修改用户' : '新增用户'" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="88px">
        <el-form-item label="账号" prop="userName">
          <el-input v-model="form.userName" :disabled="!!form.userId" maxlength="64" placeholder="登录时使用" />
        </el-form-item>
        <el-form-item label="名称" prop="nickName">
          <el-input v-model="form.nickName" maxlength="64" placeholder="列表和顶栏显示的名称" />
        </el-form-item>
        <el-form-item v-if="!form.userId" label="口令" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="不填则用参数设置中的初始口令" />
        </el-form-item>
        <el-form-item label="部门" prop="deptId">
          <el-tree-select
            v-model="form.deptId"
            :data="depts"
            check-strictly
            clearable
            :render-after-expand="false"
            :props="{ label: 'deptName', value: 'deptId', children: 'children' }"
            placeholder="选择部门"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="角色" prop="roleIds">
          <el-select v-model="form.roleIds" multiple placeholder="可登录后能做什么，由角色决定" style="width: 100%">
            <el-option v-for="item in roles" :key="item.roleId" :label="item.roleName" :value="item.roleId" />
          </el-select>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phoneNumber" maxlength="16" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" maxlength="64" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.sex">
            <el-radio label="0">男</el-radio>
            <el-radio label="1">女</el-radio>
            <el-radio label="2">未知</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status" :disabled="form.userId === 1">
            <el-radio label="0">正常</el-radio>
            <el-radio label="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" maxlength="500" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="pwdVisible" title="重置口令" width="420px" destroy-on-close>
      <p class="hint">将为「{{ pwdTarget?.nickName || pwdTarget?.userName }}」设置新口令，对方需用新口令登录。</p>
      <el-form ref="pwdRef" :model="pwdForm" :rules="pwdRules" label-width="88px">
        <el-form-item label="新口令" prop="password">
          <el-input v-model="pwdForm.password" type="password" show-password placeholder="至少 5 位" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitPwd">确定</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from "element-plus";
import {
  addUser,
  changeUserStatus,
  getUser,
  getInitPassword,
  listDeptOptions,
  listRoleOptions,
  listUsers,
  removeUser,
  resetUserPwd,
  updateUser,
  type RoleOption,
  type SysUser
} from "@/api/system/user";
import type { SysDept } from "@/api/system/dept";

const loading = ref(false);
const saving = ref(false);
const rows = ref<SysUser[]>([]);
const total = ref(0);
const depts = ref<SysDept[]>([]);
const roles = ref<RoleOption[]>([]);
const query = reactive({ pageNum: 1, pageSize: 10, userName: "", status: "", deptId: undefined as number | undefined });

const formVisible = ref(false);
const formRef = ref<FormInstance>();
const form = reactive<SysUser>({});
const formRules: FormRules = {
  userName: [{ required: true, message: "请填写账号", trigger: "blur" }],
  nickName: [{ required: true, message: "请填写名称", trigger: "blur" }]
};

const pwdVisible = ref(false);
const pwdRef = ref<FormInstance>();
const pwdTarget = ref<SysUser>();
const pwdForm = reactive({ password: "" });
const pwdRules: FormRules = {
  password: [{ required: true, message: "请填写新口令", trigger: "blur" }]
};

async function load() {
  loading.value = true;
  try {
    const res = await listUsers(query);
    rows.value = res.data?.records || [];
    total.value = res.data?.total || 0;
  } finally {
    loading.value = false;
  }
}

function search() {
  query.pageNum = 1;
  load();
}

function resetQuery() {
  query.userName = "";
  query.status = "";
  query.deptId = undefined;
  search();
}

async function loadOptions() {
  const [deptRes, roleRes] = await Promise.all([listDeptOptions(), listRoleOptions()]);
  depts.value = deptRes.data || [];
  roles.value = roleRes.data || [];
}

function resetForm() {
  form.userId = undefined;
  form.deptId = undefined;
  form.userName = "";
  form.nickName = "";
  form.password = "";
  form.email = "";
  form.phoneNumber = "";
  form.sex = "0";
  form.status = "0";
  form.remark = "";
  form.roleIds = [];
}

async function openCreate() {
  resetForm();
  try {
    const res = await getInitPassword();
    form.password = res.data || "";
  } catch {
    form.password = "";
  }
  formVisible.value = true;
}

async function openEdit(row: SysUser) {
  if (!row.userId) {
    return;
  }
  const res = await getUser(row.userId);
  resetForm();
  Object.assign(form, res.data, { password: "" });
  form.roleIds = res.data?.roleIds || [];
  formVisible.value = true;
}

async function submitForm() {
  const valid = await formRef.value?.validate().catch(() => false);
  if (!valid) {
    return;
  }
  saving.value = true;
  try {
    if (form.userId) {
      await updateUser(form);
      ElMessage.success("已保存");
    } else {
      await addUser(form);
      ElMessage.success("已新增用户");
    }
    formVisible.value = false;
    await load();
  } catch {
    /* 失败原因已由请求拦截器提示 */
  } finally {
    saving.value = false;
  }
}

function openReset(row: SysUser) {
  pwdTarget.value = row;
  pwdForm.password = "";
  pwdVisible.value = true;
}

async function submitPwd() {
  const valid = await pwdRef.value?.validate().catch(() => false);
  if (!valid || !pwdTarget.value?.userId) {
    return;
  }
  saving.value = true;
  try {
    await resetUserPwd(pwdTarget.value.userId, pwdForm.password);
    ElMessage.success("口令已重置，请通知对方使用新口令登录");
    pwdVisible.value = false;
  } finally {
    saving.value = false;
  }
}

async function toggleStatus(row: SysUser) {
  if (!row.userId) {
    return;
  }
  const next = row.status === "0" ? "1" : "0";
  const action = next === "1" ? "停用" : "启用";
  await ElMessageBox.confirm(
    next === "1" ? `确定停用「${row.nickName}」？停用后将无法登录。` : `确定启用「${row.nickName}」？`,
    action,
    { type: "warning" }
  );
  await changeUserStatus(row.userId, next);
  ElMessage.success(next === "1" ? "账号已停用" : "账号已启用");
  await load();
}

async function onRemove(row: SysUser) {
  if (!row.userId) {
    return;
  }
  await ElMessageBox.confirm(`确定删除「${row.nickName}」？删除后无法登录。`, "删除用户", { type: "warning" });
  await removeUser([row.userId]);
  ElMessage.success("已删除");
  await load();
}

onMounted(async () => {
  await Promise.all([load(), loadOptions()]);
});
</script>

<style scoped>
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.hint {
  margin: 0 0 16px;
  color: #5c6370;
  font-size: 13px;
}
</style>
