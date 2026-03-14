// 1. 先创建 axios 实例（推荐，避免污染全局 axios）
import axios from 'axios';
import {ElMessage} from "element-plus";

// 创建自定义 axios 实例
const request = axios.create({
baseURL: 'http://localhost:3100/', // 后端接口基础地址
timeout: 5000, // 请求超时时间
headers: {
'Content-Type': 'application/json;charset=utf-8' // 默认请求头
}
});

// 2. 添加请求拦截器：统一携带 Token
request.interceptors.request.use(
(config) => {
// 从 localStorage/sessionStorage 中获取 Token（根据你的存储方式选择）
const token = localStorage.getItem('token');

// 如果 Token 存在，添加到请求头
if (token) {
// 注意：后端约定的 Token 字段名（常见的是 Authorization/Token/token）
// 若后端要求 Bearer 前缀，需写成：`Bearer ${token}`
config.headers['key'] = token;
// 或 config.headers['Token'] = token;（根据后端要求调整）
}
return config;
},
(error) => {
// 请求拦截器异常处理（如配置错误）
return Promise.reject(error);
}
);

// 3. 可选：添加响应拦截器（处理 Token 过期）
request.interceptors.response.use(
(response) => {
return response;
},
(error) => {
// 捕获 401 未授权（Token 过期/无效）
if (error.response?.status === 401) {
    ElMessage.error("认证失败,请进行重新授权")

// // 清除本地 Token
// localStorage.removeItem('token');
// // // 跳转到登录页（根据你的路由框架调整）
// // window.location.href = '/JadeStartPage/login';
// // 或 Vue Router：router.push('/login');
}
return Promise.reject(error);
}
);

// 导出实例，供全局使用
export default request;