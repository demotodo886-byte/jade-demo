<template>
  <el-row>
    <el-col span="3">
      请输入会议室名：
      <el-input
          v-model="parmBodyLike.object.roomName"
          style="width: 240px"
          placeholder="Please input"
          clearable
      />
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
    <el-col span="3">
      选择当前预约状态：
      <el-select v-model="parmBodyLike.object.status" placeholder="Select" style="width: 240px" @change="onStateChange">
        <el-option
            v-for="(item,index) in statusSelect"
            :key="index"
            :label="item.label"
            :value="item.status"
        />
      </el-select>
    </el-col>
    <el-col span="2">
      <el-button type="primary" @click="selectByParm">查询</el-button>
      <el-button type="warning" @click="clearParm">清空</el-button>

    </el-col>

  </el-row>
  <el-button type="danger" @click="idsDelete">批量删除</el-button>

  <el-table :data="userDates" @selection-change="getSelectionRows" stripe style="width: 100%">
    <el-table-column type="selection" width="55" />
    <el-table-column prop="roomName" label="会议室名" width="180"/>
    <el-table-column prop="status" label="当前状态" width="180">
      <template #default="scope">
<!--        审批状态 0审批中 1审批通过 2审批未通过-->
<!--        预约状态 过期为0  使用中 为 2 已预约 为 1-->
        <el-tag type="warning" v-if="scope.row.status == 0">
          已过期
        </el-tag>
        <el-tag type="primary" v-else-if="scope.row.status == 1 && scope.row.approveStatus == 0">
          已预约:审批中
        </el-tag>
        <el-tag type="success" v-else-if="scope.row.approveStatus == 1">
          审批通过
        </el-tag>
        <el-tag type="warning" v-else-if="scope.row.approveStatus == 2">
          审批未通过
        </el-tag>
      </template>
    </el-table-column>
    <el-table-column prop="startDateTime" label="开始预约时间"/>
    <el-table-column prop="endDateTime" label="结束预约时间"/>
    <el-table-column prop="endDateTime" label="操作">
      <template #default="scope">
        <el-button v-if="scope.row.status == 1"
                   size="small"
                   type="primary"
                   @click="handleEdit(scope.row)"
        >
          Edit
        </el-button>
        <el-button
            size="small"
            type="danger"
            @click="handleDelete(scope.row)"
        >
          Delete
        </el-button>


      </template>

    </el-table-column>
  </el-table>
  <el-pagination
      v-model:current-page="parmBodyLike.object.pageNum"
      v-model:page-size="parmBodyLike.object.pageSize"
      :page-sizes="[5,10,15]"
      layout="total, sizes, prev, pager, next, jumper"
      :total="timeCount"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
  />
  <!--预约弹窗 负责填写信息-->
  <el-dialog
      v-model="reserveIsShow"
      title="预约信息变更"
      width="700"
      :before-close="handleClose"
  >
    <el-row>
      <el-card
          style="width: 100%; margin-bottom: 10px; display: flex; justify-content: center; align-items: center;">
        <span>请选择您需要预约的会议室：</span>
        <el-select v-model="valueDate" placeholder="Select" style="width: 240px" @change="roomChange">
          <el-option
              v-for="(item,index) in datesByJade"
              :key="index"
              :label="item.roomName"
              :value="item.cid"
          />
        </el-select>
        已预约状态：<span class="active">&nbsp;&nbsp;&nbsp;&nbsp;</span>
        <el-calendar v-if="dataLoading" ref="calendar" v-model="currentDate">
          <template #header="{ date}">
            <span>会议室预约</span>
