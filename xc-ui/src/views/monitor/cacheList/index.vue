<template>
  <el-card class="page-card page-list" shadow="never">
    <div v-if="disabled" class="empty-wrap">
      <el-alert :title="disabledMessage" type="info" :closable="false" show-icon />
    </div>
    <template v-else>
      <div class="page-toolbar">
        <el-form :inline="true" class="page-toolbar__filters" @submit.prevent>
          <el-form-item label="键名">
            <el-input v-model="query.cacheKey" placeholder="按键名查找" clearable @keyup.enter="search" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="search">查询</el-button>
            <el-button icon="Refresh" @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="page-toolbar__actions">
          <el-button v-hasPermi="'monitor:cache:remove'" type="danger" plain icon="Delete" @click="onClear">
            清理本系统缓存
          </el-button>
        </div>
      </div>
      <div class="page-table">
        <el-table
          v-loading="loading"
          :data="rows"
          border
          height="100%"
          empty-text="当前没有本系统写入的缓存。"
        >
          <el-table-column prop="cacheKey" label="键名" min-width="280" show-overflow-tooltip />
          <el-table-column prop="remainingText" label="剩余有效" width="120">
            <template #default="{ row }">{{ row.remainingText || "—" }}</template>
          </el-table-column>
          <el-table-column label="操作" width="160" fixed="right">
            <template #default="{ row }">
              <el-button v-hasPermi="'monitor:cache:query'" link type="primary" icon="View" @click="onView(row)">
                查看
              </el-button>
              <el-button v-hasPermi="'monitor:cache:remove'" link type="danger" icon="Delete" @click="onRemove(row)">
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
    </template>

    <el-dialog v-model="viewVisible" title="缓存内容" width="640px" destroy-on-close>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="键名">{{ viewRow?.cacheKey }}</el-descriptions-item>
        <el-descriptions-item label="剩余有效">{{ viewRow?.remainingText || "—" }}</el-descriptions-item>
      </el-descriptions>
      <pre class="cache-value">{{ viewRow?.cacheValue || "—" }}</pre>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  clearOwnedCache,
  getCacheInfo,
  getCacheValue,
  listCacheKeys,
  removeCacheKey,
  type CacheKey,
  type CacheValue
} from "@/api/monitor/cache";

const loading = ref(false);
const disabled = ref(false);
const disabledMessage = ref("当前未使用外部缓存。");
const rows = ref<CacheKey[]>([]);
const total = ref(0);
const query = reactive({ pageNum: 1, pageSize: 10, cacheKey: "" });
const viewVisible = ref(false);
const viewRow = ref<CacheValue>();

async function load() {
  loading.value = true;
  try {
    const info = await getCacheInfo();
    if (!info.data?.enabled) {
      disabled.value = true;
      disabledMessage.value = info.data?.message || "当前未使用外部缓存。";
      rows.value = [];
      total.value = 0;
      return;
    }
    disabled.value = false;
    const res = await listCacheKeys(query);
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
  query.cacheKey = "";
  query.pageNum = 1;
  load();
}

async function onView(row: CacheKey) {
  const res = await getCacheValue(row.cacheKey);
  viewRow.value = res.data;
  viewVisible.value = true;
}

async function onRemove(row: CacheKey) {
  await ElMessageBox.confirm("确定删除该缓存？若是登录会话，对应人员需要重新登录。", "删除缓存", {
    type: "warning"
  });
  await removeCacheKey(row.cacheKey);
  ElMessage.success("已删除");
  load();
}

async function onClear() {
  await ElMessageBox.confirm(
    "将清理本系统写入的缓存（含当前登录会话），所有人需要重新登录。确定继续？",
    "清理本系统缓存",
    { type: "warning" }
  );
  const res = await clearOwnedCache();
  ElMessage.success(res.msg || "已清理");
  load();
}

onMounted(load);
</script>

<style scoped>
.empty-wrap {
  flex: 1;
}

.cache-value {
  margin: 12px 0 0;
  padding: 12px;
  max-height: 360px;
  overflow: auto;
  background: #f5f7fa;
  border-radius: 6px;
  white-space: pre-wrap;
  word-break: break-all;
  font-size: 13px;
  line-height: 1.5;
}
</style>
