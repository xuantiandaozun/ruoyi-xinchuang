<template>
  <el-card class="page-card page-list" shadow="never">
    <div class="page-toolbar">
      <el-form :inline="true" class="page-toolbar__filters" @submit.prevent>
        <el-form-item label="角色名称">
          <el-input v-model="query.roleName" placeholder="按名称查找" clearable @keyup.enter="search" />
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
        <el-button v-hasPermi="'system:role:add'" type="primary" icon="Plus" @click="openCreate">新增</el-button>
      </div>
    </div>
    <div class="page-table">
      <el-table
        v-loading="loading"
        :data="rows"
        border
        height="100%"
        empty-text="还没有角色。可以新增一个，并勾选能使用的菜单。"
      >
      <el-table-column prop="roleName" label="角色名称" min-width="140" />
      <el-table-column prop="roleKey" label="权限字符" min-width="120" />
      <el-table-column prop="roleSort" label="显示顺序" width="100" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === '0' ? 'success' : 'info'" size="small">
            {{ row.status === "0" ? "正常" : "停用" }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="170" />
      <el-table-column label="操作" width="240" fixed="right">
        <template #default="{ row }">
          <el-button v-hasPermi="'system:role:edit'" link type="primary" icon="Edit" @click="openEdit(row)">修改</el-button>
          <el-button v-if="row.roleId !== 1" v-hasPermi="'system:role:edit'" link type="primary" icon="Switch" @click="toggleStatus(row)">
            {{ row.status === "0" ? "停用" : "启用" }}
          </el-button>
          <el-button v-if="row.roleId !== 1" v-hasPermi="'system:role:remove'" link type="danger" icon="Delete" @click="onRemove(row)">删除</el-button>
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

    <el-dialog
      v-model="formVisible"
      :title="form.roleId ? '修改角色' : '新增角色'"
      width="560px"
      destroy-on-close
      @opened="applyCheckedMenus"
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="96px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" maxlength="64" placeholder="给操作员看的名称" />
        </el-form-item>
        <el-form-item label="权限字符" prop="roleKey">
          <el-input v-model="form.roleKey" :disabled="form.roleId === 1" maxlength="64" placeholder="英文标识，不能重复" />
        </el-form-item>
        <el-form-item label="显示顺序">
          <el-input-number v-model="form.roleSort" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status" :disabled="form.roleId === 1">
            <el-radio label="0">正常</el-radio>
            <el-radio label="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="菜单权限">
          <el-alert
            v-if="form.roleId === 1"
            title="系统管理员默认可以使用全部功能，不必再勾选。"
            type="info"
            :closable="false"
            show-icon
          />
          <el-tree
            v-else
            ref="treeRef"
            :data="menuTree"
            show-checkbox
            node-key="menuId"
            :props="{ label: 'menuName', children: 'children' }"
            default-expand-all
            :check-strictly="false"
          />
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
  </el-card>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from "element-plus";
import {
  addRole,
  changeRoleStatus,
  getRole,
  listRoleMenuTree,
  listRoles,
  removeRole,
  updateRole,
  type SysRole
} from "@/api/system/role";
import type { SysMenu } from "@/api/system/menu";

const loading = ref(false);
const saving = ref(false);
const rows = ref<SysRole[]>([]);
const total = ref(0);
const menuTree = ref<SysMenu[]>([]);
const query = reactive({ pageNum: 1, pageSize: 10, roleName: "", status: "" });
const formVisible = ref(false);
const formRef = ref<FormInstance>();
const treeRef = ref();
const pendingCheckedKeys = ref<number[]>([]);
const form = reactive<SysRole>({});
const formRules: FormRules = {
  roleName: [{ required: true, message: "请填写角色名称", trigger: "blur" }],
  roleKey: [{ required: true, message: "请填写权限字符", trigger: "blur" }]
};

async function load() {
  loading.value = true;
  try {
    const res = await listRoles(query);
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
  query.roleName = "";
  query.status = "";
  search();
}

async function loadMenus() {
  const res = await listRoleMenuTree();
  menuTree.value = res.data || [];
}

function resetForm() {
  form.roleId = undefined;
  form.roleName = "";
  form.roleKey = "";
  form.roleSort = 0;
  form.status = "0";
  form.remark = "";
  form.menuIds = [];
}

function leafMenuIds(ids: number[] | undefined, nodes: SysMenu[]): number[] {
  if (!ids?.length) {
    return [];
  }
  const selected = new Set(ids.map(Number));
  const leaves: number[] = [];
  const walk = (list: SysMenu[]) => {
    for (const node of list) {
      const kids = node.children;
      if (kids && kids.length > 0) {
        walk(kids);
      } else if (node.menuId != null && selected.has(Number(node.menuId))) {
        leaves.push(node.menuId);
      }
    }
  };
  walk(nodes);
  return leaves;
}

function applyCheckedMenus() {
  treeRef.value?.setCheckedKeys(pendingCheckedKeys.value);
}

function openCreate() {
  resetForm();
  pendingCheckedKeys.value = [];
  formVisible.value = true;
}

async function openEdit(row: SysRole) {
  if (!row.roleId) {
    return;
  }
  const res = await getRole(row.roleId);
  resetForm();
  Object.assign(form, res.data);
  // 库里存了半选父节点，直接勾父节点会把未授权的子菜单一并勾上
  pendingCheckedKeys.value = leafMenuIds(res.data?.menuIds, menuTree.value);
  formVisible.value = true;
}

function collectMenuIds(): number[] {
  const tree = treeRef.value;
  if (!tree) {
    return [];
  }
  const checked = (tree.getCheckedKeys() as number[]) || [];
  const half = (tree.getHalfCheckedKeys() as number[]) || [];
  return [...checked, ...half];
}

async function submitForm() {
  const valid = await formRef.value?.validate().catch(() => false);
  if (!valid) {
    return;
  }
  saving.value = true;
  try {
    const payload: SysRole = { ...form, menuIds: form.roleId === 1 ? form.menuIds : collectMenuIds() };
    if (form.roleId) {
      await updateRole(payload);
      ElMessage.success("已保存");
    } else {
      await addRole(payload);
      ElMessage.success("已新增角色");
    }
    formVisible.value = false;
    await load();
  } catch {
    /* 失败原因已由请求拦截器提示 */
  } finally {
    saving.value = false;
  }
}

async function toggleStatus(row: SysRole) {
  if (!row.roleId) {
    return;
  }
  const next = row.status === "0" ? "1" : "0";
  await ElMessageBox.confirm(
    next === "1" ? `确定停用「${row.roleName}」？该角色下的用户将无法使用对应功能。` : `确定启用「${row.roleName}」？`,
    next === "1" ? "停用角色" : "启用角色",
    { type: "warning" }
  );
  await changeRoleStatus(row.roleId, next);
  ElMessage.success(next === "1" ? "角色已停用" : "角色已启用");
  await load();
}

async function onRemove(row: SysRole) {
  if (!row.roleId) {
    return;
  }
  await ElMessageBox.confirm(`确定删除「${row.roleName}」？仍有用户使用时无法删除。`, "删除角色", { type: "warning" });
  await removeRole([row.roleId]);
  ElMessage.success("已删除");
  await load();
}

onMounted(async () => {
  await Promise.all([load(), loadMenus()]);
});
</script>

<style scoped>
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
