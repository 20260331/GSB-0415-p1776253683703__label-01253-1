<template>
  <el-dialog 
    v-model="visible" 
    width="420px" 
    class="payment-dialog"
    :show-close="false"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    @close="handleClose"
  >
    <!-- 自定义头部 -->
    <template #header>
      <div class="dialog-header">
        <div class="header-left">
          <div class="header-icon">
            <el-icon><CreditCard /></el-icon>
          </div>
          <span class="header-title">{{ step === 'select' ? '收银台' : step === 'qrcode' ? '扫码支付' : '支付完成' }}</span>
        </div>
        <button class="close-btn" @click="handleClose">
          <el-icon><Close /></el-icon>
        </button>
      </div>
    </template>

    <!-- 步骤1：选择支付方式 -->
    <div v-if="step === 'select'" class="step-select">
      <div class="amount-display">
        <span class="amount-label">支付金额</span>
        <div class="amount-value">
          <span class="currency">¥</span>
          <span class="number">{{ order?.totalAmount || '0.00' }}</span>
        </div>
        <span class="order-no">订单号：{{ order?.orderNo }}</span>
      </div>

      <div class="payment-methods">
        <div class="methods-title">选择支付方式</div>
        <div class="method-item" 
          :class="{ active: paymentMethod === 1 }"
          @click="paymentMethod = 1"
        >
          <div class="method-icon wechat">
            <svg viewBox="0 0 1228 1024" fill="currentColor" width="24" height="24">
              <path d="M530.8928 703.1296a41.472 41.472 0 0 1-35.7376-19.8144l-2.7136-5.5808L278.272 394.752a18.7392 18.7392 0 0 1-2.048-8.1408 19.968 19.968 0 0 1 20.48-19.3536c4.608 0 8.8576 1.4336 12.288 3.84l234.3936 139.9296a64.4096 64.4096 0 0 0 54.528 5.9392L1116.2624 204.8C1004.9536 80.896 821.76 0 614.4 0 275.0464 0 0 216.576 0 483.6352c0 145.7152 82.7392 276.8896 212.2752 365.5168a38.1952 38.1952 0 0 1 17.2032 31.488 44.4928 44.4928 0 0 1-2.1504 12.3904l-27.6992 97.4848c-1.3312 4.608-3.328 9.3696-3.328 14.1312 0 10.752 9.216 19.3536 20.48 19.3536 4.4032 0 8.0384-1.536 11.776-3.584l134.5536-73.3184c10.1376-5.5296 20.7872-8.96 32.6144-8.96 6.2976 0 12.288 0.9216 18.0736 2.5088 62.72 17.0496 130.4576 26.5728 200.5504 26.5728C953.7024 967.168 1228.8 750.592 1228.8 483.6352c0-80.9472-25.4464-157.1328-70.0416-224.1024l-604.9792 436.992-4.4544 2.4064a42.1376 42.1376 0 0 1-18.432 4.1984z"/>
            </svg>
          </div>
          <div class="method-info">
            <span class="method-name">微信支付</span>
            <span class="method-desc">推荐使用</span>
          </div>
          <div class="method-check">
            <el-icon v-if="paymentMethod === 1"><CircleCheckFilled /></el-icon>
            <div v-else class="check-empty"></div>
          </div>
        </div>
        
        <div 
          class="method-item" 
          :class="{ active: paymentMethod === 2 }"
          @click="paymentMethod = 2"
        >
          <div class="method-icon alipay">
            <svg viewBox="0 0 1024 1024" fill="currentColor" width="24" height="24">
              <path d="M620.544 587.264c54.272-98.304 73.728-192 73.728-192H512V326.144h216.576v-29.696H512V193.024h-98.816v103.424h-197.12v29.696h197.12v69.12H245.76v29.696h339.968c0 5.12 0 5.12-5.12 9.728 0 34.304-24.576 83.456-44.544 123.392-250.88-98.816-325.12-39.424-344.576-29.696-167.424 118.272-9.728 266.24 14.848 261.12 177.152 39.424 290.816-34.304 369.664-128 5.12 5.12 9.728 5.12 14.848 5.12 54.272 29.696 315.392 152.576 315.392 152.576v-147.968c-39.424-0.512-182.272-49.664-285.696-83.968z m-128 44.032c-123.392 157.696-270.848 108.544-295.424 98.304-58.88-14.848-78.848-123.392-5.12-157.696 123.392-39.424 231.424 5.12 310.272 44.544-5.12 10.24-9.728 14.848-9.728 14.848z"/>
            </svg>
          </div>
          <div class="method-info">
            <span class="method-name">支付宝</span>
            <span class="method-desc">快捷支付</span>
          </div>
          <div class="method-check">
            <el-icon v-if="paymentMethod === 2"><CircleCheckFilled /></el-icon>
            <div v-else class="check-empty"></div>
          </div>
        </div>
      </div>

      <div class="step-actions">
        <el-button class="btn-cancel" @click="handleClose">取消</el-button>
        <el-button type="primary" class="btn-next" @click="handleCreatePayment" :loading="creating">
          确认支付
        </el-button>
      </div>
    </div>

    <!-- 步骤2：扫码支付 -->
    <div v-else-if="step === 'qrcode'" class="step-qrcode">
      <div class="qrcode-amount">
        <span class="label">支付金额</span>
        <div class="value">
          <span class="currency">¥</span>
          <span class="number">{{ paymentInfo?.amount }}</span>
        </div>
      </div>

      <div class="qrcode-wrapper">
        <div class="qrcode-box" :class="{ expired: isExpired }">
          <div class="real-qrcode">
            <canvas ref="qrcodeCanvas"></canvas>
          </div>
          <div v-if="isExpired" class="expired-mask">
            <el-icon class="expired-icon"><WarningFilled /></el-icon>
            <span>二维码已过期</span>
            <el-button type="primary" size="small" @click="refreshQrCode">点击刷新</el-button>
          </div>
        </div>
        
        <div class="scan-tip">
          <div class="tip-icon" :class="paymentMethod === 1 ? 'wechat' : 'alipay'">
            <el-icon v-if="paymentMethod === 1"><ChatDotRound /></el-icon>
            <el-icon v-else><Wallet /></el-icon>
          </div>
          <span>请使用{{ paymentMethod === 1 ? '微信' : '支付宝' }}扫码支付</span>
        </div>
        
        <div class="countdown-bar" v-if="!isExpired">
          <el-icon><Clock /></el-icon>
          <span>剩余支付时间：</span>
          <span class="time">{{ formatCountdown }}</span>
        </div>
      </div>

      <!-- 模拟支付按钮 -->
      <div class="mock-section" v-if="paymentInfo?.mockMode">
        <div class="mock-divider"><span>测试模式</span></div>
        <el-button type="success" class="mock-btn" @click="handleMockPay" :loading="mockPaying">
          <el-icon><CircleCheck /></el-icon>
          模拟支付成功
        </el-button>
        <p class="mock-hint">点击按钮模拟完成支付</p>
      </div>

      <div class="qrcode-actions">
        <el-button @click="step = 'select'">
          <el-icon><Back /></el-icon>
          返回
        </el-button>
      </div>
    </div>

    <!-- 步骤3：支付成功 -->
    <div v-else-if="step === 'success'" class="step-success">
      <div class="success-animation">
        <div class="success-circle">
          <el-icon><Check /></el-icon>
        </div>
      </div>
      <h3 class="success-title">支付成功</h3>
      <p class="success-amount">¥{{ paymentInfo?.amount }}</p>
      <div class="success-detail">
        <div class="detail-row">
          <span class="label">支付方式</span>
          <span class="value">{{ paymentMethod === 1 ? '微信支付' : '支付宝' }}</span>
        </div>
        <div class="detail-row">
          <span class="label">交易单号</span>
          <span class="value">{{ paymentInfo?.paymentNo }}</span>
        </div>
      </div>
      <el-button type="primary" class="success-btn" @click="handleComplete">完成</el-button>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch, onUnmounted, nextTick } from 'vue'
