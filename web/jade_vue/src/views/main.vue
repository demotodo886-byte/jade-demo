<template>
  <el-container class="container">
    <el-header class="header" height="60">
      <el-row justify="end" align="middle" class="header-row">
        <el-col span="1" class="header-col">
          <div class="header-role header_block">
            <el-tag type="primary" :size="'large'">{{ userRoleName }}</el-tag>
          </div>
          <div class="demo-image header_block">
            <el-image @click="showDialog"
                      style="width: 50px; height: 50px; border-radius: 100%"
                      :src="imageHead"
                      fit="cover"
                      round
            ></el-image>
          </div>
          <div class="header-user header_block">
            {{ userName }}
          </div>
        </el-col>
        <el-col span="1" class="header-col" STYLE="margin-left: 20px">
           <el-button type="warning" @click="logout">登出</el-button>
        </el-col>
      </el-row>
    </el-header>
    <el-container class="main-container">
      <el-aside width="200px" class="sidebar">
        <el-menu
            :default-active="baseUrl+defaultActive"
            :default-openeds="defaultActives"
            class="el-menu-vertical-demo"
            unique-opened="unique-opened"
            router="router"
            @close="handleClose"
        >
          <el-sub-menu :index="index" v-for="(item,index) in navList.list" :key="index">
            <template #title>
              <el-icon :size="size" :color="color">
                <component :is="item.icon"/>
              </el-icon>
              <!--              上级权限-->
              {{ item.permissionName }}
            </template>
            <el-menu-item :index="baseUrl+item_s.url" v-for="(item_s,index_s) in item.children" :key="index_s">
              <template #title>
                <el-icon :size="size" :color="color">
                  <component :is="item_s.icon"/>
                </el-icon>
                <!--              下级权限-->

                {{ item_s.permissionName }}
              </template>
            </el-menu-item>
          </el-sub-menu>
        </el-menu>
      </el-aside>
      <el-main class="content-main">
        <router-view></router-view>
      </el-main>
    </el-container>
  </el-container>

  <el-dialog
      v-model="dialogVisible"
      title="用户信息编辑"
      width="500"
      :before-close="handleClose"
  >
    <el-upload
        v-model:file-list="fileList"
        class="upload-demo"
        ref="uploadRef"
        action="http://localhost:3100/common/updateUserHeadPic"
        method="put"
        :on-remove="handleRemove"
        name="head_pic"
        :on-success="handleAvatarSuccess"
        :before-upload="beforeAvatarUpload"
        drag
        :limit=1
        :data="uploadData"
        :on-exceed="headPicExceed"
        :auto-upload="false"
        :headers="uploadHeaders"
    >
      <el-icon class="el-icon--upload">
        <upload-filled/>
      </el-icon>
      <div class="el-upload__text">
        拖住头像文件 <em>或者点击上传头像</em>
      </div>
      <template #tip>
        <div class="el-upload__tip">
          头像格式为 jpg/png 并且不能超出20mb
        </div>
      </template>
    </el-upload>
    <el-button type="primary" :onclick="commitHeadPic">提交头像</el-button>
    <div style="margin-top: 10px">
      <el-row>
        邮箱：
        <el-input v-model="userSampleInfo.email" style="width: 240px" placeholder="Please input email"/>
      </el-row>
      <el-row>
        手机号 ：
        <el-input v-model="userSampleInfo.phone" style="width: 240px" placeholder="Please input phone"/>
      </el-row>
    </div>


    <el-button type="warning" style="margin-top: 10px" @click="dialogVisible=false">关闭用户信息编辑窗口</el-button>
    <el-button type="primary" style="margin-top: 10px" @click="commitSampleUserInfo">提交信息</el-button>

  </el-dialog>
</template>

<style>
/* 全局基础样式：确保满高继承，无默认边距 */
html,
body {
  margin: 0;
  padding: 0;
  height: 100%;
}

.container {
  height: 100vh; /* 占满整个视口高度 */
  display: flex;
  flex-direction: column; /* 垂直排列：头部 + 主内容区域 */
  overflow: hidden; /* 避免整体溢出产生滚动条 */
}

.header {
  background: #b0bad5; /* 保留你原始的背景色，不改动视觉偏好 */
  height: 60px !important; /* 匹配模板设置，固定高度不偏移 */
  padding: 0 20px; /* 左右内边距，避免内容贴边 */
  box-sizing: border-box; /* 内边距计入高度，不溢出 */
}

