<template>
  <div class="order-detail-page">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item @click="$router.push('/')">首页</el-breadcrumb-item>
      <el-breadcrumb-item @click="$router.push('/orders')">我的订单</el-breadcrumb-item>
      <el-breadcrumb-item>订单详情</el-breadcrumb-item>
    </el-breadcrumb>

    <el-card v-if="order" class="detail-card">
      <template #header>
        <div class="card-header">
          <span><el-icon><Document /></el-icon> 订单详情</span>
          <el-tag :type="getOrderStatusType(order.status)" size="large">
            {{ getOrderStatusText(order.status) }}
          </el-tag>
        </div>
      </template>

      <div class="order-status-section">
        <el-steps :active="getStepStatus(order.status)" align-center>
          <el-step title="创建订单" description="等待支付">
            <template #icon>
              <el-icon size="25"><Document /></el-icon>
            </template>
          </el-step>
          <el-step title="支付成功" description="等待发货">
            <template #icon>
              <el-icon size="25"><Money /></el-icon>
            </template>
          </el-step>
          <el-step title="已发货" description="等待收货">
            <template #icon>
              <el-icon size="25"><Truck /></el-icon>
            </template>
          </el-step>
          <el-step title="已完成" description="交易完成">
            <template #icon>
              <el-icon size="25"><CircleCheck /></el-icon>
            </template>
          </el-step>
        </el-steps>
      </div>

      <div class="order-info-section">
        <h3><el-icon><InfoFilled /></el-icon> 订单信息</h3>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">
            {{ order.orderNo }}
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">
            {{ formatDateTime(order.createdAt) }}
          </el-descriptions-item>
          <el-descriptions-item label="支付时间">
            {{ formatDateTime(order.paidAt) || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="完成时间">
            {{ formatDateTime(order.completedAt) || '-' }}
          </el-descriptions-item>
        </el-descriptions>
      </div>

      <div class="order-item-section">
        <h3><el-icon><ShoppingBag /></el-icon> 商品信息</h3>
        <el-card shadow="never">
          <div class="item-detail">
            <div class="item-thumbnail">
              <img :src="order.item?.imageUrl || 'data:image/svg+xml,<svg xmlns=%22http://www.w3.org/2000/svg%22 width=%22100%22 height=%22100%22><rect fill=%22%23f0f0f0%22 width=%22100%22 height=%22100%22/><text x=%2250%22 y=%2252%22 text-anchor=%22middle%22 dy=%22.3em%22 fill=%22%23999%22>暂无图片</text></svg>'" 
                   :alt="order.item?.name" />
            </div>
            <div class="item-info">
              <div class="item-name">{{ order.item?.name }}</div>
              <div class="item-desc">{{ order.item?.description?.substring(0, 100) }}...</div>
              <div class="item-price">
                <span>成交价: </span>
                <span class="price-value">¥{{ order.totalAmount?.toLocaleString() }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </div>

      <div class="order-amount-section">
        <h3><el-icon><Money /></el-icon> 价格明细</h3>
        <el-card shadow="never">
          <div class="amount-row">
            <span class="label">商品成交价</span>
            <span class="value">¥{{ order.totalAmount?.toLocaleString() }}</span>
          </div>
          <div class="amount-row total">
            <span class="label">应付总额</span>
            <span class="value">¥{{ order.totalAmount?.toLocaleString() }}</span>
          </div>
        </el-card>
      </div>

      <div class="order-action-section" v-if="order.status === 'PENDING' || order.status === 'PAID'">
        <el-button 
          type="primary" 
          size="large"
          v-if="order.status === 'PENDING'"
          @click="handlePay"
          :loading="paying"
          :disabled="paying || completing"
        >
          <el-icon><Money /></el-icon>
          立即支付 ¥{{ order.totalAmount?.toLocaleString() }}
        </el-button>
        <el-button 
          type="success" 
          size="large"
          v-if="order.status === 'PAID'"
          @click="handleComplete"
          :loading="completing"
          :disabled="paying || completing"
        >
          <el-icon><CircleCheck /></el-icon>
          确认收货
        </el-button>
      </div>
    </el-card>

    <el-empty v-else description="订单不存在" />
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { orderApi, paymentApi } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'OrderDetail',
  setup() {
    const route = useRoute()
    const router = useRouter()
    
    const order = ref(null)
    const paying = ref(false)
    const completing = ref(false)
    
    const getOrderStatusText = (status) => {
      const statusMap = {
        'PENDING': '待支付',
        'PAID': '已支付',
        'SHIPPED': '已发货',
        'COMPLETED': '已完成',
        'CANCELLED': '已取消',
        'REFUNDED': '已退款'
      }
      return statusMap[status] || status
    }
    
    const getOrderStatusType = (status) => {
      const typeMap = {
        'PENDING': 'warning',
        'PAID': 'primary',
        'SHIPPED': 'info',
        'COMPLETED': 'success',
        'CANCELLED': 'info',
        'REFUNDED': 'danger'
      }
      return typeMap[status] || 'info'
    }
    
    const getStepStatus = (status) => {
      const stepMap = {
        'PENDING': 0,
        'PAID': 1,
        'SHIPPED': 2,
        'COMPLETED': 3,
        'CANCELLED': -1,
        'REFUNDED': -1
      }
      return stepMap[status] ?? -1
    }
    
    const formatDateTime = (date) => {
      if (!date) return ''
      const d = new Date(date)
      return d.toLocaleString('zh-CN')
    }
    
    const loadOrder = async () => {
      try {
        const response = await orderApi.getById(route.params.id)
        order.value = response.data
      } catch (error) {
        ElMessage.error('加载订单详情失败')
      }
    }
    
    const handlePay = async () => {
      try {
        await ElMessageBox.confirm(
          `确认支付订单 ${order.value.orderNo}，金额 ¥${order.value.totalAmount?.toLocaleString()}？`,
          '支付确认',
          {
            confirmButtonText: '确认支付',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )
        
        paying.value = true
        const paymentResponse = await paymentApi.create(order.value.id, '在线支付')
        await paymentApi.success(paymentResponse.data.id, `TXN${Date.now()}`)
        
        ElMessage.success('支付成功')
        loadOrder()
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(error.message || '支付失败')
        }
      } finally {
        paying.value = false
      }
    }
    
    const handleComplete = async () => {
      try {
        await ElMessageBox.confirm('确认已收到商品？确认后订单将完成。', '确认收货', {
          confirmButtonText: '确认',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        completing.value = true
        await orderApi.complete(order.value.id)
        
        ElMessage.success('确认收货成功')
        loadOrder()
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(error.message || '操作失败')
        }
      } finally {
        completing.value = false
      }
    }
    
    onMounted(() => {
      loadOrder()
    })
    
    return {
      order,
      paying,
      completing,
      getOrderStatusText,
      getOrderStatusType,
      getStepStatus,
      formatDateTime,
      handlePay,
      handleComplete
    }
  }
}
</script>

<style scoped>
.order-detail-page {
  max-width: 900px;
  margin: 0 auto;
}

.breadcrumb {
  margin-bottom: 20px;
}

.detail-card {
  border-radius: 12px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: 600;
}

.order-status-section {
  margin-bottom: 30px;
  padding: 20px 0;
}

.order-info-section,
.order-item-section,
.order-amount-section {
  margin-bottom: 25px;
}

.order-info-section h3,
.order-item-section h3,
.order-amount-section h3 {
  font-size: 16px;
  margin: 0 0 15px 0;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 8px;
}

.item-detail {
  display: flex;
  align-items: center;
  gap: 20px;
}

.item-thumbnail {
  width: 100px;
  height: 100px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.item-thumbnail img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.item-info {
  flex: 1;
  min-width: 0;
}

.item-name {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.item-desc {
  font-size: 14px;
  color: #909399;
  margin-bottom: 10px;
}

.item-price {
  font-size: 14px;
  color: #606266;
}

.price-value {
  font-size: 20px;
  font-weight: 700;
  color: #f56c6c;
}

.amount-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #ebeef5;
}

.amount-row:last-child {
  border-bottom: none;
}

.amount-row.total {
  padding-top: 15px;
}

.amount-row.total .label {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.amount-row.total .value {
  font-size: 24px;
  font-weight: 700;
  color: #f56c6c;
}

.amount-row .label {
  font-size: 14px;
  color: #909399;
}

.amount-row .value {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.order-action-section {
  text-align: center;
  padding-top: 20px;
}
</style>
