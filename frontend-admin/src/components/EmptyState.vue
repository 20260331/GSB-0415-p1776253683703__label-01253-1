<template>
  <div class="empty-state">
    <el-icon class="empty-icon" :size="80"><DocumentDelete /></el-icon>
    <h3 class="empty-title">{{ title }}</h3>
    <p class="empty-description">{{ description }}</p>
    <el-button v-if="showButton" type="primary" @click="handleAction">
      {{ buttonText }}
    </el-button>
  </div>
</template>

<script setup>
const props = defineProps({
  title: {
    type: String,
    default: '暂无数据'
  },
  description: {
    type: String,
    default: '当前没有任何记录'
  },
  showButton: {
    type: Boolean,
    default: false
  },
  buttonText: {
    type: String,
    default: '立即添加'
  }
})

const emit = defineEmits(['action'])

const handleAction = () => {
  emit('action')
}
</script>

<style scoped lang="scss">
.empty-state {
  text-align: center;
  padding: 80px 20px;
  
  .empty-icon {
    color: #c0c4cc;
    margin-bottom: 24px;
    opacity: 0.6;
  }
  
  .empty-title {
    font-size: 20px;
    color: #606266;
    margin-bottom: 12px;
    font-weight: 500;
  }
  
  .empty-description {
    font-size: 14px;
    color: #909399;
    margin-bottom: 24px;
  }
}
</style>
