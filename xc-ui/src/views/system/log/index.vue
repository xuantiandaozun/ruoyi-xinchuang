<template>
  <el-card class="page-card" shadow="never">
    <template #header>日志</template>
    <el-tabs v-model="tab">
      <el-tab-pane label="操作记录" name="oper">
        <el-form :inline="true" class="page-toolbar" @submit.prevent>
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
            <el-button type="primary" @click="searchOper">查询</el-button>
            <el-button @click="resetOper">重置</el-button>
            <el-button type="danger" plain @click="onCleanOper">清空</el-button>
          </el-form-item>
        </el-form>
        <el-table v-loading="operLoading" :data="operRows" border empty-text="还没有操作记录。增删改用户、角色、菜单后会出现在这里。">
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
          <el-table-column label="操作" width="90" fixed="right">
            <template #default="{ row }">
              <el-button link type="danger" @click="onRemoveOper(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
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
        <el-form :inline="true" class="page-toolbar" @submit.prevent>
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
            <el-button type="primary" @click="searchLogin">查询</el-button>
            <el-button @click="resetLogin">重置</el-button>
            <el-button type="danger" plain @click="onCleanLogin">清空</el-button>
          </el-form-item>
        </el-form>
        <el-table v-loading="loginLoading" :data="loginRows" border empty-text="还没有登录记录。登录成功或失败后会出现在这里。">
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
          <el-table-column label="操作" width="90" fixed="right">
            <template #default="{ row }">
              <el-button link type="danger" @click="onRemoveLogin(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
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
  </el-card>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref, watch } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  cleanLoginLogs,
  cleanOperLogs,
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
const operQuery = reactive({ pageNum: 1, pageSize: 10, operName: "", status: "" });
const loginQuery = reactive({ pageNum: 1, pageSize: 10, userName: "", status: "" });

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
  await ElMessageBox.confirm("将删除全部操作记录，无法恢复。", "清空操作记录", { type: "warning" });
  await cleanOperLogs();
  ElMessage.success("操作记录已清空");
  await loadOper();
}

async function onCleanLogin() {
  await ElMessageBox.confirm("将删除全部登录记录，无法恢复。", "清空登录记录", { type: "warning" });
  await cleanLoginLogs();
  ElMessage.success("登录记录已清空");
  await loadLogin();
}

watch(tab, (name) => {
  if (name === "login") {
    loadLogin();
  }
});

onMounted(loadOper);
</script>

<style scoped>
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
