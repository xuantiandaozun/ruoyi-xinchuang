<template>
  <el-card class="page-card page-list" shadow="never">
    <div class="page-toolbar">
      <el-form :inline="true" class="page-toolbar__filters" @submit.prevent>
        <el-form-item label="账号">
          <el-input v-model="query.userName" placeholder="按账号查找" clearable @keyup.enter="search" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="search">查询</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    <div class="page-table">
      <el-table
        v-loading="loading"
        :data="rows"
        border
        height="100%"
        empty-text="当前没有在线会话。"
      >
        <el-table-column prop="userName" label="账号" min-width="120" />
        <el-table-column prop="nickName" label="名称" min-width="120">
          <template #default="{ row }">{{ row.nickName || "—" }}</template>
        </el-table-column>
        <el-table-column prop="loginIp" label="登录地址" min-width="140">
          <template #default="{ row }">{{ row.loginIp || "—" }}</template>
        </el-table-column>
        <el-table-column prop="loginTime" label="登录时间" min-width="170">
          <template #default="{ row }">{{ row.loginTime || "—" }}</template>
        </el-table-column>
        <el-table-column prop="remainingText" label="剩余有效" width="110">
          <template #default="{ row }">{{ row.remainingText || "—" }}</template>
        </el-table-column>
        <el-table-column prop="client" label="客户端" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">{{ row.client || "—" }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="!row.current"
              v-hasPermi="'monitor:online:forceLogout'"
              link
              type="danger"
              icon="SwitchButton"
              @click="onKick(row)"
            >
              强退
            </el-button>
            <span v-else class="current">当前</span>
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
  </el-card>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { forceLogout, listOnlineUsers, type OnlineUser } from "@/api/monitor/online";

const loading = ref(false);
const rows = ref<OnlineUser[]>([]);
const total = ref(0);
const query = reactive({ pageNum: 1, pageSize: 10, userName: "" });

async function load() {
  loading.value = true;
  try {
    const res = await listOnlineUsers(query);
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
  query.pageNum = 1;
  load();
}

async function onKick(row: OnlineUser) {
  await ElMessageBox.confirm(
    `确定强退「${row.nickName || row.userName}」？对方需要重新登录。`,
    "强退",
    { type: "warning" }
  );
  await forceLogout(row.tokenId);
  ElMessage.success("已强退");
  load();
}

onMounted(load);
</script>

<style scoped>
.current {
  color: var(--xc-muted);
  font-size: 13px;
}
</style>