import { createPayment, queryPaymentStatus, mockPaySuccess } from '@/api/payment'
import { ElMessage } from 'element-plus'
import QRCode from 'qrcode'
import { 
  CreditCard, Close, CircleCheckFilled, ChatDotRound, 
  Wallet, Clock, WarningFilled, CircleCheck, Back, Check
} from '@element-plus/icons-vue'

const props = defineProps({
  modelValue: Boolean,
  order: Object
})

const emit = defineEmits(['update:modelValue', 'success'])

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const step = ref('select')
const paymentMethod = ref(1)
const paymentInfo = ref(null)
const creating = ref(false)
const mockPaying = ref(false)
const countdown = ref(0)
const isExpired = ref(false)
const qrcodeCanvas = ref(null)

let countdownTimer = null
let pollingTimer = null

const formatCountdown = computed(() => {
  const minutes = Math.floor(countdown.value / 60)
  const seconds = countdown.value % 60
  return `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`
})

// 生成真实二维码
const generateQRCode = async () => {
  await nextTick()
  if (!qrcodeCanvas.value || !paymentInfo.value) return
  
  // 生成支付链接内容
  const paymentUrl = paymentInfo.value.qrCodeUrl || 
    `https://pay.example.com/${paymentInfo.value.paymentNo}?amount=${paymentInfo.value.amount}&method=${paymentMethod.value}`
  
  try {
    await QRCode.toCanvas(qrcodeCanvas.value, paymentUrl, {
      width: 180,
      margin: 2,
      color: {
        dark: '#000000',
        light: '#ffffff'
      }
    })
  } catch (error) {
    console.error('生成二维码失败', error)
  }
}

