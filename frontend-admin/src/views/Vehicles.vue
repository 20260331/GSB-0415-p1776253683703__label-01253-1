<template>
  <div class="page-container">
    <div class="page-header">
      <h2>车辆管理</h2>
      <el-button type="primary" @click="handleAdd">
        <el-icon>
          <Plus />
        </el-icon>
        添加车辆
      </el-button>
    </div>

    <!-- 搜索表单 -->
    <div class="search-form">
      <el-form :inline="true" :model="searchForm" class="search-form-inline">
        <el-form-item label="分类">
          <el-select v-model="searchForm.categoryId" placeholder="全部分类" clearable style="width: 160px;">
            <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>

        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 160px;">
            <el-option label="维护中" :value="0" />
            <el-option label="可租赁" :value="1" />
            <el-option label="已租出" :value="2" />
          </el-select>
        </el-form-item>

        <el-form-item label="关键字">
          <el-input v-model="searchForm.keyword" placeholder="车牌号/品牌/型号" clearable style="width: 200px;" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 车辆列表 -->
    <div class="table-container">
      <el-table :data="tableData" stripe v-loading="loading" style="width: 100%;">
        <el-table-column label="车辆图片" width="100">
          <template #default="{ row }">
            <div class="table-image-cell" @click="handlePreviewImage(row.imageUrl)">
              <img v-if="row.imageUrl" :src="row.imageUrl" :alt="row.brand" />
              <div v-else class="image-placeholder">
                <el-icon>
                  <Picture />
                </el-icon>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="plateNumber" label="车牌号" min-width="110" />
        <el-table-column prop="brand" label="品牌" min-width="80" />
        <el-table-column prop="model" label="型号" min-width="100" />
        <el-table-column prop="categoryName" label="分类" min-width="80">
          <template #default="{ row }">
            <el-tag size="small" type="info">{{ row.categoryName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="dailyRent" label="日租金" min-width="100">
          <template #default="{ row }">
            <span class="price-text">¥{{ row.dailyRent }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="color" label="颜色" min-width="80" />
        <el-table-column prop="seats" label="座位数" min-width="70" align="center" />
        <el-table-column prop="status" label="状态" min-width="90">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" effect="light">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEdit(row)">
              <el-icon>
                <Edit />
              </el-icon>编辑
            </el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">
              <el-icon>
                <Delete />
              </el-icon>删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination v-model:current-page="pagination.current" v-model:page-size="pagination.size"
        :total="pagination.total" :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next, jumper"
        @current-change="fetchData" @size-change="fetchData" style="margin-top: 16px; justify-content: flex-end;" />
    </div>

    <!-- 添加/编辑对话框 -->
    <el-dialog v-model="dialogVisible" title="" width="680px" class="beautiful-dialog vehicle-form-dialog"
      :show-close="false" @close="handleDialogClose">
      <template #header>
        <div class="dialog-header">
          <div class="header-icon">
            <el-icon>
              <Van />
            </el-icon>
          </div>
          <span class="header-title">{{ dialogTitle }}</span>
          <button class="close-btn" @click="dialogVisible = false">
            <el-icon>
              <Close />
            </el-icon>
          </button>
        </div>
      </template>

      <div class="dialog-body vehicle-form-body">
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
          <!-- 基本信息区块 -->
          <div class="form-section">
            <div class="section-title">
              <el-icon>
                <Document />
              </el-icon>
              <span>基本信息</span>
            </div>
            <div class="section-content">
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="车牌号" prop="plateNumber">
                    <el-input v-model="form.plateNumber" placeholder="如：京A88888">
                      <template #prefix>
                        <el-icon>
                          <Ticket />
                        </el-icon>
                      </template>
                    </el-input>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="分类" prop="categoryId">
                    <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%;">
                      <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
                    </el-select>
                  </el-form-item>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="品牌" prop="brand">
                    <el-input v-model="form.brand" placeholder="如：宝马、奔驰" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="型号" prop="model">
                    <el-input v-model="form.model" placeholder="如：X5、E级" />
                  </el-form-item>
                </el-col>
              </el-row>
            </div>
          </div>

          <!-- 车辆配置区块 -->
          <div class="form-section">
            <div class="section-title">
              <el-icon>
                <Setting />
              </el-icon>
              <span>车辆配置</span>
            </div>
            <div class="section-content">
              <el-row :gutter="20">
                <el-col :span="8">
                  <el-form-item label="日租金 (元)" prop="dailyRent">
                    <el-input-number v-model="form.dailyRent" :min="0" :precision="2" :controls="false"
                      style="width: 100%;" placeholder="0.00" />
                  </el-form-item>
                </el-col>
                <el-col :span="8">
                  <el-form-item label="座位数" prop="seats">
                    <el-select v-model="form.seats" style="width: 100%;">
                      <el-option :value="2" label="2座" />
                      <el-option :value="4" label="4座" />
                      <el-option :value="5" label="5座" />
                      <el-option :value="6" label="6座" />
                      <el-option :value="7" label="7座" />
                      <el-option :value="9" label="9座" />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="8">
                  <el-form-item label="颜色" prop="color">
                    <el-input v-model="form.color" placeholder="如：白色" />
                  </el-form-item>
                </el-col>
              </el-row>

              <el-form-item label="车辆状态" prop="status">
                <div class="status-cards">
                  <div class="status-card" :class="{ active: form.status === 0 }" @click="form.status = 0">
                    <el-icon>
                      <Warning />
                    </el-icon>
                    <span>维护中</span>
                  </div>
                  <div class="status-card success" :class="{ active: form.status === 1 }" @click="form.status = 1">
                    <el-icon>
                      <CircleCheck />
                    </el-icon>
                    <span>可租赁</span>
                  </div>
                </div>
              </el-form-item>
            </div>
          </div>

          <!-- 图片上传区块 -->
          <div class="form-section">
            <div class="section-title">
              <el-icon>
                <Picture />
              </el-icon>
              <span>车辆图片</span>
              <span class="required-mark">*</span>
            </div>
            <div class="section-content">
              <el-form-item prop="imageUrl" class="image-form-item">
                <div class="image-upload-container">
                  <!-- 已有图片预览 -->
                  <div class="image-preview-card" v-if="form.imageUrl">
                    <img :src="form.imageUrl" alt="车辆图片" />
                    <div class="image-overlay">
                      <el-button type="danger" circle size="small" @click="form.imageUrl = ''">
                        <el-icon>
                          <Delete />
                        </el-icon>
                      </el-button>
                    </div>
                  </div>

                  <!-- 上传区域 -->
                  <div class="upload-container" v-else>
                    <el-upload class="image-uploader" :show-file-list="false" :before-upload="handleBeforeUpload"
                      :http-request="handleUpload" accept="image/*" drag>
                      <div class="upload-dragger">
                        <el-icon v-if="!isUploading" class="upload-icon">
                          <Upload />
                        </el-icon>
                        <el-icon v-else class="upload-icon spinning">
                          <Loading />
                        </el-icon>
                        <div class="upload-text">
                          <span class="main-text">{{ isUploading ? '上传中...' : '拖拽图片到此处或点击上传' }}</span>
                          <span class="sub-text">支持 JPG、PNG、GIF 格式，不超过 5MB</span>
                        </div>
                      </div>
                    </el-upload>
                  </div>
                </div>
              </el-form-item>
            </div>
          </div>

          <!-- 描述区块 -->
          <div class="form-section">
            <div class="section-title">
              <el-icon>
                <EditPen />
              </el-icon>
              <span>车辆描述</span>
            </div>
            <div class="section-content">
              <el-form-item prop="description">
                <el-input v-model="form.description" type="textarea" :rows="3"
                  placeholder="请输入车辆描述，如：动力强劲，内饰豪华，适合商务出行..." maxlength="500" show-word-limit />
              </el-form-item>
            </div>
          </div>
        </el-form>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false" size="large">取消</el-button>
          <el-button type="primary" @click="handleSubmit" size="large">
            <el-icon>
              <Check />
            </el-icon>
            {{ form.id ? '保存修改' : '添加车辆' }}
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 图片预览对话框 -->
    <el-dialog v-model="previewVisible" title="" width="600px" class="beautiful-dialog preview-dialog"
      :show-close="false">
      <template #header>
        <div class="dialog-header">
          <div class="header-icon">
            <el-icon>
              <Picture />
            </el-icon>
          </div>
          <span class="header-title">图片预览</span>
          <button class="close-btn" @click="previewVisible = false">
            <el-icon>
              <Close />
            </el-icon>
          </button>
        </div>
      </template>
      <div class="preview-image-wrapper">
        <img :src="previewImageUrl" alt="预览图片" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getVehicleList, getCategoryList, addVehicle, updateVehicle, deleteVehicle, uploadImage } from '@/api/vehicle'
import { ElMessage, ElMessageBox, ElLoading } from 'element-plus'
import { Plus, Edit, Delete, Picture, Upload, Loading, Close, Van, Document, Setting, Warning, CircleCheck, EditPen, Check, Ticket } from '@element-plus/icons-vue'

const loading = ref(false)
const tableData = ref([])
const categories = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('添加车辆')
const formRef = ref(null)
const previewVisible = ref(false)
const previewImageUrl = ref('')
const isUploading = ref(false)

// 图片预览
const handlePreviewImage = (url) => {
  previewImageUrl.value = url
  previewVisible.value = true
}
const searchForm = reactive({
  categoryId: null,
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
  plateNumber: '',
  brand: '',
  model: '',
  categoryId: null,
  dailyRent: 0,
  color: '',
  seats: 5,
  imageUrl: '',
  status: 1,
  description: ''
})

// 车牌号校验规则
const validatePlateNumber = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请输入车牌号'))
    return
  }
  // 中国车牌号正则：省份简称 + 字母 + 5位字母数字（支持新能源6位）
  // 普通车牌：京A12345 或 京A1234X
  // 新能源车牌：京AD12345 或 京AF12345
  const plateRegex = /^[京津沪渝冀豫云辽黑湘皖鲁新苏浙赣鄂桂甘晋蒙陕吉闽贵粤青藏川宁琼使领][A-HJ-NP-Z][A-HJ-NP-Z0-9]{4,5}[A-HJ-NP-Z0-9挂学警港澳]$/
  if (!plateRegex.test(value)) {
    callback(new Error('请输入正确的车牌号，如：京A12345'))
    return
  }
  callback()
}

