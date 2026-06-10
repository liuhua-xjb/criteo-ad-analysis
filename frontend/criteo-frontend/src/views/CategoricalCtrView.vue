<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { fetchCategoricalFeatureTopValues } from '../api/analysis'
import BaseChart from '../components/charts/BaseChart.vue'

const features = Array.from({ length: 26 }, (_, index) => `C${index + 1}`)
const selectedFeature = ref('C1')
const rows = ref([])
const loading = ref(false)
const error = ref('')

const typeColors = {
  热门优质型: '#2f7d69',
  曝光浪费型: '#c46a4a',
  潜力增长型: '#5b78b8',
  冷门低效型: '#808a86'
}

const scatterOption = computed(() => ({
  tooltip: {
    trigger: 'item',
    formatter: (params) => {
      const item = params.data
      return [
        `${item.name}`,
        `曝光量：${formatInteger(item.value[0])}`,
        `CTR：${formatPercent(item.value[1])}`,
        `类型：${item.type}`
      ].join('<br/>')
    }
  },
  legend: {
    top: 0,
    data: Object.keys(typeColors)
  },
  grid: {
    left: 72,
    right: 28,
    top: 44,
    bottom: 52
  },
  xAxis: {
    type: 'value',
    name: '曝光量'
  },
  yAxis: {
    type: 'value',
    name: 'CTR',
    axisLabel: {
      formatter: (value) => `${Math.round(value * 100)}%`
    }
  },
  series: Object.keys(typeColors).map((type) => ({
    name: type,
    type: 'scatter',
    symbolSize: (value) => Math.max(10, Math.min(30, Math.sqrt(value[0]) / 8)),
    itemStyle: { color: typeColors[type] },
    data: rows.value
      .filter((item) => item.type === type)
      .map((item) => ({
        name: item.featureValue,
        value: [item.impressions, item.ctr],
        type: item.type
      }))
  }))
}))

onMounted(loadData)
watch(selectedFeature, loadData)

async function loadData() {
  loading.value = true
  error.value = ''
  try {
    rows.value = await fetchCategoricalFeatureTopValues(selectedFeature.value)
  } catch (err) {
    error.value = err.message || '接口请求失败'
  } finally {
    loading.value = false
  }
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
        <p class="eyebrow">Feature 3 · Categorical Value CTR</p>
        <h1>类别特征高频值 CTR 与冷热价值识别</h1>
      </div>
      <label class="select-control">
        <span>特征</span>
        <select v-model="selectedFeature">
          <option v-for="feature in features" :key="feature" :value="feature">{{ feature }}</option>
        </select>
      </label>
    </section>

    <p v-if="error" class="error">{{ error }}</p>

    <section class="panel hero-panel">
      <div class="panel-head">
        <h2>{{ selectedFeature }} 高频哈希取值价值分布</h2>
        <p>{{ loading ? '加载中' : rows[0]?.mock ? '当前为 mock 数据' : '当前为 MongoDB 数据' }}</p>
      </div>
      <BaseChart :option="scatterOption" />
    </section>

    <section class="panel table-panel full-width">
      <div class="panel-head">
        <h2>TopN 明细</h2>
        <p>按曝光量排序，并结合曝光量与 CTR 标记价值类型</p>
      </div>
      <div class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>哈希值</th>
              <th>曝光量</th>
              <th>点击量</th>
              <th>CTR</th>
              <th>类型</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in rows" :key="item.featureValue">
              <td>{{ item.featureValue }}</td>
              <td>{{ formatInteger(item.impressions) }}</td>
              <td>{{ formatInteger(item.clicks) }}</td>
              <td>{{ formatPercent(item.ctr) }}</td>
              <td><span class="type-tag" :style="{ borderColor: typeColors[item.type], color: typeColors[item.type] }">{{ item.type }}</span></td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>
  </main>
</template>
