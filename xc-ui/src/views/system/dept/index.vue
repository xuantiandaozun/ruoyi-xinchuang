<template>
  <el-card class="page-card page-list" shadow="never">
    <div class="page-toolbar">
      <el-form :inline="true" class="page-toolbar__filters" @submit.prevent>
        <el-form-item label="部门名称">
          <el-input v-model="query.deptName" placeholder="按名称查找" clearable @keyup.enter="load" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="正常" value="0" />
            <el-option label="停用" value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="load">查询</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <div class="page-toolbar__actions">
        <el-button v-hasPermi="'system:dept:add'" type="primary" icon="Plus" @click="openCreate(0)">新增</el-button>
      </div>
    </div>
    <div class="page-table">
      <el-table
        v-loading="loading"
        :data="rows"
        border
        height="100%"
        row-key="deptId"
        :tree-props="{ children: 'children' }"
        default-expand-all
        empty-text="还没有部门。先建组织，再把用户归进去。"
      >
        <el-table-column prop="deptName" label="部门名称" min-width="180" />
        <el-table-column prop="leader" label="负责人" min-width="120">
          <template #default="{ row }">{{ row.leader || "—" }}</template>
        </el-table-column>
        <el-table-column prop="phone" label="联系电话" min-width="130">
          <template #default="{ row }">{{ row.phone || "—" }}</template>
        </el-table-column>
        <el-table-column prop="orderNum" label="排序" width="80" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === '0' ? 'success' : 'info'" size="small">
              {{ row.status === "0" ? "正常" : "停用" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button v-hasPermi="'system:dept:add'" link type="primary" icon="Plus" @click="openCreate(row.deptId)">新增</el-button>
            <el-button v-hasPermi="'system:dept:edit'" link type="primary" icon="Edit" @click="openEdit(row)">修改</el-button>
            <el-button v-hasPermi="'system:dept:remove'" link type="danger" icon="Delete" @click="onRemove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="formVisible" :title="form.deptId ? '修改部门' : '新增部门'" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="96px">
        <el-form-item label="上级部门">
          <el-tree-select
            v-model="form.parentId"
            :data="parentOptions"
            check-strictly
            :render-after-expand="false"
            :props="{ label: 'deptName', value: 'deptId', children: 'children', disabled: 'disabled' }"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="部门名称" prop="deptName">
          <el-input v-model="form.deptName" maxlength="64" placeholder="如研发部" />
        </el-form-item>
        <el-form-item label="显示顺序">
          <el-input-number v-model="form.orderNum" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="form.leader" maxlength="64" placeholder="可选" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.phone" maxlength="16" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" maxlength="64" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio label="0">正常</el-radio>
            <el-radio label="1">停用</el-radio>
          </el-radio-group>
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
import { computed, onMounted, reactive, ref } from "vue";
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from "element-plus";
import { addDept, listDepts, removeDept, updateDept, type SysDept } from "@/api/system/dept";

interface DeptOption extends SysDept {
  disabled?: boolean;
  children?: DeptOption[];
}

const loading = ref(false);
const saving = ref(false);
const rows = ref<SysDept[]>([]);
const query = reactive({ deptName: "", status: "" });
const formVisible = ref(false);
const formRef = ref<FormInstance>();
const form = reactive<SysDept>({});
const formRules: FormRules = {
  deptName: [{ required: true, message: "请填写部门名称", trigger: "blur" }]
};

const parentOptions = computed(() => [
  { deptId: 0, deptName: "顶级", children: markDisabled(rows.value, form.deptId) }
]);

function markDisabled(nodes: SysDept[] | undefined, currentId?: number): DeptOption[] {
  if (!nodes?.length) {
    return [];
  }
  return nodes.map((node) => {
    const blocked = currentId != null && isSelfOrDescendant(node, currentId);
    return {
      ...node,
      disabled: blocked,
      children: markDisabled(node.children, currentId)
    };
  });
}

function isSelfOrDescendant(node: SysDept, currentId: number): boolean {
  if (node.deptId === currentId) {
    return true;
  }
  return (node.children || []).some((child) => isSelfOrDescendant(child, currentId));
}

async function load() {
  loading.value = true;
  try {
    const res = await listDepts({ deptName: query.deptName, status: query.status });
    rows.value = res.data || [];
  } finally {
    loading.value = false;
  }
}

function resetQuery() {
  query.deptName = "";
  query.status = "";
  load();
}

function resetForm(parentId: number) {
  form.deptId = undefined;
  form.parentId = parentId;
  form.deptName = "";
  form.orderNum = 0;
  form.leader = "";
  form.phone = "";
  form.email = "";
  form.status = "0";
}

function openCreate(parentId?: number) {
  resetForm(parentId ?? 0);
  formVisible.value = true;
}

function openEdit(row: SysDept) {
  Object.assign(form, {
    deptId: row.deptId,
    parentId: row.parentId ?? 0,
    deptName: row.deptName,
    orderNum: row.orderNum ?? 0,
    leader: row.leader || "",
    phone: row.phone || "",
    email: row.email || "",
    status: row.status || "0"
  });
  formVisible.value = true;
}

async function submitForm() {
  const valid = await formRef.value?.validate().catch(() => false);
  if (!valid) {
    return;
  }
  saving.value = true;
  try {
    if (form.deptId) {
      await updateDept(form);
      ElMessage.success("已保存");
    } else {
      await addDept(form);
      ElMessage.success("已新增部门");
    }
    formVisible.value = false;
    await load();
  } catch {
    /* 失败原因已由请求拦截器提示 */
  } finally {
    saving.value = false;
  }
}

async function onRemove(row: SysDept) {
  if (!row.deptId) {
    return;
  }
  await ElMessageBox.confirm(
    `确定删除「${row.deptName}」？有下级或已分配用户时不能删。`,
    "删除部门",
    { type: "warning" }
  );
  await removeDept(row.deptId);
  ElMessage.success("已删除");
  await load();
}

onMounted(load);
</script>