const handleCreatePayment = async () => {
  creating.value = true
  try {
    const result = await createPayment({
      orderId: props.order.id,
      paymentMethod: paymentMethod.value
    })
    paymentInfo.value = result
    step.value = 'qrcode'
    countdown.value = (result.timeoutMinutes || 30) * 60
    startCountdown()
    startPolling()
    // 生成二维码
    generateQRCode()
  } catch (error) {
    console.error('创建支付订单失败', error)
  } finally {
    creating.value = false
  }
}

const startCountdown = () => {
  stopCountdown()
  countdownTimer = setInterval(() => {
    if (countdown.value > 0) {
      countdown.value--
    } else {
      isExpired.value = true
      stopCountdown()
      stopPolling()
    }
  }, 1000)
}

const stopCountdown = () => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
    countdownTimer = null
  }
}

const startPolling = () => {
  stopPolling()
  pollingTimer = setInterval(async () => {
    if (!paymentInfo.value?.paymentNo) return
    try {
      const result = await queryPaymentStatus(paymentInfo.value.paymentNo)
      if (result.status === 1) {
        stopPolling()
        stopCountdown()
        paymentSucceeded.value = true
        step.value = 'success'
        ElMessage.success('支付成功！')
      }
    } catch (error) {
      console.error('查询支付状态失败', error)
    }
  }, 2000)
}

const stopPolling = () => {
  if (pollingTimer) {
    clearInterval(pollingTimer)
    pollingTimer = null
  }
}

const refreshQrCode = async () => {
  isExpired.value = false
  await handleCreatePayment()
}

const handleMockPay = async () => {
  mockPaying.value = true
  try {
    await mockPaySuccess(paymentInfo.value.paymentNo)
    stopPolling()
    stopCountdown()
    paymentSucceeded.value = true
    step.value = 'success'
    ElMessage.success('支付成功！')
  } catch (error) {
    console.error('模拟支付失败', error)
  } finally {
    mockPaying.value = false
  }
}

// 记录是否已支付成功
const paymentSucceeded = ref(false)

const handleClose = () => {
  stopCountdown()
  stopPolling()
  
  // 如果已支付成功，关闭时也要触发刷新
  if (paymentSucceeded.value || step.value === 'success') {
    emit('success')
  }
  
  visible.value = false
  setTimeout(() => {
    step.value = 'select'
    paymentInfo.value = null
    isExpired.value = false
    paymentSucceeded.value = false
  }, 300)
}

const handleComplete = () => {
  handleClose()
}

watch(visible, (val) => {
  if (!val) {
    stopCountdown()
    stopPolling()
  }
})

onUnmounted(() => {
  stopCountdown()
  stopPolling()
})
</script>