const rules = {
  plateNumber: [
    { required: true, message: '请输入车牌号', trigger: 'blur' },
    { validator: validatePlateNumber, trigger: 'blur' }
  ],
  brand: [{ required: true, message: '请输入品牌', trigger: 'blur' }],
  model: [{ required: true, message: '请输入型号', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  dailyRent: [
    { required: true, message: '请输入日租金', trigger: 'blur' },
    { type: 'number', min: 1, message: '日租金必须大于0', trigger: 'blur' }
  ],
  imageUrl: [{ required: true, message: '请上传车辆图片', trigger: 'change' }]
}

const getStatusType = (status) => {
  const map = { 0: 'warning', 1: 'success', 2: 'info' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { 0: '维护中', 1: '可租赁', 2: '已租出' }
  return map[status] || '未知'
}

const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...searchForm
    }
    const data = await getVehicleList(params)
    tableData.value = data.records
    pagination.total = data.total
  } catch (error) {
    // 错误已在request拦截器中统一处理
    console.error('获取车辆列表失败', error)
  } finally {
    loading.value = false
  }
}

const fetchCategories = async () => {
  try {
    categories.value = await getCategoryList()
  } catch (error) {
    // 错误已在request拦截器中统一处理
    console.error('获取分类列表失败', error)
  }
}

