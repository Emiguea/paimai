<template>
  <div class="order-list-page">
    <div class="page-header">
      <h2>我的订单</h2>
      <el-tabs v-model="activeTab" @tab-click="loadOrders">
        <el-tab-pane label="全部订单" name="all" />
        <el-tab-pane label="待支付" name="pending" />
        <el-tab-pane label="已支付" name="paid" />
        <el-tab-pane label="已完成" name="completed" />
        <el-tab-pane label="已取消" name="cancelled" />
      </el-tabs>
    </div>

    <el-card v-if="orders.length > 0">
      <div 
        class="order-item" 
        v-for="order in orders" 
        :key="order.id"
        @click="goToDetail(order.id)"
      >
        <div class="order-header">
          <div class="order-info">
            <span class="order-label">订单号:</span>
            <span class="order-no">{{ order.orderNo }}</span>
          </div>
          <el-tag :type="getOrderStatusType(order.status)" size="large">
            {{ getOrderStatusText(order.status) }}
          </el-tag>
        </div>
        
        <div class="order-content">
          <div class="order-item-info">
            <div class="item-thumbnail">
              <img :src="order.item?.imageUrl || 'data:image/svg+xml,<svg xmlns=%22http://www.w3.org/2000/svg%22 width=%2280%22 height=%2280%22><rect fill=%22%23f0f0f0%22 width=%2280%22 height=%2280%22/><text x=%2240%22 y=%2242%22 text-anchor=%22middle%22 dy=%22.3em%22 fill=%22%23999%22>暂无图片</text></svg>'" 
                   :alt="order.item?.name" />
            </div>
            <div class="item-detail">
              <div class="item-name">{{ order.item?.name }}</div>
              <div class="item-time">
                <span>成交时间: {{ formatDateTime(order.createdAt) }}</span>
              </div>
            </div>
          </div>
          
          <div class="order-price">
            <div class="price-label">成交价格</div>
            <div class="price-value">¥{{ order.totalAmount?.toLocaleString() }}</div>
          </div>
          
          <div class="order-actions">
            <el-button 
              type="primary" 
              size="small"
              v-if="order.status === 'PENDING'"
              :loading="payingOrderId === order.id"
              :disabled="payingOrderId !== null && payingOrderId !== order.id"
              @click.stop="handlePay(order)"
            >
              立即支付
            </el-button>
            <el-button 
              type="success" 
              size="small"
              v-if="order.status === 'PAID' || order.status === 'SHIPPED'"
              :loading="completingOrderId === order.id"
              :disabled="completingOrderId !== null && completingOrderId !== order.id"
              @click.stop="handleComplete(order)"
            >
              确认收货
            </el-button>
            <el-button 
              type="primary" 
              link 
              size="small"
            >
              查看详情
            </el-button>
          </div>
        </div>
      </div>
    </el-card>

    <el-empty v-else description="暂无订单数据">
      <el-button type="primary" @click="$router.push('/auctions/ongoing')">
        去拍卖大厅看看
      </el-button>
    </el-empty>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { orderApi, paymentApi } from '../../api'
import userStore from '../../store/userStore'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'OrderList',
  setup() {
    const router = useRouter()
    const orders = ref([])
    const activeTab = ref('all')
    const loading = ref(false)
    const payingOrderId = ref(null)
    const completingOrderId = ref(null)
    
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
    
    const formatDateTime = (date) => {
      if (!date) return '-'
      const d = new Date(date)
      return d.toLocaleString('zh-CN')
    }
    
    const goToDetail = (id) => {
      router.push(`/orders/${id}`)
    }
    
    const loadOrders = async () => {
      let buyerId
      try {
        buyerId = userStore.requireUserId()
      } catch (e) {
        ElMessage.error(e.message || '请先登录')
        return
      }
      
      loading.value = true
      try {
        const response = await orderApi.getByBuyer(buyerId)
        let data = response.data || []
        
        if (activeTab.value !== 'all') {
          const statusMap = {
            'pending': ['PENDING'],
            'paid': ['PAID', 'SHIPPED'],
            'completed': ['COMPLETED'],
            'cancelled': ['CANCELLED', 'REFUNDED']
          }
          const statuses = statusMap[activeTab.value] || []
          if (statuses.length > 0) {
            data = data.filter(order => statuses.includes(order.status))
          }
        }
        
        orders.value = data
      } catch (error) {
        ElMessage.error('加载订单列表失败')
      } finally {
        loading.value = false
      }
    }
    
    const handlePay = async (order) => {
      if (payingOrderId.value !== null) {
        ElMessage.warning('请等待当前支付操作完成')
        return
      }
      
      try {
        await ElMessageBox.confirm(`确认支付订单 ${order.orderNo}，金额 ¥${order.totalAmount?.toLocaleString()}？`, '支付确认', {
          confirmButtonText: '确认支付',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        payingOrderId.value = order.id
        
        const paymentResponse = await paymentApi.create(order.id, '在线支付')
        await paymentApi.success(paymentResponse.data.id, `TXN${Date.now()}`)
        
        ElMessage.success('支付成功')
        loadOrders()
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(error.message || '支付失败')
        }
      } finally {
        payingOrderId.value = null
      }
    }
    
    const handleComplete = async (order) => {
      if (completingOrderId.value !== null) {
        ElMessage.warning('请等待当前操作完成')
        return
      }
      
      try {
        await ElMessageBox.confirm('确认已收到商品？', '确认收货', {
          confirmButtonText: '确认',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        completingOrderId.value = order.id
        
        await orderApi.complete(order.id)
        ElMessage.success('确认收货成功')
        loadOrders()
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(error.message || '操作失败')
        }
      } finally {
        completingOrderId.value = null
      }
    }
    
    onMounted(() => {
      loadOrders()
    })
    
    return {
      orders,
      activeTab,
      loading,
      payingOrderId,
      completingOrderId,
      getOrderStatusText,
      getOrderStatusType,
      formatDateTime,
      goToDetail,
      loadOrders,
      handlePay,
      handleComplete
    }
  }
}
</script>

<style scoped>
.order-list-page {
  max-width: 1000px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 22px;
  margin: 0 0 15px 0;
  color: #303133;
}

.order-item {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  margin-bottom: 15px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.order-item:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  background: #f5f7fa;
  border-radius: 8px 8px 0 0;
}

.order-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.order-label {
  font-size: 14px;
  color: #909399;
}

.order-no {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.order-content {
  display: flex;
  align-items: center;
  padding: 20px;
  gap: 20px;
}

.order-item-info {
  display: flex;
  align-items: center;
  gap: 15px;
  flex: 1;
  min-width: 0;
}

.item-thumbnail {
  width: 80px;
  height: 80px;
  border-radius: 6px;
  overflow: hidden;
  flex-shrink: 0;
}

.item-thumbnail img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.item-detail {
  min-width: 0;
}

.item-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-time {
  font-size: 13px;
  color: #909399;
}

.order-price {
  text-align: right;
  min-width: 120px;
}

.price-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 4px;
}

.price-value {
  font-size: 20px;
  font-weight: 700;
  color: #f56c6c;
}

.order-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 100px;
}
</style>
