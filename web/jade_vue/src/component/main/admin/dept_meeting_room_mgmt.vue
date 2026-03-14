
<template>
  <el-row>
    <el-col span="1">
      <el-text >请输入需要筛选的部门名：</el-text>
      <el-input style="display: inline" type="text" placeholder="在此输入部门名" v-model="parmLike.organizationName" ></el-input>
    </el-col>
    <el-col span="1" :offset="1">
      <el-text >请输入需要筛选的会议室名：</el-text>
      <el-input style="display: inline" type="text" placeholder="在此输入会议室名" v-model="parmLike.roomName" ></el-input>
    </el-col>
    <el-col span="1" :offset="1">
       <el-button type="primary" @click="commit">搜索</el-button>
      <el-button type="warning" @click="clear">清空</el-button>

    </el-col>
  </el-row>


  <el-table
      :data="tableData.croomList"
      style="width: 100%"
      disabled="tableDisabled"
  >
    <el-table-column type="expand" >
      <template #default="props">
        <el-table :data="props.row.jadeCroomList"  style="margin-left: 70px">
          <el-table-column label="会议室名" prop="roomName" />
          <el-table-column label="操作" >
            <template #default="scope">
              <el-button type="warning" @click="deleteVisibleByCroom=true;deleteCid=scope.row.id">删除当前会议室</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </el-table-column>
    <el-table-column label="部门名" prop="dname" />
    <el-table-column label="操作" >
      <template #default="scope">
        <el-button type="primary" @click="addVisibleByCroom = true;croomSampleInfo.deId = scope.row.did">添加会议室</el-button>
        <el-button type="danger" @click="deleteVisibleByDept = true;deleteDid=scope.row.did">清退部门</el-button>
      </template>

    </el-table-column>
  </el-table>

  <span>当前总数:</span><el-text type="primary">{{tableData.count}}</el-text>

  <el-dialog
      v-model="deleteVisibleByDept"
      title="删除部门确认"
      width="500"
  >
    <span><el-text type="danger">是否确定删除，删除后只能由数据库恢复！</el-text> </span>
    <template #footer>
      <div class="dialog-footer">
        <el-button type="primary" @click="deleteVisibleByDept = false">取消</el-button>
        <el-button type="danger" @click="deleteByDept">
          确认删除
        </el-button>
      </div>
    </template>
  </el-dialog>




  <el-dialog
      v-model="deleteVisibleByCroom"
      title="删除会议室确认"
      width="500"
  >
    <span><el-text type="danger">是否确定删除，删除后只能由数据库恢复！</el-text> </span>
    <template #footer>
      <div class="dialog-footer">
        <el-button type="primary" @click="deleteVisibleByCroom = false">取消</el-button>
        <el-button type="danger" @click="deleteByCroom">
          确认删除
        </el-button>
      </div>
    </template>
  </el-dialog>

  <el-dialog
      v-model="addVisibleByCroom"
      title="添加会议室"
      width="500"
      before-close="clearAddCroomParm"
  >
    <el-text>请输入会议室名：</el-text>
    <el-input type="text" v-model="croomSampleInfo.roomName" placeholder="请输入会议室名"></el-input>
    <el-text >请输入会议室备注：</el-text>
    <el-input type="text" v-model="croomSampleInfo.info" placeholder="请输入会议室备注"></el-input>

    <el-footer style="margin-top: 20px">
      <el-button type="primary" @click="commitCroomInfo">
        提交会议室信息
      </el-button>
      <el-button type="default" @click="addVisibleByCroom = false">
        关闭
      </el-button>
    </el-footer>

  </el-dialog>
</template>


<script setup>
import {ref, reactive, onMounted} from "vue";
import icon_json from "@/component/icon_json.js";
import axios from "axios";
import {useRouter, useRoute} from "vue-router";
import {ElMessage} from "element-plus";
import request from "@/component/main/axios/axiosInterceptor.js";

