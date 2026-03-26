<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { loginAdmin } from '../api/adminAuth'
import AdminAsideCard from '../components/AdminAsideCard.vue'
import { ensureAdminSession, getFirstAdminMenuPath, setAdminToken } from '../utils/adminAuth'

const router = useRouter()
const form = reactive({
  username: '',
  password: '',
})
const loading = ref(false)
const errorMessage = ref('')

async function handleLogin() {
  if (!form.username.trim() || !form.password.trim()) {
    errorMessage.value = '请输入账号和密码'
    return
  }
  loading.value = true
  errorMessage.value = ''
  try {
    const result = await loginAdmin({
      username: form.username.trim(),
      password: form.password,
    })
    setAdminToken(result.accessToken)
    await ensureAdminSession(router)
    const redirect = String(router.currentRoute.value.query.redirect ?? '') || getFirstAdminMenuPath()
    await router.replace(redirect)
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '登录失败'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="admin-login">
    <div class="admin-login__layout">
      <section class="admin-login__brand-panel">
        <p class="admin-login__brand-eyebrow">后台统一管理平台</p>
        <h1>智能问答系统</h1>
        <p class="admin-login__brand-desc">
          覆盖题库、试卷、场次、评分、报表和任务巡检的统一后台。当前使用账号密码登录，菜单和操作权限按角色动态加载。
        </p>
        <dl class="admin-login__brand-metrics">
          <div>
            <dt>系统定位</dt>
            <dd>智能 AI 问答与考试管理</dd>
          </div>
          <div>
            <dt>访问范围</dt>
            <dd>管理后台 / H5 答题端</dd>
          </div>
          <div>
            <dt>鉴权方式</dt>
            <dd>JWT + 动态菜单 + 按钮权限</dd>
          </div>
        </dl>
      </section>

      <section class="admin-login__content">
        <section class="admin-login__card">
          <header class="admin-login__header">
            <p>欢迎登录</p>
            <h2>管理后台</h2>
          </header>
          <p class="admin-login__desc">请输入管理员账号和密码，登录后系统将根据角色动态加载菜单和操作权限。</p>
          <p v-if="errorMessage" class="admin-login__error">{{ errorMessage }}</p>

          <label class="admin-login__field">
            <span>账号</span>
            <input
              data-testid="admin-username"
              v-model="form.username"
              placeholder="请输入账号"
              autocomplete="username"
            />
          </label>
          <label class="admin-login__field">
            <span>密码</span>
            <input
              data-testid="admin-password"
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              autocomplete="current-password"
              @keyup.enter="handleLogin"
            />
          </label>

          <button
            data-testid="admin-login-submit"
            class="admin-login__submit"
            type="button"
            :disabled="loading"
            @click="handleLogin"
          >
            {{ loading ? '登录中...' : '登录后台' }}
          </button>

          <footer class="admin-login__footer">
            <span>默认超管账号：admin</span>
            <span>初始化密码请查看部署说明</span>
          </footer>
        </section>

        <aside class="admin-login__aside">
          <AdminAsideCard
            title="登录说明"
            description="当前后台使用统一账号密码登录，登录成功后会按角色加载菜单、页签和按钮权限。"
            :items="[
              '首次登录建议先验证任务中心、题库、试卷、场次主流程。',
              '若出现页面无权限或空白，请优先检查角色菜单分配。',
              '功能验证完成后建议及时修改默认管理员密码。'
            ]"
          />
          <AdminAsideCard
            title="验证建议"
            :items="[
              '先验证后台登录与菜单加载。',
              '再验证题库、试卷、场次、报表与评分链路。',
              'H5 端可用于非飞书场景的完整答题验证。'
            ]"
          />
        </aside>
      </section>
    </div>
  </div>
</template>

<style scoped>
.admin-login {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 32px;
  background:
    linear-gradient(135deg, rgba(64, 158, 255, 0.12) 0%, rgba(64, 158, 255, 0.02) 36%, transparent 36%),
    linear-gradient(180deg, #eef3f8 0%, #dfe8f3 100%);
}

.admin-login__layout {
  width: min(100%, 1040px);
  min-height: 560px;
  display: grid;
  grid-template-columns: minmax(0, 1.02fr) minmax(420px, 520px);
  border-radius: 8px;
  overflow: hidden;
  background: #fff;
  box-shadow: 0 12px 32px rgba(31, 45, 61, 0.12);
}

.admin-login__brand-panel {
  padding: 56px 52px;
  color: #fff;
  background:
    linear-gradient(180deg, rgba(0, 0, 0, 0.06), rgba(0, 0, 0, 0.18)),
    linear-gradient(135deg, #324157 0%, #263445 100%);
  display: grid;
  align-content: center;
  gap: 18px;
}

.admin-login__brand-eyebrow,
.admin-login__header p {
  margin: 0;
  font-size: 12px;
  letter-spacing: 0.18em;
  text-transform: uppercase;
}

.admin-login__brand-eyebrow {
  color: rgba(255, 255, 255, 0.78);
}

.admin-login__brand-panel h1 {
  margin: 0;
  font-size: 34px;
  font-weight: 700;
}

.admin-login__brand-desc {
  margin: 0;
  max-width: 420px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.86);
}

.admin-login__brand-metrics {
  display: grid;
  gap: 12px;
  margin: 6px 0 0;
}

.admin-login__brand-metrics div {
  padding: 14px 16px;
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 4px;
  background: rgba(255, 255, 255, 0.08);
}

.admin-login__brand-metrics dt {
  margin: 0 0 6px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.72);
}

.admin-login__brand-metrics dd {
  margin: 0;
  font-size: 14px;
  font-weight: 600;
}

.admin-login__content {
  display: grid;
  grid-template-columns: minmax(0, 1fr);
  gap: 18px;
  padding: 32px 32px 32px 28px;
  background: #f8fbff;
}

.admin-login__card {
  display: grid;
  align-content: center;
  gap: 16px;
  min-width: 0;
  padding: 28px 32px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  background: #fff;
}

.admin-login__aside {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.admin-login__header p {
  color: #409eff;
}

.admin-login__header h2 {
  margin: 8px 0 0;
  font-size: 28px;
  color: #303133;
}

.admin-login__desc {
  margin: 0;
  color: #606266;
}

.admin-login__error {
  margin: 0;
  padding: 10px 12px;
  border: 1px solid #fbc4c4;
  border-radius: 4px;
  color: #f56c6c;
  background: #fef0f0;
}

.admin-login__field {
  display: grid;
  gap: 8px;
}

.admin-login__field span {
  color: #606266;
  font-size: 14px;
}

.admin-login__field input {
  height: 40px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 0 14px;
  font: inherit;
  background: #fff;
}

.admin-login__submit {
  height: 40px;
  border: 1px solid #409eff;
  border-radius: 4px;
  font: inherit;
  font-weight: 600;
  color: #fff;
  background: #409eff;
}

.admin-login__submit:hover {
  background: #66b1ff;
  border-color: #66b1ff;
}

.admin-login__footer {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding-top: 8px;
  font-size: 12px;
  color: #909399;
}

@media (max-width: 920px) {
  .admin-login__layout {
    grid-template-columns: 1fr;
  }

  .admin-login__brand-panel {
    padding: 32px 24px;
  }

  .admin-login__content {
    padding: 24px 20px;
  }

  .admin-login__aside {
    grid-template-columns: 1fr;
  }
}
</style>
