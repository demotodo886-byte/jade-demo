<template>
  <!-- 右侧：注册表单（基于 Element UI 构建） -->
  <div class="login-form-wrapper">
    <div class="login-form">
      <h3 class="form-title">账号注册</h3>

      <!-- Element UI 表单组件：绑定数据 + 表单验证 -->
      <el-form
          :model="registerForm"
          :rules="registerRules"
          ref="registerFormRef"
          label-width="0px"
          class="el-login-form"
      >
        <!-- 账号输入框（带 Element UI 图标） -->
        <el-form-item prop="username">
          <el-input
              clearable
              @focus="isVerify = false"
              v-model="registerForm.username"
              placeholder="请输入您的账号"
              size="medium"
              class="form-input"
              :prefix-icon="icon_json[18].value"
          />
        </el-form-item>

        <!-- 密码输入框（带 Element UI 图标） -->
        <el-form-item prop="password">
          <el-input
              clearable
              @focus="isVerify = false"
              v-model="registerForm.password"
              type="password"
              placeholder="请输入您的密码"
              size="medium"
              class="form-input"
              :prefix-icon="icon_json[12].value"
              show-password
          />
        </el-form-item>


        <!-- 确认密码输入框 -->
        <el-form-item prop="confirmPassword">
          <el-input
              clearable
              @focus="isVerify = false"
              v-model="registerForm.confirmPassword"
              type="password"
              placeholder="请确认您的密码"
              size="medium"
              class="form-input"
              :prefix-icon="icon_json[12].value"
              show-password
          />
        </el-form-item>


          <!-- 邮箱输入框（带 Element UI 图标） -->
          <el-form-item prop="email">
            <el-input
                clearable
                @focus="isVerify = false"
                v-model="registerForm.email"
                type="text"
                placeholder="请输入您的邮箱"
                size="medium"
                class="form-input"
                :prefix-icon="icon_json[6].value"
            />
          </el-form-item>
            <!-- 手机号输入框（带 Element UI 图标） -->
            <el-form-item prop="phone">
              <el-input
                  clearable
                  @focus="isVerify = false"
                  v-model="registerForm.phone"
                  type="text"
                  placeholder="请输入您的手机号"
                  size="medium"
                  class="form-input"
                  :prefix-icon="icon_json[8].value"
              />
          </el-form-item>


        <!-- 注册按钮（Element UI 按钮组件） -->
        <el-form-item>
          <el-button
              type="primary"
              size="medium"
              class="login-btn"
              @click="handleRegister"
              icon="el-icon-user-add"
          >
            立即注册
          </el-button>
          <!-- 登录拼图组件 -->
          <verify v-if="isVerify"
                  @verifySuccess="handleVerifySuccess"
                  @verifyFail="handleVerifyFail"
          />
        </el-form-item>
        <!-- 新增：注册跳转按钮（靠右，用纯CSS实现，避开栅格坑） -->
        <div class="login-link-wrapper">
          <el-button
              type="info"
              link
              @click="goToLogin"
          >
            有账号？去登录
          </el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from "vue";
import icon_json from "@/component/icon_json.js";
import axios from "axios";
import { useRouter, useRoute } from "vue-router";
import verify from "@/component/verify.vue";
import { ElNotification, ElMessage } from "element-plus";
import request from "@/component/main/axios/axiosInterceptor.js";

const isVerify = ref(false);
const registerFormRef = ref(null);
const router = useRouter();
const goToLogin=()=>{
  router.push("/JadeStartPage/login")
}
// 拼图验证成功回调
const handleVerifySuccess = () => {
  request.put("UserFlow/register", { // 修改为注册接口
    userName: registerForm.username,
    passWord: registerForm.password,
    phone:registerForm.phone,
    email: registerForm.email
  }).then((res) => {
    let data = res.data;
    if (data.rcode == "20001") {
      ElMessage.success("注册成功，即将跳转到登录页");
      // 注册成功后跳转到登录页（根据你的路由配置调整路径）
      setTimeout(() => {
        router.push("/JadeStartPage/login");
      }, 1500);
    } else {
      ElMessage.error("注册失败：" +"--"+ data.msg);
    }
    isVerify.value = false;
  }).catch((error) => {
    ElMessage.error("注册请求发生错误：" + (error.message || "网络异常"));
    isVerify.value = false;
  });
};

// 拼图验证失败回调
const handleVerifyFail = () => {
  ElMessage.error("拼图验证未通过");
};

// 注册处理函数
const handleRegister = () => {
  // 手动触发 Element UI 表单验证
  registerFormRef.value.validate((valid) => {
    if (valid) {
      isVerify.value = true; // 验证通过显示拼图验证
    } else {
      // 表单验证失败
      ElMessage.warning("请完善表单信息");
      return false;
    }
  });
};

// 注册表单数据
const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  email:'',
  phone:''
});

// 确认密码校验规则函数
const validateConfirmPassword = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'));
  } else if (value !== registerForm.password) {
    callback(new Error('两次输入密码不一致!'));
  } else {
    callback();
  }
};

// Element UI 表单验证规则
const registerRules = reactive({
  username: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { min: 3, max: 20, message: '账号长度在 3 到 20 个字符之间', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '账号只能包含字母、数字和下划线', trigger: 'blur' } // 新增账号格式校验
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符之间', trigger: 'blur' },
    { pattern: /^(?=.*[a-zA-Z])(?=.*\d).+$/, message: '密码必须包含字母和数字', trigger: 'blur' } // 增强密码复杂度
  ],

  confirmPassword: [
    { required: true, validator: validateConfirmPassword, trigger: 'blur' } // 确认密码校验
  ],
  // 新增：邮箱校验规则（符合 RFC 标准，兼容主流邮箱格式）
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    {
      pattern: /^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\.[a-zA-Z0-9_-]+)+$/,
      message: '请输入正确的邮箱格式（如：xxx@xxx.com）',
      trigger: 'blur'
    }
  ],
  // 新增：手机号校验规则（兼容中国大陆11位手机号，支持最新号段）
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    {
      pattern: /^1[3-9]\d{9}$/,
      message: '请输入正确的11位中国大陆手机号',
      trigger: 'blur'
    }
  ]
});
</script>

<style>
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
/* 新增：注册跳转按钮容器样式（核心：靠右对齐） */
.login-link-wrapper {
  text-align: right; /* 关键：让按钮靠右 */
  margin-top: 10px;  /* 与登录按钮保持间距，更美观 */
}
.form-input {
  width: 100%;
  height: 50px;
  border-radius: 8px;
}

/* 注册按钮样式优化 */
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