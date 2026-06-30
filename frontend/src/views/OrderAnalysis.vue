<template>
  <div>
    <h2 class="page-title">订单分析</h2>
    <el-row :gutter="16">
      <el-col :span="6">
        <div class="card-box stat-card"><div class="stat-label">订单总数</div><div class="stat-value">{{ data.orderCount }}</div></div>
      </el-col>
      <el-col :span="6">
        <div class="card-box stat-card"><div class="stat-label">总销售额</div><div class="stat-value revenue">¥{{ data.revenue }}</div></div>
      </el-col>
      <el-col :span="6">
        <div class="card-box stat-card"><div class="stat-label">客单价</div><div class="stat-value">¥{{ data.avgAmount }}</div></div>
      </el-col>
      <el-col :span="6">
        <div class="card-box stat-card"><div class="stat-label">热销商品</div><div class="stat-value">{{ data.topProducts?.length || 0 }} 款</div></div>
      </el-col>
    </el-row>
    <!-- 销售趋势 -->
    <div class="card-box">
      <h3>销售趋势</h3>
      <v-chart :option="trendOption" style="height: 340px" autoresize />
    </div>
    <!-- 热销商品榜 -->
    <div class="card-box">
      <h3>热销商品排行</h3>
      <el-table :data="data.topProducts" stripe>
        <el-table-column type="index" label="排名" width="70" />
        <el-table-column prop="name" label="商品名称" />
        <el-table-column prop="quantity" label="销量" width="100" sortable />
        <el-table-column prop="amount" label="销售额" width="140" sortable>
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
import { BarChart, LineChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import { analysis } from '../api'

use([CanvasRenderer, BarChart, LineChart, GridComponent, TooltipComponent, LegendComponent])

const data = ref({ orderCount: 0, revenue: '0', avgAmount: '0', trend: [], topProducts: [] })

const trendOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  legend: { data: ['订单数', '销售额'] },
  xAxis: { type: 'category', data: data.value.trend.map(i => i.date) },
  yAxis: [
    { type: 'value', name: '订单数' },
    { type: 'value', name: '销售额' }
  ],
  series: [
    { name: '订单数', type: 'bar', data: data.value.trend.map(i => i.orders), itemStyle: { color: '#409eff' } },
    { name: '销售额', type: 'line', yAxisIndex: 1, data: data.value.trend.map(i => i.revenue), smooth: true, itemStyle: { color: '#e6a23c' } }
  ]
}))

onMounted(async () => {
  try { data.value = await analysis.orders(30) } catch (e) {}
})
</script>

<style scoped>
.stat-card { text-align: center; }
.stat-label { color: #909399; font-size: 13px; margin-bottom: 8px; }
.stat-value { font-size: 24px; font-weight: 700; }
.stat-value.revenue { color: #e6a23c; }
h3 { margin: 0 0 12px; font-size: 15px; }
</style>
