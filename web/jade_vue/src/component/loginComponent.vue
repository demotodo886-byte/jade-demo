<template>
  <!-- 右侧：登录表单（基于 Element UI 构建） -->
  <div class="login-form-wrapper">
    <div class="login-form">
      <h3 class="form-title">账号登录</h3>

      <!-- Element UI 表单组件：绑定数据 + 表单验证 -->
      <el-form
          :model="loginForm"
          :rules="loginRules"
          ref="loginFormRef"
          label-width="0px"
          class="el-login-form"
      >
        <!-- 账号输入框（带 Element UI 图标） -->
        <el-form-item prop="username">
          <el-input
              clearable
              @focus="isVerify = false"
              v-model="loginForm.username"
              placeholder="请输入您的账号"
              size="medium"
              autocomplete="off"
              class="form-input"
              :prefix-icon="icon_json[18].value"
          />
        </el-form-item>

        <!-- 密码输入框（带 Element UI 图标） -->
        <el-form-item prop="password">
          <el-input
              clearable
              @focus="isVerify = false"
              v-model="loginForm.password"
              type="password"
              placeholder="请输入您的密码"
              size="medium"
              autocomplete="current-password"
              class="form-input"
              :prefix-icon="icon_json[12].value"
          />
        </el-form-item>

        <!-- 登录按钮（Element UI 按钮组件） -->
        <el-form-item>
          <el-button
              type="primary"
              size="medium"
              class="login-btn"
              @click="handleLogin"
              icon="el-icon-login"
          >
            立即登录
          </el-button>
          <!-- 登录拼图组件 -->
          <verify v-if="isVerify"
                  @verifySuccess="handleVerifySuccess"
                  @verifyFail="handleVerifyFail"
          />
        </el-form-item>

        <!-- 新增：注册跳转按钮（靠右，用纯CSS实现，避开栅格坑） -->
        <div class="register-link-wrapper">
          <el-button
              type="info"
              link
              @click="goToRegister"
          >
            还没有账号？去注册
          </el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import {ref, reactive, onMounted} from "vue";
import icon_json from "@/component/icon_json.js";
import axios from "axios";
import {useRouter,useRoute} from "vue-router";
import verify from "@/component/verify.vue";
import {ElNotification,ElMessage} from "element-plus";
import request from "@/component/main/axios/axiosInterceptor.js";
const isVerify = ref(false);
const loginFormRef = ref(null);
const router = useRouter(); // 新增：引入路由用于跳转


const goToRegister = () => {
  router.push("/JadeStartPage/register");
};

// 拼图验证成功回调
const handleVerifySuccess = ()=> {

  request.post("UserFlow/loginByToken",{
    userName: loginForm.username,
    passWord: loginForm.password
  }).then((res)=>{
    let data = res.data;
    if(res.status == 200 && data.rcode == null){
      let key = res.headers.get("key");
      if(key != null && key != ''){
        localStorage.token = key;
        console.log(localStorage.token)

      }
      ElMessage.success("登陆成功")
      let str = JSON.stringify(data);
      sessionStorage.user = str;
      //跳转主页面
      router.push("/JadeStartPage/main")
    }else{
      //登录失败才有msg
      ElMessage.error("登陆失败"+"--"+data.msg)
    }
    isVerify.value=false
  }).catch((error)=>{
    ElMessage.error("登陆发生错误")
    isVerify.value=false
  });
}


// 拼图验证失败回调
const handleVerifyFail= ()=> {
  ElMessage.error("拼图验证未通过")
}

// 登录处理函数
const handleLogin=  ()=> {
  // 手动触发 Element UI 表单验证
  loginFormRef.value.validate((valid) => {
    if (valid) {
      isVerify.value=true;
    } else {
      // 表单验证失败
      return false;
    }
  });
}

// 登录表单数据
const loginForm = reactive({
  username: 'user1',
  password: 'user123'
})

// Element UI 表单验证规则
const loginRules = reactive( {
  username: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { min: 3, max: 20, message: '账号长度在 3 到 20 个字符之间', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符之间', trigger: 'blur' }
  ]
})

onMounted(()=>{
  //存在token情况下 并且登录用户信息存在 直接跳转主页面
  if (sessionStorage.user != undefined &&  localStorage.token != undefined){
    //跳转主页面
    router.push("/JadeStartPage/main")
  }
})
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

/* 新增：注册跳转按钮容器样式（核心：靠右对齐） */
.register-link-wrapper {
  text-align: right; /* 关键：让按钮靠右 */
  margin-top: 10px;  /* 与登录按钮保持间距，更美观 */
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