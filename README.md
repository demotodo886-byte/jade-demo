# 玉枢会议室管理系统
个人独立开发 | 企业级会议室预约与权限管理平台

## 🌐 在线演示
演示地址：
http://106.12.167.50:8087/JadeStartPage/login
![img.png](img.png)

### 测试账号
- 普通用户
  账号：user1
  密码：user123

- 部门管理员
  账号：user3
  密码：user1234

- 预约审批管理员
  账号：user4
  密码：user1234

## 📖 目录
- [项目介绍](#项目介绍)
- [核心功能](#核心功能)
- [技术栈](#技术栈)
- [快速开始](#快速开始)
- [项目结构说明](#项目结构说明)
- [贡献](#贡献)
- [许可证](#许可证)

## 项目介绍
玉枢会议室管理系统是一套基于前后端分离架构的企业级会议室预约管理平台，
支持多级权限控制、智能会议预约、自动时间合并、预约审核、会议室资源管理等完整功能，
适用于企业、学校、政府单位等多场景会议室统一管理。

## 核心功能
### 👤 多级权限体系
- 普通用户：会议室预约、个人预约记录管理
- 预约管理员：预约记录审核、预约信息查询
- 部门管理员：用户权限管理、会议室增删管理、部门成员管理
- 逻辑处理数据：逻辑删除，逻辑增加，雪花ID加密
### 🚀 系统特性
- 前端支持会议预约时间**自动合并**，避免时间冲突
- 后端支持预约状态自动分类：审核中、待审批、已过期、未过期
- 基于 **SpringSecurity + Token + Redis** 实现细粒度权限控制
- Redis 实现 Token 主动失效，安全可靠
- 全局统一异常处理器，标准化接口返回格式
- 统一文件上传/图片访问映射，支持静态资源 URL 访问
- 自定义 DTO/VO 模型转换，灵活控制前端数据返回
- 全局时区统一为北京时间，支持自定义配置

## 🛠 技术栈
- 前端：Vue + ElementUI + HTML + CSS
- 后端：SpringBoot + SpringSecurity + MyBatis + MyBatis-Plus + JWT
- 数据库：MySQL 8.0+
- 缓存：Redis
- 构建工具：Maven

## 🚀 快速开始
### 1. 环境要求
- JDK 19+
- Maven 3.6+
- MySQL 8.0+
- Redis
- Node.js（前端运行）

### 2. 后端部署（管理员端 + 用户端）

```bash
git clone https://github.com/xxx/xxx.git
```
1. 配置jade_web_admin和jade_web_user 的 application.yml 数据库和Redis地址
2. jade_web_admin和jade_web_user运行mvn clean install
3. 运行 JadeWebAdminApplication和JadeWebUserApplication 主类
4. 进入项目根目录下
```bash
 cd .\web\jade_vue\
npm install
npm start
```
打开网址
```bash
 http://localhost:5173/
```
