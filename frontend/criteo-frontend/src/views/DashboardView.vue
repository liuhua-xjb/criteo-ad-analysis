<script setup>
import { computed, onMounted, ref } from 'vue'
import {
  fetchCategoryCardinality,
  fetchMissingStats,
  fetchProfileSummary
} from '../api/analysis'
import BaseChart from '../components/charts/BaseChart.vue'

const summary = ref(null)
const missingStats = ref([])
const cardinality = ref([])
const loading = ref(true)
const error = ref('')

const metricCards = computed(() => {
  const data = summary.value || {}
  return [
    { label: '总样本数', value: formatInteger(data.totalSamples) },
    { label: '点击样本数', value: formatInteger(data.clickSamples) },
    { label: '未点击样本数', value: formatInteger(data.nonClickSamples) },
    { label: '整体 CTR', value: formatPercent(data.overallCtr) }
  ]
})

const clickPieOption = computed(() => {
  const data = summary.value || {}
  return {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      bottom: 0
    },
    series: [
      {
        name: '样本比例',
        type: 'pie',
        radius: ['48%', '70%'],
        center: ['50%', '46%'],
        data: [
          { value: data.clickSamples || 0, name: '点击' },
          { value: data.nonClickSamples || 0, name: '未点击' }
        ]
      }
    ]
  }
})

const missingBarOption = computed(() => ({
  tooltip: {
    trigger: 'axis',
    valueFormatter: (value) => formatPercent(value)
  },
  grid: {
    left: 44,
    right: 24,
    top: 20,
    bottom: 72
  },
  xAxis: {
    type: 'category',
    data: missingStats.value.map((item) => item.fieldName),
    axisLabel: {
      rotate: 45
    }
  },
  yAxis: {
    type: 'value',
    axisLabel: {
      formatter: (value) => `${Math.round(value * 100)}%`
    }
  },
  series: [
    {
      name: '缺失率',
      type: 'bar',
      data: missingStats.value.map((item) => item.missingRate),
      itemStyle: {
        color: '#2f7d69'
      }
    }
  ]
}))

const cardinalityBarOption = computed(() => {
  const topItems = cardinality.value.slice(0, 12)
  return {
    tooltip: {
      trigger: 'axis'
    },
    grid: {
      left: 64,
      right: 24,
      top: 20,
      bottom: 52
    },
    xAxis: {
      type: 'category',
      data: topItems.map((item) => item.fieldName)
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: 'distinct 数量',
        type: 'bar',
        data: topItems.map((item) => item.distinctCount),
        itemStyle: {
          color: '#5b78b8'
        }
      }
    ]
  }
})

onMounted(async () => {
  try {
    const [summaryData, missingData, cardinalityData] = await Promise.all([
      fetchProfileSummary(),
      fetchMissingStats(),
      fetchCategoryCardinality()
    ])
    summary.value = summaryData
    missingStats.value = missingData
    cardinality.value = cardinalityData
  } catch (err) {
    error.value = err.message || '接口请求失败'
  } finally {
    loading.value = false
  }
})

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
        <p class="eyebrow">Feature 1 · Data Quality Profile</p>
        <h1>Criteo 广告点击数据质量画像</h1>
      </div>
      <span class="status-pill">{{ loading ? '加载中' : summary?.mock ? 'Mock 数据' : 'MongoDB 数据' }}</span>
    </section>

    <p v-if="error" class="error">{{ error }}</p>

    <section class="metric-grid">
      <article v-for="item in metricCards" :key="item.label" class="metric">
        <span>{{ item.label }}</span>
        <strong>{{ item.value }}</strong>
      </article>
    </section>

    <section class="analysis-grid">
      <article class="panel panel-small">
        <div class="panel-head">
          <h2>点击 / 未点击样本比例</h2>
          <p>正样本 {{ formatPercent(summary?.positiveRatio) }}，负样本 {{ formatPercent(summary?.negativeRatio) }}</p>
        </div>
        <BaseChart :option="clickPieOption" />
      </article>

      <article class="panel panel-wide">
        <div class="panel-head">
          <h2>字段缺失率</h2>
          <p>label、I1-I13、C1-C26 共 40 个字段</p>
        </div>
        <BaseChart :option="missingBarOption" />
      </article>
    </section>

    <section class="analysis-grid lower">
      <article class="panel panel-wide">
        <div class="panel-head">
          <h2>类别特征基数排行</h2>
          <p>C1-C26 distinct 取值数量，展示前 12 个</p>
        </div>
        <BaseChart :option="cardinalityBarOption" />
      </article>

      <article class="panel table-panel">
        <div class="panel-head">
          <h2>类别特征明细</h2>
          <p>用于说明匿名哈希特征的离散程度</p>
        </div>
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>字段</th>
                <th>Distinct</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in cardinality" :key="item.fieldName">
                <td>{{ item.fieldName }}</td>
                <td>{{ formatInteger(item.distinctCount) }}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </article>
    </section>
  </main>
</template>
