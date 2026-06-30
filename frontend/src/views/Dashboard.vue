<template>
  <div>
    <h2 class="page-title">经营概览</h2>
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6">
        <div class="card-box stat-card">
          <div class="stat-label">订单总数</div>
          <div class="stat-value">{{ stats.orderCount }}</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="card-box stat-card">
          <div class="stat-label">总销售额</div>
          <div class="stat-value revenue">¥{{ stats.revenue }}</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="card-box stat-card">
          <div class="stat-label">总访客(UV)</div>
          <div class="stat-value">{{ stats.totalUv }}</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="card-box stat-card">
          <div class="stat-label">转化率</div>
          <div class="stat-value conversion">{{ stats.conversion }}%</div>
        </div>
      </el-col>
    </el-row>
    <!-- 销售趋势图 -->
    <div class="card-box">
      <h3>近 30 天销售趋势</h3>
      <v-chart :option="trendOption" style="height: 360px" autoresize />
    </div>
    <!-- 热销商品 -->
    <div class="card-box">
      <h3>热销商品 TOP 5</h3>
      <el-table :data="stats.topProducts" stripe size="small">
        <el-table-column prop="name" label="商品名称" />
        <el-table-column prop="quantity" label="销量" width="100" />
        <el-table-column prop="amount" label="销售额" width="120">
          <template #default="{ row }">¥{{ row.amount }}</template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, BarChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import { analysis } from '../api'

use([CanvasRenderer, LineChart, BarChart, GridComponent, TooltipComponent, LegendComponent])

const stats = ref({
  orderCount: 0, revenue: '0', totalUv: 0, conversion: '0',
  trend: [], topProducts: []
})

const trendOption = computed(() => {
  const dates = stats.value.trend.map(i => i.date)
  return {
    tooltip: { trigger: 'axis' },
    legend: { data: ['订单数', '销售额'] },
    xAxis: { type: 'category', data: dates },
    yAxis: [
      { type: 'value', name: '订单数' },
      { type: 'value', name: '销售额(元)' }
    ],
    series: [
      { name: '订单数', type: 'bar', data: stats.value.trend.map(i => i.orders), itemStyle: { color: '#409eff' } },
      { name: '销售额', type: 'line', yAxisIndex: 1, data: stats.value.trend.map(i => i.revenue), smooth: true, itemStyle: { color: '#e6a23c' } }
    ]
  }
})

onMounted(async () => {
  try {
    const [orderData, trafficData] = await Promise.all([
      analysis.orders(30),
      analysis.traffic(30)
    ])
    stats.value = {
      ...orderData,
      totalUv: trafficData.totalUv,
      conversion: trafficData.conversion
    }
  } catch (e) {
    // 错误已在拦截器中处理
  }
})
</script>

<style scoped>
.stat-row { margin-bottom: 16px; }
.stat-card { text-align: center; }
.stat-label { color: #909399; font-size: 13px; margin-bottom: 8px; }
.stat-value { font-size: 26px; font-weight: 700; color: #303133; }
.stat-value.revenue { color: #e6a23c; }
.stat-value.conversion { color: #67c23a; }
h3 { margin: 0 0 12px; font-size: 15px; }
</style>