.header-row {
  height: 100%; /* 继承头部高度，实现垂直居中基础 */
  margin: 0; /* 消除Element Row默认外边距 */
}

.header-col {
  display: flex;
  align-items: center; /* 垂直居中，确保所有header_block对齐一致 */
  justify-content: flex-end; /* 保持右对齐，贴合你的原始逻辑 */
  gap: 12px; /* 新增：子元素统一间距，比margin更柔和且易维护 */
}


.header-user {
  font-size: 18px; /* 重点修改：从15px放大到18px，字体更醒目 */
  font-family: "Microsoft YaHei", "Academy Engraved LET", sans-serif;
  color: #5a5e79;
  white-space: nowrap; /* 防止用户名过长换行 */
  letter-spacing: 0.8px; /* 文字舒展不拥挤 */
  font-weight: 400; /* 恢复正常字重，配合大字体更清晰 */
  line-height: 1; /* 重置行高，确保垂直对齐 */
  padding-top: 1px; /* 微调对齐，与头像中心匹配 */
  text-shadow: 0 1px 2px rgba(255, 255, 255, 0.6);
  transition: color 0.25s ease-in-out;
}

/* 主容器（侧边栏+主内容）：弹性布局，满高适配 */
.main-container {
  flex: 1; /* 自动占满头部下方剩余空间 */
  display: flex; /* 水平排列侧边栏和主内容 */
  height: calc(100vh - 60px); /* 减去头部高度，不溢出视口 */
}

/* 侧边栏：保留200px宽度，优化满高和内容适配 */
.sidebar {
  background: #f5f7fa; /* 浅灰背景，与头部协调 */
  padding-top: 15px; /* 顶部内边距，避免菜单贴边 */
  box-sizing: border-box; /* 内边距计入宽度，不改变200px原始宽度 */
  height: 100%; /* 继承主容器高度，满高显示 */
  overflow: auto; /* 菜单过多时显示滚动条 */
}

/* 垂直菜单：保留原始样式，优化满高和视觉 */
.el-menu-vertical-demo {
  height: 100%;
  border-right: none; /* 移除右侧边框，更整洁 */
  background: transparent !important; /* 继承侧边栏背景 */
}

/* 主内容区域：优化满高和内容适配 */
.content-main {
  flex: 1; /* 自动占满剩余空间 */
  background: #fff; /* 白色背景，提升可读性 */
  padding: 20px; /* 内边距，避免内容贴边 */
  box-sizing: border-box; /* 内边距计入宽度，不溢出 */
  height: 100%; /* 继承主容器高度，满高显示 */
  overflow: auto; /* 内容过多时显示滚动条 */
}

</style>

<script lang="ts" setup>
import {onMounted, ref, reactive, computed} from "vue";
import axios from "axios";
import {ElMessage} from "element-plus";
import {useRouter, useRoute} from "vue-router";
import {UploadFilled} from '@element-plus/icons-vue'
import type {UploadProps, UploadUserFile} from 'element-plus'
import request from "@/component/main/axios/axiosInterceptor.js";


const uploadHeaders = computed(() => {
  // 从本地存储/状态管理中获取Token
  const token = localStorage.getItem('token');
  return {
    'key': token
  }
})



const user = JSON.parse(sessionStorage.user);


//实时更新 头像
const imageHead = ref("");
const router = useRouter();
const route = useRoute();
const userSampleInfo = reactive({uid: user.uid, email: user.email, phone: user.phone})


//登出方法
const logout = ()=>{
  request.get("UserFlow/logout")
      .then((res) => {
        let data = res.data;
        //登出成功
        if (data.rcode == "20001") {
          sessionStorage.removeItem("user")
          localStorage.removeItem("token")
          ElMessage.info("登出成功")
          router.push("/");
        } else {
          ElMessage.error(data.msg);
        }
      })
      .catch((err) => {
        ElMessage.error('登出失败，请重试！')
      })
}

