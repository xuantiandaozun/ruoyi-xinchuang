<template>
  <div class="login">
    <section class="stage">
      <StageArt class="stage-art" />
      <img
        v-show="heroOk"
        class="stage-photo"
        src="/login-hero.png"
        alt=""
        @load="heroOk = true"
        @error="heroOk = false"
      />
      <div class="stage-copy">
        <BrandMark :size="36" />
        <h1>{{ settings.title }}</h1>
      </div>
    </section>
    <section class="panel">
      <div class="panel-inner">
        <p class="kicker">欢迎回来</p>
        <h2>登录</h2>
        <p class="hint">使用已授权的账号进入后台</p>
        <el-form ref="formRef" :model="form" :rules="rules" @keyup.enter="onSubmit">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="账号" size="large">
              <template #prefix>
                <AppIcon name="User" :size="16" />
              </template>
            </el-input>
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="密码" size="large" show-password>
              <template #prefix>
                <AppIcon name="Lock" :size="16" />
              </template>
            </el-input>
          </el-form-item>
          <el-button type="primary" size="large" class="submit" :loading="loading" @click="onSubmit">
            登录
          </el-button>
        </el-form>
        <p class="foot">内部系统，请妥善保管账号</p>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import type { FormInstance, FormRules } from "element-plus";
import { ElMessage } from "element-plus";
import { useUserStore } from "@/stores/user";
import { settings } from "@/settings";
import AppIcon from "@/components/AppIcon.vue";
import BrandMark from "@/components/BrandMark.vue";
import StageArt from "./StageArt.vue";

const router = useRouter();
const route = useRoute();
const userStore = useUserStore();
const formRef = ref<FormInstance>();
const loading = ref(false);
const heroOk = ref(false);
const form = reactive({
  username: "admin",
  password: "admin123"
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
    if (e instanceof Error) {
      ElMessage.error(e.message);
    }
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped lang="scss">
.login {
  min-height: 100%;
  display: flex;
  background: #0c1a2b;
}

.stage {
  position: relative;
  flex: 1 1 56%;
  min-width: 0;
  overflow: hidden;
  color: #e8eef4;
}

.stage-art {
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
}

.stage-photo {
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center;
}

.stage-copy {
  position: absolute;
  left: 48px;
  bottom: 48px;
  right: 48px;
  z-index: 1;
}

.stage-copy :deep(.brand-mark) {
  margin-bottom: 16px;
}

h1 {
  margin: 0;
  font-size: 32px;
  font-weight: 600;
  letter-spacing: 2px;
}

.panel {
  flex: 0 0 440px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f7f5f1;
}

.panel-inner {
  width: 320px;
}

.kicker {
  margin: 0 0 8px;
  color: #1e5f8a;
  font-size: 12px;
  letter-spacing: 2px;
}

h2 {
  margin: 0 0 8px;
  font-size: 26px;
  color: #1a2433;
}

.hint {
  margin: 0 0 28px;
  color: #5a6878;
  font-size: 13px;
}

.submit {
  width: 100%;
  margin-top: 8px;
}

.foot {
  margin: 24px 0 0;
  color: #8a96a3;
  font-size: 12px;
}

@media (max-width: 960px) {
  .login {
    display: block;
  }

  .stage {
    height: 220px;
    flex: none;
  }

  .stage-copy {
    left: 24px;
    right: 24px;
    bottom: 20px;
  }

  h1 {
    font-size: 22px;
  }

  .panel {
    min-height: calc(100% - 220px);
    flex: none;
    width: 100%;
  }
}
</style>
