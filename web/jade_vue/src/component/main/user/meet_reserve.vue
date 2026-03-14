<template>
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
  <!--预约弹窗 负责填写信息-->
  <el-dialog
      v-model="reserveIsShow"
      title="预约信息填写"
      width="700"
      :before-close="handleClose"
  >

    <el-row>
      <el-col span="2">

      </el-col>
      <el-col span="2" :offset="1">
        <el-select
            v-model="times.object.timesList"
            multiple
            clearable
            collapse-tags
            placeholder="Select"
            popper-class="custom-header"
            :max-collapse-tags="1"
            style="width: 240px"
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
          <el-input v-model="times.object.info" style="width: 240px" placeholder="请输入预约备注"/>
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
<script lang="ts" setup>
import {onActivated, onMounted, reactive, ref} from 'vue'
import request from "@/component/main/axios/axiosInterceptor.js";


import {CalendarDateType, CalendarInstance, CheckboxValueType, ElMessage} from 'element-plus'
import axios from "axios";
//存储当前的会议室id
const valueDate = ref("");
//日历当前时间
const currentDate = ref(new Date())
//等待后端数据加载
const dataLoading = ref(false);
//日历对象
const calendar = ref()
const reserveIsShow = ref(false)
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
  let dayTime = date.date;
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
// 1. 定义响应式数组，用于存储子复选框的选中值（核心绑定数据）
const times = reactive({object: {uid: "", cid: "", timesList: [], info: ""}})
//预约的时间段对象列表
var reserveTimeIndexList = ref([]);
//通过选择的时间段 用字段对应索引来找到对应值
const getReserveTimeList = () => {
  let timeArray = [];

  times.object.timesList.forEach((item, index) => {
    timeArray.push(reserveTimeIndexList.value[item].value)
  })
  return timeArray;
}
//传入当前日期时间 和 预约状态
const reserveDialog = (date) => {
  let time = date.date;
  let today = new Date();
  //测试最大预约时间 最小时间的区间
  let endTime = 17;
  let startTime = 8;
  if (reserveStatus(date) == 7) {
    ElMessage.warning("休息日中")
    return;
  } else if (reserveStatus(date) == -1) {
    ElMessage.warning("今天约满了,换一天吧！")
    return;
  }

  // 通过判定结果 来确定是否显示弹出弹窗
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
    //显示弹窗
    reserveIsShow.value = true;
  }
}

// 2. 全选处理函数，接收全选框的选中状态（checkboxValueType：布尔值，true=全选，false=取消全选）
const handleCheckAll = (val: CheckboxValueType) => {
  // 3. 重置「半选状态」（indeterminate：用于表示部分子复选框被选中的中间状态）
  indeterminate.value = false

  // 4. 全选逻辑（当全选框被选中时）
  if (val) {
    // 遍历 testModel 数组，提取每个元素的 `value` 属性，赋值给 timeValues
    // 效果：所有子复选框的 value 都被选中，实现「全选」
    times.timesList = testModel.value.map((_) => _.value)
  } else {
    // 5. 取消全选逻辑（当全选框未被选中时）
    // 效果：清空选中值数组，所有子复选框都取消选中，实现「取消全选」
    times.timesList = []
  }
  ElMessage.success("全天预约")
}

