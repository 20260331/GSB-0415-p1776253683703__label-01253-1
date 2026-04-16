<template>
  <div class="page-container">
    <div class="page-header">
      <h2>数据概览</h2>
    </div>
    
    <!-- 统计卡片 -->
    <el-row :gutter="24" style="margin-bottom: 24px;">
      <el-col :span="6">
        <div class="stat-card primary">
          <div class="stat-icon">
            <el-icon :size="32"><Document /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.totalOrders || 0 }}</div>
            <div class="stat-title">总订单数</div>
          </div>
        </div>
      </el-col>
      
      <el-col :span="6">
        <div class="stat-card warning">
          <div class="stat-icon">
            <el-icon :size="32"><Clock /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.pendingOrders || 0 }}</div>
            <div class="stat-title">待支付订单</div>
          </div>
        </div>
      </el-col>
      
      <el-col :span="6">
        <div class="stat-card success">
          <div class="stat-icon">
            <el-icon :size="32"><Van /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.rentingOrders || 0 }}</div>
            <div class="stat-title">租赁中订单</div>
          </div>
        </div>
      </el-col>
      
      <el-col :span="6">
        <div class="stat-card danger">
          <div class="stat-icon">
            <el-icon :size="32"><Wallet /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">¥{{ formatMoney(statistics.totalRevenue) }}</div>
            <div class="stat-title">总收入</div>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <!-- 图表区域 -->
    <el-row :gutter="24" style="margin-bottom: 24px;">
      <el-col :span="16">
        <div class="card">
          <h3 class="card-title">近7天订单趋势</h3>
          <div ref="trendChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="card">
          <h3 class="card-title">车辆分类订单分布</h3>
          <div ref="categoryChartRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>
    
    <!-- 最近订单 -->
    <div class="card">
      <h3 class="card-title">最近订单</h3>
      <el-table :data="recentOrders" stripe>
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="userRealName" label="客户姓名" width="120" />
        <el-table-column prop="vehicleInfo" label="车辆信息" />
        <el-table-column prop="totalAmount" label="金额" width="120">
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: 600;">¥{{ row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getOrderStatusType(row.status)">
              {{ getOrderStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="180" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { getOrderStatistics, getOrderList, getOrderTrend, getCategoryOrderStats } from '@/api/order'
import { Document, Clock, Van, Wallet } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

const statistics = ref({})
const recentOrders = ref([])
const trendChartRef = ref(null)
const categoryChartRef = ref(null)

let trendChart = null
let categoryChart = null

const formatMoney = (value) => {
  if (!value) return '0.00'
  return Number(value).toFixed(2)
}

const getOrderStatusType = (status) => {
  const map = { 0: 'warning', 1: 'info', 2: 'primary', 3: 'success', 4: 'danger' }
  return map[status] || 'info'
}

const getOrderStatusText = (status) => {
  const map = { 0: '待支付', 1: '已支付', 2: '租赁中', 3: '已归还', 4: '已取消' }
  return map[status] || '未知'
}

// 初始化订单趋势图表
const initTrendChart = (data) => {
  if (!trendChartRef.value) return
  
  trendChart = echarts.init(trendChartRef.value)
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'cross' }
    },
    legend: {
      data: ['订单数', '收入(元)'],
      bottom: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: data.map(item => item.date)
    },
    yAxis: [
      {
        type: 'value',
        name: '订单数',
        position: 'left'
      },
      {
        type: 'value',
        name: '收入(元)',
        position: 'right'
      }
    ],
    series: [
      {
        name: '订单数',
        type: 'line',
        smooth: true,
        data: data.map(item => item.orders),
        itemStyle: { color: '#409EFF' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
          ])
        }
      },
      {
        name: '收入(元)',
        type: 'bar',
        yAxisIndex: 1,
        data: data.map(item => item.revenue),
        itemStyle: { color: '#67C23A' }
      }
    ]
  }
  trendChart.setOption(option)
}

// 初始化分类饼图
const initCategoryChart = (data) => {
  if (!categoryChartRef.value) return
  
  categoryChart = echarts.init(categoryChartRef.value)
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center'
    },
    series: [
      {
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['35%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 16,
            fontWeight: 'bold'
          }
        },
        labelLine: { show: false },
        data: data.map(item => ({
          name: item.categoryName || '未分类',
          value: item.orderCount || 0
        }))
      }
    ]
  }
  categoryChart.setOption(option)
}

const fetchData = async () => {
  try {
    // 获取统计数据
    statistics.value = await getOrderStatistics()
    
    // 获取最近订单
    const orderData = await getOrderList({ current: 1, size: 10 })
    recentOrders.value = orderData.records
    
    // 获取趋势数据
    const trendData = await getOrderTrend()
    await nextTick()
    initTrendChart(trendData)
    
    // 获取分类统计
    const categoryData = await getCategoryOrderStats()
    initCategoryChart(categoryData)
  } catch (error) {
    console.error('获取数据失败', error)
  }
}

// 窗口大小变化时重绘图表
const handleResize = () => {
  trendChart?.resize()
  categoryChart?.resize()
}

onMounted(() => {
  fetchData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  categoryChart?.dispose()
})
</script>

<style scoped lang="scss">
.stat-card {
  display: flex;
  align-items: center;
  padding: 24px;
  border-radius: 12px;
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  
  .stat-icon {
    width: 64px;
    height: 64px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 16px;
  }
  
  .stat-info {
    .stat-value {
      font-size: 28px;
      font-weight: 700;
      color: #303133;
      line-height: 1.2;
    }
    
    .stat-title {
      font-size: 14px;
      color: #909399;
      margin-top: 4px;
    }
  }
  
  &.primary .stat-icon {
    background: rgba(64, 158, 255, 0.1);
    color: #409EFF;
  }
  
  &.warning .stat-icon {
    background: rgba(230, 162, 60, 0.1);
    color: #E6A23C;
  }
  
  &.success .stat-icon {
    background: rgba(103, 194, 58, 0.1);
    color: #67C23A;
  }
  
  &.danger .stat-icon {
    background: rgba(245, 108, 108, 0.1);
    color: #F56C6C;
  }
}

.card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  
  .card-title {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 16px;
    padding-bottom: 12px;
    border-bottom: 1px solid #f0f0f0;
  }
}

.chart-container {
  height: 300px;
}
</style>
