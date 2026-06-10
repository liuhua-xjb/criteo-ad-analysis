<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import AnomalyPatternView from './views/AnomalyPatternView.vue'
import CategoricalCtrView from './views/CategoricalCtrView.vue'
import DashboardView from './views/DashboardView.vue'
import FeatureCombinationView from './views/FeatureCombinationView.vue'
import ModelPredictionView from './views/ModelPredictionView.vue'
import NumericCtrView from './views/NumericCtrView.vue'

const navItems = [
  { path: '/', label: '数据画像', component: DashboardView },
  { path: '/numeric-ctr', label: '数值 CTR', component: NumericCtrView },
  { path: '/category-ctr', label: '类别 CTR', component: CategoricalCtrView },
  { path: '/feature-combinations', label: '组合 CTR', component: FeatureCombinationView },
  { path: '/anomaly-patterns', label: '异常模式', component: AnomalyPatternView },
  { path: '/model', label: '预测模型', component: ModelPredictionView }
]

const currentPath = ref(getHashPath())

const currentView = computed(() => {
  const matched = navItems.find((item) => item.path === currentPath.value)
  return matched ? matched.component : DashboardView
})

onMounted(() => {
  window.addEventListener('hashchange', syncHashPath)
  if (!window.location.hash) {
    window.location.hash = '#/'
  }
})

onBeforeUnmount(() => {
  window.removeEventListener('hashchange', syncHashPath)
})

function syncHashPath() {
  currentPath.value = getHashPath()
}

function getHashPath() {
  const path = window.location.hash.replace(/^#/, '')
  return path || '/'
}
</script>

<template>
  <div class="app-shell">
    <aside class="side-nav">
      <div class="brand">
        <span>Criteo</span>
        <strong>CTR Analysis</strong>
      </div>
      <nav>
        <a
          v-for="item in navItems"
          :key="item.path"
          :href="`#${item.path}`"
          :class="{ active: currentPath === item.path }"
        >
          {{ item.label }}
        </a>
      </nav>
    </aside>
    <component :is="currentView" />
  </div>
</template>
