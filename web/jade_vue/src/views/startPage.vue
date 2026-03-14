<template>
  <div class="login-container">
    <!-- 左侧：图片 + 悬浮文字 -->
    <div class="login-banner">
      <div class="banner-img">
        <!-- 占位图片（可替换为自有图片地址） -->
        <img src="../images/backgroud2.png" alt="登录背景图"  />
      </div>
      <div class="banner-text">
        <h2 class="banner-title">玉枢会议室预约系统</h2>
        <p class="banner-desc">每一次登录，都是为了更好地前行</p>
      </div>
    </div>
    <router-view></router-view>
  </div>
</template>


<style scoped>
/* 全局容器样式 */
.login-container {
  display: flex;
  width: 100vw;
  height: 100vh;
  background-color: #f5f7fa;
  overflow: hidden;
}

/* 左侧图片横幅样式 */
.login-banner {
  flex: 1;
  position: relative;
  height: 100%;
  color: #ffffff;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.5s ease-in-out;
}

.login-banner:hover {
  transform: scale(1.02);
}

.login-banner .banner-img {
  width: 100%;
  height: 100%;
  filter: brightness(0.85);
  transition: all 0.5s ease-in-out;
}

.login-banner:hover .banner-img {
  filter: brightness(0.75);
}

/* 左侧悬浮文字样式 */
.banner-text {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  z-index: 2;
  transition: all 0.5s ease-in-out;
}

.login-banner:hover .banner-text {
  top: 48%;
  text-shadow: 0 0 15px rgba(255, 255, 255, 0.8);
}

.banner-title {
  font-size: 2.5rem;
  font-weight: 700;
  margin-bottom: 1rem;
  letter-spacing: 2px;
}

.banner-desc {
  font-size: 1.1rem;
  opacity: 0.9;
  letter-spacing: 1px;
}

/* 右侧表单容器样式 */
.login-form-wrapper {
  flex: 0 0 600px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #ffffff;
  box-shadow: -5px 0 15px rgba(0, 0, 0, 0.05);
}

.login-form {
  width: 80%;
  max-width: 350px;
}

.form-title {
  font-size: 1.8rem;
  font-weight: 600;
  color: #1d2129;
  margin-bottom: 2rem;
  text-align: center;
}

/* Element UI 表单样式优化 */
.el-login-form {
  width: 100%;
}

.form-input {
  width: 100%;
  height: 50px;
  border-radius: 8px;
}

/* 登录按钮样式优化 */
.login-btn {
  width: 100%;
  height: 50px;
  font-size: 1rem;
  font-weight: 500;
  border-radius: 8px;
  background-color: #165dff;
  border: none;
  transition: all 0.3s ease;
}

.login-btn:hover {
  background-color: #0e4fd8;
  transform: translateY(-2px);
}

.login-btn:active {
  transform: translateY(0);
}

/* 响应式适配（移动端堆叠布局） */
@media (max-width: 768px) {
  .login-container {
    flex-direction: column;
  }

  .login-banner {
    flex: 0 0 250px;
  }

  .banner-title {
    font-size: 1.8rem;
  }

  .banner-desc {
    font-size: 0.9rem;
  }

  .login-form-wrapper {
    flex: 1;
    box-shadow: 0 -5px 15px rgba(0, 0, 0, 0.05);
  }
}
</style>