<template>
  <el-row>
    <el-col span="2">
      <el-text>请输入需要筛选的部门：</el-text>
      <el-select  v-model="parmLike.did" placeholder="Select" style="width: 240px">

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
      <el-text>请输入需要筛选的用户名：</el-text>
      <el-input v-model="parmLike.userName" style="display:  inline" type="text"
                placeholder="在此输入用户名"></el-input>
    </el-col>
    <el-col span="3">
      选择预约起始的时间：
      <el-date-picker
          v-model="pickerDate"
          type="daterange"
          range-separator="To"
          start-placeholder="Start date"
          end-placeholder="End date"

      />
    </el-col>
    <el-col span="1" :offset="1">
      <el-button type="primary" @click="getUserReserveList(2)">查询</el-button>
      <el-button type="warning" @click="clearParms">清空</el-button>
    </el-col>
  </el-row>





  <el-table :data="allUserReserveList" stripe style="width: 100%">
    <el-table-column prop="userName" label="用户名" width="180" />
    <el-table-column prop="organization_name" label="部门名" width="180" />
    <el-table-column prop="startTime" label="开始时间" />
    <el-table-column prop="endTime" label="结束时间" />
    <el-table-column prop="info" label="备注信息" />
    <el-table-column  label="状态">
<!-- status预约状态 过期为0  使用中 为 2 已预约 为 1  approveStatus   0审批中 1审批通过 2审批未通过-->
      <template #default="scope">
        <el-tag type="info" v-if="scope.row.status == 2">使用中:不可审批</el-tag>
        <el-tag type="primary" v-if="scope.row.status == 1 && scope.row.approveStatus == 0">已预约：未审批</el-tag>
        <el-tag type="success" v-if="scope.row.status == 1  && scope.row.approveStatus == 1">已预约：已审批</el-tag>
        <el-tag type="warning" v-if="scope.row.status == 1  && scope.row.approveStatus == 2">已预约：审批未通过</el-tag>
      </template>
    </el-table-column>
    <el-table-column  label="审批操作">
      <template #default="scope">
<!--        根据已审批或者正在使用的状态执行审计操作-->
        <el-button type="info" v-if="scope.row.isEnable == false">使用中:不可审批</el-button>
<!--        已经审批的状态 需要取消审批-->
        <el-button type="warning" v-if="scope.row.isEnable == true && (scope.row.approveStatus == 1 || scope.row.approveStatus == 2)" @click="commitStatus(scope.row.id,0)">取消审批</el-button>
        <!--        已经审批的状态 并且通过状态 或者没进行审批-->
        <el-button type="warning" v-if="scope.row.isEnable == true && (scope.row.approveStatus == 1 || scope.row.approveStatus ==0)" @click="commitStatus(scope.row.id,2)">审批不通过</el-button>
        <!--        已经审批的状态 并且未通过状态 或者没进行审批-->
        <el-button type="primary" v-if="scope.row.isEnable == true && (scope.row.approveStatus == 2 || scope.row.approveStatus ==0)" @click="commitStatus(scope.row.id,1)">审批通过</el-button>
      </template>
    </el-table-column>
  </el-table>
  <el-pagination
      v-model:current-page="parmLike.pageNum"
      :page-size="100"
      :disabled="pageEnable"
      layout="total, prev, pager, next"
      :total="pageCount"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
  />
</template>

<script setup>
import {ref,reactive,onMounted} from "vue";
import axios from "axios";
import {useRouter,useRoute} from "vue-router";
import {ElMessage} from "element-plus";
const base_url = "http://localhost:3200"
import request from "@/component/main/axios/axiosInterceptor.js";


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
//预约记录查询参数 cid保留参数
const parmLike = ref({cid:null,did:null,userName:null,startTime:null,endTime:null,pageNum:1,pageSize:5})

//起始的时间
const pickerDate = ref("");

//清空查询参数
const clearParms = () => {
  if (!isEmpty()) {
    parmLike.value.cid = null;
    parmLike.value.did = null;
    parmLike.value.userName = null;
    parmLike.value.startTime = null;
    parmLike.value.endTime = null;
  } else {
    ElMessage.warning("无需清空参数")
  }

}
//检查当前参数是否为空
const isEmpty = () => {
  if (parmLike.did == 0 && parmLike.userName == null && parmLike.startTime == null && parmLike.endTime == null) {
    return true;
  }
  return false;
}

//预约记录数组
const allUserReserveList = ref([]);
//变更记录审批状态
const commitStatus = (id,statusByReserve) =>{
  axios.request(base_url+"/reserve_Admin/updateByApprove",{timeId:id,approve:statusByReserve},{headers:{"Content-Type":"application/x-www-form-urlencoded"}}).then((res)=>{
    const data =  res.data;
    if (data.rcode == "20001") {
      if(statusByReserve == 0){
        ElMessage.success("取消审批成功")
      }else if(statusByReserve == 1){
        ElMessage.success("审批成功")
      }else if(statusByReserve == 2){
        ElMessage.success("取消成功")
      }
      getUserReserveList(1)
    } else {
      ElMessage.error("初始化失败: "+data.msg)
    }
  })
}

//每页显示数变更时的 查询
const handleSizeChange = (size) => {
  parmLike.pageSize = size;
  getUserReserveList(1);
}
//当前页变更时的查询
const handleCurrentChange = (current) => {
  parmLike.pageNum = current;

  getUserReserveList(1);
}

//只有有数据时 分页生效
const  pageEnable = ref(true);
//预约数据数量
const pageCount = ref(0);
//共通获取列表方法 status = 0初始化 1 正常更新
const getUserReserveList = async (status)=>{
  parmLike.value.startTime = pickerDate.value[0] == undefined ? null : pickerDate.value[0];
  parmLike.value.endTime = pickerDate.value[1] == undefined ? null : pickerDate.value[1];
 await request.post(base_url+"/reserve_Admin/getAllUserReserve",parmLike.value).then((res)=>{
    const data =  res.data;
    if (data.rcode == "20001") {
      //第一次获取
      if(status == 0){
        ElMessage.success("初始化成功")
      }else if(status == 2){
        ElMessage.success("查询成功")
      }
      //赋值后端记录数组
      allUserReserveList.value = data.data;
      if(allUserReserveList.value.length != 0){
        pageEnable.value = false;
        pageCount.value = allUserReserveList.value.length;
      }

    } else {
      ElMessage.error("初始化失败: "+data.msg)
    }
  })
}

onMounted(()=>{
   request.get(base_url + '/dept_Admin/allDR', parmLike).then((res) => {
    let data = res.data;
    if (data.rcode == "20001") {
      jadeDepartmentList.value = data.data.jadeDepartmentList;
    }
  })
  getUserReserveList(0)
})
</script>



<style scoped>

</style>