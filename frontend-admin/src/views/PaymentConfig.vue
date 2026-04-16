<template>
  <div class="payment-config-page">
    <div class="page-header">
      <h2>支付配置</h2>
      <p class="page-desc">配置微信支付和支付宝支付参数，启用后可接收真实支付</p>
    </div>

    <el-row :gutter="24">
      <!-- 微信支付配置 -->
      <el-col :span="12">
        <div class="config-card wechat">
          <div class="card-header">
            <div class="card-icon wechat">
              <svg viewBox="0 0 1228 1024" fill="currentColor" width="28" height="28">
                <path
                  d="M530.8928 703.1296a41.472 41.472 0 0 1-35.7376-19.8144l-2.7136-5.5808L278.272 394.752a18.7392 18.7392 0 0 1-2.048-8.1408 19.968 19.968 0 0 1 20.48-19.3536c4.608 0 8.8576 1.4336 12.288 3.84l234.3936 139.9296a64.4096 64.4096 0 0 0 54.528 5.9392L1116.2624 204.8C1004.9536 80.896 821.76 0 614.4 0 275.0464 0 0 216.576 0 483.6352c0 145.7152 82.7392 276.8896 212.2752 365.5168a38.1952 38.1952 0 0 1 17.2032 31.488 44.4928 44.4928 0 0 1-2.1504 12.3904l-27.6992 97.4848c-1.3312 4.608-3.328 9.3696-3.328 14.1312 0 10.752 9.216 19.3536 20.48 19.3536 4.4032 0 8.0384-1.536 11.776-3.584l134.5536-73.3184c10.1376-5.5296 20.7872-8.96 32.6144-8.96 6.2976 0 12.288 0.9216 18.0736 2.5088 62.72 17.0496 130.4576 26.5728 200.5504 26.5728C953.7024 967.168 1228.8 750.592 1228.8 483.6352c0-80.9472-25.4464-157.1328-70.0416-224.1024l-604.9792 436.992-4.4544 2.4064a42.1376 42.1376 0 0 1-18.432 4.1984z" />
              </svg>
            </div>
            <div class="card-title">
              <h3>微信支付</h3>
              <el-tag :type="wechatConfig.enabled ? 'success' : 'info'" size="small">
                {{ wechatConfig.enabled ? '已启用' : '未启用' }}
              </el-tag>
            </div>
            <el-switch v-model="wechatConfig.enabled" @change="handleWechatToggle" />
          </div>

          <el-form :model="wechatConfig" label-position="top" class="config-form">
            <el-form-item label="商户号 (MchId)">
              <el-input v-model="wechatConfig.mchId" placeholder="请输入微信支付商户号" />
            </el-form-item>
            <el-form-item label="AppID">
              <el-input v-model="wechatConfig.appId" placeholder="请输入微信公众号/小程序AppID" />
            </el-form-item>
            <el-form-item label="API密钥 (ApiKey)">
              <el-input v-model="wechatConfig.apiKey" type="password" show-password placeholder="请输入API密钥" />
            </el-form-item>
            <el-form-item label="API证书序列号">
              <el-input v-model="wechatConfig.serialNo" placeholder="请输入证书序列号" />
            </el-form-item>
            <el-form-item label="私钥文件">
              <el-upload :auto-upload="false" :show-file-list="false"
                @change="(file) => handleFileChange(file, 'wechat', 'privateKey')">
                <el-button type="primary" plain>
                  <el-icon>
                    <Upload />
                  </el-icon>
                  上传私钥文件
                </el-button>
              </el-upload>
              <span class="file-hint" v-if="wechatConfig.privateKeyFile">
                已上传: {{ wechatConfig.privateKeyFile }}
              </span>
            </el-form-item>
            <el-form-item label="回调地址">
              <el-input v-model="wechatConfig.notifyUrl"
                placeholder="https://your-domain.com/api/payment/callback/wechat" />
            </el-form-item>
          </el-form>

          <div class="card-footer">
            <el-button @click="testWechatConnection" :loading="testingWechat">
              <el-icon>
                <Connection />
              </el-icon>
              测试连接
            </el-button>
            <el-button type="primary" @click="saveWechatConfig" :loading="savingWechat">
              <el-icon>
                <Check />
              </el-icon>
              保存配置
            </el-button>
          </div>
        </div>
      </el-col>

      <!-- 支付宝配置 -->
      <el-col :span="12">
        <div class="config-card alipay">
          <div class="card-header">
            <div class="card-icon alipay">
              <svg viewBox="0 0 1024 1024" fill="currentColor" width="28" height="28">
                <path
                  d="M620.544 587.264c54.272-98.304 73.728-192 73.728-192H512V326.144h216.576v-29.696H512V193.024h-98.816v103.424h-197.12v29.696h197.12v69.12H245.76v29.696h339.968c0 5.12 0 5.12-5.12 9.728 0 34.304-24.576 83.456-44.544 123.392-250.88-98.816-325.12-39.424-344.576-29.696-167.424 118.272-9.728 266.24 14.848 261.12 177.152 39.424 290.816-34.304 369.664-128 5.12 5.12 9.728 5.12 14.848 5.12 54.272 29.696 315.392 152.576 315.392 152.576v-147.968c-39.424-0.512-182.272-49.664-285.696-83.968z m-128 44.032c-123.392 157.696-270.848 108.544-295.424 98.304-58.88-14.848-78.848-123.392-5.12-157.696 123.392-39.424 231.424 5.12 310.272 44.544-5.12 10.24-9.728 14.848-9.728 14.848z" />
              </svg>
            </div>
            <div class="card-title">
              <h3>支付宝</h3>
              <el-tag :type="alipayConfig.enabled ? 'success' : 'info'" size="small">
                {{ alipayConfig.enabled ? '已启用' : '未启用' }}
              </el-tag>
            </div>
            <el-switch v-model="alipayConfig.enabled" @change="handleAlipayToggle" />
          </div>

          <el-form :model="alipayConfig" label-position="top" class="config-form">
            <el-form-item label="AppID">
              <el-input v-model="alipayConfig.appId" placeholder="请输入支付宝应用AppID" />
            </el-form-item>
            <el-form-item label="商户私钥">
              <el-input v-model="alipayConfig.privateKey" type="password" show-password placeholder="请输入商户私钥" />
            </el-form-item>
            <el-form-item label="支付宝公钥">
              <el-input v-model="alipayConfig.alipayPublicKey" type="password" show-password placeholder="请输入支付宝公钥" />
            </el-form-item>
            <el-form-item label="签名类型">
              <el-select v-model="alipayConfig.signType" style="width: 100%">
                <el-option label="RSA2 (推荐)" value="RSA2" />
                <el-option label="RSA" value="RSA" />
              </el-select>
            </el-form-item>
            <el-form-item label="网关地址">
              <el-select v-model="alipayConfig.gateway" style="width: 100%">
                <el-option label="正式环境" value="https://openapi.alipay.com/gateway.do" />
                <el-option label="沙箱环境" value="https://openapi-sandbox.dl.alipaydev.com/gateway.do" />
              </el-select>
            </el-form-item>
            <el-form-item label="回调地址">
              <el-input v-model="alipayConfig.notifyUrl"
                placeholder="https://your-domain.com/api/payment/callback/alipay" />
            </el-form-item>
          </el-form>

          <div class="card-footer">
            <el-button @click="testAlipayConnection" :loading="testingAlipay">
              <el-icon>
                <Connection />
              </el-icon>
              测试连接
            </el-button>
            <el-button type="primary" @click="saveAlipayConfig" :loading="savingAlipay">
              <el-icon>
                <Check />
              </el-icon>
              保存配置
            </el-button>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 模拟模式提示 -->
    <div class="mock-mode-card" :class="{ disabled: !canDisableMockMode }">
      <div class="mock-header">
        <el-icon>
          <InfoFilled />
        </el-icon>
        <span>模拟支付模式</span>
        <el-switch v-model="mockMode" @change="handleMockModeChange" />
      </div>
      <p class="mock-desc">
        开启模拟模式后，支付将不会调用真实支付接口，用户可通过"模拟支付成功"按钮完成支付。
        <strong>建议在开发测试阶段开启此模式。</strong>
      </p>
      <p class="mock-warning" v-if="!canDisableMockMode">
        <el-icon>
          <WarningFilled />
        </el-icon>
        关闭模拟模式前，请先配置并启用至少一种支付方式
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { getPaymentConfig, savePaymentConfig, testPaymentConnection } from '@/api/payment'
import { Upload, Connection, Check, InfoFilled, WarningFilled } from '@element-plus/icons-vue'

