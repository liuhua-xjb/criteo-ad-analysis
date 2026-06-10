<script setup>
import { computed, onMounted, ref } from 'vue'
import { fetchFeatureCombinations } from '../api/analysis'
import BaseChart from '../components/charts/BaseChart.vue'

const rows = ref([])
const loading = ref(true)
const error = ref('')

const rankTypes = ['高CTR组合', '高曝光低CTR组合', '低曝光高CTR组合']

const topChartOption = computed(() => {
  const data = filterRows('高CTR组合').slice(0, 10)
  return {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      valueFormatter: (value) => formatPercent(value)
    },
    grid: { left: 60, right: 24, top: 20, bottom: 88 },
    xAxis: {
      type: 'category',
      data: data.map((item) => shortLabel(item.combinationValue)),
      axisLabel: { rotate: 35 }
    },
    yAxis: {
      type: 'value',
      axisLabel: { formatter: (value) => `${Math.round(value * 100)}%` }
    },
    series: [
      {
        name: 'CTR',
        type: 'bar',
        data: data.map((item) => item.ctr),
        itemStyle: { color: '#2f7d69' }
      }
    ]
  }
})

onMounted(async () => {
  try {
    rows.value = await fetchFeatureCombinations()
  } catch (err) {
    error.value = err.message || '接口请求失败'
  } finally {
    loading.value = false
  }
})

function filterRows(rankType) {
  return rows.value.filter((item) => item.rankType === rankType)
}

function shortLabel(value) {
  const text = String(value || '')
  return text.length > 16 ? `${text.slice(0, 16)}...` : text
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
        <p class="eyebrow">Feature 4 · Combination CTR</p>
        <h1>特征组合点击率分析</h1>
      </div>
      <span class="status-pill">{{ loading ? '加载中' : rows[0]?.mock ? 'Mock 数据' : 'MongoDB 数据' }}</span>
    </section>

    <p v-if="error" class="error">{{ error }}</p>

    <section class="panel hero-panel">
      <div class="panel-head">
        <h2>高 CTR 特征组合 Top10</h2>
        <p>C1+C2、C1+C3、C2+C5、I1区间+C1、I2区间+C2</p>
      </div>
      <BaseChart :option="topChartOption" />
    </section>

    <section class="combo-grid">
      <article v-for="rankType in rankTypes" :key="rankType" class="panel table-panel">
        <div class="panel-head">
          <h2>{{ rankType }}</h2>
          <p>{{ filterRows(rankType).length }} 条组合</p>
        </div>
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>组合</th>
                <th>取值</th>
                <th>曝光</th>
                <th>点击</th>
                <th>CTR</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in filterRows(rankType)" :key="`${item.rankType}-${item.combinationName}-${item.combinationValue}`">
                <td>{{ item.combinationName }}</td>
                <td>{{ item.combinationValue }}</td>
                <td>{{ formatInteger(item.impressions) }}</td>
                <td>{{ formatInteger(item.clicks) }}</td>
                <td>{{ formatPercent(item.ctr) }}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </article>
    </section>
  </main>
</template>
