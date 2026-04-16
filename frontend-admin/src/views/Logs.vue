<template>
  <div class="page-container">
    <div class="page-header">
      <h2>操作日志</h2>
      <el-button type="danger" @click="handleClear" :disabled="tableData.length === 0">
        <el-icon><Delete /></el-icon>
        清空日志
      </el-button>
    </div>
    
    <!-- 搜索表单 -->
    <div class="search-form">
      <el-form :inline="true" :model="searchForm" class="search-form-inline">
        <el-form-item label="模块">
          <el-input v-model="searchForm.module" placeholder="请输入模块名称" clearable style="width: 200px;" />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <!-- 日志列表 -->
    <div class="table-container">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="module" label="模块" width="120" />
        <el-table-column prop="operation" label="操作描述" min-width="200" />
        <el-table-column prop="method" label="方法" width="200" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP地址" width="140" />
        <el-table-column prop="createTime" label="操作时间" width="180" />
        <el-table-column label="参数" width="100">
          <template #default="{ row }">
            <el-button v-if="row.params" link type="primary" size="small" @click="showParams(row)">
              查看
            </el-button>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @current-change="fetchData"
        @size-change="fetchData"
        style="margin-top: 16px; justify-content: flex-end;"
      />
    </div>
    
    <!-- 参数详情对话框 -->
    <el-dialog v-model="paramsVisible" title="" width="600px" class="beautiful-dialog" :show-close="false">
      <template #header>
        <div class="dialog-header">
          <div class="header-icon">
            <el-icon><Document /></el-icon>
          </div>
          <span class="header-title">请求参数</span>
          <button class="close-btn" @click="paramsVisible = false">
            <el-icon><Close /></el-icon>
          </button>
        </div>
      </template>
      <div class="dialog-body">
        <pre class="params-content">{{ currentParams }}</pre>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getLogList, clearLogs } from '@/api/log'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete, Document, Close } from '@element-plus/icons-vue'

const loading = ref(false)
const tableData = ref([])
const paramsVisible = ref(false)
const currentParams = ref('')

const searchForm = reactive({
  module: ''
})

const pagination = reactive({
  current: 1,
  size: 20,
  total: 0
})

const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...searchForm
    }
    const data = await getLogList(params)
    tableData.value = data.records
    pagination.total = data.total
  } catch (error) {
    console.error('获取日志列表失败', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.current = 1
  fetchData()
}

const handleReset = () => {
  searchForm.module = ''
  handleSearch()
}

const showParams = (row) => {
  try {
    currentParams.value = JSON.stringify(JSON.parse(row.params), null, 2)
  } catch {
    currentParams.value = row.params
  }
  paramsVisible.value = true
}

const handleClear = () => {
  ElMessageBox.confirm('确定要清空所有操作日志吗？此操作不可恢复！', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await clearLogs()
      ElMessage.success('日志已清空')
      fetchData()
    } catch (error) {
      console.error('清空失败', error)
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped lang="scss">
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.params-content {
  background: #f5f7fa;
  padding: 16px;
  border-radius: 8px;
  max-height: 400px;
  overflow: auto;
  font-size: 13px;
  line-height: 1.6;
}
</style>
