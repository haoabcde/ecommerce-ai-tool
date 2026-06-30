<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="brand">🛒 电商经营 AI</div>
      <el-menu :default-active="route.path" router class="menu" background-color="#001529" text-color="#b7c0cd" active-text-color="#fff">
        <el-menu-item index="/dashboard"><el-icon><DataLine /></el-icon><span>经营概览</span></el-menu-item>
        <el-sub-menu index="analysis">
          <template #title><el-icon><TrendCharts /></el-icon><span>数据分析</span></template>
          <el-menu-item index="/orders">订单分析</el-menu-item>
          <el-menu-item index="/traffic">流量分析</el-menu-item>
          <el-menu-item index="/reviews">评价分析</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="content">
          <template #title><el-icon><MagicStick /></el-icon><span>AI 内容生成</span></template>
          <el-menu-item index="/copy">商品文案</el-menu-item>
          <el-menu-item index="/marketing">营销获客</el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/knowledge"><el-icon><Collection /></el-icon><span>知识库</span></el-menu-item>
        <el-menu-item index="/chat"><el-icon><ChatDotRound /></el-icon><span>经营对话</span></el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <span class="crumb">{{ route.meta.title || '电商经营 AI 工具' }}</span>
        <el-dropdown @command="onCommand">
          <span class="user">{{ auth.user?.nickname || auth.user?.username || '用户' }} ▾</span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import {
  DataLine, TrendCharts, MagicStick, Collection, ChatDotRound
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

function onCommand(cmd) {
  if (cmd === 'logout') {
    auth.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
.layout { height: 100vh; }
.aside { background: #001529; overflow: hidden; }
.brand {
  height: 60px; line-height: 60px; text-align: center;
  color: #fff; font-size: 16px; font-weight: 600;
}
.menu { border-right: none; }
.header {
  background: #fff; display: flex; align-items: center;
  justify-content: space-between; border-bottom: 1px solid #ebeef5;
}
.crumb { font-size: 16px; font-weight: 600; }
.user { cursor: pointer; color: #409eff; }
.main { background: #f5f7fa; padding: 20px; overflow-y: auto; flex: 1; min-height: 0; }
</style>
