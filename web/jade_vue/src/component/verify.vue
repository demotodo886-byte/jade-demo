<template>
  <div class="puzzle-verify-container" ref="verifyContainer">
    <div class="puzzle-verify-panel">
      <div class="puzzle-bg" ref="puzzleBg">
        <div class="puzzle-gap" ref="puzzleGap" :style="{ left: gapLeft + 'px', top: gapTop + 'px' }"></div>
        <div
            class="puzzle-block"
            ref="puzzleBlock"
            :style="{
            left: blockLeft + 'px',
            top: gapTop + 'px',
            backgroundPosition: -gapLeft + 'px ' + (-gapTop) + 'px'
          }"
            @mousedown="handleMouseDown"
            @touchstart="handleTouchStart"
        ></div>
      </div>

      <div class="puzzle-slider-wrapper">
        <div class="puzzle-slider-track" ref="sliderTrack"></div>
        <div
            class="puzzle-slider-btn"
            ref="sliderBtn"
            :style="{ left: sliderLeft + 'px' }"
            :class="{ 'slider-active': isDragging, 'slider-success': verifySuccess, 'slider-fail': verifyFail }"
            @mousedown="handleMouseDown"
            @touchstart="handleTouchStart"
        >
          <i class="puzzle-icon">➤</i>
        </div>
      </div>

      <div class="puzzle-tip" :class="{ 'tip-success': verifySuccess, 'tip-fail': verifyFail }">
        {{ tipText }}
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'PuzzleVerify',
  data() {
    return {
      gapLeft: 0,
      gapTop: 0,
      blockLeft: 0,
      sliderLeft: 0,
      isDragging: false,
      verifySuccess: false,
      verifyFail: false,
      tipText: '请拖拽滑块完成拼图验证',
      startX: 0,
      maxSliderLeft: 0,
      tolerance: 5,
      blockSize: 40, // 明确拼图块尺寸
      puzzleBgRef: null,
      sliderBtnRef: null,
      sliderTrackRef: null
    };
  },
  mounted() {
    this.$nextTick(() => { // 确保DOM完全渲染后再初始化
      this.initPuzzle();
    });
    // 绑定全局事件
    window.addEventListener('mousemove', this.handleMouseMove);
    window.addEventListener('mouseup', this.handleMouseUp);
    window.addEventListener('touchmove', this.handleTouchMove, { passive: false });
    window.addEventListener('touchend', this.handleTouchEnd);
  },
  beforeDestroy() {
    window.removeEventListener('mousemove', this.handleMouseMove);
    window.removeEventListener('mouseup', this.handleMouseUp);
    window.removeEventListener('touchmove', this.handleTouchMove);
    window.removeEventListener('touchend', this.handleTouchEnd);
  },
  methods: {
    initPuzzle() {
      this.puzzleBgRef = this.$refs.puzzleBg;
      this.sliderBtnRef = this.$refs.sliderBtn;
      this.sliderTrackRef = this.$refs.sliderTrack;

      if (!this.puzzleBgRef || !this.sliderBtnRef || !this.sliderTrackRef) return;

      const bgWidth = this.puzzleBgRef.offsetWidth;
      const bgHeight = this.puzzleBgRef.offsetHeight;
      const sliderTrackWidth = this.sliderTrackRef.offsetWidth;
      const sliderBtnWidth = this.sliderBtnRef.offsetWidth;

      // 计算最大可拖动距离
      this.maxSliderLeft = sliderTrackWidth - sliderBtnWidth;
      // 随机生成缺口位置（避免太靠近边缘）
      this.gapLeft = Math.floor(Math.random() * (bgWidth - this.blockSize * 3)) + this.blockSize * 2;
      this.gapTop = Math.floor(Math.random() * (bgHeight - this.blockSize));
      // 重置状态
      this.resetVerifyState();
    },
    resetVerifyState() {
      this.blockLeft = 0;
      this.sliderLeft = 0;
      this.isDragging = false;
      this.verifySuccess = false;
      this.verifyFail = false;
      this.tipText = '请拖拽滑块完成拼图验证';
    },
    handleMouseDown(e) {
      e.preventDefault(); // 阻止默认行为
      if (this.verifySuccess) return;
      this.isDragging = true;
      this.startX = e.clientX;
    },
    handleTouchStart(e) {
      if (this.verifySuccess) return;
      this.isDragging = true;
      this.startX = e.touches[0].clientX;
    },
    handleMouseMove(e) {
      if (!this.isDragging) return;
      this.updateDragPosition(e.clientX);
    },
    handleTouchMove(e) {
      e.preventDefault(); // 阻止页面滚动
      if (!this.isDragging) return;
      this.updateDragPosition(e.touches[0].clientX);
    },
    // 核心：修复拖拽位置计算逻辑
    updateDragPosition(currentX) {
      const offsetX = currentX - this.startX;
      // 限制范围在 0 ~ maxSliderLeft 之间
      const newLeft = Math.max(0, Math.min(this.maxSliderLeft, offsetX));
      this.sliderLeft = newLeft;
      this.blockLeft = newLeft;
    },
    handleMouseUp() {
      this.finishDrag();
    },
    handleTouchEnd() {
      this.finishDrag();
    },
    finishDrag() {
      if (!this.isDragging) return;
      this.isDragging = false;

      const positionDiff = Math.abs(this.blockLeft - this.gapLeft);
      if (positionDiff <= this.tolerance) {
        this.verifySuccess = true;
        this.verifyFail = false;
        this.tipText = '拼图验证成功！';
        this.blockLeft = this.gapLeft;
        this.sliderLeft = this.gapLeft;
        this.$emit('verifySuccess');
      } else {
        this.verifyFail = true;
        this.verifySuccess = false;
        this.tipText = '验证失败，请重试';
        setTimeout(() => {
          this.resetVerifyState();
        }, 1000);
        this.$emit('verifyFail');
      }
    },
    refreshVerify() {
      this.initPuzzle();
    }
  }
};
</script>

