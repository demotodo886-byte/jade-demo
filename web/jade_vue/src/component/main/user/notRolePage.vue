<template>
  <!-- 页面整体容器 -->
  <div class="welcome-container">
    <!-- 头部区域 -->
    <header class="welcome-header">
      <div class="header-content">
        <h1>欢迎回来</h1>
        <p>你的专属系统首页，一切准备就绪</p>
      </div>
    </header>

    <!-- 核心内容区域 -->
    <main class="welcome-main">
      <div class="welcome-card">
        <!-- 左侧图标与文案 -->
        <div class="card-left">
          <div class="icon-box">
            <span class="icon-check">✓</span>
          </div>
          <div class="card-text">
            <h2>登录成功，开启全新体验</h2>
            <p>所有功能未解锁，如有疑问可联系管理员</p>
          </div>
        </div>

        <!-- 右侧返回按钮 -->
        <div class="card-right">
          <button @click="goBackToLogin" class="back-btn">
            ← 返回登录页面
          </button>
        </div>
      </div>
    </main>

    <!-- 底部版权区域 -->
    <footer class="welcome-footer">
      <p>© 2026 玉枢版权所有 | 保留所有权利</p>
    </footer>
  </div>
</template>

<script setup>
// Vue 3 组合式 API
import { useRouter } from 'vue-router';

// 初始化路由实例
const router = useRouter();

/**
 * 返回登录页面方法
 */
const goBackToLogin = () => {
  // 跳转至登录页（路由路径可根据项目修改）
  router.push('/JadeStartPage/login').catch(err => {
    // 捕获非重复导航异常
    if (!err.message.includes('NavigationDuplicated')) {
      console.error('跳转登录页失败：', err);
    }
  });
};
</script>

<style scoped>
/* 全局重置与基础样式 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: "Microsoft YaHei", Arial, sans-serif;
}

/* 整体容器 */
.welcome-container {
  min-height: 100vh;
  width: 100%;
  overflow-x: hidden;
  background-color: #f5f7fa;
}

/* 头部样式 */
.welcome-header {
  height: 200px;
  background: linear-gradient(135deg, #4287f5, #2e5bdb);
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
}

.welcome-header::after {
  content: "";
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.1);
}

.header-content {
  position: relative;
  z-index: 1;
  text-align: center;
  color: #ffffff;
}

.header-content h1 {
  font-size: 2.5rem;
  margin-bottom: 1rem;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.header-content p {
  font-size: 1.1rem;
  opacity: 0.9;
  max-width: 600px;
  margin: 0 auto;
}

/* 核心内容区域 */
.welcome-main {
  width: 90%;
  max-width: 1000px;
  margin: -50px auto 0;
  position: relative;
  z-index: 2;
}

.welcome-card {
  background-color: #ffffff;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  padding: 2rem;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: space-between;
  gap: 2rem;
  transition: all 0.3s ease;
}

.welcome-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 30px rgba(66, 135, 245, 0.15);
}

/* 卡片左侧内容 */
.card-left {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.icon-box {
  width: 80px;
  height: 80px;
  background-color: rgba(66, 135, 245, 0.1);
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  margin-bottom: 1rem;
}

.icon-check {
  font-size: 2.5rem;
  color: #4287f5;
  font-weight: bold;
}

.card-text h2 {
  font-size: 1.8rem;
  color: #333333;
  margin-bottom: 0.8rem;
}

.card-text p {
  font-size: 1rem;
  color: #666666;
  max-width: 400px;
}

/* 卡片右侧按钮 */
.card-right {
  margin-top: 1rem;
}

.back-btn {
  padding: 0.8rem 2rem;
  border: 2px solid #4287f5;
  background-color: #ffffff;
  color: #4287f5;
  border-radius: 8px;
  font-size: 1rem;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.back-btn:hover {
  background-color: #4287f5;
  color: #ffffff;
  box-shadow: 0 4px 12px rgba(66, 135, 245, 0.2);
}

/* 底部样式 */
.welcome-footer {
  margin-top: 3rem;
  padding: 2rem 0;
  text-align: center;
  color: #999999;
  font-size: 0.9rem;
  border-top: 1px solid #eeeeee;
}

/* 响应式适配（平板及以上设备） */
@media (min-width: 768px) {
  .welcome-card {
    flex-direction: row;
    text-align: left;
    padding: 3rem;
  }

  .card-left {
    align-items: flex-start;
    text-align: left;
  }
}
</style>