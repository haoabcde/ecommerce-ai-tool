<template>
  <div>
    <h2 class="page-title">AI 商品文案生成</h2>
    <el-row :gutter="20">
      <el-col :span="10">
        <div class="card-box">
          <h3>输入商品信息</h3>
          <el-form :model="form" label-position="top">
            <el-form-item label="商品名称" required>
              <el-input v-model="form.name" placeholder="如：北欧简约陶瓷马克杯" />
            </el-form-item>
            <el-form-item label="类目">
              <el-input v-model="form.category" placeholder="如：家居" />
            </el-form-item>
            <el-form-item label="价格（元）">
              <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
            <el-form-item label="核心卖点（每行一个）">
              <el-input v-model="featuresText" type="textarea" :rows="4" placeholder="如：&#10;精选骨瓷&#10;温润手感&#10;高颜值设计" />
            </el-form-item>
            <el-form-item label="补充描述">
              <el-input v-model="form.description" type="textarea" :rows="2" placeholder="其他需要强调的信息" />
            </el-form-item>
            <el-button type="primary" :loading="loading" @click="generate" style="width: 100%">✨ 生成文案</el-button>
          </el-form>
          <!-- 快捷填充 -->
          <el-divider>快捷填充示例</el-divider>
          <el-button size="small" @click="fillExample">填充示例商品</el-button>
        </div>
      </el-col>
      <el-col :span="14">
        <div class="card-box result-box">
          <h3>生成结果</h3>
          <div v-if="result" class="result-content">
            <el-button type="primary" link @click="copyResult">📋 复制</el-button>
            <pre>{{ result }}</pre>
          </div>
          <el-empty v-else description="填写商品信息后点击生成" />
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { ai } from '../api'

const form = ref({ name: '', category: '', price: 0, features: [], description: '' })
const featuresText = ref('')
const loading = ref(false)
const result = ref('')

function fillExample() {
  form.value = {
    name: '北欧简约陶瓷马克杯',
    category: '家居',
    price: 39.9,
    features: ['骨瓷质地', '温润手感', '高颜值设计', '办公室居家皆宜'],
    description: '多色可选，送礼自用两相宜'
  }
  featuresText.value = '骨瓷质地\n温润手感\n高颜值设计\n办公室居家皆宜'
}

async function generate() {
  if (!form.value.name) {
    ElMessage.warning('请填写商品名称')
    return
  }
  loading.value = true
  result.value = ''
  const features = featuresText.value ? featuresText.value.split('\n').map(s => s.trim()).filter(Boolean) : []
  try {
    const resp = await ai.copy({ ...form.value, features })
    result.value = resp?.content || JSON.stringify(resp)
  } catch (e) {} finally {
    loading.value = false
  }
}

function copyResult() {
  navigator.clipboard.writeText(result.value).then(() => ElMessage.success('已复制'))
}
</script>

<style scoped>
h3 { margin: 0 0 12px; font-size: 15px; }
.result-box { min-height: 400px; }
.result-content { white-space: pre-wrap; font-size: 14px; line-height: 1.8; color: #303133; }
.result-content pre { white-space: pre-wrap; word-break: break-word; }
</style>