<!--调试时间 可以去除-->
            <span>{{ date }}</span>
            <el-button-group>
              <el-button size="small" @click="selectDate('prev-year')">
                Previous Year
              </el-button>
              <el-button size="small" @click="selectDate('prev-month')">
                Previous Month
              </el-button>
              <el-button size="small" @click="selectDate('today')">Today</el-button>
              <el-button size="small" @click="selectDate('next-month')">
                Next Month
              </el-button>
              <el-button size="small" @click="selectDate('next-year')">
                Next Year
              </el-button>
            </el-button-group>

          </template>
          <template #date-cell="{ data }">
            <div class="date-cell active" @click="reserveDialog(data)">
              <p :class="data.isSelected ? 'is-selected' : ''">
                {{ data.day.split("-")[1] + "-" + data.day.split("-")[2] }}
                <el-tag type="warning" size="small" v-if="reserveStatus(data) == 7">休息日</el-tag>
                <el-tag type="warning" size="small" v-else-if="reserveStatus(data) == 0">不可预约</el-tag>
                <el-tag type="danger" size="small" v-else-if="reserveStatus(data) == -1">已约满</el-tag>
                <el-tag type="primary" size="small" v-else-if="reserveStatus(data) == 1">可预约</el-tag>
              </p>
            </div>
          </template>
        </el-calendar>
      </el-card>
    </el-row>
    <el-row>
      <el-col span="2">
        <el-text class="mx-1" type="info" size="large"> 预约时间选择：</el-text>
      </el-col>
      <el-col span="2" :offset="1">
        <el-select
            v-if="dataLoading"
            v-model="times.object.time"
            clearable
            collapse-tags
            placeholder="Select"
            popper-class="custom-header"
            :max-collapse-tags="1"
            style="width: 240px"
            :disabled="dialogSelectIsShow"
        >

          <template #header>
            <el-checkbox
                v-model="checkAll"
                :indeterminate="indeterminate"
                @change="handleCheckAll"
            >
              All
            </el-checkbox>
          </template>
          <el-option
              v-for="(item,index) in testModel"
              :key="index"
              :label="item.label"
              :value="item.value"
              :disabled="item.status == false"
          >
            <span style="float: left">{{ item.label }}</span>
            <span
                style="
          float: right;
          color: var(--el-text-color-secondary);
          font-size: 13px;
        "
            >
        <el-tag type="warning" v-if="item.status == false">已被占用预约</el-tag>
        <el-tag type="primary" v-if="item.status == true">正常状态</el-tag>
      </span>
          </el-option>
        </el-select>

      </el-col>

    </el-row>
    <div class="dialog-common-col">
      <el-row>
        <el-col span="2">
          <el-text class="mx-1" type="info" size="large"> 请输入用途：</el-text>

        </el-col>
        <el-col span="1" :offset="1">
          <el-input v-model="times.object.info" :disabled="dialogSelectIsShow"
                    style="width: 240px" placeholder="请输入预约备注"/>
        </el-col>

      </el-row>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button type="primary" @click="commitReserve">
          提交预约
        </el-button>
      </div>
    </template>
  </el-dialog>

</template>
<script  setup>
import {ref, reactive, onMounted, onActivated} from "vue";
import axios from "axios";
import request from "@/component/main/axios/axiosInterceptor.js";

//存储在sessionStorge中的用户信息对象
const sessionUser =  JSON.parse(sessionStorage.user);
//查询的总数
const timeCount = ref(0);





//每页显示数变更时的 查询
const handleSizeChange = (size) => {
  parmBodyLike.object.pageSize = size;
  getTimeListByUser(1);
}
//当前页变更时的查询
const handleCurrentChange = (current) => {
  parmBodyLike.object.pageNum = current;

  getTimeListByUser(1);
}







//用于查询条件的对象
//默认设置当前页为1
//每页显示数为5
const parmBodyLike = reactive({object: {uid:sessionUser.uid,roomName: null,startDateTime:null,endDateTime:null,status:-1,pageNum:1,pageSize:5}});

//用于当前下拉菜单选择
const statusSelect = ref([{status:-1,label: "全部状态"},{status:1,label:"已预约"},{status:0,label:"已过期"},{status:2,label:"使用中"}])

//起始的时间
const pickerDate = ref("");


const selectByParm = ()=>{
    parmBodyLike.object.startDateTime = pickerDate.value[0] == undefined ? null : pickerDate.value[0];
    parmBodyLike.object.endDateTime = pickerDate.value[1] == undefined ? null : pickerDate.value[1];
    getTimeListByUser(2);
}
//清除参数 并重新查询
const clearParm = ()=>{
  parmBodyLike.object =  {uid:sessionUser.uid,roomName: null,startDateTime:null,endDateTime:null,status:-1,pageNum:1,pageSize:5};
  getTimeListByUser(0);
}


//用户预约时间数组
const userDates = ref([]);
//设置插槽显示内容
const testModel = ref([
  {
    "label": "时间段",
    "value": 0,
    "status": true
  }
])
//选择的会议室对象
var dates = ref(
    {
      cid: "0", roomName: "无", times: {
        startDateTime: "",
        endDateTime: ""
      }
    }
);
//从后端取出的完整数据
var datesByJade = ref([{}]);
//用于显示弹窗
const reserveIsShow = ref(false);

// 1. 定义响应式数组，用于存储子复选框的选中值（核心绑定数据）
const times = reactive({object: {id: "", cid: "", time: "", info: ""}})
/**
 * 删除预约记录
 * @param row
 */
