<template>
  <div>
    <h2 class="page-title">流量分析</h2>
    <el-row :gutter="16">
      <el-col :span="8">
        <div class="card-box stat-card"><div class="stat-label">总 PV</div><div class="stat-value">{{ data.totalPv }}</div></div>
      </el-col>
      <el-col :span="8">
        <div class="card-box stat-card"><div class="stat-label">总 UV</div><div class="stat-value">{{ data.totalUv }}</div></div>
      </el-col>
      <el-col :span="8">
        <div class="card-box stat-card"><div class="stat-label">整体转化率</div><div class="stat-value conversion">{{ data.conversion }}%</div></div>
      </el-col>
    </el-row>
    <!-- PV/UV 趋势 -->
    <div class="card-box">
      <h3>PV / UV 趋势</h3>
      <v-chart :option="trendOption" style="height: 340px" autoresize />
    </div>
    <!-- 来源占比 -->
    <el-row :gutter="16">
      <el-col :span="12">
        <div class="card-box">
          <h3>流量来源占比</h3>
          <v-chart :option="pieOption" style="height: 300px" autoresize />
        </div>
      </el-col>
      <el-col :span="12">
        <div class="card-box">
          <h3>来源详情</h3>
          <el-table :data="data.sourceDist" stripe size="small">
            <el-table-column prop="source" label="来源" />
            <el-table-column prop="orders" label="订单数" width="100" />
          </el-table>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, PieChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import { analysis } from '../api'

use([CanvasRenderer, LineChart, PieChart, GridComponent, TooltipComponent, LegendComponent])

const data = ref({ totalPv: 0, totalUv: 0, conversion: '0', trend: [], sourceDist: [] })

const trendOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  legend: { data: ['PV', 'UV'] },
  xAxis: { type: 'category', data: data.value.trend.map(i => i.date) },
  yAxis: { type: 'value' },
  series: [
    { name: 'PV', type: 'line', data: data.value.trend.map(i => i.pv), smooth: true, areaStyle: { opacity: 0.15 }, itemStyle: { color: '#409eff' } },
    { name: 'UV', type: 'line', data: data.value.trend.map(i => i.uv), smooth: true, areaStyle: { opacity: 0.15 }, itemStyle: { color: '#67c23a' } }
  ]
}))

const pieOption = computed(() => ({
  tooltip: { trigger: 'item' },
  series: [{
    type: 'pie', radius: ['40%', '70%'],
    data: (data.value.sourceDist || []).map(i => ({ name: i.source, value: i.orders }))
  }]
}))

onMounted(async () => {
  try { data.value = await analysis.traffic(30) } catch (e) {}
})
</script>

<style scoped>
.stat-card { text-align: center; }
.stat-label { color: #909399; font-size: 13px; margin-bottom: 8px; }
.stat-value { font-size: 24px; font-weight: 700; }
.stat-value.conversion { color: #67c23a; }
h3 { margin: 0 0 12px; font-size: 15px; }
</style>
