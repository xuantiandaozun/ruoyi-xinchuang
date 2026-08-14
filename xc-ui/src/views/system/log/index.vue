<template>
  <el-card class="page-card page-list" shadow="never">
    <el-tabs v-model="tab" class="page-tabs">
      <el-tab-pane label="操作记录" name="oper">
        <p class="hint">{{ retainHint }}</p>
        <div class="page-toolbar">
          <el-form :inline="true" class="page-toolbar__filters" @submit.prevent>
            <el-form-item label="操作人员">
              <el-input v-model="operQuery.operName" placeholder="按人员查找" clearable @keyup.enter="searchOper" />
            </el-form-item>
            <el-form-item label="结果">
              <el-select v-model="operQuery.status" placeholder="全部" clearable style="width: 120px">
                <el-option label="成功" value="0" />
                <el-option label="失败" value="1" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" icon="Search" @click="searchOper">查询</el-button>
              <el-button icon="Refresh" @click="resetOper">重置</el-button>
            </el-form-item>
          </el-form>
          <div class="page-toolbar__actions">
            <el-button
              v-if="retainDays > 0"
              v-hasPermi="'monitor:log:remove'"
              type="danger"
              plain
              icon="Delete"
              @click="onCleanOper"
            >
              清理过期
            </el-button>
          </div>
        </div>
        <div class="page-table">
          <el-table
            v-loading="operLoading"
            :data="operRows"
            border
            height="100%"
            empty-text="还没有操作记录。增删改用户、部门、角色、菜单后会出现在这里。"
          >
          <el-table-column prop="title" label="模块" width="100" />
          <el-table-column label="动作" width="90">
            <template #default="{ row }">{{ businessLabel(row.businessType) }}</template>
          </el-table-column>
          <el-table-column prop="operName" label="操作人员" min-width="110" />
          <el-table-column prop="operUrl" label="请求" min-width="180" />
          <el-table-column prop="operIp" label="来源" min-width="120" />
          <el-table-column label="结果" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === 0 ? 'success' : 'danger'" size="small">
                {{ row.status === 0 ? "成功" : "失败" }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="operTime" label="时间" min-width="170" />
          <el-table-column prop="costTime" label="耗时(ms)" width="100" />
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button v-hasPermi="'monitor:log:list'" link type="primary" icon="View" @click="onViewOper(row)">查看</el-button>
              <el-button v-hasPermi="'monitor:log:remove'" link type="danger" icon="Delete" @click="onRemoveOper(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        </div>
        <div class="pager">
          <el-pagination
            v-model:current-page="operQuery.pageNum"
            v-model:page-size="operQuery.pageSize"
            :total="operTotal"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next"
            @current-change="loadOper"
            @size-change="loadOper"
          />
        </div>
      </el-tab-pane>
      <el-tab-pane label="登录记录" name="login">
        <p class="hint">{{ retainHint }}</p>
        <div class="page-toolbar">
          <el-form :inline="true" class="page-toolbar__filters" @submit.prevent>
            <el-form-item label="账号">
              <el-input v-model="loginQuery.userName" placeholder="按账号查找" clearable @keyup.enter="searchLogin" />
            </el-form-item>
            <el-form-item label="结果">
              <el-select v-model="loginQuery.status" placeholder="全部" clearable style="width: 120px">
                <el-option label="成功" value="0" />
                <el-option label="失败" value="1" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" icon="Search" @click="searchLogin">查询</el-button>
              <el-button icon="Refresh" @click="resetLogin">重置</el-button>
            </el-form-item>
          </el-form>
          <div class="page-toolbar__actions">
            <el-button
              v-if="retainDays > 0"
              v-hasPermi="'monitor:log:remove'"
              type="danger"
              plain
              icon="Delete"
              @click="onCleanLogin"
            >
              清理过期
            </el-button>
          </div>
        </div>
        <div class="page-table">
          <el-table
            v-loading="loginLoading"
            :data="loginRows"
            border
            height="100%"
            empty-text="还没有登录记录。登录成功或失败后会出现在这里。"
          >
          <el-table-column prop="userName" label="账号" min-width="120" />
          <el-table-column prop="ipaddr" label="来源" min-width="140" />
          <el-table-column label="结果" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === '0' ? 'success' : 'danger'" size="small">
                {{ row.status === "0" ? "成功" : "失败" }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="msg" label="说明" min-width="160" />
          <el-table-column prop="loginTime" label="时间" min-width="170" />
          <el-table-column label="操作" width="110" fixed="right">
            <template #default="{ row }">
              <el-button v-hasPermi="'monitor:log:remove'" link type="danger" icon="Delete" @click="onRemoveLogin(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        </div>
        <div class="pager">
          <el-pagination
            v-model:current-page="loginQuery.pageNum"
            v-model:page-size="loginQuery.pageSize"
            :total="loginTotal"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next"
            @current-change="loadLogin"
            @size-change="loadLogin"
          />
        </div>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="detailVisible" title="操作详情" width="720px" destroy-on-close>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="模块">{{ detail.title || "—" }}</el-descriptions-item>
        <el-descriptions-item label="动作">{{ businessLabel(detail.businessType) }}</el-descriptions-item>
        <el-descriptions-item label="操作人员">{{ detail.operName || "—" }}</el-descriptions-item>
        <el-descriptions-item label="结果">{{ detail.status === 0 ? "成功" : "失败" }}</el-descriptions-item>
        <el-descriptions-item label="请求" :span="2">{{ detail.operUrl || "—" }}</el-descriptions-item>
        <el-descriptions-item label="来源">{{ detail.operIp || "—" }}</el-descriptions-item>
        <el-descriptions-item label="耗时">{{ detail.costTime != null ? `${detail.costTime} ms` : "—" }}</el-descriptions-item>
        <el-descriptions-item label="时间" :span="2">{{ detail.operTime || "—" }}</el-descriptions-item>
      </el-descriptions>
      <p v-if="detail.errorMsg" class="error-msg">失败说明：{{ detail.errorMsg }}</p>
      <h4 class="block-title">请求内容</h4>
      <pre class="payload">{{ pretty(detail.operParam) }}</pre>
      <h4 class="block-title">返回内容</h4>
      <pre class="payload">{{ pretty(detail.jsonResult) }}</pre>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  cleanLoginLogs,
  cleanOperLogs,
  getLogPolicy,
  getOperLog,
  listLoginLogs,
  listOperLogs,
  removeLoginLogs,
  removeOperLogs,
  type SysLoginLog,
  type SysOperLog
} from "@/api/system/log";

const tab = ref("oper");
const operLoading = ref(false);
const loginLoading = ref(false);
const operRows = ref<SysOperLog[]>([]);
const loginRows = ref<SysLoginLog[]>([]);
const operTotal = ref(0);
const loginTotal = ref(0);
const retainDays = ref(90);
const detailVisible = ref(false);
const detail = ref<SysOperLog>({});
const operQuery = reactive({ pageNum: 1, pageSize: 10, operName: "", status: "" });
const loginQuery = reactive({ pageNum: 1, pageSize: 10, userName: "", status: "" });

const retainHint = computed(() => {
  if (retainDays.value > 0) {
    return `系统会定期清理过期记录，当前保留 ${retainDays.value} 天。需要马上腾空间时，可点「清理过期」。`;
  }
  return "当前未开启自动清理，记录会一直保留。";
});

function businessLabel(type?: number) {
  if (type === 1) {
    return "新增";
  }
  if (type === 2) {
    return "修改";
  }
  if (type === 3) {
    return "删除";
  }
  return "其它";
}

function pretty(value?: string) {
  if (!value) {
    return "（无）";
  }
  try {
    return JSON.stringify(JSON.parse(value), null, 2);
  } catch {
    return value;
  }
}

async function loadPolicy() {
  try {
    const res = await getLogPolicy();
    retainDays.value = res.data?.retainDays ?? 90;
  } catch {
    retainDays.value = 90;
  }
}

async function loadOper() {
  operLoading.value = true;
  try {
    const res = await listOperLogs(operQuery);
    operRows.value = res.data?.records || [];
    operTotal.value = res.data?.total || 0;
  } finally {
    operLoading.value = false;
  }
}

async function loadLogin() {
  loginLoading.value = true;
  try {
    const res = await listLoginLogs(loginQuery);
    loginRows.value = res.data?.records || [];
    loginTotal.value = res.data?.total || 0;
  } finally {
    loginLoading.value = false;
  }
}

function searchOper() {
  operQuery.pageNum = 1;
  loadOper();
}

function resetOper() {
  operQuery.operName = "";
  operQuery.status = "";
  searchOper();
}

function searchLogin() {
  loginQuery.pageNum = 1;
  loadLogin();
}

function resetLogin() {
  loginQuery.userName = "";
  loginQuery.status = "";
  searchLogin();
}

async function onViewOper(row: SysOperLog) {
  if (!row.operId) {
    return;
  }
  const res = await getOperLog(row.operId);
  detail.value = res.data || {};
  detailVisible.value = true;
}

async function onRemoveOper(row: SysOperLog) {
  if (!row.operId) {
    return;
  }
  await ElMessageBox.confirm("确定删除这条操作记录？", "删除", { type: "warning" });
  await removeOperLogs([row.operId]);
  ElMessage.success("已删除");
  await loadOper();
}

async function onRemoveLogin(row: SysLoginLog) {
  if (!row.infoId) {
    return;
  }
  await ElMessageBox.confirm("确定删除这条登录记录？", "删除", { type: "warning" });
  await removeLoginLogs([row.infoId]);
  ElMessage.success("已删除");
  await loadLogin();
}

async function onCleanOper() {
  await ElMessageBox.confirm(
    `将删除 ${retainDays.value} 天前的操作记录，无法恢复。`,
    "清理过期操作记录",
    { type: "warning" }
  );
  const res = await cleanOperLogs();
  ElMessage.success(res.msg || "已清理过期记录");
  await loadOper();
}

async function onCleanLogin() {
  await ElMessageBox.confirm(
    `将删除 ${retainDays.value} 天前的登录记录，无法恢复。`,
    "清理过期登录记录",
    { type: "warning" }
  );
  const res = await cleanLoginLogs();
  ElMessage.success(res.msg || "已清理过期记录");
  await loadLogin();
}

watch(tab, (name) => {
  if (name === "login") {
    loadLogin();
  }
});

onMounted(async () => {
  await loadPolicy();
  await loadOper();
});
</script>

<style scoped>
.hint {
  margin: 0 0 12px;
  color: var(--el-text-color-secondary);
  font-size: 13px;
  line-height: 1.5;
}
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
.block-title {
  margin: 16px 0 8px;
  font-size: 14px;
  font-weight: 600;
}
.payload {
  margin: 0;
  max-height: 240px;
  overflow: auto;
  padding: 12px;
  background: var(--el-fill-color-light);
  border-radius: 4px;
  font-size: 12px;
  line-height: 1.5;
  white-space: pre-wrap;
  word-break: break-all;
}
.error-msg {
  margin: 12px 0 0;
  color: var(--el-color-danger);
  font-size: 13px;
}
</style>