const handleDelete = (row) => {
  let body = [parseInt(row.id)]
  commonDelete(body,1);
}
//共同删除 status = 0 批量删除 1为单体删除
const  commonDelete = (array,status) =>{
  request.delete("/reserveFlow/reserveTimeList/", {data: array}).then((res) => {
    let data = res.data;
    //删除成功 更新视图表
    if (data.rcode == "20001") {
      //更新视图
      getTimeListByUser(1);
      if(status == 1){
        ElMessage.success("该预约记录删除成功");

      }else{
        ElMessage.success("批量预约删除成功");

      }
    } else {
      ElMessage.error(data.msg);
    }
  })
}
//存储删除id
var ids = [];
//实时存储id数组
const getSelectionRows=(rows)=>{
    let temp = [];
  rows.forEach((item,index) => {
      temp.push(item.id)
    })
  ids = temp;
}
//批量删除
const  idsDelete = ()=>{
  commonDelete(ids,1);
}
/**
 * 修改预约记录
 * @param status
 * @returns {Promise<void>}
 */
const handleEdit = (row) => {
  dataLoading.value = true;

  reserveIsShow.value = true;
  reId = row.id;
}
const getTimeListByUser = async (status) => {
  let requestBody = null;
  if(status == 0){
    //默认的查询参数
    requestBody = {uid:sessionUser.uid,roomName: "",startDateTime:null,endDateTime:null,status:-1,pageNum:1,pageSize:5};
  }else{
     requestBody = parmBodyLike.object;
  }
  await request.post("/reserveFlow/reserveTimeList/getTimeListByUser/",requestBody).then((res) => {
    let data = res.data;
    //预约时间列表成功返回
    if (data.rcode == "20001") {
      timeCount.value = data.data.count;
      userDates.value = data.data.userTimeReserves;

      if (status == 0) {
        ElMessage.success("预约信息更新成功");
        //这个2为 条件查询
      }else if(status == 2){
        ElMessage.success("预约信息查询成功");
      }
    } else {
      ElMessage.error(data.msg);
      userDates.value = [];
    }
  })
}
onMounted(() => {
  getTimeListByUser(0);
  reserveTimeListByGet(0);
})


//--------------------------------------- 日历相关

const dialogSelectIsShow = ref(true);


import {ElMessage} from 'element-plus'
//存储当前的会议室id
const valueDate = ref("");
//日历当前时间
const currentDate = ref(new Date())
//等待后端数据加载
const dataLoading = ref(false);
//日历对象
const calendar = ref()
//备注信息
const info = ref("")
/**
 * 选择函数 以及选择全部标识
 * @param val
 */
const checkAll = ref(false)
const indeterminate = ref(false)
//如果会议室发生了变化 那么就改变对应会议室的预约情况
//响应式变化追踪 在reserveStatus存在变量
const roomChange = (value) => {
  //如果cid相等 那么存入变量
  datesByJade.value.forEach((item) => {
    if (item.cid == value) {
      dates.value = item;
    }
  })

  ElMessage.success("当前会议室预览已经切换到" + dates.value.roomName)
}

//日历每个日期计算 是否有空闲
const reserveStatus = (date) => {
  let dayTime = null;
  if(date === currentDate.value){
     dayTime = date;
  }else{
    dayTime =  date.date;
  }
  let today = new Date()
  let end = new Date(today.getFullYear(), today.getMonth(), today.getDate(), 17)
  //判断日历时间是否是以前时间
  if (formatDateToYmd(dayTime) < formatDateToYmd(today) || dayTime.getHours() > 17 && formatDateToYmd(dayTime).getTime() == formatDateToYmd(today).getTime()) {
    return 0;
  }
  //判断是否是休息日
  if (formatDateToYmd(dayTime).getDay() == 0 || formatDateToYmd(dayTime).getDay() == 6) {
    return 7;
  }
  let countTimes = 0;
  let temp = dates.value;

  //循环判定是否处于当前时间范围
  for (let k = 0; k < temp.times.length; k++) {
    let time1 = new Date(temp.times[k].startDateTime);
    let time2 = new Date(temp.times[k].endDateTime);
    //如果有脏数据格式化
    let startDateTime = new Date(time1.getFullYear(), time1.getMonth(), time1.getDate(), time1.getHours());
    let endDateTime = new Date(time2.getFullYear(), time2.getMonth(), time2.getDate(), time2.getHours());
    //判断是否是一天
    if (formatDateToYmd(startDateTime).getTime() == formatDateToYmd(dayTime).getTime()) {
      // console.log(formatDateToYmd(startDateTime).getTime() ==  formatDateToYmd(dayTime).getTime())
      // console.log("sta"+formatDateToYmd(startDateTime))
      // console.log("dayTime"+formatDateToYmd(dayTime))
      //加上每一个起始时间
      //开始时间必须比当前小时大于一个小时
      //这个判定是否是今天
      if (formatDateToYmd(today).getTime() == formatDateToYmd(dayTime).getTime()) {

        //约满
        //判定时间是否比当前时间+1大 因为要提前1小时 在当前时间往后计算
        if (startDateTime.getHours() > (today.getHours() + 1)) {
          countTimes += (endDateTime.getTime() - startDateTime.getTime());
        }
        //如果时间是同一天的场合进行时间的累加计算
        console.log((end.getTime() - (today.getTime() + 3600000)) / 1000 / 60 / 60)
        if (countTimes >= (end.getTime() - (today.getTime() + 3600000))) {
          return -1;
        }
      } else {
        //约满
        countTimes += (endDateTime.getTime() - startDateTime.getTime());
        //第一条件 9小时占满 第二条件是剩余时间小于1小时
        if (countTimes >= 32400000 || 32400000 - countTimes < 3600000) {
          return -1;
        }
      }
    }
  }
  //有空闲时间
  return 1;
}