<style scoped lang="scss">
$primary: #667eea;
$primary-dark: #5a67d8;
$wechat: #07c160;
$alipay: #1677ff;
$text-dark: #1f2937;
$text-gray: #6b7280;
$text-light: #9ca3af;
$border: #e5e7eb;
$bg-gray: #f9fafb;

.payment-dialog {
  :deep(.el-overlay-dialog) {
    padding: 0 !important;
  }
  
  :deep(.el-dialog) {
    border-radius: 16px;
    overflow: hidden;
    box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
    margin: 15vh auto !important;
    --el-dialog-padding-primary: 0 !important;
  }
  
  :deep(.el-dialog__header) {
    padding: 0 !important;
    margin: 0 !important;
  }
  
  :deep(.el-dialog__body) {
    padding: 0 !important;
  }
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
  
  .header-left {
    display: flex;
    align-items: center;
    gap: 10px;
    color: #fff;
    
    .header-icon {
      width: 32px;
      height: 32px;
      background: rgba(255,255,255,0.2);
      border-radius: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 16px;
    }
    
    .header-title {
      font-size: 16px;
      font-weight: 600;
    }
  }
  
  .close-btn {
    width: 28px;
    height: 28px;
    border: none;
    background: rgba(255,255,255,0.15);
    border-radius: 6px;
    color: #fff;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: background 0.2s;
    
    &:hover {
      background: rgba(255,255,255,0.25);
    }
  }
}

// 步骤1：选择支付方式
.step-select {
  padding: 24px;
  
  .amount-display {
    text-align: center;
    padding: 20px;
    background: $bg-gray;
    border-radius: 12px;
    margin-bottom: 24px;
    
    .amount-label {
      display: block;
      font-size: 13px;
      color: $text-gray;
      margin-bottom: 8px;
    }
    
    .amount-value {
      margin-bottom: 8px;
      
      .currency {
        font-size: 20px;
        color: #ef4444;
        font-weight: 500;
      }
      
      .number {
        font-size: 36px;
        font-weight: 700;
        color: #ef4444;
      }
    }
    
    .order-no {
      font-size: 12px;
      color: $text-light;
    }
  }

  .payment-methods {
    .methods-title {
      font-size: 13px;
      color: $text-gray;
      margin-bottom: 12px;
    }
    
    .method-item {
      display: flex;
      align-items: center;
      gap: 14px;
      padding: 14px 16px;
      border: 2px solid $border;
      border-radius: 12px;
      cursor: pointer;
      transition: all 0.2s;
      margin-bottom: 10px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      &:hover {
        border-color: $primary;
        background: rgba($primary, 0.02);
      }
      
      &.active {
        border-color: $primary;
        background: rgba($primary, 0.04);
      }
      
      .method-icon {
        width: 44px;
        height: 44px;
        border-radius: 10px;
        display: flex;
        align-items: center;
        justify-content: center;
        
        &.wechat {
          background: rgba($wechat, 0.1);
          color: $wechat;
        }
        
        &.alipay {
          background: rgba($alipay, 0.1);
          color: $alipay;
        }
      }
      
      .method-info {
        flex: 1;
        
        .method-name {
          display: block;
          font-size: 15px;
          font-weight: 600;
          color: $text-dark;
          margin-bottom: 2px;
        }
        
        .method-desc {
          font-size: 12px;
          color: $text-light;
        }
      }
      
      .method-check {
        font-size: 22px;
        color: $primary;
        
        .check-empty {
          width: 20px;
          height: 20px;
          border: 2px solid $border;
          border-radius: 50%;
        }
      }
    }
  }
  
  .step-actions {
    display: flex;
    gap: 12px;
    margin-top: 24px;
    
    .btn-cancel {
      flex: 1;
      height: 44px;
      border-radius: 10px;
      font-size: 15px;
    }
    
    .btn-next {
      flex: 2;
      height: 44px;
      border-radius: 10px;
      font-size: 15px;
      font-weight: 600;
      background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
      border: none;
    }
  }
}

