<script setup>
import { computed, onMounted, ref } from 'vue'
import { fetchModelMetrics, fetchModelPredictions } from '../api/analysis'
import BaseChart from '../components/charts/BaseChart.vue'

const metrics = ref(null)
const predictions = ref([])
const loading = ref(true)
const error = ref('')

const metricCards = computed(() => {
  const data = metrics.value || {}
  return [
    { label: 'Accuracy', value: formatPercent(data.accuracy) },
    { label: 'AUC', value: formatPercent(data.auc) },
    { label: 'Precision', value: formatPercent(data.precision) },
    { label: 'Recall', value: formatPercent(data.recall) },
    { label: 'F1', value: formatPercent(data.f1) }
  ]
})

const metricChartOption = computed(() => ({
  tooltip: {
    trigger: 'axis',
    valueFormatter: (value) => formatPercent(value)
  },
  grid: { left: 60, right: 24, top: 24, bottom: 48 },
  xAxis: {
    type: 'category',
    data: ['Accuracy', 'AUC', 'Precision', 'Recall', 'F1']
  },
  yAxis: {
    type: 'value',
    min: 0,
    max: 1,
    axisLabel: { formatter: (value) => `${Math.round(value * 100)}%` }
  },
  series: [
    {
      name: '模型指标',
      type: 'bar',
      data: [
        metrics.value?.accuracy || 0,
        metrics.value?.auc || 0,
        metrics.value?.precision || 0,
        metrics.value?.recall || 0,
        metrics.value?.f1 || 0
      ],
      itemStyle: { color: '#2f7d69' }
    }
  ]
}))

onMounted(async () => {
  try {
    const [metricData, predictionData] = await Promise.all([
      fetchModelMetrics(),
      fetchModelPredictions()
    ])
    metrics.value = metricData
    predictions.value = predictionData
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
        <p class="eyebrow">Feature 6 · Spark MLlib Prediction</p>
        <h1>广告点击预测模型</h1>
      </div>
      <span class="status-pill">{{ loading ? '加载中' : metrics?.mock ? 'Mock 数据' : 'MongoDB 数据' }}</span>
    </section>

    <p v-if="error" class="error">{{ error }}</p>

    <section class="metric-grid model-metric-grid">
      <article v-for="item in metricCards" :key="item.label" class="metric">
        <span>{{ item.label }}</span>
        <strong>{{ item.value }}</strong>
      </article>
    </section>

    <section class="analysis-grid">
      <article class="panel panel-wide">
        <div class="panel-head">
          <h2>模型评估指标</h2>
          <p>Accuracy、AUC、Precision、Recall、F1</p>
        </div>
        <BaseChart :option="metricChartOption" />
      </article>

      <article class="panel panel-small">
        <div class="panel-head">
          <h2>模型说明</h2>
          <p>Spark MLlib Logistic Regression</p>
        </div>
        <div class="model-note">
          <p>训练特征：{{ metrics?.featureColumns || 'I1-I13,C1-C5' }}</p>
          <p>训练集样本：{{ formatInteger(metrics?.trainCount) }}</p>
          <p>测试集样本：{{ formatInteger(metrics?.testCount) }}</p>
          <p>运行样本上限：{{ formatInteger(metrics?.maxRows) }}</p>
          <p>类别特征使用 StringIndexer，数值特征和索引后的类别特征通过 VectorAssembler 组装后输入 Logistic Regression。</p>
        </div>
      </article>
    </section>

    <section class="panel table-panel full-width">
      <div class="panel-head">
        <h2>预测样例</h2>
        <p>probability 表示预测为点击的概率</p>
      </div>
      <div class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>样本</th>
              <th>真实 label</th>
              <th>预测 prediction</th>
              <th>点击概率</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in predictions" :key="item.sampleId">
              <td>{{ item.sampleId }}</td>
              <td>{{ item.label }}</td>
              <td>{{ item.prediction }}</td>
              <td>{{ formatPercent(item.probability) }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>
  </main>
</template>