const commitSampleUserInfo = () => {
  // 1. 邮箱正则验证
  const emailReg = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/
  if (!emailReg.test(userSampleInfo.email)) {
    ElMessage.error('请输入正确的邮箱格式！')
    return // 验证失败，终止提交
  }

  // 2. 手机号正则验证
  const phoneReg = /^1[3-9]\d{9}$/
  if (!phoneReg.test(userSampleInfo.phone)) {
    ElMessage.error('请输入正确的11位手机号！')
    return // 验证失败，终止提交
  }

  // 3. 验证通过，提交接口
  request.put("/common/updateUserSampleInfo", userSampleInfo)
      .then((res) => {
        let data = res.data;
        //删除成功 更新视图表
        if (data.rcode == "20001") {
          ElMessage.success("修改成功");
          user.email = userSampleInfo.email;
          user.phone = userSampleInfo.phone;
          //同步到sessionStorage
          sessionStorage.user = JSON.stringify(user)

          dialogVisible.value = false
        } else {
          ElMessage.error(data.msg);
        }
      })
      .catch((err) => {
        ElMessage.error('提交失败，请重试！')
        console.log('提交错误：', err)
      })
}

//默认激活导航
const defaultActive = ref("")
const defaultActives = ref([0])
//用户名
const userName = ref("");
//管理名
const userRoleName = ref("");
//导航列表
const navList = reactive({list: []});
//导航前置
const baseUrl = "/JadeStartPage/main";
const dialogVisible = ref(false);
const handleClose = () => {
  dialogVisible.value = false;
}
// 补充原始代码中缺失的size和color（避免控制台报错，不改动业务逻辑）
const size = ref(16);
const showDialog = () => {
  dialogVisible.value = true
}

const color = ref("#333");
onMounted(() => {
  userName.value = user.userName;
  userRoleName.value = user.roleName;
  imageHead.value = user.headPic;

  //设置查询权限导航
  let uidUrl = 'UserFlow/user-nav-list/' + user.uid

  request.get(uidUrl).then((res) => {
    const roleData = res.data;
    if (roleData.rcode == 20001) {
      ElMessage.success("数据获取成功");
      navList.list = roleData.data;
      /**
       * 默认展开第一个菜单 没有就是一个身份也没有 设置默认跳转
       */
      if (navList.list.length != 0 && navList.list[0].children.length != 0) {
        if (sessionStorage.url != null && sessionStorage.url != "") {

        } else {
          let url = navList.list[0].children[0].url;
          //当前激活的路径
          sessionStorage.active = url;
        }
        defaultActive.value = sessionStorage.active;
        router.push(baseUrl + defaultActive.value);
      } else {
        router.push(baseUrl + "/main/notRole")
      }
    } else {
      ElMessage.error(roleData.msg)
    }
  })

})

// <!--图片上传逻辑-->
//对应上传对像
const uploadRef = ref(null)
//user的id
const uploadData = reactive({uid: user.uid})
const fileList = ref<UploadUserFile[]>([])
// 2. 定义缺失的 imageUrl 变量
const imageUrl = ref('')

const commitHeadPic = () => {
  uploadRef.value.submit()
}


const handleRemove: UploadProps['onRemove'] = (uploadFile, uploadFiles) => {
  console.log(uploadFile, uploadFiles)
}
//超出1个图像问文件限制
const headPicExceed = (files, uploadFiles) => {
  fileList.value = [files[0]]
  console.log(fileList.value[0])
  ElMessage.primary("当前头像已覆盖")
}


const handleAvatarSuccess: UploadProps['onSuccess'] = (
    response,
    uploadFile
) => {
  // 增加空值保护，避免 uploadFile.raw 为 undefined 时报错
  if (uploadFile.raw) {
    imageUrl.value = URL.createObjectURL(uploadFile.raw)
  }
  ElMessage.success("上传成功")
  //上传成功后清除图像列表 并更新图像地址
  imageHead.value = response.data;
  fileList.value = []
}

const beforeAvatarUpload: UploadProps['beforeUpload'] = (rawFile) => {
  // 3. 完善验证逻辑，增加空值判断
  if (!rawFile) return false

  // 文件格式验证
  if (rawFile.type !== 'image/jpeg' && rawFile.type !== 'image/png') {
    ElMessage.error('头像图片必须是 JPG/PNG 格式!')
    return false
  }

  // 文件大小验证 (20MB)
  const maxSize = 20 * 1024 * 1024 // 20MB
  if (rawFile.size > maxSize) {
    ElMessage.error('头像图片大小不能超过 20MB!')
    return false
  }

  return true
}
</script>