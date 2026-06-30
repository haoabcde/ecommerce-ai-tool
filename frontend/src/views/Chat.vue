<template>
  <div>
    <h2 class="page-title">AI 经营对话助手</h2>
    <el-row :gutter="20">
      <!-- 对话区域 -->
      <el-col :xs="24" :sm="24" :md="16" :lg="16" :xl="16">
        <div class="card-box chat-box">
          <div class="chat-messages" ref="msgContainer">
            <div v-for="(msg, i) in messages" :key="i" :class="['msg', msg.role]">
              <div class="msg-avatar">{{ msg.role === 'user' ? '我' : 'AI' }}</div>
              <div class="msg-bubble" v-html="formatMsg(msg.content)"></div>
            </div>
            <div v-if="loading" class="msg assistant">
              <div class="msg-avatar">AI</div>
              <div class="msg-bubble"><el-icon class="is-loading"><Loading /></el-icon> 思考中...</div>
            </div>
          </div>
          <div class="chat-input">
            <el-input v-model="question" placeholder="输入你的经营问题，如：如何提升转化率？" @keyup.enter="send" :disabled="loading" size="large" />
            <el-button type="primary" :loading="loading" @click="send" size="large">发送</el-button>
          </div>
        </div>
      </el-col>
      <!-- 侧栏 -->
      <el-col :xs="24" :sm="24" :md="8" :lg="8" :xl="8">
        <!-- 快捷问题 -->
        <div class="card-box">
          <h3>💡 快捷提问</h3>
          <div class="quick-list">
            <el-button v-for="q in quickQuestions" :key="q" size="small" @click="question = q" style="margin: 4px;">
              {{ q }}
            </el-button>
          </div>
        </div>
        <!-- RAG 来源 -->
        <div v-if="lastSources.length" class="card-box">
          <h3>📚 参考知识库</h3>
          <div v-for="s in lastSources" :key="s.doc_id" class="source-item">
            <el-tag size="small" type="info">{{ s.title }}</el-tag>
            <p class="source-text">{{ s.text?.substring(0, 80) }}...</p>
          </div>
        </div>
        <!-- 操作 -->
        <div class="card-box">
          <el-button type="warning" @click="clearChat" style="width: 100%">清空对话</el-button>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted } from 'vue'
import { Loading } from '@element-plus/icons-vue'
import { ai } from '../api'

const messages = ref([
  { role: 'assistant', content: '你好！我是电商经营 AI 助手，可以帮你分析经营数据、生成文案、回答经营问题。试试问我：如何提升转化率？' }
])
const question = ref('')
const loading = ref(false)
const lastSources = ref([])
const msgContainer = ref(null)

const quickQuestions = [
  '如何提升订单转化率？',
  '怎么获取更多流量？',
  '差评太多怎么办？',
  '客单价怎么提升？',
  '大促营销怎么做？',
  '选品有什么方法论？'
]

function formatMsg(text) {
  if (!text) return ''
  let html = text
    // 转义 HTML 特殊字符（防 XSS）
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    // 标题 ### / ## / #
    .replace(/^### (.+)$/gm, '<b>$1</b>')
    .replace(/^## (.+)$/gm, '<b style="font-size:15px">$1</b>')
    .replace(/^# (.+)$/gm, '<b style="font-size:16px">$1</b>')
    // 加粗 **text**
    .replace(/\*\*(.+?)\*\*/g, '<b>$1</b>')
    // 斜体 *text*
    .replace(/(?<!\*)\*([^*]+)\*(?!\*)/g, '<i>$1</i>')
    // 行内代码 `code`
    .replace(/`([^`]+)`/g, '<code style="background:#e8e8e8;padding:1px 4px;border-radius:3px;font-size:13px">$1</code>')
    // 无序列表 - item → • item
    .replace(/^- (.+)$/gm, '<div style="padding-left:8px">• $1</div>')
    // 有序列表 1. item → ① item
    .replace(/^(\d+)\.\s+(.+)$/gm, '<div style="padding-left:8px"><b>$1.</b> $2</div>')
    // 换行
    .replace(/\n/g, '<br>')
  return html
}

function scrollBottom() {
  nextTick(() => {
    if (msgContainer.value) {
      msgContainer.value.scrollTop = msgContainer.value.scrollHeight
    }
  })
}

/** 加载历史对话记录。 */
onMounted(async () => {
  try {
    const history = await ai.chatHistory()
    if (history && history.length > 0) {
      messages.value = history.map(h => ({ role: h.role, content: h.content }))
      scrollBottom()
    }
  } catch {
    // 加载失败不影响使用，保持默认欢迎消息
  }
})

async function send() {
  const q = question.value.trim()
  if (!q || loading.value) return
  messages.value.push({ role: 'user', content: q })
  question.value = ''
  loading.value = true
  scrollBottom()
  try {
    const history = messages.value.slice(0, -1).map(m => ({ role: m.role, content: m.content }))
    const resp = await ai.chat(q, history)
    messages.value.push({ role: 'assistant', content: resp?.answer || JSON.stringify(resp) })
    lastSources.value = resp?.sources || []
  } catch {
    messages.value.push({ role: 'assistant', content: '抱歉，请求失败，请稍后重试。' })
  } finally {
    loading.value = false
    scrollBottom()
  }
}

async function clearChat() {
  try {
    await ai.clearChatHistory()
  } catch {
    // 静默失败
  }
  messages.value = [
    { role: 'assistant', content: '对话已清空。有什么经营问题可以继续问我！' }
  ]
  lastSources.value = []
}
</script>

<style scoped>
.chat-box { padding: 0; display: flex; flex-direction: column; height: calc(100vh - 120px); min-height: 400px; }
.chat-messages { flex: 1; overflow-y: auto; padding: 16px; }
.msg { display: flex; margin-bottom: 16px; }
.msg.user { flex-direction: row-reverse; }
.msg-avatar { width: 36px; height: 36px; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 12px; font-weight: 600; flex-shrink: 0; }
.msg.user .msg-avatar { background: #409eff; color: #fff; margin-left: 8px; }
.msg.assistant .msg-avatar { background: #67c23a; color: #fff; margin-right: 8px; }
.msg-bubble { max-width: 80%; padding: 10px 14px; border-radius: 8px; font-size: 14px; line-height: 1.6; word-break: break-word; overflow-wrap: break-word; }
.msg.user .msg-bubble { background: #409eff; color: #fff; }
.msg.assistant .msg-bubble { background: #f4f4f5; color: #303133; }
.chat-input { padding: 12px 16px; border-top: 1px solid #ebeef5; display: flex; gap: 8px; }
.chat-input .el-input { flex: 1; }
h3 { margin: 0 0 12px; font-size: 15px; }
.quick-list { line-height: 2; }
.source-item { margin-bottom: 10px; }
.source-text { color: #909399; font-size: 12px; margin-top: 4px; }
.msg-bubble :deep(b) { font-weight: 600; }
.msg-bubble :deep(div) { margin: 2px 0; }
/* 响应式：小屏时侧栏折叠到下方 */
@media (max-width: 992px) {
  .chat-box { height: calc(100vh - 160px); }
}
@media (max-width: 768px) {
  .chat-box { height: 50vh; min-height: 300px; }
  .msg-bubble { max-width: 90%; }
}
</style>
