<template>
  <el-row>
    <el-col span="2">
      <el-text>请输入需要筛选的部门：</el-text>
      <el-select multiple v-model="parmLike.departmentIds" placeholder="Select" style="width: 240px">

        <el-option-group
            v-for="(group,index) in jadeDepartmentList"
            :key="index"
            :label="group.organizationName"
        >
          <el-option
              v-for="(item,index) in group.childrenDeptList"
              :key="index"
              :label="item.organizationName"
              :value="item.id"
          />
        </el-option-group>
      </el-select>
    </el-col>
    <el-col span="1" :offset="1">
      <el-text>请输入需要筛选的用户权限：</el-text>
      <el-select multiple v-model="parmLike.roleIds" placeholder="Select" style="width: 240px">
        <el-option
            v-for="item in jadeRoleList"
            :key="item.id"
            :label="item.roleName"
            :value="item.id"
        />
      </el-select>
    </el-col>
    <el-col span="1" :offset="1">
      <el-text>请输入需要筛选的用户名：</el-text>
      <el-input v-model="parmLike.userName" style="display:  inline" type="text"
                placeholder="在此输入用户名"></el-input>
    </el-col>
    <el-col span="1" :offset="1">
      <el-text>请输入需要筛选的邮箱：</el-text>
      <el-input v-model="parmLike.email" style="display: inline" type="text" placeholder="在此输入邮箱"></el-input>
    </el-col>
    <el-col span="1">
      <el-text>请输入需要筛选的手机号：</el-text>
      <el-input v-model="parmLike.phone" style="display: inline" type="text" placeholder="在此输入手机号"></el-input>
    </el-col>
    <el-col span="1" :offset="1">
      <el-button type="primary" @click="selectUserByParms">查询</el-button>
      <el-button type="warning" @click="clearParms">清空</el-button>
    </el-col>
  </el-row>

  <el-table :data="tableData" style="width: 100%">
    <el-table-column prop="userName" label="用户名" width="100"/>
    <el-table-column prop="loginTime" label="最后登录时间"/>
    <el-table-column prop="phone" label="手机号"/>
    <el-table-column prop="roleId" label="权限">
      <template #default="scope">
        <div style="display: flex; align-items: center">
          <!-- 通过权限id 取得权限名-->
          {{ getRoName(scope.row.roleId) }}
        </div>
      </template>
    </el-table-column>
    <el-table-column prop="email" label="邮件地址"/>
    <el-table-column label="部门名">
      <template #default="scope">
        <div style="display: flex; align-items: center">
          <!--          通过id 取得部门名-->
          {{ getDeName(scope.row.departmentId) }}
        </div>
      </template>
    </el-table-column>
    <el-table-column prop="headPic" label="头像">
      <template #default="scope">
        <div style="display: flex; align-items: center">
          <el-image style="width: 50px;height: 50px;display: block" :src="scope.row.headPic"></el-image>
        </div>
      </template>
    </el-table-column>
    <el-table-column label="操作" width="500px">
      <template #default="scope">
        <el-button type="default" @click="showDialog(scope.row.uid)">变更身份</el-button>
        <el-button type="primary" @click="showDeptDialog(scope.row.uid)">调转部门</el-button>
        <el-button type="warning" v-if="scope.row.isVaild == 0" @click="changeVaild(scope.row.uid,1)">禁用账户</el-button>
        <el-button type="success" v-if="scope.row.isVaild == 1" @click="changeVaild(scope.row.uid,0)">启用账户</el-button>

      </template>
    </el-table-column>
  </el-table>
  <el-pagination
      v-model:current-page="parmLike.pageNum"
      v-model:page-size="parmLike.pageSize"
      :page-sizes="[5, 10, 20, 30]"
      :disabled="disabled_Page"
      layout="total, sizes, prev, pager, next, jumper"
      :total="pageTotal"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
  />

  <el-dialog
      v-model="roleDialogVisible"
      title="修改身份"
      width="500"
      :before-close="handleClose"
  >
    <el-select v-model="roleUpdatesParm.rid" placeholder="Select" style="width: 240px">
      <el-option
          v-for="item in jadeRoleList"
          :key="item.id"
          :label="item.roleName"
          :value="item.id"
      />
    </el-select>
    <el-button type="primary" @click="submit(1)">提交</el-button>
    <el-button type="warning" @click="roleDialogVisible = false">关闭</el-button>
  </el-dialog>


  <el-dialog
      v-model="deptDialogVisible"
      title="修改部门"
      width="500"
      :before-close="handleCloseByDept"
  >
    <el-select v-model="deptUpdatesParm.did" placeholder="Select" style="width: 240px">

      <el-option-group
          v-for="(group,index) in jadeDepartmentList"
          :key="index"
          :label="group.organizationName"
      >
        <el-option
            v-for="(item,index) in group.childrenDeptList"
            :key="index"
            :label="item.organizationName"
            :value="item.id"
        />
      </el-option-group>
    </el-select>
    <el-button type="primary" @click="submit(2)">提交</el-button>
    <el-button type="warning" @click="deptDialogVisible = false">关闭</el-button>
  </el-dialog>
</template>
<script setup>
import {ref, reactive, onMounted} from "vue";
import icon_json from "@/component/icon_json.js";
import axios from "axios";
import request from "@/component/main/axios/axiosInterceptor.js";

import {useRouter, useRoute} from "vue-router";
//默认后端管理员地址
const baseUrlAdmin = 'http://localhost:3200';
import verify from "@/component/verify.vue";