const handleSearch = () => {
  pagination.current = 1
  fetchData()
}

const handleReset = () => {
  searchForm.categoryId = null
  searchForm.status = null
  searchForm.keyword = ''
  handleSearch()
}

const handleAdd = () => {
  dialogTitle.value = '添加车辆'
  Object.assign(form, {
    id: null,
    plateNumber: '',
    brand: '',
    model: '',
    categoryId: null,
    dailyRent: 0,
    color: '',
    seats: 5,
    imageUrl: '',
    status: 1,
    description: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑车辆'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该车辆吗？', '提示', {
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
      await Promise.all([deleteVehicle(row.id), minLoadingTime])
      loadingInstance.close()
      setTimeout(() => ElMessage.success('删除成功'), 100)
      fetchData()
    } catch (error) {
      await minLoadingTime
      loadingInstance.close()
      console.error('删除失败', error)
    }
  }).catch(() => { })
}

const handleSubmit = async () => {
  await formRef.value.validate(async (valid) => {
    if (valid) {
      dialogVisible.value = false

      const loadingInstance = ElLoading.service({
        lock: true,
        text: form.id ? '正在更新...' : '正在添加...',
        background: 'rgba(255, 255, 255, 0.9)'
      })
      const minLoadingTime = new Promise(resolve => setTimeout(resolve, 1000))

      try {
        if (form.id) {
          await Promise.all([updateVehicle(form), minLoadingTime])
          loadingInstance.close()
          setTimeout(() => ElMessage.success('更新成功'), 100)
        } else {
          await Promise.all([addVehicle(form), minLoadingTime])
          loadingInstance.close()
          setTimeout(() => ElMessage.success('添加成功'), 100)
        }
        fetchData()
      } catch (error) {
        await minLoadingTime
        loadingInstance.close()
        console.error('提交失败', error)
      }
    }
  })
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
}