//默认后端管理员地址
const baseUrlAdmin = 'http://localhost:3200';
const router = useRouter(); // 新增：引入路由用于跳转

/**
 * 示例结构
 * @type {Reactive<{croomList: [{did: null, jadeCroomList: [{id: null, roomName: null}], dname: null}], count: number}>}
 */
const tableData = reactive({
  croomList: [{
    "did": null,
    "jadeCroomList": [
      {
        "id": null,
        "roomName": null
      }
    ],
    "dname": null
  }], count: 0
});
//删除确认弹窗 部门
const deleteVisibleByDept = ref(false)

//删除确认弹窗 会议室
const deleteVisibleByCroom = ref(false)
//删除部门id
const deleteDid = ref(0);
//删除会议室id
const deleteCid = ref(0);

//添加会议室 弹窗
const addVisibleByCroom = ref(false)

//提交会议室信息
const commitCroomInfo = ()=>{
  const requetPath = baseUrlAdmin + '/meeting_Admin/addByCroom';
  console.log(croomSampleInfo.value)
  request.post(requetPath,croomSampleInfo.value).then((res)=>{
    let data = res.data;
    if (data.rcode == "20001") {
     addVisibleByCroom.value = false;
      ElMessage.primary("添加成功")
      getList(1)
    } else {
      //失败获取失败提示
      ElMessage.error(data.msg)
    }
    deleteVisibleByCroom.value = false;
  })
}

//清空参数
const clearAddCroomParm = () =>{
  croomSampleInfo.value = {deId:null,roomName:null,info:null}
}

const croomSampleInfo  = ref({deId:null,roomName:null,info:null})
/**
 *
 * @returns {Promise<void>}
 */
const deleteByCroom = async ()=>{
  const requetPath = baseUrlAdmin + '/meeting_Admin/deleteByCroom/'+deleteCid.value
  await request.delete(requetPath).then((res) => {
    let data = res.data;
    if (data.rcode == "20001") {
      getList(1)
      //清空cid
      deleteCid.value = null;
      ElMessage.primary("删除成功")
    } else {
      //失败获取失败提示
      ElMessage.error(data.msg)
    }
    deleteVisibleByCroom.value = false;
  })
}



/**
 *
 * @returns {Promise<void>}
 */
const deleteByDept = async ()=>{
  const requetPath = baseUrlAdmin + '/meeting_Admin/deleteByDept/'+deleteDid.value
  await request.delete(requetPath).then((res) => {
    let data = res.data;
    if (data.rcode == "20001") {
       getList(1)
      //清空did
       deleteDid.value = null;
       ElMessage.primary("清退成功")
    } else {
      //失败获取失败提示
      ElMessage.error(data.msg)
    }
    deleteVisibleByDept.value = false;
  })
}

//条件查询参数
const parmLike = reactive({
  "roomName": null,
  "organizationName": null,
})



//清空参数
const clear = ()=>{
  parmLike.roomName = null;
  parmLike.organizationName = null;
}
//提交查询参数
const commit = ()=>{
  getList(1)
}

//status 为0 初始化查询 手动查询为1
const getList = async (status) =>{
  const requetPath = baseUrlAdmin + '/meeting_Admin/meetingRoomList'
  await request.post(requetPath, parmLike).then((res) => {
    let data = res.data;
    if (data.rcode == "20001") {
      if(status == 0){
        //加载成功 会议室列表
        ElMessage.success("加载成功")
      }

      //因为data是body 再次data才是后端返回
      tableData.croomList = data.data.croomList;
      tableData.count = data.data.count;
      //赋值之后解除禁用
      tableDisabled.value = false;
    } else {
      //失败获取失败提示
      ElMessage.error(data.msg)
    }
  })
}

//默认禁用表格 加载完成后使用表格
const tableDisabled = ref(true)
onMounted( () => {
 getList(0)
})
</script>

<style scoped>

</style>