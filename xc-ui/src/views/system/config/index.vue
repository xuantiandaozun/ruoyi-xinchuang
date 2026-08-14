<template>
  <el-card class="page-card page-list" shadow="never">
    <div class="page-toolbar">
      <el-form :inline="true" class="page-toolbar__filters" @submit.prevent>
        <el-form-item label="名称">
          <el-input v-model="query.configName" placeholder="按名称查找" clearable @keyup.enter="search" />
        </el-form-item>
        <el-form-item label="键名">
          <el-input v-model="query.configKey" placeholder="按键名查找" clearable @keyup.enter="search" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="search">查询</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <div class="page-toolbar__actions">
        <el-button v-hasPermi="'system:config:add'" type="primary" icon="Plus" @click="openCreate">新增</el-button>
      </div>
    </div>
    <div class="page-table">
      <el-table
        v-loading="loading"
        :data="rows"
        border
        height="100%"
        empty-text="还没有参数。现场约定的取值写在这里，改值不必重新发版。"
      >
        <el-table-column prop="configName" label="名称" min-width="140" />
        <el-table-column prop="configKey" label="键名" min-width="180" />
        <el-table-column prop="configValue" label="取值" min-width="160">
          <template #default="{ row }">{{ displayValue(row) }}</template>
        </el-table-column>
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.configType === 'Y' ? 'warning' : 'info'" size="small">
              {{ row.configType === "Y" ? "系统内置" : "自定义" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="说明" min-width="180">
          <template #default="{ row }">{{ row.remark || "—" }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="170" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button v-hasPermi="'system:config:edit'" link type="primary" icon="Edit" @click="openEdit(row)">修改</el-button>
            <el-button
              v-if="row.configType !== 'Y'"
              v-hasPermi="'system:config:remove'"
              link
              type="danger"
              icon="Delete"
              @click="onRemove(row)"
            >
              删除
            </el-button>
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

    <el-dialog v-model="formVisible" :title="form.configId ? '修改参数' : '新增参数'" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="88px">
        <el-form-item label="名称" prop="configName">
          <el-input v-model="form.configName" maxlength="128" placeholder="给操作员看的名称" />
        </el-form-item>
        <el-form-item label="键名" prop="configKey">
          <el-input
            v-model="form.configKey"
            :disabled="form.configType === 'Y'"
            maxlength="128"
            placeholder="程序读取用，如 mail.host"
          />
        </el-form-item>
        <el-form-item label="取值" prop="configValue">
          <el-input
            v-if="isSecretKey(form.configKey) || form.secret"
            v-model="form.configValue"
            type="password"
            show-password
            maxlength="500"
            placeholder="口令、密钥等"
          />
          <el-input
            v-else
            v-model="form.configValue"
            type="textarea"
            :rows="3"
            maxlength="500"
            placeholder="地址、开关或其它约定值"
          />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="form.remark" type="textarea" :rows="2" maxlength="500" placeholder="这条是干什么的，方便现场对照" />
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
  addConfig,
  getConfig,
  listConfigs,
  removeConfig,
  updateConfig,
  type SysConfig
} from "@/api/system/config";

const loading = ref(false);
const saving = ref(false);
const rows = ref<SysConfig[]>([]);
const total = ref(0);
const query = reactive({ pageNum: 1, pageSize: 10, configName: "", configKey: "" });
const formVisible = ref(false);
const formRef = ref<FormInstance>();
const form = reactive<SysConfig>({});
const formRules: FormRules = {
  configName: [{ required: true, message: "请填写名称", trigger: "blur" }],
  configKey: [{ required: true, message: "请填写键名", trigger: "blur" }]
};

function displayValue(row: SysConfig) {
  if (row.secret) {
    return "******";
  }
  return row.configValue || "—";
}

function isSecretKey(configKey?: string) {
  const key = (configKey || "").toLowerCase();
  return key.includes("password")
    || key.includes("secret")
    || key.includes("token")
    || key.includes("apikey")
    || key.includes("accesskey")
    || key.includes("appkey");
}

async function load() {
  loading.value = true;
  try {
    const res = await listConfigs(query);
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
  query.configName = "";
  query.configKey = "";
  search();
}

function resetForm() {
  form.configId = undefined;
  form.configName = "";
  form.configKey = "";
  form.configValue = "";
  form.configType = "N";
  form.secret = false;
  form.remark = "";
}

function openCreate() {
  resetForm();
  formVisible.value = true;
}

async function openEdit(row: SysConfig) {
  if (!row.configId) {
    return;
  }
  const res = await getConfig(row.configId);
  resetForm();
  Object.assign(form, res.data);
  formVisible.value = true;
}

async function submitForm() {
  const valid = await formRef.value?.validate().catch(() => false);
  if (!valid) {
    return;
  }
  saving.value = true;
  try {
    if (form.configId) {
      await updateConfig(form);
      ElMessage.success("已保存");
    } else {
      await addConfig(form);
      ElMessage.success("已新增参数");
    }
    formVisible.value = false;
    await load();
  } catch {
    /* 失败原因已由请求拦截器提示 */
  } finally {
    saving.value = false;
  }
}

async function onRemove(row: SysConfig) {
  if (!row.configId) {
    return;
  }
  await ElMessageBox.confirm(`确定删除「${row.configName}」？程序再读取该键将拿不到值。`, "删除参数", { type: "warning" });
  await removeConfig([row.configId]);
  ElMessage.success("已删除");
  await load();
}

onMounted(load);
</script>

<style scoped>
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
