<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()

const showAdminShell = computed(() => route.path.startsWith('/admin'))

const adminLinks = [
  { label: '任务中心', name: 'admin-task-center' },
  { label: '场次', name: 'admin-session-list' },
  { label: '发卡批次', name: 'admin-send-card-batch-list' },
  { label: '试卷', name: 'admin-paper-list' },
  { label: '题库', name: 'admin-question-bank-list' },
  { label: '导入任务', name: 'admin-import-job-list' },
  { label: '报表', name: 'admin-report', params: { sessionId: '2001' } },
  { label: '评分', name: 'admin-review-list', params: { sessionId: '2001' } },
  { label: '导出任务', name: 'admin-export-job-list' },
]
</script>

<template>
  <div class="app-shell">
    <div class="app-shell__glow app-shell__glow--left"></div>
    <div class="app-shell__glow app-shell__glow--right"></div>
    <div v-if="showAdminShell" class="admin-shell">
      <aside class="admin-shell__nav">
        <div class="admin-shell__brand">
          <p>Admin Console</p>
          <strong>管理后台</strong>
        </div>
        <nav class="admin-shell__links">
          <router-link
            v-for="link in adminLinks"
            :key="link.name"
            class="admin-shell__link"
            :to="{ name: link.name, params: link.params }"
          >
            {{ link.label }}
          </router-link>
        </nav>
      </aside>
      <section class="admin-shell__content">
        <router-view />
      </section>
    </div>
    <router-view v-else />
  </div>
</template>

<style scoped>
.app-shell {
  min-height: 100vh;
  position: relative;
  overflow: hidden;
}

.app-shell__glow {
  position: fixed;
  width: 18rem;
  height: 18rem;
  border-radius: 999px;
  filter: blur(80px);
  opacity: 0.3;
  pointer-events: none;
}

.app-shell__glow--left {
  top: -4rem;
  left: -4rem;
  background: rgba(255, 122, 89, 0.45);
}

.app-shell__glow--right {
  right: -4rem;
  bottom: -4rem;
  background: rgba(31, 135, 255, 0.35);
}

.admin-shell {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 16rem minmax(0, 1fr);
  position: relative;
  z-index: 1;
}

.admin-shell__nav {
  padding: 1.25rem 1rem;
  background: rgba(15, 23, 42, 0.92);
  color: #e2e8f0;
  display: grid;
  align-content: start;
  gap: 1rem;
  box-shadow: 20px 0 50px rgba(15, 23, 42, 0.18);
}

.admin-shell__brand p {
  margin: 0;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  font-size: 0.78rem;
  color: #93c5fd;
}

.admin-shell__brand strong {
  display: block;
  margin-top: 0.35rem;
  font-size: 1.2rem;
}

.admin-shell__links {
  display: grid;
  gap: 0.6rem;
}

.admin-shell__link {
  border-radius: 0.9rem;
  padding: 0.85rem 0.95rem;
  color: #e2e8f0;
  text-decoration: none;
  background: rgba(30, 41, 59, 0.7);
}

.admin-shell__link.router-link-active {
  background: linear-gradient(135deg, #2563eb, #0ea5e9);
  color: #eff6ff;
}

.admin-shell__content {
  min-width: 0;
}

@media (max-width: 960px) {
  .admin-shell {
    grid-template-columns: 1fr;
  }

  .admin-shell__nav {
    position: sticky;
    top: 0;
    z-index: 2;
  }

  .admin-shell__links {
    grid-template-columns: repeat(5, minmax(0, 1fr));
  }
}
</style>