//提交预约信息
const commitReserve = () => {
  let user = JSON.parse(sessionStorage.user);
  let postBody = times.object;
  postBody.timesList = getReserveTimeList();
  //临时的tempList合并时间段
  let tempList = [];
  //外层循环拿到所有时间段
  for (let i = 0; i < postBody.timesList.length; i++) {
    let time1 = postBody.timesList[i];
    //判定时间段
    let flag = true;
    //内层如果连续时间进行时间段追加
    for (let j = 0; j < tempList.length; j++) {
      let time2 = tempList[j];
      //判断所有时间段中是否有相邻时间段
      if(((time1.endTime.getHours()-time2.endTime.getHours())==1)){
        //生成新时间段
        let datevo = {
          startTime: time2.startTime,
          endTime: new Date(time1.endTime.getFullYear(), time1.endTime.getMonth(), time1.endTime.getDate(), time1.endTime.getHours())
        }
       //覆盖旧时间段
        tempList[j] = datevo;
        //设为false表示已经找到增加相邻时间
        flag = false;
        break;
      }
    }
    //没有找到时 进行不用相加时间 就是正常单独时间
    if (flag) {
      tempList.push({startTime: time1.startTime, endTime: time1.endTime})
    }
  }
  //进行新旧复制
  postBody.timesList = tempList;
  postBody.uid = user.uid;
  postBody.cid = valueDate.value;
  console.log(postBody.cid)

  request.put("/reserveFlow/reserveTimeList/saveAppointment",postBody).then((res)=>{
    let data = res.data;
    if (data.rcode == "20001") {
      dataLoading.value = false;
      reserveTimeListByGet(1);
      handleClose();
    }else{
      ElMessage.error(data.msg)
    }
  }).catch((err)=>{
    ElMessage.error(err)
  })
}


//点击空白关闭时预约弹窗的清除操作
//清空对象和所有动态索引内容
const handleClose = () => {
  info.value = "";
  reserveIsShow.value = false;
  reserveTimeIndexList.value = []
  times.object = {uid: "", cid: "", timesList: [], info: ""};
}

const selectDate = (val: CalendarDateType) => {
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
const reserveTimeListByGet=  (status)=>{
  let user = JSON.parse(sessionStorage.user);
  request.get("/reserveFlow/reserveTimeList/" + user.uid).then((res) => {
    let data = res.data;
    //预约时间列表成功返回
    if (data.rcode == "20001") {
      datesByJade.value = data.data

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
      if(status == 0){
        ElMessage.success("加载预约系统成功");

      }else{
        ElMessage.success("预约信息更新成功");

      }
    } else {
        ElMessage.error( data.msg);
    }
  })
}
onMounted(() => {
  reserveTimeListByGet(0)
})

</script>

<style scoped>
.dialog-common-col {
  margin-top: 10px;
}

/* 1. 核心：让 date-cell 完全撑满父容器（无任何空隙） */
.date-cell {
  width: 100% !important; /* 强制横向撑满 */
  height: 100% !important; /* 强制纵向撑满 */
  box-sizing: border-box; /* 内边距/边框不挤压尺寸 */
  margin: 0 !important; /* 清除自身外边距 */
  padding: 0 !important; /* 清除自身内边距 */
  justify-content: center; /* 水平居中 */
  align-items: center; /* 垂直居中 */
  cursor: pointer; /* 鼠标悬浮手型，提升体验 */
}

.active {
  background: aqua;
}

/* 2. 清除 p 标签默认间距（关键：消除内部微小空隙） */
.date-cell p {
  margin: 0 !important; /* 清除 p 标签默认上下外边距 */
  padding: 0 !important; /* 清除 p 标签默认内边距 */
  line-height: 1.5; /* 优化行高，避免文字溢出 */
}

/* 3. 选中样式（保留你的需求，无额外空隙） */
.is-selected {
  color: #1989fa;
  font-weight: bold;
}

/* 4. 穿透清除日历组件默认样式（核心：消除外部空隙） */
/* 清除 td 单元格默认内边距、边框 */
:deep(.el-calendar-table td) {
  padding: 0 !important;
  border: none !important;
  border-spacing: 0 !important;
}

/* 清除表格默认边框间距、合并边框 */
:deep(.el-calendar-table) {
  border-collapse: collapse !important; /* 合并单元格边框，消除间隙 */
  border-spacing: 0 !important; /* 清除表格单元格之间的默认间距 */
}

/* 清除日历内容容器默认内边距（可选，适配部分组件版本） */
:deep(.el-calendar__content) {
  padding: 0 !important;
}

</style>