const mockMode = ref(true)
const testingWechat = ref(false)
const testingAlipay = ref(false)
const savingWechat = ref(false)
const savingAlipay = ref(false)

// 记录测试连接是否通过
const wechatTestPassed = ref(false)
const alipayTestPassed = ref(false)

// 计算是否可以关闭模拟模式
const canDisableMockMode = computed(() => {
  return (wechatConfig.value.enabled && wechatTestPassed.value) ||
    (alipayConfig.value.enabled && alipayTestPassed.value)
})

const wechatConfig = ref({
  enabled: false,
  mchId: '',
  appId: '',
  apiKey: '',
  serialNo: '',
  privateKey: '',
  privateKeyFile: '',
  notifyUrl: ''
})

const alipayConfig = ref({
  enabled: false,
  appId: '',
  privateKey: '',
  alipayPublicKey: '',
  signType: 'RSA2',
  gateway: 'https://openapi-sandbox.dl.alipaydev.com/gateway.do',
  notifyUrl: ''
})

const fetchConfig = async () => {
  try {
    const data = await getPaymentConfig()
    if (data.wechat) wechatConfig.value = { ...wechatConfig.value, ...data.wechat }
    if (data.alipay) alipayConfig.value = { ...alipayConfig.value, ...data.alipay }
    if (data.mockMode !== undefined) mockMode.value = data.mockMode
  } catch (error) {
    console.error('获取支付配置失败', error)
  }
}