const router = useRouter(); // 新增：引入路由用于跳转
import {ElMessage} from "element-plus";

const tableData = ref([]);

//更新用户 账户
const changeVaild = (uid, valid) => {
  request.put(baseUrlAdmin + '/dept_Admin/updateByValid', {uid: uid, isValid: valid}).then((res) => {
    let data = res.data;
    if (data.rcode == "20001") {
      if (valid == 1) {
        ElMessage.success("账户禁用成功")
      } else {
        ElMessage.success("账户启用成功")
      }
      getAllUserList()
    } else {
      ElMessage.error(data.msg)
    }
  })
}

//更新参数对象
const roleUpdatesParm = {uid: null, rid: null}

//清除弹窗参数方法
const handleClose = () => {
  roleUpdatesParm.uid = null
  roleUpdatesParm.rid = null
  roleDialogVisible.value = false
}
//是否显示修改身份弹窗
const roleDialogVisible = ref(false)

//显示弹窗方法
const showDialog = (uid) => {

  roleUpdatesParm.uid = uid;
  roleDialogVisible.value = true;
}


//更新参数对象
const deptUpdatesParm = {uid: null, did: null}

//清除弹窗参数方法
const handleCloseByDept = () => {
  deptUpdatesParm.uid = null
  deptUpdatesParm.did = null
  deptDialogVisible.value = false
}
//是否显示修改身份弹窗
const deptDialogVisible = ref(false)

//显示弹窗方法
const showDeptDialog = (uid) => {
  deptUpdatesParm.uid = uid;
  deptDialogVisible.value = true;
}
//提交方法 status = 1时 执行身份更新 2 执行部门更新
const submit = (status) => {
  let requetPath = null;
  let body = null;
  if (status == 1) {
    requetPath = baseUrlAdmin + '/dept_Admin/updateByRole';
    body = roleUpdatesParm;
  } else {
    requetPath = baseUrlAdmin + '/dept_Admin/updateByDept';
    body = deptUpdatesParm;
  }
  request.put(requetPath, body).then((res) => {
    let data = res.data;
    if (data.rcode == "20001") {
      if (status == 1) {
        ElMessage.success("权限修改成功")
        roleDialogVisible.value = false;
        getAllUserList()
      } else {
        ElMessage.success("部门更新成功")
        deptDialogVisible.value = false;
        getAllUserList()
      }

    } else {
      ElMessage.error(data.msg)
    }
  })
}

const parmLike = reactive({
      userName: null,
      email: null,
      phone: null,
      departmentIds: [],
      roleIds: [],
      pageNum: 1,
      pageSize: 5
    }
)// //选择的部门id
// const deptValue = ref();
//
// //选择的权限id
// const roleValue = ref();
//部门数组
const depts = ref([{id: "", organizationName: ""}]);
const disabled_Page = ref(false);
const handleSizeChange = (number) => {
  getAllUserList()
}
const handleCurrentChange = (number) => {
  getAllUserList()
}


//后端数据 权限类别
const jadeRoleList = ref([
  {
    "id": null,
    "roleName": null
  }
]);
const pageTotal = ref(40);
//后端数据 部门类别
const jadeDepartmentList = ref([{
  "id": null,
  "pid": null,
  "organizationName": null,
  "childrenDeptList": [
    {
      "id": -1,
      "pid": 0,
      "organizationName": "test",
      "childrenDeptList": null
    }
  ]
}]);
//通过当前部门id 获取部门名
const getDeName = (id) => {
  let name = "";
  jadeDepartmentList.value.forEach((item) => {
    item.childrenDeptList.forEach((item) => {
      if (item.id == id) {
        name = item.organizationName
      }
    })
  })
  return name
}

//通过当前部门id 获取部门名
const getRoName = (id) => {
  let name = "";
  jadeRoleList.value.forEach((item) => {
    if (item.id == id) {
      name = item.roleName
    }
  })
  return name
}
//直接通过参数进行模糊或者精确查询
const selectUserByParms = () => {
  getAllUserList(0)
}

//共同查询函数 status==0时为模糊查询
const getAllUserList = (status) => {
  request.post(baseUrlAdmin + '/dept_Admin/allUser', parmLike).then((res) => {
    let data = res.data;
    if (data.rcode == "20001") {
      if (status == 0) {
        ElMessage.success("查询成功")
      }
      tableData.value = data.data.userList;
      pageTotal.value = data.data.total;
    }
  })
}
//清空查询参数
const clearParms = () => {
  if (!isEmpty()) {
    parmLike.departmentIds = []
    parmLike.roleIds = []
    parmLike.email = null
    parmLike.phone = null
    parmLike.userName = null
  } else {
    ElMessage.warning("无需清空参数")
  }

}
//检查当前参数是否为空
const isEmpty = () => {
  if (parmLike.departmentIds.length == 0 && parmLike.roleIds.length == 0 && parmLike.email == null && parmLike.phone == null && parmLike.userName == null) {
    return true;
  }
  return false;
}

onMounted(async () => {
  await request.get(baseUrlAdmin + '/dept_Admin/allDR', parmLike).then((res) => {
    let data = res.data;
    if (data.rcode == "20001") {
      jadeRoleList.value = data.data.jadeRoleList;
      jadeDepartmentList.value = data.data.jadeDepartmentList;
    }
  })
  getAllUserList()
})
</script>
<style scoped>

</style>