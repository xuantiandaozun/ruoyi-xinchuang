<template>
  <div class="login">
    <div class="panel">
      <h1>管理后台</h1>
      <p class="hint">使用账号登录后管理用户、角色和菜单</p>
      <el-form ref="formRef" :model="form" :rules="rules" @keyup.enter="onSubmit">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="账号" size="large" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" size="large" show-password />
        </el-form-item>
        <el-button type="primary" size="large" class="submit" :loading="loading" @click="onSubmit">
          登录
        </el-button>
      </el-form>
      <p v-if="mockLogin" class="dev">开发环境可使用 admin / admin123 进入界面骨架</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import type { FormInstance, FormRules } from "element-plus";
import { ElMessage } from "element-plus";
import { useUserStore } from "@/stores/user";

const mockLogin = import.meta.env.VITE_APP_MOCK_LOGIN === "true";
const router = useRouter();
const route = useRoute();
const userStore = useUserStore();
const formRef = ref<FormInstance>();
const loading = ref(false);
const form = reactive({
  username: mockLogin ? "admin" : "",
  password: mockLogin ? "admin123" : ""
});

const rules: FormRules = {
  username: [{ required: true, message: "请输入账号", trigger: "blur" }],
  password: [{ required: true, message: "请输入密码", trigger: "blur" }]
};

async function onSubmit() {
  const valid = await formRef.value?.validate().catch(() => false);
  if (!valid) {
    return;
  }
  loading.value = true;
  try {
    await userStore.login(form);
    ElMessage.success("登录成功");
    const redirect = (route.query.redirect as string) || "/workbench";
    await router.replace(redirect);
  } catch (e) {
    ElMessage.error(e instanceof Error ? e.message : "登录失败");
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped lang="scss">
.login {
  min-height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #e8edf3;
}

.panel {
  width: 380px;
  padding: 36px 32px 28px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 8px 24px rgba(28, 36, 48, 0.08);
}

h1 {
  margin: 0 0 8px;
  font-size: 22px;
}

.hint {
  margin: 0 0 24px;
  color: #5c6370;
  font-size: 13px;
}

.submit {
  width: 100%;
}

.dev {
  margin: 16px 0 0;
  color: #8a93a0;
  font-size: 12px;
}
</style>
