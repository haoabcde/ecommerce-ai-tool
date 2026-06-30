<template>
  <div>
    <h2 class="page-title">知识库管理（RAG 语料）</h2>
    <el-row :gutter="20">
      <!-- 文档列表 -->
      <el-col :span="14">
        <div class="card-box">
          <h3>已录入文档（{{ docs.length }} 篇）</h3>
          <el-table :data="docs" stripe size="small">
            <el-table-column prop="title" label="标题" min-width="200" />
            <el-table-column prop="source" label="来源" width="100" />
            <el-table-column prop="createTime" label="时间" width="160" />
          </el-table>
        </div>
      </el-col>
      <!-- 新增文档 -->
      <el-col :span="10">
        <div class="card-box">
          <h3>新增知识文档</h3>
          <el-form :model="form" label-position="top">
            <el-form-item label="标题" required>
              <el-input v-model="form.title" placeholder="文档标题" />
            </el-form-item>
            <el-form-item label="来源">
              <el-input v-model="form.source" placeholder="如：运营手册" />
            </el-form-item>
            <el-form-item label="正文内容" required>
              <el-input v-model="form.content" type="textarea" :rows="10" placeholder="粘贴或输入知识内容..." />
            </el-form-item>
            <el-button type="primary" :loading="loading" @click="addDoc" style="width: 100%">📥 录入并索引</el-button>
          </el-form>
          <el-alert type="info" :closable="false" show-icon style="margin-top: 12px;">
            录入的文档将自动分块并向量化，供「经营对话」RAG 检索使用。
          </el-alert>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { shop } from '../api'

const docs = ref([])
const loading = ref(false)
const form = ref({ title: '', source: '', content: '' })

async function loadDocs() {
  try { docs.value = await shop.knowledge() } catch (e) {}
}

async function addDoc() {
  if (!form.value.title || !form.value.content) {
    ElMessage.warning('请填写标题和正文')
    return
  }
  loading.value = true
  try {
    await shop.addKnowledge(form.value)
    ElMessage.success('录入成功')
    form.value = { title: '', source: '', content: '' }
    loadDocs()
  } catch (e) {} finally {
    loading.value = false
  }
}

onMounted(loadDocs)
</script>

<style scoped>
h3 { margin: 0 0 12px; font-size: 15px; }
</style>