//选择的会议室对象
var dates = ref(
    {
      cid: "0", roomName: "无", times: {
        startDateTime: "",
        endDateTime: ""
      }
    }
);
//从后端取出的完整数据
var datesByJade = ref([{}]);

//检查时间段是否被预约 startTime endTime 其中带Date是数据数据
const checkTime = (startTime, endTime) => {
  let temp = dates.value;
  //循环判定是否处于当前时间范围
  for (let k = 0; k < temp.times.length; k++) {
    let time1 = new Date(temp.times[k].startDateTime);
    let time2 = new Date(temp.times[k].endDateTime);
    //如果有脏数据格式化
    let startDateTime = new Date(time1.getFullYear(), time1.getMonth(), time1.getDate(), time1.getHours());
    let endDateTime = new Date(time2.getFullYear(), time2.getMonth(), time2.getDate(), time2.getHours());
    //判断是否是一天
    if (formatDateToYmd(startDateTime).getTime() == formatDateToYmd(startTime).getTime()) {
      //判断是否是被预约过得时间段 用时间段范围验证
      if (startTime.getTime() >= startDateTime.getTime() && endTime.getTime() <= endDateTime.getTime()) {

        return false;
      }
    }
  }
  return true;
}

//传入当前日期时间 和 预约状态
const reserveDialog = (date) => {
  let time = null;
  if(date === currentDate.value) {
   // 当前时间对象
       time = date;
  }
  else{
    //日历时间对象
      time = date.date;
    ElMessage.primary("当前选择日期为:" + date.day);

  }
  let today = new Date();
  //测试最大预约时间 最小时间的区间
  let endTime = 17;
  let startTime = 8;
  if (reserveStatus(date) == 7) {
    dialogSelectIsShow.value = true;
    ElMessage.warning("休息日中")
    return;
  } else if (reserveStatus(date) == -1) {
    dialogSelectIsShow.value = true;
    ElMessage.warning("今天约满了,换一天吧！")
    return;
  }
// 日期验证函数
  if (isValiDate(time)) {
    //检查是不是点击的这天 如果不是今天 起始时间设为8 小于就不是今天而是明天
    //大于是上面判断的 = 是今天 走下面判断
    if (formatDateToYmd(today).getTime() < formatDateToYmd(time).getTime()) {
      startTime = 8;
    } else if (time.getHours() > endTime) {
      //最大预约时间固定 startTime不能低于 8点
      // //其他小于8时的 按8时开始预约循环时间段
      //如果不是今天 那就按8时开始预约
      ElMessage.error("今日预约时间不足")
      dialogSelectIsShow.value = true;
      return
    } else if (time.getHours() > 8) {
      //其他超过8小时 直接+1往后延时一小时预约 生成时间段
      startTime = time.getHours() + 1;
    }

    //生成时间数组
    let tempArray = [];
    //循环次数 也是数组坐标
    let count = 0;
    for (let i = startTime; i < endTime; i++) {
      let str = i + ":" + "00" + "——" + (i + 1) + ":" + "00";
      //获取的临时时间 作为当前时间映射
      let start_date_temp = new Date(time.getFullYear(), time.getMonth(), time.getDate(), i, 0, 0);
      let end_date_temp = new Date(time.getFullYear(), time.getMonth(), time.getDate(), i + 1, 0, 0);
      //判断时间是否被占用
      let status = true;

      if (!checkTime(start_date_temp, end_date_temp)) {
        status = false;
      }
      tempArray.push({
        "label": str,
        "value": count,
        "status": status
      });
      //索引和时间段对象绑定
      reserveTimeIndexList.value.push({
        index: count,
        value: {
          startTime: start_date_temp,
          endTime: end_date_temp
        }
      });
      count++;
    }
    //绑定选项数据模型
    testModel.value = tempArray;
    dialogSelectIsShow.value = false;

  }

}