// 上传前检查
const handleBeforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}

// 自定义上传
const handleUpload = async (options) => {
  isUploading.value = true
  try {
    const url = await uploadImage(options.file)
    form.imageUrl = url
    // 清除图片字段的校验错误
    formRef.value?.clearValidate('imageUrl')
    ElMessage.success('上传成功')
  } catch (error) {
    console.error('上传失败', error)
  } finally {
    isUploading.value = false
  }
}

onMounted(() => {
  fetchData()
  fetchCategories()
})
</script>

<style scoped lang="scss">
.page-container {
  .table-container {
    .price-text {
      color: #f56c6c;
      font-weight: 600;
      font-size: 14px;
    }

    .table-image-cell {
      width: 80px;
      height: 50px;
      border-radius: 6px;
      overflow: hidden;
      cursor: pointer;

      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
        transition: transform 0.3s;
      }

      &:hover img {
        transform: scale(1.05);
      }
    }

    .image-placeholder {
      width: 80px;
      height: 50px;
      background: #f5f7fa;
      border-radius: 6px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #c0c4cc;
      font-size: 20px;
    }

    :deep(.el-table) {
      .el-button+.el-button {
        margin-left: 8px;
      }
    }
  }
}

// 车辆表单弹窗样式
.vehicle-form-dialog {
  :deep(.el-dialog__body) {
    padding: 0 !important;
    max-height: 70vh;
    overflow-y: auto;
  }
}

