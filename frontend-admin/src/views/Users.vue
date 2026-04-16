<template>
  <div class="page-container">
    <div class="page-header">
      <h2>用户管理</h2>
    </div>
    
    <!-- 搜索表单 -->
    <div class="search-form">
      <el-form :inline="true" :model="searchForm" class="search-form-inline">
        <el-form-item label="角色">
          <el-select v-model="searchForm.role" placeholder="全部角色" clearable style="width: 160px;">
            <el-option label="管理员" :value="0" />
            <el-option label="普通用户" :value="1" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 160px;">
            <el-option label="禁用" :value="0" />
            <el-option label="启用" :value="1" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="关键字">
          <el-input v-model="searchForm.keyword" placeholder="用户名/姓名/手机号" clearable style="width: 200px;" />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <!-- 用户列表 -->
    <div class="table-container">
      <el-table :data="tableData" stripe v-loading="loading" style="width: 100%;">
        <el-table-column label="用户信息" min-width="200">
          <template #default="{ row }">
            <div class="user-info">
              <div class="user-avatar">
                <el-icon><User /></el-icon>
              </div>
              <div class="user-detail">
                <span class="username">{{ row.username }}</span>
                <span class="realname">{{ row.realName || '-' }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" min-width="130">
          <template #default="{ row }">
            <span class="phone-text">{{ row.phone || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="idCard" label="身份证号" min-width="180">
          <template #default="{ row }">
            <span class="id-text">{{ row.idCard || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="driverLicense" label="驾驶证号" min-width="160">
          <template #default="{ row }">
            <span class="id-text">{{ row.driverLicense || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="role" label="角色" min-width="100">
          <template #default="{ row }">
            <el-tag :type="row.role === 0 ? 'danger' : ''" effect="light" size="small">
              {{ row.role === 0 ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" min-width="80">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(row)"
              size="small"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" min-width="170">
          <template #default="{ row }">
            <span class="time-text">{{ formatTime(row.createTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>编辑
            </el-button>
            <el-button
              v-if="row.role !== 0"
              link
              type="danger"
              size="small"
              @click="handleDelete(row)"
            >
              <el-icon><Delete /></el-icon>删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @current-change="fetchData"
        @size-change="fetchData"
        style="margin-top: 16px; justify-content: flex-end;"
      />
    </div>
    
    <!-- 编辑对话框 -->
    <el-dialog v-model="dialogVisible" title="" width="560px" class="beautiful-dialog" :show-close="false" @close="handleDialogClose">
      <template #header>
        <div class="dialog-header">
          <div class="header-icon">
            <el-icon><Edit /></el-icon>
          </div>
          <span class="header-title">编辑用户</span>
          <button class="close-btn" @click="dialogVisible = false">
            <el-icon><Close /></el-icon>
          </button>
        </div>
      </template>
      
      <div class="dialog-body">
        <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" disabled />
          </el-form-item>
          
          <el-form-item label="真实姓名" prop="realName">
            <el-input v-model="form.realName" placeholder="请输入真实姓名" />
          </el-form-item>
          
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="form.phone" placeholder="请输入手机号" />
          </el-form-item>
          
          <el-form-item label="身份证号" prop="idCard">
            <el-input v-model="form.idCard" placeholder="请输入身份证号" />
          </el-form-item>
          
          <el-form-item label="驾驶证号" prop="driverLicense">
            <el-input v-model="form.driverLicense" placeholder="请输入驾驶证号" />
          </el-form-item>
        </el-form>
      </div>
      
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getUserList, updateUser, updateUserStatus, deleteUser } from '@/api/user'
import { ElMessage, ElMessageBox, ElLoading } from 'element-plus'
import { User, Edit, Delete, Close } from '@element-plus/icons-vue'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const formRef = ref(null)

const searchForm = reactive({
  role: null,
  status: null,
  keyword: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const form = reactive({
  id: null,
  username: '',
  realName: '',
  phone: '',
  idCard: '',
  driverLicense: ''
})

const rules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ]
}

const formatTime = (timestamp) => {
  if (!timestamp) return '-'
  const date = new Date(timestamp)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...searchForm
    }
    const data = await getUserList(params)
    tableData.value = data.records
    pagination.total = data.total
  } catch (error) {
    console.error('获取用户列表失败', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.current = 1
  fetchData()
}

const handleReset = () => {
  searchForm.role = null
  searchForm.status = null
  searchForm.keyword = ''
  handleSearch()
}

const handleStatusChange = async (row) => {
  const loadingInstance = ElLoading.service({
    lock: true,
    text: '正在更新状态...',
    background: 'rgba(255, 255, 255, 0.9)'
  })
  const minLoadingTime = new Promise(resolve => setTimeout(resolve, 800))
  
  try {
    await Promise.all([updateUserStatus(row.id, row.status), minLoadingTime])
    loadingInstance.close()
    setTimeout(() => ElMessage.success('状态更新成功'), 100)
  } catch (error) {
    await minLoadingTime
    loadingInstance.close()
    row.status = row.status === 1 ? 0 : 1
    console.error('状态更新失败', error)
  }
}

const handleEdit = (row) => {
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该用户吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const loadingInstance = ElLoading.service({
      lock: true,
      text: '正在删除...',
      background: 'rgba(255, 255, 255, 0.9)'
    })
    const minLoadingTime = new Promise(resolve => setTimeout(resolve, 1000))
    
    try {
      await Promise.all([deleteUser(row.id), minLoadingTime])
      loadingInstance.close()
      setTimeout(() => ElMessage.success('删除成功'), 100)
      fetchData()
    } catch (error) {
      await minLoadingTime
      loadingInstance.close()
      console.error('删除失败', error)
    }
  }).catch(() => {})
}

const handleSubmit = async () => {
  await formRef.value.validate(async (valid) => {
    if (valid) {
      dialogVisible.value = false
      
      const loadingInstance = ElLoading.service({
        lock: true,
        text: '正在更新...',
        background: 'rgba(255, 255, 255, 0.9)'
      })
      const minLoadingTime = new Promise(resolve => setTimeout(resolve, 1000))
      
      try {
        await Promise.all([updateUser(form), minLoadingTime])
        loadingInstance.close()
        setTimeout(() => ElMessage.success('更新成功'), 100)
        fetchData()
      } catch (error) {
        await minLoadingTime
        loadingInstance.close()
        console.error('更新失败', error)
      }
    }
  })
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped lang="scss">
.page-container {
  .table-container {
    .user-info {
      display: flex;
      align-items: center;
      gap: 12px;
      
      .user-avatar {
        width: 40px;
        height: 40px;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        border-radius: 10px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
        font-size: 18px;
      }
      
      .user-detail {
        display: flex;
        flex-direction: column;
        gap: 2px;
        
        .username {
          font-weight: 600;
          color: #1a1a2e;
          font-size: 14px;
        }
        
        .realname {
          font-size: 12px;
          color: #64748b;
        }
      }
    }
    
    .phone-text {
      font-family: 'Monaco', 'Menlo', monospace;
      font-size: 13px;
      color: #1a1a2e;
    }
    
    .id-text {
      font-family: 'Monaco', 'Menlo', monospace;
      font-size: 12px;
      color: #64748b;
    }
    
    .time-text {
      font-size: 13px;
      color: #64748b;
    }
    
    :deep(.el-table) {
      .el-button + .el-button {
        margin-left: 8px;
      }
    }
  }
}
</style>