//通过选择的时间段 用字段对应索引来找到对应值
const getReserveTimeList = (index) => {
  //如果没选择 默认给当前值
  if(reserveTimeIndexList.value.length == 0){
    reserveDialog(currentDate.value);
  }
  return reserveTimeIndexList.value[index].value;
}
//id 当前记录的id; 默认-1 当打开修改时 会变为对应记录的id
var reId = -1;
//提交预约信息
const commitReserve = () => {
  let postBody = times.object;
  postBody.cid = valueDate.value;
  console.log(postBody)
  postBody.time = getReserveTimeList(postBody.time);
  postBody.id = reId;
  console.log(postBody);
  request.put("/reserveFlow/reserveTimeList/updateByUserReserve", postBody).then((res) => {
    let data = res.data;
    if (data.rcode == "20001") {
      getTimeListByUser(0);

      handleClose();
    } else {
      ElMessage.error(data.msg)
    }
  }).catch((err) => {
    ElMessage.error(err)
  })


}
//预约的时间段对象列表
var reserveTimeIndexList = ref([]);

//点击空白关闭时预约弹窗的清除操作
//清空对象和所有动态索引内容
const handleClose = () => {
  info.value = "";
  reserveIsShow.value = false;
  reserveTimeIndexList.value = []
  times.object = {uid: "", cid: "", time: "", info: ""};
  reserveTimeListByGet(2);
  dataLoading.value = false;
  reId = -1;
}

const selectDate = (val) => {
  if (!calendar.value) return
  calendar.value.selectDate(val)
  if (!isValiDate(null)) {
    currentDate.value = new Date();
  }
}

/**
 * 格式化日期：保留年月日，清除时分秒毫秒（返回当日凌晨 00:00:00 的 Date 实例）
 * 无论时分秒差多少，格式化后都统一为凌晨 0 点，消除差值干扰
 */
const formatDateToYmd = (date) => {
  if (!(date instanceof Date) || isNaN(date.getTime())) {
    ElMessage.warning("无效的日期格式，请重新选择");
    return null;
  }
  // 只保留年月日，时分秒毫秒强制设为 0
  return new Date(date.getFullYear(), date.getMonth(), date.getDate());
};


/**
 * 日期判定函数
 */
const isValiDate = (date) => {
  let new_date = formatDateToYmd(new Date());
  let tempDate = null;
  /**
   * 视图参数是不用传时间的
   * 实时点击需要预约的日历col 需要传时间
   */
  if (date != null) {
    tempDate = formatDateToYmd(date);
  } else {
    tempDate = formatDateToYmd(currentDate.value);
  }

  if (tempDate.getTime() < new_date.getTime() && tempDate.getTime() != new_date.getTime()) {
    ElMessage.error("不能查看和预约晚于今天的会议室")
    return false;
  }
  return true;
}
//status为初始化 和后期进行更新的行为判断 0为初始化 1为后期更新不用提示
const reserveTimeListByGet = (status) => {
  request.get("/reserveFlow/reserveTimeList/" + sessionUser.uid).then((res) => {
    let data = res.data;
    //预约时间列表成功返回
    if (data.rcode == "20001") {

      datesByJade.value = data.data;

      //如果第一个存在那就把默认选择第一个会议室
      if (datesByJade.value.length != 0 && datesByJade.value[0].roomName != "" && datesByJade.value[0].roomName != null) {
        valueDate.value = datesByJade.value[0].cid;
        //把第一个元素存入数组
        dates.value = datesByJade.value[0];
        dataLoading.value = true

      } else {
        //全部
        dates.value = datesByJade.value
      }
      if (status == 0) {
        ElMessage.success("加载预约系统成功");

      } else if(status == 1){
        ElMessage.success("预约信息已修改");
      }
    } else {
      ElMessage.error(data.msg);
    }
  })
}
</script>

<style scoped>


</style>