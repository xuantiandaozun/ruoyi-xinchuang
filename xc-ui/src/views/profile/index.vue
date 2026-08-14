<template>
  <el-card class="page-card" shadow="never" v-loading="loading">
    <el-tabs v-if="profile" v-model="tab" class="page-tabs profile-tabs" @tab-change="onTabChange">
      <el-tab-pane label="基本资料" name="info">
        <div class="identity">
          <div class="avatar" aria-hidden="true">{{ avatarText }}</div>
          <div class="identity-body">
            <h2 class="name">{{ profile.nickName || profile.userName }}</h2>
            <p class="meta">
              账号 {{ profile.userName }}
              <span class="dot">·</span>
              {{ profile.deptName || "未分配部门" }}
              <span class="dot">·</span>
              {{ profile.roleNames || "未分配角色" }}
            </p>
            <p class="meta muted">
              {{ loginText }}
              <template v-if="profile.createTime">
                <span class="dot">·</span>
                创建于 {{ profile.createTime }}
              </template>
            </p>
          </div>
        </div>
        <p class="hint">名称会显示在顶栏。部门和角色由管理员分配，这里不能改。</p>
        <el-form ref="infoRef" :model="infoForm" :rules="infoRules" label-width="88px" class="form">
          <el-form-item label="账号">
            <el-input :model-value="profile.userName" disabled />
          </el-form-item>
          <el-form-item label="名称" prop="nickName">
            <el-input v-model="infoForm.nickName" maxlength="64" placeholder="顶栏和列表里看到的名称" />
          </el-form-item>
          <el-form-item label="手机号" prop="phoneNumber">
            <el-input v-model="infoForm.phoneNumber" maxlength="16" />
          </el-form-item>
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="infoForm.email" maxlength="64" />
          </el-form-item>
          <el-form-item label="性别">
            <el-radio-group v-model="infoForm.sex">
              <el-radio label="0">男</el-radio>
              <el-radio label="1">女</el-radio>
              <el-radio label="2">未知</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="savingInfo" @click="saveInfo">保存资料</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>
      <el-tab-pane label="修改密码" name="pwd">
        <p class="hint">请先核对当前密码。改完后本次登录会失效，需要用新密码重新登录。</p>
        <el-form ref="pwdRef" :model="pwdForm" :rules="pwdRules" label-width="88px" class="form">
          <el-form-item label="当前密码" prop="oldPassword">
            <el-input v-model="pwdForm.oldPassword" type="password" show-password autocomplete="current-password" />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="至少 5 位" autocomplete="new-password" />
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input v-model="pwdForm.confirmPassword" type="password" show-password autocomplete="new-password" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="savingPwd" @click="savePwd">更新密码</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>
    </el-tabs>
  </el-card>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { ElMessage, type FormInstance, type FormRules } from "element-plus";
import { getProfile, updateProfile, updatePwd, type ProfileInfo } from "@/api/auth";
import { useUserStore } from "@/stores/user";

const mockEnabled = import.meta.env.VITE_APP_MOCK_LOGIN === "true";
const router = useRouter();
const userStore = useUserStore();
const loading = ref(false);
const savingInfo = ref(false);
const savingPwd = ref(false);
const tab = ref("info");
const profile = ref<ProfileInfo>();
const infoRef = ref<FormInstance>();
const pwdRef = ref<FormInstance>();

const infoForm = reactive({
  nickName: "",
  phoneNumber: "",
  email: "",
  sex: "0"
});

const pwdForm = reactive({
  oldPassword: "",
  newPassword: "",
  confirmPassword: ""
});

const infoRules: FormRules = {
  nickName: [{ required: true, message: "请填写名称", trigger: "blur" }]
};

const pwdRules: FormRules = {
  oldPassword: [{ required: true, message: "请填写当前密码", trigger: "blur" }],
  newPassword: [
    { required: true, message: "请填写新密码", trigger: "blur" },
    { min: 5, message: "新密码至少 5 位", trigger: "blur" }
  ],
  confirmPassword: [
    { required: true, message: "请再次填写新密码", trigger: "blur" },
    {
      validator: (_rule, value, callback) => {
        if (value !== pwdForm.newPassword) {
          callback(new Error("两次填写的新密码不一致"));
        } else {
          callback();
        }
      },
      trigger: "blur"
    }
  ]
};

