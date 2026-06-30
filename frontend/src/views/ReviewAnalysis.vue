<template>
  <div>
    <h2 class="page-title">评价分析</h2>
    <el-row :gutter="16">
      <el-col :span="6">
        <div class="card-box stat-card"><div class="stat-label">评价总数</div><div class="stat-value">{{ data.total }}</div></div>
      </el-col>
      <el-col :span="6">
        <div class="card-box stat-card"><div class="stat-label">好评率</div><div class="stat-value good">{{ data.goodRate }}%</div></div>
      </el-col>
      <el-col :span="6">
        <div class="card-box stat-card"><div class="stat-label">平均评分</div><div class="stat-value">{{ data.avgRating }}</div></div>
      </el-col>
      <el-col :span="6">
        <div class="card-box stat-card"><div class="stat-label">待处理负面</div><div class="stat-value bad">{{ data.sentimentCount?.negative || 0 }}</div></div>
      </el-col>
    </el-row>
    <el-row :gutter="16">
      <!-- 评分分布 -->
      <el-col :span="10">
        <div class="card-box">
          <h3>评分分布</h3>
          <v-chart :option="barOption" style="height: 280px" autoresize />
        </div>
      </el-col>
      <!-- 情感占比 -->
      <el-col :span="7">
        <div class="card-box">
          <h3>情感分布</h3>
          <v-chart :option="sentimentPie" style="height: 280px" autoresize />
        </div>
      </el-col>
      <!-- AI 情感分析 -->
      <el-col :span="7">
        <div class="card-box">
          <h3>AI 情感分析</h3>
          <p style="color: #909399; font-size: 13px; margin-bottom: 8px;">选择一条评价进行 AI 分析</p>
          <el-select v-model="selectedReview" placeholder="请选择评价" size="small" style="width: 100%" @change="onAnalyze">
            <el-option v-for="r in data.list" :key="r.id" :value="r.id"
              :label="r.content?.substring(0, 30) + '...'" />
          </el-select>
          <div v-if="sentiment" class="sentiment-result">
            <el-tag :type="sentiment.label === '正面' ? 'success' : sentiment.label === '负面' ? 'danger' : 'info'" size="large">
              {{ sentiment.label }} {{ sentiment.score }}
            </el-tag>
            <p style="margin-top: 8px; font-size: 13px; color: #606266;">{{ sentiment.summary }}</p>
            <div style="margin-top: 6px;">
              <el-tag v-for="k in sentiment.keywords" :key="k" size="small" type="warning" style="margin-right: 4px;">{{ k }}</el-tag>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
    <!-- 评价列表 -->
    <div class="card-box">
      <h3>评价列表</h3>
      <el-table :data="data.list" stripe size="small">
        <el-table-column prop="userName" label="用户" width="100" />
        <el-table-column prop="content" label="评价内容" min-width="300" />
        <el-table-column prop="rating" label="评分" width="70">
          <template #default="{ row }">
            <span :style="{ color: row.rating >= 4 ? '#67c23a' : row.rating <= 2 ? '#f56c6c' : '#e6a23c' }">
              {{ '★'.repeat(row.rating) }}{{ '☆'.repeat(5 - row.rating) }}
            </span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { BarChart, PieChart } from 'echarts/charts'
import { GridComponent, TooltipComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import { analysis, ai } from '../api'

use([CanvasRenderer, BarChart, PieChart, GridComponent, TooltipComponent])

const data = ref({ total: 0, goodRate: 0, avgRating: 0, sentimentCount: {}, distribution: [], list: [] })
const selectedReview = ref(null)
const sentiment = ref(null)

const barOption = computed(() => ({
  tooltip: {},
  xAxis: { type: 'category', data: data.value.distribution.map(i => i.star + '星') },
  yAxis: { type: 'value', name: '数量' },
  series: [{ type: 'bar', data: data.value.distribution.map(i => i.count), itemStyle: { color: '#409eff' } }]
}))

const sentimentPie = computed(() => ({
  tooltip: { trigger: 'item' },
  series: [{
    type: 'pie', radius: ['35%', '65%'],
    data: [
      { name: '正面', value: data.value.sentimentCount?.positive || 0, itemStyle: { color: '#67c23a' } },
      { name: '中性', value: data.value.sentimentCount?.neutral || 0, itemStyle: { color: '#e6a23c' } },
      { name: '负面', value: data.value.sentimentCount?.negative || 0, itemStyle: { color: '#f56c6c' } }
    ]
  }]
}))

async function onAnalyze(id) {
  const review = data.value.list.find(r => r.id === id)
  if (!review) return
  sentiment.value = null
  try {
    sentiment.value = await ai.sentiment(review.content)
  } catch (e) {}
}

onMounted(async () => {
  try { data.value = await analysis.reviews() } catch (e) {}
})
</script>

<style scoped>
.stat-card { text-align: center; }
.stat-label { color: #909399; font-size: 13px; margin-bottom: 8px; }
.stat-value { font-size: 24px; font-weight: 700; }
.stat-value.good { color: #67c23a; }
.stat-value.bad { color: #f56c6c; }
h3 { margin: 0 0 12px; font-size: 15px; }
.sentiment-result { margin-top: 12px; }
</style>
