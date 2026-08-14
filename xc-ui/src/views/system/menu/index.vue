<template>
  <el-card class="page-card page-list" shadow="never">
    <div class="page-toolbar">
      <el-form :inline="true" class="page-toolbar__filters" @submit.prevent>
        <el-form-item label="菜单名称">
          <el-input v-model="query.menuName" placeholder="按名称查找" clearable @keyup.enter="load" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="load">查询</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <div class="page-toolbar__actions">
        <el-button v-hasPermi="'system:menu:add'" type="primary" icon="Plus" @click="openCreate()">新增</el-button>
      </div>
    </div>
    <div class="page-table">
    <el-table
      v-loading="loading"
      :data="rows"
      border
      height="100%"
      row-key="menuId"
      :tree-props="{ children: 'children' }"
      default-expand-all
      empty-text="还没有菜单。"
    >
      <el-table-column prop="menuName" label="菜单名称" min-width="180" />
      <el-table-column label="图标" width="70" align="center">
        <template #default="{ row }">
          <AppIcon v-if="isTopMenu(row)" :name="row.icon" :size="16" />
          <span v-else>—</span>
        </template>
      </el-table-column>
      <el-table-column label="类型" width="90">
        <template #default="{ row }">{{ typeLabel(row.menuType) }}</template>
      </el-table-column>
      <el-table-column prop="orderNum" label="排序" width="80" />
      <el-table-column prop="routePath" label="路由地址" min-width="140">
        <template #default="{ row }">{{ row.routePath || "—" }}</template>
      </el-table-column>
      <el-table-column prop="perms" label="权限标识" min-width="160">
        <template #default="{ row }">{{ row.perms || "—" }}</template>
      </el-table-column>
      <el-table-column label="显示" width="80">
        <template #default="{ row }">{{ row.visible === "1" ? "隐藏" : "显示" }}</template>
      </el-table-column>
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === '0' ? 'success' : 'info'" size="small">
            {{ row.status === "0" ? "正常" : "停用" }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="240" fixed="right">
        <template #default="{ row }">
          <el-button v-hasPermi="'system:menu:add'" link type="primary" icon="Plus" @click="openCreate(row.menuId)">新增</el-button>
          <el-button v-hasPermi="'system:menu:edit'" link type="primary" icon="Edit" @click="openEdit(row)">修改</el-button>
          <el-button v-hasPermi="'system:menu:remove'" link type="danger" icon="Delete" @click="onRemove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    </div>

    <el-dialog v-model="formVisible" :title="form.menuId ? '修改菜单' : '新增菜单'" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="96px">
        <el-form-item label="上级菜单">
          <el-tree-select
            v-model="form.parentId"
            :data="parentOptions"
            check-strictly
            :render-after-expand="false"
            :props="{ label: 'menuName', value: 'menuId', children: 'children' }"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="菜单类型" prop="menuType">
          <el-radio-group v-model="form.menuType">
            <el-radio label="M">目录</el-radio>
            <el-radio label="C">菜单</el-radio>
            <el-radio label="F">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="菜单名称" prop="menuName">
          <el-input
            v-model="form.menuName"
            maxlength="64"
            :placeholder="form.menuType === 'F' ? '如用户新增' : '如用户管理，尽量四个字'"
          />
        </el-form-item>
        <el-form-item v-if="isTopLevelForm" label="图标">
          <IconSelect v-model="form.icon" />
        </el-form-item>
        <el-form-item v-if="form.menuType !== 'F'" label="路由地址">
          <el-input v-model="form.routePath" maxlength="200" placeholder="如 user" />
        </el-form-item>
        <el-form-item v-if="form.menuType === 'C'" label="组件路径">
          <el-input v-model="form.component" maxlength="255" placeholder="如 system/user/index" />
        </el-form-item>
        <el-form-item v-if="form.menuType === 'F'" label="权限标识">
          <el-input v-model="form.perms" maxlength="128" placeholder="如 system:user:add" />
        </el-form-item>
        <el-form-item label="显示顺序">
          <el-input-number v-model="form.orderNum" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item v-if="form.menuType !== 'F'" label="显示">
          <el-radio-group v-model="form.visible">
            <el-radio label="0">显示</el-radio>
            <el-radio label="1">隐藏</el-radio>
          </el-radio-group>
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
import { computed, onMounted, reactive, ref, watch } from "vue";
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from "element-plus";
import { addMenu, listMenus, removeMenu, updateMenu, type SysMenu } from "@/api/system/menu";
import { useUserStore } from "@/stores/user";
import AppIcon from "@/components/AppIcon.vue";
import IconSelect from "@/components/IconSelect.vue";

const userStore = useUserStore();
const loading = ref(false);
const saving = ref(false);
const rows = ref<SysMenu[]>([]);
const query = reactive({ menuName: "" });
const formVisible = ref(false);
const formRef = ref<FormInstance>();
const form = reactive<SysMenu>({});
const formRules: FormRules = {
  menuName: [{ required: true, message: "请填写菜单名称", trigger: "blur" }],
  menuType: [{ required: true, message: "请选择菜单类型", trigger: "change" }]
};

const parentOptions = computed(() => {
  if (userStore.isAdmin) {
    return [{ menuId: 0, menuName: "顶级", children: rows.value }];
  }
  return rows.value;
});

const isTopLevelForm = computed(() => (form.parentId ?? 0) === 0 && form.menuType !== "F");

function isTopMenu(row: SysMenu) {
  return (row.parentId ?? 0) === 0 && row.menuType !== "F";
}

watch(
  () => [form.parentId, form.menuType],
  () => {
    if (!isTopLevelForm.value) {
      form.icon = "";
    }
  }
);

function typeLabel(type?: string) {
  if (type === "M") {
    return "目录";
  }
  if (type === "C") {
    return "菜单";
  }
  if (type === "F") {
    return "按钮";
  }
  return type || "—";
}

async function load() {
  loading.value = true;
  try {
    const res = await listMenus({ menuName: query.menuName });
    rows.value = res.data || [];
  } finally {
    loading.value = false;
  }
}

function resetQuery() {
  query.menuName = "";
  load();
}

function resetForm(parentId?: number) {
  form.menuId = undefined;
  form.parentId = parentId;
  form.menuName = "";
  form.menuType = "C";
  form.orderNum = 0;
  form.routePath = "";
  form.component = "";
  form.perms = "";
  form.icon = "";
  form.visible = "0";
  form.status = "0";
}

function openCreate(parentId?: number) {
  resetForm(parentId ?? (userStore.isAdmin ? 0 : undefined));
  formVisible.value = true;
}

function openEdit(row: SysMenu) {
  Object.assign(form, {
    menuId: row.menuId,
    parentId: row.parentId ?? 0,
    menuName: row.menuName,
    menuType: row.menuType,
    orderNum: row.orderNum ?? 0,
    routePath: row.routePath || "",
    component: row.component || "",
    perms: row.perms || "",
    icon: row.icon || "",
    visible: row.visible || "0",
    status: row.status || "0"
  });
  formVisible.value = true;
}

async function submitForm() {
  const valid = await formRef.value?.validate().catch(() => false);
  if (!valid) {
    return;
  }
  if (!isTopLevelForm.value) {
    form.icon = "";
  }
  saving.value = true;
  try {
    if (form.menuId) {
      await updateMenu(form);
      ElMessage.success("已保存");
    } else {
      await addMenu(form);
      ElMessage.success("已新增菜单");
    }
    formVisible.value = false;
    await load();
  } catch {
    /* 失败原因已由请求拦截器提示 */
  } finally {
    saving.value = false;
  }
}

async function onRemove(row: SysMenu) {
  if (!row.menuId) {
    return;
  }
  await ElMessageBox.confirm(`确定删除「${row.menuName}」？有下级时请先删下级。`, "删除菜单", { type: "warning" });
  await removeMenu(row.menuId);
  ElMessage.success("已删除");
  await load();
}

onMounted(load);
</script>
