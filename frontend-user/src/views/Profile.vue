<template>
  <div class="page-container">
    <div class="container">
      <h2 class="page-title">个人中心</h2>
      
      <el-tabs v-model="activeTab" class="profile-tabs">
        <!-- 基本信息 -->
        <el-tab-pane label="基本信息" name="info">
          <el-card class="profile-card">
            <el-form ref="infoFormRef" :model="infoForm" :rules="infoRules" label-width="120px">
              <el-form-item label="用户名">
                <el-input v-model="infoForm.username" disabled />
              </el-form-item>
              
              <el-form-item label="真实姓名" prop="realName">
                <el-input v-model="infoForm.realName" placeholder="请输入真实姓名" />
              </el-form-item>
              
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="infoForm.phone" placeholder="请输入手机号" />
              </el-form-item>
              
              <el-form-item label="身份证号" prop="idCard">
                <el-input v-model="infoForm.idCard" placeholder="请输入身份证号" />
              </el-form-item>
              
              <el-form-item label="驾驶证号" prop="driverLicense">
                <el-input v-model="infoForm.driverLicense" placeholder="请输入驾驶证号" />
              </el-form-item>
              
              <el-form-item>
                <el-button type="primary" @click="handleInfoSubmit" :loading="infoLoading">保存修改</el-button>
              </el-form-item>
            </el-form>
          </el-card>
        </el-tab-pane>
        
        <!-- 修改密码 -->
        <el-tab-pane label="修改密码" name="password">
          <el-card class="profile-card">
            <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="120px">
              <el-form-item label="原密码" prop="oldPassword">
                <el-input v-model="pwdForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
              </el-form-item>
              
              <el-form-item label="新密码" prop="newPassword">
                <el-input v-model="pwdForm.newPassword" type="password" placeholder="请输入新密码（至少6位）" show-password />
              </el-form-item>
              
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input v-model="pwdForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
              </el-form-item>
              
              <el-form-item>
                <el-button type="primary" @click="handlePwdSubmit" :loading="pwdLoading">修改密码</el-button>
              </el-form-item>
            </el-form>
          </el-card>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getUserInfo } from '@/api/auth'
import { updateUser, changePassword } from '@/api/user'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const activeTab = ref('info')
const infoFormRef = ref(null)
const pwdFormRef = ref(null)
const infoLoading = ref(false)
const pwdLoading = ref(false)

const infoForm = reactive({
  id: null,
  username: '',
  realName: '',
  phone: '',
  idCard: '',
  driverLicense: ''
})

const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const infoRules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ]
}

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const fetchData = async () => {
  try {
    const data = await getUserInfo()
    Object.assign(infoForm, data)
  } catch (error) {
    console.error('获取用户信息失败', error)
  }
}

const handleInfoSubmit = async () => {
  await infoFormRef.value.validate(async (valid) => {
    if (valid) {
      infoLoading.value = true
      try {
        await updateUser(infoForm)
        ElMessage.success('保存成功')
        userStore.fetchUserInfo()
      } catch (error) {
        console.error('保存失败', error)
      } finally {
        infoLoading.value = false
      }
    }
  })
}

const handlePwdSubmit = async () => {
  await pwdFormRef.value.validate(async (valid) => {
    if (valid) {
      pwdLoading.value = true
      try {
        await changePassword({
          oldPassword: pwdForm.oldPassword,
          newPassword: pwdForm.newPassword
        })
        ElMessage.success('密码修改成功，请重新登录')
        // 清空表单
        pwdForm.oldPassword = ''
        pwdForm.newPassword = ''
        pwdForm.confirmPassword = ''
        // 退出登录
        setTimeout(() => {
          userStore.logout()
        }, 1500)
      } catch (error) {
        console.error('修改密码失败', error)
      } finally {
        pwdLoading.value = false
      }
    }
  })
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped lang="scss">
.page-container {
  padding: 48px 0;
  min-height: calc(100vh - 200px);
  
  .container {
    max-width: 800px;
    margin: 0 auto;
    padding: 0 24px;
  }
  
  .page-title {
    font-size: 32px;
    margin-bottom: 32px;
    text-align: center;
  }
  
  .profile-tabs {
    :deep(.el-tabs__header) {
      margin-bottom: 24px;
    }
  }
  
  .profile-card {
    padding: 24px;
  }
}
</style>