const handleWechatToggle = (val) => {
  if (val) {
    if (!wechatConfig.value.mchId || !wechatConfig.value.appId) {
      ElMessage.warning('请先完善微信支付配置')
      wechatConfig.value.enabled = false
      return
    }
    if (!wechatTestPassed.value) {
      ElMessage.warning('请先测试连接通过后再开启')
      wechatConfig.value.enabled = false
      return
    }
  }
}

const handleAlipayToggle = (val) => {
  if (val) {
    if (!alipayConfig.value.appId || !alipayConfig.value.privateKey) {
      ElMessage.warning('请先完善支付宝配置')
      alipayConfig.value.enabled = false
      return
    }
    if (!alipayTestPassed.value) {
      ElMessage.warning('请先测试连接通过后再开启')
      alipayConfig.value.enabled = false
      return
    }
  }
}

const handleFileChange = (file, type, field) => {
  const reader = new FileReader()
  reader.onload = (e) => {
    if (type === 'wechat') {
      wechatConfig.value.privateKeyFile = file.name
      wechatConfig.value.privateKey = e.target.result
      // 配置变更后重置测试状态
      wechatTestPassed.value = false
    }
    ElMessage.success('私钥文件已读取')
  }
  reader.onerror = () => {
    ElMessage.error('文件读取失败')
  }
  reader.readAsText(file.raw)
}

const testWechatConnection = async () => {
  if (!wechatConfig.value.mchId || !wechatConfig.value.appId) {
    ElMessage.warning('请先填写商户号和AppID')
    return
  }
  if (!wechatConfig.value.privateKey && !wechatConfig.value.apiKey) {
    ElMessage.warning('请上传私钥文件或填写API密钥')
    return
  }
  testingWechat.value = true
  wechatTestPassed.value = false
  try {
    await testPaymentConnection({ type: 'wechat', config: wechatConfig.value })
    wechatTestPassed.value = true
    ElMessage.success('微信支付连接测试成功，可以开启')
  } catch (error) {
    wechatTestPassed.value = false
    ElMessage.error('连接测试失败：' + (error.message || '请检查配置'))
  } finally {
    testingWechat.value = false
  }
}

const testAlipayConnection = async () => {
  if (!alipayConfig.value.appId || !alipayConfig.value.privateKey) {
    ElMessage.warning('请先填写AppID和商户私钥')
    return
  }
  testingAlipay.value = true
  alipayTestPassed.value = false
  try {
    await testPaymentConnection({ type: 'alipay', config: alipayConfig.value })
    alipayTestPassed.value = true
    ElMessage.success('支付宝连接测试成功，可以开启')
  } catch (error) {
    alipayTestPassed.value = false
    ElMessage.error('连接测试失败：' + (error.message || '请检查配置'))
  } finally {
    testingAlipay.value = false
  }
}

