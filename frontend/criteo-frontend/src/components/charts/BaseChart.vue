<script setup>
import * as echarts from 'echarts'
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'

const props = defineProps({
  option: {
    type: Object,
    required: true
  }
})

const chartRef = ref(null)
let chart

onMounted(() => {
  chart = echarts.init(chartRef.value)
  chart.setOption(props.option)
  window.addEventListener('resize', resize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  chart?.dispose()
})

watch(
  () => props.option,
  (option) => chart?.setOption(option, true),
  { deep: true }
)

function resize() {
  chart?.resize()
}
</script>

<template>
  <div ref="chartRef" class="base-chart"></div>
</template>