const avatarText = computed(() => {
  const name = profile.value?.nickName || profile.value?.userName || "";
  return name.slice(0, 1) || "?";
});

const loginText = computed(() => {
  if (!profile.value?.loginDate) {
    return "尚无登录记录";
  }
  const source = profile.value.loginIp ? `，来源 ${profile.value.loginIp}` : "";
  return `上次登录 ${profile.value.loginDate}${source}`;
});

function fill(data: ProfileInfo) {
  profile.value = data;
  infoForm.nickName = data.nickName || "";
  infoForm.phoneNumber = data.phoneNumber || "";
  infoForm.email = data.email || "";
  infoForm.sex = data.sex || "0";
}

function resetPwdForm() {
  pwdForm.oldPassword = "";
  pwdForm.newPassword = "";
  pwdForm.confirmPassword = "";
  pwdRef.value?.clearValidate();
}

function onTabChange(name: string | number) {
  if (name !== "pwd") {
    resetPwdForm();
  }
}

async function load() {
  loading.value = true;
  try {
    if (mockEnabled) {
      fill({
        userName: userStore.userName || "admin",
        nickName: userStore.nickName || "管理员",
        email: "",
        phoneNumber: "",
        sex: "0",
        deptName: "总部",
        roleNames: "超级管理员",
        createTime: "",
        loginDate: "",
        roles: userStore.roles,
        permissions: userStore.permissions
      });
      return;
    }
    const res = await getProfile();
    if (res.data) {
      fill(res.data);
    }
  } finally {
    loading.value = false;
  }
}

async function saveInfo() {
  const valid = await infoRef.value?.validate().catch(() => false);
  if (!valid) {
    return;
  }
  savingInfo.value = true;
  try {
    if (mockEnabled) {
      userStore.nickName = infoForm.nickName;
      if (profile.value) {
        profile.value.nickName = infoForm.nickName;
      }
      ElMessage.success("资料已保存");
      return;
    }
    await updateProfile({
      nickName: infoForm.nickName,
      phoneNumber: infoForm.phoneNumber,
      email: infoForm.email,
      sex: infoForm.sex
    });
    userStore.nickName = infoForm.nickName;
    if (profile.value) {
      profile.value.nickName = infoForm.nickName;
    }
    ElMessage.success("资料已保存");
  } catch {
    /* 失败原因已由请求拦截器提示 */
  } finally {
    savingInfo.value = false;
  }
}

async function savePwd() {
  const valid = await pwdRef.value?.validate().catch(() => false);
  if (!valid) {
    return;
  }
  savingPwd.value = true;
  try {
    if (!mockEnabled) {
      await updatePwd({
        oldPassword: pwdForm.oldPassword,
        newPassword: pwdForm.newPassword
      });
    }
    ElMessage.success("密码已更新，请使用新密码重新登录");
    await userStore.logout(false);
    await router.push("/login");
  } catch {
    /* 失败原因已由请求拦截器提示 */
  } finally {
    savingPwd.value = false;
  }
}

onMounted(load);
</script>

<style scoped>
.identity {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}

.avatar {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: #e8eef4;
  color: #1e5f8a;
  font-size: 22px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.name {
  margin: 0 0 6px;
  font-size: 18px;
  font-weight: 600;
}

.meta {
  margin: 0;
  color: var(--xc-text);
  font-size: 13px;
  line-height: 1.6;
}

.meta.muted {
  color: var(--xc-muted);
}

.dot {
  margin: 0 6px;
  color: var(--xc-muted);
}

.hint {
  margin: 0 0 16px;
  color: var(--xc-muted);
  font-size: 13px;
}

.form {
  max-width: 420px;
}

.profile-tabs :deep(.el-tabs__content) {
  overflow: auto;
}

.profile-tabs :deep(.el-tab-pane) {
  height: auto;
  display: block;
}
</style>