.vehicle-form-body {
  padding: 20px 24px;

  .form-section {
    margin-bottom: 24px;

    &:last-child {
      margin-bottom: 0;
    }

    .section-title {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 15px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 16px;
      padding-bottom: 10px;
      border-bottom: 1px solid #f0f0f0;

      .el-icon {
        color: #409eff;
        font-size: 18px;
      }

      .required-mark {
        color: #f56c6c;
        font-size: 14px;
        margin-left: -4px;
      }
    }

    .section-content {
      padding-left: 4px;

      :deep(.el-form-item) {
        margin-bottom: 18px;

        .el-form-item__label {
          font-weight: 500;
          color: #606266;
          padding-bottom: 6px;
        }
      }
    }
  }

  // 状态卡片
  .status-cards {
    display: flex;
    gap: 16px;

    .status-card {
      flex: 1;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
      padding: 14px 20px;
      border: 2px solid #e4e7ed;
      border-radius: 10px;
      cursor: pointer;
      transition: all 0.3s;
      background: #fafafa;

      .el-icon {
        font-size: 20px;
        color: #909399;
      }

      span {
        font-size: 14px;
        color: #606266;
        font-weight: 500;
      }

      &:hover {
        border-color: #c0c4cc;
        background: #fff;
      }

      &.active {
        border-color: #e6a23c;
        background: linear-gradient(135deg, #fdf6ec 0%, #fef0e0 100%);

        .el-icon {
          color: #e6a23c;
        }

        span {
          color: #e6a23c;
        }
      }

      &.success.active {
        border-color: #67c23a;
        background: linear-gradient(135deg, #f0f9eb 0%, #e1f3d8 100%);

        .el-icon {
          color: #67c23a;
        }

        span {
          color: #67c23a;
        }
      }
    }
  }

  // 图片上传容器
  .image-upload-container {
    width: 100%;

    .image-preview-card {
      position: relative;
      width: 100%;
      max-width: 320px;
      height: 180px;
      border-radius: 12px;
      overflow: hidden;
      border: 1px solid #e4e7ed;

      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }

      .image-overlay {
        position: absolute;
        inset: 0;
        background: rgba(0, 0, 0, 0.5);
        display: flex;
        align-items: center;
        justify-content: center;
        opacity: 0;
        transition: opacity 0.3s;
      }

      &:hover .image-overlay {
        opacity: 1;
      }
    }

    .upload-container {
      .image-uploader {
        width: 100%;

        :deep(.el-upload) {
          width: 100%;
        }

        :deep(.el-upload-dragger) {
          width: 100%;
          height: auto;
          padding: 0;
          border: none;
          background: transparent;
        }

        .upload-dragger {
          width: 100%;
          padding: 32px 20px;
          border: 2px dashed #dcdfe6;
          border-radius: 12px;
          background: linear-gradient(135deg, #fafbfc 0%, #f5f7fa 100%);
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          cursor: pointer;
          transition: all 0.3s;

          &:hover {
            border-color: #409eff;
            background: linear-gradient(135deg, #f0f7ff 0%, #e8f4ff 100%);

            .upload-icon {
              color: #409eff;
              transform: translateY(-4px);
            }
          }

          .upload-icon {
            font-size: 48px;
            color: #c0c4cc;
            margin-bottom: 12px;
            transition: all 0.3s;

            &.spinning {
              color: #409eff;
              animation: spin 1s linear infinite;
            }
          }

          .upload-text {
            text-align: center;

            .main-text {
              display: block;
              font-size: 15px;
              color: #606266;
              margin-bottom: 6px;
            }

            .sub-text {
              display: block;
              font-size: 12px;
              color: #909399;
            }
          }
        }
      }
    }
  }
}

.image-form-item {
  :deep(.el-form-item__content) {
    display: block;
  }
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }

  to {
    transform: rotate(360deg);
  }
}

// 图片预览对话框
.preview-dialog {
  :deep(.el-dialog__body) {
    padding: 20px;
  }

  .preview-image-wrapper {
    display: flex;
    justify-content: center;
    align-items: center;

    img {
      max-width: 100%;
      max-height: 400px;
      border-radius: 8px;
    }
  }
}
</style>
