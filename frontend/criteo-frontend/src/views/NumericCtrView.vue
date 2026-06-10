<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { fetchNumericFeatureBins } from '../api/analysis'
import BaseChart from '../components/charts/BaseChart.vue'

const features = Array.from({ length: 13 }, (_, index) => `I${index + 1}`)
const selectedFeature = ref('I1')
const rows = ref([])
const loading = ref(false)
const error = ref('')

const chartOption = computed(() => ({
  tooltip: {
    trigger: 'axis',
    axisPointer: { type: 'cross' }
  },
  legend: {
    top: 0,
    data: ['曝光量', '点击量', 'CTR']
  },
  grid: {
    left: 64,
    right: 52,
    top: 44,
    bottom: 48
  },
  xAxis: {
    type: 'category',
    data: rows.value.map((item) => item.binLabel)
  },
  yAxis: [
    { type: 'value', name: '样本量' },
    {
      type: 'value',
      name: 'CTR',
      axisLabel: {
        formatter: (value) => `${Math.round(value * 100)}%`
      }
    }
  ],
  series: [
    {
      name: '曝光量',
      type: 'bar',
      data: rows.value.map((item) => item.impressions),
      itemStyle: { color: '#5b78b8' }
    },
    {
      name: '点击量',
      type: 'bar',
      data: rows.value.map((item) => item.clicks),
      itemStyle: { color: '#8bb77f' }
    },
    {
      name: 'CTR',
      type: 'line',
      yAxisIndex: 1,
      data: rows.value.map((item) => item.ctr),
      symbolSize: 8,
      itemStyle: { color: '#c46a4a' }
    }
  ]
}))

onMounted(loadData)
watch(selectedFeature, loadData)

async function loadData() {
  loading.value = true
  error.value = ''
  try {
    rows.value = await fetchNumericFeatureBins(selectedFeature.value)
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
        <p class="eyebrow">Feature 2 · Numeric Feature CTR</p>
        <h1>数值特征区间点击率分析</h1>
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
        <h2>{{ selectedFeature }} 区间曝光、点击与 CTR</h2>
        <p>{{ loading ? '加载中' : rows[0]?.mock ? '当前为 mock 数据' : '当前为 MongoDB 数据' }}</p>
      </div>
      <BaseChart :option="chartOption" />
    </section>

    <section class="panel table-panel full-width">
      <div class="panel-head">
        <h2>区间明细</h2>
        <p>分箱规则：missing、0、1-5、6-20、21-100、100+</p>
      </div>
      <div class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>区间</th>
              <th>曝光量</th>
              <th>点击量</th>
              <th>CTR</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in rows" :key="item.binLabel">
              <td>{{ item.binLabel }}</td>
              <td>{{ formatInteger(item.impressions) }}</td>
              <td>{{ formatInteger(item.clicks) }}</td>
              <td>{{ formatPercent(item.ctr) }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>
  </main>
</template>
