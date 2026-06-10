<script setup>
import { computed, onMounted, ref } from 'vue'
import { fetchAnomalyPatterns } from '../api/analysis'
import BaseChart from '../components/charts/BaseChart.vue'

const rows = ref([])
const loading = ref(true)
const error = ref('')

const typeCounts = computed(() => {
  const map = {}
  rows.value.forEach((item) => {
    map[item.abnormalType] = (map[item.abnormalType] || 0) + 1
  })
  return Object.keys(map).map((name) => ({ name, value: map[name] }))
})

const typePieOption = computed(() => ({
  tooltip: { trigger: 'item' },
  legend: { bottom: 0 },
  series: [
    {
      name: '异常类型',
      type: 'pie',
      radius: ['45%', '70%'],
      center: ['50%', '45%'],
      data: typeCounts.value
    }
  ]
}))

const ctrCompareOption = computed(() => {
  const data = rows.value.slice(0, 12)
  return {
    tooltip: { trigger: 'axis' },
    legend: { top: 0, data: ['局部 CTR', '全局 CTR'] },
    grid: { left: 60, right: 32, top: 44, bottom: 86 },
    xAxis: {
      type: 'category',
      data: data.map((item) => `${item.featureName}:${shortLabel(item.featureValue)}`),
      axisLabel: { rotate: 35 }
    },
    yAxis: {
      type: 'value',
      axisLabel: { formatter: (value) => `${Math.round(value * 100)}%` }
    },
    series: [
      {
        name: '局部 CTR',
        type: 'bar',
        data: data.map((item) => item.ctr),
        itemStyle: { color: '#c46a4a' }
      },
      {
        name: '全局 CTR',
        type: 'line',
        data: data.map((item) => item.globalCtr),
        itemStyle: { color: '#2f7d69' }
      }
    ]
  }
})

onMounted(async () => {
  try {
    rows.value = await fetchAnomalyPatterns()
  } catch (err) {
    error.value = err.message || '接口请求失败'
  } finally {
    loading.value = false
  }
})

function shortLabel(value) {
  const text = String(value || '')
  return text.length > 10 ? `${text.slice(0, 10)}...` : text
}

function formatInteger(value) {
  return Number(value || 0).toLocaleString('zh-CN')
}

function formatPercent(value) {
  return `${(Number(value || 0) * 100).toFixed(2)}%`
}
</script>

<template>
  <main class="dashboard">
    <section class="toolbar">
      <div>
        <p class="eyebrow">Feature 5 · Anomaly Patterns</p>
        <h1>异常点击特征模式识别</h1>
      </div>
      <span class="status-pill">{{ loading ? '加载中' : rows[0]?.mock ? 'Mock 数据' : 'MongoDB 数据' }}</span>
    </section>

    <p v-if="error" class="error">{{ error }}</p>

    <section class="analysis-grid">
      <article class="panel panel-small">
        <div class="panel-head">
          <h2>异常类型数量统计</h2>
          <p>按异常类型聚合模式数量</p>
        </div>
        <BaseChart :option="typePieOption" />
      </article>

      <article class="panel panel-wide">
        <div class="panel-head">
          <h2>异常 CTR 对比</h2>
          <p>局部 CTR 与全局 CTR 对比</p>
        </div>
        <BaseChart :option="ctrCompareOption" />
      </article>
    </section>

    <section class="panel table-panel full-width">
      <div class="panel-head">
        <h2>异常特征明细</h2>
        <p>高曝光低点击、异常高点击、极端稀疏高点击模式</p>
      </div>
      <div class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>特征</th>
              <th>取值</th>
              <th>曝光</th>
              <th>点击</th>
              <th>CTR</th>
              <th>异常类型</th>
              <th>原因</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in rows" :key="`${item.featureName}-${item.featureValue}-${item.abnormalType}`">
              <td>{{ item.featureName }}</td>
              <td>{{ item.featureValue }}</td>
              <td>{{ formatInteger(item.impressions) }}</td>
              <td>{{ formatInteger(item.clicks) }}</td>
              <td>{{ formatPercent(item.ctr) }}</td>
              <td><span class="type-tag">{{ item.abnormalType }}</span></td>
              <td>{{ item.reason }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>
  </main>
</template>