// 步骤2：扫码支付
.step-qrcode {
  padding: 24px;
  text-align: center;
  
  .qrcode-amount {
    margin-bottom: 20px;
    
    .label {
      display: block;
      font-size: 13px;
      color: $text-gray;
      margin-bottom: 4px;
    }
    
    .value {
      .currency {
        font-size: 18px;
        color: #ef4444;
      }
      .number {
        font-size: 32px;
        font-weight: 700;
        color: #ef4444;
      }
    }
  }

  .qrcode-wrapper {
    .qrcode-box {
      position: relative;
      display: inline-block;
      padding: 12px;
      background: #fff;
      border: 1px solid $border;
      border-radius: 12px;
      
      &.expired .real-qrcode {
        filter: blur(3px);
        opacity: 0.4;
      }
      
      .real-qrcode {
        width: 180px;
        height: 180px;
        display: flex;
        align-items: center;
        justify-content: center;
        
        canvas {
          border-radius: 4px;
        }
      }
      
      .expired-mask {
        position: absolute;
        inset: 0;
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        gap: 8px;
        background: rgba(255,255,255,0.9);
        border-radius: 12px;
        
        .expired-icon {
          font-size: 32px;
          color: #f59e0b;
        }
        
        span {
          font-size: 13px;
          color: $text-gray;
        }
      }
    }
    
    .scan-tip {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
      margin-top: 16px;
      font-size: 14px;
      color: $text-dark;
      
      .tip-icon {
        width: 24px;
        height: 24px;
        border-radius: 6px;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 14px;
        
        &.wechat { background: rgba($wechat, 0.1); color: $wechat; }
        &.alipay { background: rgba($alipay, 0.1); color: $alipay; }
      }
    }
    
    .countdown-bar {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 4px;
      margin-top: 12px;
      font-size: 13px;
      color: $text-gray;
      
      .time {
        font-weight: 600;
        color: #ef4444;
      }
    }
  }

  .mock-section {
    margin-top: 20px;
    padding-top: 20px;
    
    .mock-divider {
      position: relative;
      text-align: center;
      margin-bottom: 16px;
      
      &::before {
        content: '';
        position: absolute;
        top: 50%;
        left: 0;
        right: 0;
        height: 1px;
        background: $border;
      }
      
      span {
        position: relative;
        padding: 0 12px;
        background: #fff;
        font-size: 12px;
        color: $text-light;
      }
    }
    
    .mock-btn {
      width: 100%;
      height: 44px;
      border-radius: 10px;
      font-size: 15px;
      font-weight: 600;
    }
    
    .mock-hint {
      margin-top: 8px;
      font-size: 12px;
      color: $text-light;
    }
  }
  
  .qrcode-actions {
    margin-top: 20px;
    
    .el-button {
      height: 40px;
      border-radius: 8px;
    }
  }
}

// 步骤3：支付成功
.step-success {
  padding: 32px 24px;
  text-align: center;
  
  .success-animation {
    margin-bottom: 20px;
    
    .success-circle {
      width: 72px;
      height: 72px;
      margin: 0 auto;
      background: linear-gradient(135deg, #10b981 0%, #059669 100%);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      animation: scaleIn 0.3s ease;
      
      .el-icon {
        font-size: 36px;
        color: #fff;
      }
    }
  }
  
  .success-title {
    font-size: 20px;
    font-weight: 600;
    color: $text-dark;
    margin-bottom: 8px;
  }
  
  .success-amount {
    font-size: 28px;
    font-weight: 700;
    color: #10b981;
    margin-bottom: 20px;
  }
  
  .success-detail {
    background: $bg-gray;
    border-radius: 10px;
    padding: 16px;
    margin-bottom: 24px;
    
    .detail-row {
      display: flex;
      justify-content: space-between;
      padding: 6px 0;
      font-size: 13px;
      
      .label { color: $text-gray; }
      .value { color: $text-dark; font-weight: 500; }
    }
  }
  
  .success-btn {
    width: 100%;
    height: 44px;
    border-radius: 10px;
    font-size: 15px;
    font-weight: 600;
    background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
    border: none;
  }
}

@keyframes scaleIn {
  from {
    transform: scale(0);
    opacity: 0;
  }
  to {
    transform: scale(1);
    opacity: 1;
  }
}
</style>