const saveWechatConfig = async () => {
  savingWechat.value = true
  try {
    await savePaymentConfig({ type: 'wechat', config: wechatConfig.value })
    ElMessage.success('微信支付配置保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    savingWechat.value = false
  }
}

const saveAlipayConfig = async () => {
  savingAlipay.value = true
  try {
    await savePaymentConfig({ type: 'alipay', config: alipayConfig.value })
    ElMessage.success('支付宝配置保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    savingAlipay.value = false
  }
}

// 检查是否有可用的支付方式（必须测试通过且已启用）
const hasValidPaymentMethod = () => {
  return (wechatConfig.value.enabled && wechatTestPassed.value) ||
    (alipayConfig.value.enabled && alipayTestPassed.value)
}

const handleMockModeChange = async (val) => {
  // 关闭模拟模式时，检查是否有配置好的支付方式
  if (!val && !hasValidPaymentMethod()) {
    ElMessage.warning('请先配置并启用至少一种支付方式（微信支付或支付宝）')
    mockMode.value = true
    return
  }

  try {
    await savePaymentConfig({ type: 'mock', mockMode: val })
    ElMessage.success(val ? '已开启模拟模式' : '已关闭模拟模式，将使用真实支付')
  } catch (error) {
    ElMessage.error('设置失败')
    mockMode.value = !val
  }
}

onMounted(() => {
  fetchConfig()
})
</script>


<style scoped lang="scss">
$wechat: #07c160;
$alipay: #1677ff;
$primary: #667eea;

.payment-config-page {
  padding: 24px;

  .page-header {
    margin-bottom: 24px;

    h2 {
      font-size: 24px;
      font-weight: 600;
      color: #1f2937;
      margin-bottom: 8px;
    }

    .page-desc {
      font-size: 14px;
      color: #6b7280;
    }
  }

  .config-card {
    background: #fff;
    border-radius: 16px;
    padding: 24px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);

    .card-header {
      display: flex;
      align-items: center;
      gap: 16px;
      padding-bottom: 20px;
      border-bottom: 1px solid #f0f0f0;
      margin-bottom: 20px;

      .card-icon {
        width: 56px;
        height: 56px;
        border-radius: 14px;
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

      .card-title {
        flex: 1;

        h3 {
          font-size: 18px;
          font-weight: 600;
          color: #1f2937;
          margin-bottom: 4px;
          display: flex;
          align-items: center;
          gap: 8px;
        }
      }
    }

    .config-form {
      :deep(.el-form-item__label) {
        font-weight: 500;
        color: #374151;
      }

      .file-hint {
        display: block;
        margin-top: 8px;
        font-size: 12px;
        color: #10b981;
      }
    }

    .card-footer {
      display: flex;
      justify-content: flex-end;
      gap: 12px;
      padding-top: 20px;
      border-top: 1px solid #f0f0f0;
      margin-top: 20px;
    }
  }

  .mock-mode-card {
    margin-top: 24px;
    background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
    border-radius: 12px;
    padding: 20px 24px;
    transition: all 0.3s ease;

    &.disabled {
      background: linear-gradient(135deg, #f3f4f6 0%, #e5e7eb 100%);

      .mock-header {
        .el-icon {
          color: #9ca3af;
        }

        span {
          color: #6b7280;
        }
      }

      .mock-desc {
        color: #6b7280;

        strong {
          color: #4b5563;
        }
      }
    }

    .mock-header {
      display: flex;
      align-items: center;
      gap: 10px;
      margin-bottom: 12px;

      .el-icon {
        font-size: 20px;
        color: #d97706;
      }

      span {
        flex: 1;
        font-size: 16px;
        font-weight: 600;
        color: #92400e;
      }
    }

    .mock-desc {
      font-size: 14px;
      color: #78350f;
      line-height: 1.6;

      strong {
        color: #92400e;
      }
    }

    .mock-warning {
      display: flex;
      align-items: center;
      gap: 6px;
      margin-top: 12px;
      padding: 10px 14px;
      background: rgba(239, 68, 68, 0.1);
      border-radius: 8px;
      font-size: 13px;
      color: #dc2626;

      .el-icon {
        font-size: 16px;
        color: #dc2626;
      }
    }
  }
}
</style>