<style scoped>
.puzzle-verify-container {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  width: 100%;
  box-sizing: border-box;
}
.puzzle-verify-panel {
  width: 100%;
  max-width: 400px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.1);
  padding: 20px;
  box-sizing: border-box;
}
.puzzle-bg {
  width: 100%;
  height: 180px;
  background: url('https://picsum.photos/400/180') no-repeat center;
  background-size: cover;
  border-radius: 8px;
  position: relative;
  overflow: hidden;
  margin-bottom: 16px;
}
.puzzle-gap {
  width: 40px;
  height: 40px;
  position: absolute;
  background: rgba(0,0,0,0.5);
  clip-path: polygon(0 0,100% 0,100% 80%,90% 80%,90% 100%,10% 100%,10% 80%,0 80%);
  z-index: 1;
}
.puzzle-block {
  width: 40px;
  height: 40px;
  position: absolute;
  background: url('https://picsum.photos/400/180') no-repeat;
  background-size: 400px 180px;
  border: 2px solid #165dff;
  border-radius: 4px;
  box-shadow: 0 0 10px rgba(22,93,255,0.5);
  z-index: 2;
  cursor: grab;
  user-select: none; /* 关键：防止拖拽选中文本 */
}
.puzzle-block:active {
  cursor: grabbing;
}
.puzzle-slider-wrapper {
  width: 100%;
  height: 40px;
  position: relative;
  margin-bottom: 8px;
}
.puzzle-slider-track {
  width: 100%;
  height: 6px;
  background: #f5f7fa;
  border-radius: 3px;
  position: absolute;
  top: 50%;
  left: 0;
  transform: translateY(-50%);
}
.puzzle-slider-btn {
  width: 40px;
  height: 40px;
  background: #fff;
  border: 2px solid #165dff;
  border-radius: 50%;
  position: absolute;
  top: 0;
  left: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: grab;
  user-select: none; /* 关键：解决拖拽无响应 */
  transition: all 0.2s ease;
  z-index: 3;
  box-shadow: 0 2px 8px rgba(22,93,255,0.3);
}
.puzzle-slider-btn:active {
  cursor: grabbing;
}
.slider-active {
  background: #165dff;
  border-color: #165dff;
}
.slider-active .puzzle-icon {
  color: #fff;
}
.slider-success {
  background: #52c41a;
  border-color: #52c41a;
}
.slider-fail {
  background: #ff4d4f;
  border-color: #ff4d4f;
}
.puzzle-icon {
  font-size: 16px;
  color: #165dff;
  pointer-events: none; /* 防止图标拦截鼠标事件 */
}
.puzzle-tip {
  font-size: 14px;
  color: #8c8c8c;
  text-align: center;
  transition: all 0.3s ease;
}
.tip-success {
  color: #52c41a;
}
.tip-fail {
  color: #ff4d4f;
}
</style>