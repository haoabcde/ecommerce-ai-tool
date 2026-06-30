<template>
  <div>
    <h2 class="page-title">AI 营销话术 & 获客策略</h2>
    <el-row :gutter="20">
      <el-col :span="8">
        <div class="card-box">
          <h3>选择场景</h3>
          <el-form label-position="top">
            <el-form-item label="营销场景">
              <el-select v-model="form.scenario" style="width: 100%">
                <el-option label="日常促销" value="日常促销" />
                <el-option label="大促（618/双11）" value="大促" />
                <el-option label="新品上市" value="新品上市" />
                <el-option label="老客复购" value="老客复购" />
                <el-option label="清库存" value="清库存" />
              </el-select>
            </el-form-item>
            <el-form-item label="指定商品（可选）">
              <el-input v-model="form.productName" placeholder="留空则为全店" />
            </el-form-item>
            <el-button type="primary" :loading="loading" @click="generate" style="width: 100%">✨ 生成策略</el-button>
          </el-form>
        </div>
      </el-col>
      <el-col :span="16">
        <div class="card-box result-box">
          <h3>生成结果</h3>
          <div v-if="result" class="result-content">
            <el-button type="primary" link @click="copyResult">📋 复制</el-button>
            <pre>{{ result }}</pre>
          </div>
          <el-empty v-else description="选择场景后点击生成" />
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { ai } from '../api'

const form = ref({ scenario: '日常促销', productName: '' })
const loading = ref(false)
const result = ref('')

async function generate() {
  loading.value = true
  result.value = ''
  try {
    const resp = await ai.marketing(form.value)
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
.result-content { white-space: pre-wrap; font-size: 14px; line-height: 1.8; }
.result-content pre { white-space: pre-wrap; word-break: break-word; }
</style>
