<template>
  <el-card class="page-card page-list" shadow="never">
    <div class="page-toolbar">
      <el-form :inline="true" class="page-toolbar__filters" @submit.prevent>
        <el-form-item label="字典名称">
          <el-input v-model="query.dictName" placeholder="按名称查找" clearable @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="字典类型">
          <el-input v-model="query.dictType" placeholder="按类型查找" clearable @keyup.enter="search" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="search">查询</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <div class="page-toolbar__actions">
        <el-button v-hasPermi="'system:dict:add'" type="primary" icon="Plus" @click="openCreateType">新增</el-button>
      </div>
    </div>
    <div class="page-table">
      <el-table
        v-loading="loading"
        :data="rows"
        border
        height="100%"
        empty-text="还没有字典。可新增一类取值，再维护具体选项。"
      >
      <el-table-column prop="dictName" label="字典名称" min-width="140" />
      <el-table-column prop="dictType" label="字典类型" min-width="160" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === '0' ? 'success' : 'info'" size="small">
            {{ row.status === "0" ? "正常" : "停用" }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" min-width="160">
        <template #default="{ row }">{{ row.remark || "—" }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="170" />
      <el-table-column label="操作" width="260" fixed="right">
        <template #default="{ row }">
          <el-button v-hasPermi="'system:dict:query'" link type="primary" icon="Tickets" @click="openData(row)">字典项</el-button>
          <el-button v-hasPermi="'system:dict:edit'" link type="primary" icon="Edit" @click="openEditType(row)">修改</el-button>
          <el-button v-hasPermi="'system:dict:remove'" link type="danger" icon="Delete" @click="onRemoveType(row)">删除</el-button>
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

    <el-dialog v-model="typeVisible" :title="typeForm.dictId ? '修改字典' : '新增字典'" width="480px" destroy-on-close>
      <el-form ref="typeRef" :model="typeForm" :rules="typeRules" label-width="96px">
        <el-form-item label="字典名称" prop="dictName">
          <el-input v-model="typeForm.dictName" maxlength="64" placeholder="给操作员看的名称" />
        </el-form-item>
        <el-form-item label="字典类型" prop="dictType">
          <el-input v-model="typeForm.dictType" maxlength="64" placeholder="英文标识，不能重复" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="typeForm.status">
            <el-radio label="0">正常</el-radio>
            <el-radio label="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="typeForm.remark" type="textarea" :rows="2" maxlength="500" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="typeVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitType">保存</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="dataVisible" :title="`字典项 · ${currentType?.dictName || ''}`" size="640px" destroy-on-close>
      <div class="drawer-head">
        <el-button v-hasPermi="'system:dict:add'" type="primary" icon="Plus" @click="openCreateData">新增字典项</el-button>
      </div>
      <el-table v-loading="dataLoading" :data="dataRows" border empty-text="还没有字典项。">
        <el-table-column prop="dictLabel" label="标签" min-width="120" />
        <el-table-column prop="dictValue" label="取值" min-width="120" />
        <el-table-column prop="dictSort" label="排序" width="80" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === '0' ? 'success' : 'info'" size="small">
              {{ row.status === "0" ? "正常" : "停用" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button v-hasPermi="'system:dict:edit'" link type="primary" icon="Edit" @click="openEditData(row)">修改</el-button>
            <el-button v-hasPermi="'system:dict:remove'" link type="danger" icon="Delete" @click="onRemoveData(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination
          v-model:current-page="dataQuery.pageNum"
          v-model:page-size="dataQuery.pageSize"
          :total="dataTotal"
          layout="total, prev, pager, next"
          @current-change="loadData"
        />
      </div>
    </el-drawer>

    <el-dialog v-model="dataFormVisible" :title="dataForm.dictCode ? '修改字典项' : '新增字典项'" width="460px" append-to-body destroy-on-close>
      <el-form ref="dataRef" :model="dataForm" :rules="dataRules" label-width="88px">
        <el-form-item label="标签" prop="dictLabel">
          <el-input v-model="dataForm.dictLabel" maxlength="64" placeholder="界面上看到的文字" />
        </el-form-item>
        <el-form-item label="取值" prop="dictValue">
          <el-input v-model="dataForm.dictValue" maxlength="64" placeholder="程序使用的值" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="dataForm.dictSort" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="dataForm.status">
            <el-radio label="0">正常</el-radio>
            <el-radio label="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dataFormVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitData">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from "element-plus";
import {
  addDictData,
  addDictType,
  listDictData,
  listDictTypes,
  removeDictData,
  removeDictType,
  updateDictData,
  updateDictType,
  type SysDictData,
  type SysDictType
} from "@/api/system/dict";

const loading = ref(false);
const saving = ref(false);
const rows = ref<SysDictType[]>([]);
const total = ref(0);
const query = reactive({ pageNum: 1, pageSize: 10, dictName: "", dictType: "" });

const typeVisible = ref(false);
const typeRef = ref<FormInstance>();
const typeForm = reactive<SysDictType>({});
const typeRules: FormRules = {
  dictName: [{ required: true, message: "请填写字典名称", trigger: "blur" }],
  dictType: [{ required: true, message: "请填写字典类型", trigger: "blur" }]
};

const dataVisible = ref(false);
const dataLoading = ref(false);
const dataRows = ref<SysDictData[]>([]);
const dataTotal = ref(0);
const currentType = ref<SysDictType>();
const dataQuery = reactive({ pageNum: 1, pageSize: 10, dictType: "" });

const dataFormVisible = ref(false);
const dataRef = ref<FormInstance>();
const dataForm = reactive<SysDictData>({});
const dataRules: FormRules = {
  dictLabel: [{ required: true, message: "请填写标签", trigger: "blur" }],
  dictValue: [{ required: true, message: "请填写取值", trigger: "blur" }]
};

async function load() {
  loading.value = true;
  try {
    const res = await listDictTypes(query);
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
  query.dictName = "";
  query.dictType = "";
  search();
}

function openCreateType() {
  Object.assign(typeForm, { dictId: undefined, dictName: "", dictType: "", status: "0", remark: "" });
  typeVisible.value = true;
}

function openEditType(row: SysDictType) {
  Object.assign(typeForm, row);
  typeVisible.value = true;
}

async function submitType() {
  const valid = await typeRef.value?.validate().catch(() => false);
  if (!valid) {
    return;
  }
  saving.value = true;
  try {
    if (typeForm.dictId) {
      await updateDictType(typeForm);
      ElMessage.success("已保存");
    } else {
      await addDictType(typeForm);
      ElMessage.success("已新增字典");
    }
    typeVisible.value = false;
    await load();
  } catch {
    /* 失败原因已由请求拦截器提示 */
  } finally {
    saving.value = false;
  }
}

async function onRemoveType(row: SysDictType) {
  if (!row.dictId) {
    return;
  }
  await ElMessageBox.confirm(`确定删除「${row.dictName}」？其中的字典项会一并删除。`, "删除字典", { type: "warning" });
  await removeDictType([row.dictId]);
  ElMessage.success("已删除");
  await load();
}

async function openData(row: SysDictType) {
  currentType.value = row;
  dataQuery.dictType = row.dictType || "";
  dataQuery.pageNum = 1;
  dataVisible.value = true;
  await loadData();
}

async function loadData() {
  if (!dataQuery.dictType) {
    return;
  }
  dataLoading.value = true;
  try {
    const res = await listDictData(dataQuery);
    dataRows.value = res.data?.records || [];
    dataTotal.value = res.data?.total || 0;
  } finally {
    dataLoading.value = false;
  }
}

function openCreateData() {
  Object.assign(dataForm, {
    dictCode: undefined,
    dictType: currentType.value?.dictType,
    dictLabel: "",
    dictValue: "",
    dictSort: 0,
    status: "0"
  });
  dataFormVisible.value = true;
}

function openEditData(row: SysDictData) {
  Object.assign(dataForm, row);
  dataFormVisible.value = true;
}

async function submitData() {
  const valid = await dataRef.value?.validate().catch(() => false);
  if (!valid) {
    return;
  }
  saving.value = true;
  try {
    if (dataForm.dictCode) {
      await updateDictData(dataForm);
      ElMessage.success("已保存");
    } else {
      await addDictData(dataForm);
      ElMessage.success("已新增字典项");
    }
    dataFormVisible.value = false;
    await loadData();
  } catch {
    /* 失败原因已由请求拦截器提示 */
  } finally {
    saving.value = false;
  }
}

async function onRemoveData(row: SysDictData) {
  if (!row.dictCode) {
    return;
  }
  await ElMessageBox.confirm(`确定删除「${row.dictLabel}」？`, "删除字典项", { type: "warning" });
  await removeDictData([row.dictCode]);
  ElMessage.success("已删除");
  await loadData();
}

onMounted(load);
</script>

<style scoped>
.drawer-head {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  margin-bottom: 12px;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
