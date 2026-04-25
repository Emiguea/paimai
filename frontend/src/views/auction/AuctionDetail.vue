<template>
  <div class="auction-detail-page">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item @click="$router.push('/')">首页</el-breadcrumb-item>
      <el-breadcrumb-item @click="$router.push('/auctions/ongoing')">拍卖大厅</el-breadcrumb-item>
      <el-breadcrumb-item>{{ item?.name || '拍品详情' }}</el-breadcrumb-item>
    </el-breadcrumb>

    <el-row :gutter="20" v-if="item">
      <el-col :span="14">
        <el-card class="detail-card">
          <div class="item-gallery">
            <div class="main-image">
              <img :src="item.imageUrl || 'data:image/svg+xml,<svg xmlns=%22http://www.w3.org/2000/svg%22 width=%22600%22 height=%22400%22><rect fill=%22%23f0f0f0%22 width=%22600%22 height=%22400%22/><text x=%22300%22 y=%22200%22 text-anchor=%22middle%22 dy=%22.3em%22 fill=%22%23999%22 font-size=%2224%22>暂无图片</text></svg>'" 
                   :alt="item.name" />
            </div>
          </div>
          
          <div class="item-info">
            <h2 class="item-title">{{ item.name }}</h2>
            <el-tag :type="getStatusTagType(item.status)" size="large" class="status-tag">
              {{ getStatusText(item.status) }}
            </el-tag>
            
            <div class="info-section">
              <h3>拍品描述</h3>
              <p class="description">{{ item.description || '暂无描述' }}</p>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="10">
        <el-card class="price-card">
          <div class="price-header">
            <h3>当前价格</h3>
            <div class="current-price">
              <span class="currency">¥</span>
              <span class="value">{{ item.currentPrice?.toLocaleString() }}</span>
            </div>
          </div>
          
          <div class="price-details">
            <div class="price-row">
              <span class="label">起拍价</span>
              <span class="value">¥{{ item.startPrice?.toLocaleString() }}</span>
            </div>
            <div class="price-row">
              <span class="label">加价幅度</span>
              <span class="value">¥{{ item.incrementPrice?.toLocaleString() || '100' }}</span>
            </div>
            <div class="price-row">
              <span class="label">最低出价</span>
              <span class="value highlight">¥{{ minBidAmount?.toLocaleString() }}</span>
            </div>
          </div>

          <div class="timer-section" v-if="item.status === 'ONGOING'">
            <div class="timer-label">
              <el-icon><Timer /></el-icon>
              <span>剩余时间</span>
            </div>
            <div class="timer-value">
              <div class="time-unit">
                <span class="number">{{ timeLeft.days }}</span>
                <span class="unit">天</span>
              </div>
              <span class="separator">:</span>
              <div class="time-unit">
                <span class="number">{{ timeLeft.hours }}</span>
                <span class="unit">时</span>
              </div>
              <span class="separator">:</span>
              <div class="time-unit">
                <span class="number">{{ timeLeft.minutes }}</span>
                <span class="unit">分</span>
              </div>
              <span class="separator">:</span>
              <div class="time-unit">
                <span class="number">{{ timeLeft.seconds }}</span>
                <span class="unit">秒</span>
              </div>
            </div>
          </div>

          <div class="bid-section" v-if="item.status === 'ONGOING'">
            <el-form :model="bidForm" label-position="top">
              <el-form-item label="出价金额">
                <el-input-number 
                  v-model="bidForm.bidAmount" 
                  :min="minBidAmount"
                  :step="item.incrementPrice || 100"
                  :precision="0"
                  style="width: 100%"
                  size="large"
                />
              </el-form-item>
            </el-form>
            
            <div class="bid-buttons">
              <el-button 
                type="primary" 
                size="large" 
                block 
                :loading="placeBidLoading"
                :disabled="placeBidLoading || placeAutoBidLoading"
                @click="placeBid"
              >
                确认出价
              </el-button>
              <el-button 
                type="success" 
                size="large" 
                block 
                :loading="placeAutoBidLoading"
                :disabled="placeBidLoading || placeAutoBidLoading"
                @click="placeAutoBid"
              >
                自动加价 (¥{{ (item.currentPrice + (item.incrementPrice || 100)).toLocaleString() }})
              </el-button>
            </div>
          </div>

          <div class="auction-result" v-else-if="item.status === 'ENDED' || item.status === 'SOLD'">
            <el-alert 
              :title="item.highestBidderId ? '拍卖结束，恭喜买家！' : '拍卖结束，无人竞拍'"
              :type="item.highestBidderId ? 'success' : 'info'"
              show-icon
            >
            </el-alert>
            <div class="result-info" v-if="item.highestBidderId">
              <div class="result-row">
                <span class="label">成交价</span>
                <span class="value">¥{{ item.currentPrice?.toLocaleString() }}</span>
              </div>
              <div class="result-row">
                <span class="label">最高出价者</span>
                <span class="value">用户 #{{ item.highestBidderId }}</span>
              </div>
              <el-button 
                v-if="!hasOrder"
                type="primary" 
                @click="createOrder"
                :loading="creatingOrder"
              >
                生成订单
              </el-button>
            </div>
          </div>
        </el-card>

        <el-card class="history-card" v-if="bids.length > 0">
          <template #header>
            <div class="card-header">
              <span><el-icon><List /></el-icon> 竞价历史</span>
              <el-tag type="info">{{ bids.length }} 次出价</el-tag>
            </div>
          </template>
          <div class="bid-history">
            <div 
              class="bid-item" 
              v-for="(bid, index) in bids" 
              :key="bid.id"
              :class="{ 'highest': index === 0 && item.status === 'ONGOING' }"
            >
              <div class="bid-info">
                <div class="bidder-avatar">
                  <el-avatar :size="36">
                    <el-icon><User /></el-icon>
                  </el-avatar>
                </div>
                <div class="bid-detail">
                  <div class="bidder-info">
                    <span class="bidder-name">用户 #{{ bid.bidderId }}</span>
                    <el-tag v-if="index === 0 && item.status === 'ONGOING'" type="danger" size="small">领先</el-tag>
                  </div>
                  <div class="bid-time">{{ formatDateTime(bid.bidTime) }}</div>
                </div>
              </div>
              <div class="bid-amount">
                <span class="amount">¥{{ bid.bidAmount?.toLocaleString() }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-empty v-else description="拍品不存在或已被删除" />
  </div>
</template>

<script>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { itemApi, bidApi, orderApi } from '../../api'
import webSocketService from '../../utils/websocket'
import userStore from '../../store/userStore'
import { ElMessage } from 'element-plus'

export default {
  name: 'AuctionDetail',
  setup() {
    const route = useRoute()
    const router = useRouter()
    
    const item = ref(null)
    const bids = ref([])
    const placeBidLoading = ref(false)
    const placeAutoBidLoading = ref(false)
    const creatingOrder = ref(false)
    const hasOrder = ref(false)
    const subscriptions = []
    
    const bidForm = ref({
      bidAmount: 0
    })
    
    const timeLeft = ref({
      days: 0,
      hours: 0,
      minutes: 0,
      seconds: 0
    })
    
    let timerInterval = null
    
    const minBidAmount = computed(() => {
      if (!item.value) return 0
      const increment = item.value.incrementPrice || 100
      return (item.value.currentPrice || 0) + increment
    })
    
    const getStatusText = (status) => {
      const statusMap = {
        'DRAFT': '草稿',
        'PUBLISHED': '即将开始',
        'ONGOING': '拍卖中',
        'ENDED': '已结束',
        'SOLD': '已成交',
        'CANCELLED': '已取消'
      }
      return statusMap[status] || status
    }
    
    const getStatusTagType = (status) => {
      const typeMap = {
        'DRAFT': 'info',
        'PUBLISHED': 'primary',
        'ONGOING': 'danger',
        'ENDED': 'success',
        'SOLD': 'success',
        'CANCELLED': 'info'
      }
      return typeMap[status] || 'info'
    }
    
    const formatDateTime = (date) => {
      if (!date) return ''
      const d = new Date(date)
      return d.toLocaleString('zh-CN')
    }
    
    const updateTimeLeft = () => {
      if (!item.value || !item.value.endTime) return
      
      const end = new Date(item.value.endTime)
      const now = new Date()
      const diff = end - now
      
      if (diff <= 0) {
        timeLeft.value = { days: 0, hours: 0, minutes: 0, seconds: 0 }
        return
      }
      
      timeLeft.value = {
        days: Math.floor(diff / (1000 * 60 * 60 * 24)),
        hours: Math.floor((diff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60)),
        minutes: Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60)),
        seconds: Math.floor((diff % (1000 * 60)) / 1000)
      }
    }
    
    const loadItem = async () => {
      try {
        const itemId = route.params.id
        const response = await itemApi.getById(itemId)
        item.value = response.data
        
        if (item.value) {
          bidForm.value.bidAmount = minBidAmount.value
        }
      } catch (error) {
        console.error('Failed to load item:', error)
      }
    }
    
    const loadBids = async () => {
      try {
        const itemId = route.params.id
        const response = await bidApi.getByItem(itemId)
        bids.value = response.data || []
      } catch (error) {
        console.error('Failed to load bids:', error)
      }
    }
    
    const placeBid = async () => {
      if (!bidForm.value.bidAmount || bidForm.value.bidAmount < minBidAmount.value) {
        ElMessage.warning('出价金额必须大于等于最低出价')
        return
      }
      
      let bidderId
      try {
        bidderId = userStore.requireUserId()
      } catch (e) {
        ElMessage.error(e.message || '请先登录')
        return
      }
      
      placeBidLoading.value = true
      try {
        await bidApi.place(item.value.id, bidderId, bidForm.value.bidAmount)
        ElMessage.success('出价成功！')
        await loadItem()
        await loadBids()
      } catch (error) {
        ElMessage.error(error.response?.data || '出价失败')
      } finally {
        placeBidLoading.value = false
      }
    }
    
    const placeAutoBid = async () => {
      let bidderId
      try {
        bidderId = userStore.requireUserId()
      } catch (e) {
        ElMessage.error(e.message || '请先登录')
        return
      }
      
      placeAutoBidLoading.value = true
      try {
        await bidApi.placeAuto(item.value.id, bidderId)
        ElMessage.success('自动加价成功！')
        await loadItem()
        await loadBids()
      } catch (error) {
        ElMessage.error(error.response?.data || '出价失败')
      } finally {
        placeAutoBidLoading.value = false
      }
    }
    
    const createOrder = async () => {
      creatingOrder.value = true
      try {
        await orderApi.createFromAuction(item.value.id)
        ElMessage.success('订单生成成功！')
        hasOrder.value = true
        await loadItem()
      } catch (error) {
        ElMessage.error(error.response?.data || '订单生成失败')
      } finally {
        creatingOrder.value = false
      }
    }
    
    const setupWebSocket = async () => {
      try {
        await webSocketService.connect()
        
        const itemId = route.params.id
        
        const auctionSub = webSocketService.subscribeToAuction(itemId, (data) => {
          console.log('New bid:', data)
          loadItem()
          loadBids()
        })
        
        const timerSub = webSocketService.subscribeToAuctionTimer(itemId, (data) => {
          if (data.currentTime && data.endTime) {
            updateTimeLeft()
          }
        })
        
        const eventsSub = webSocketService.subscribeToAuctionEvents((data) => {
          if (data.itemId == itemId) {
            if (data.type === 'AUCTION_ENDED') {
              ElMessage.info('拍卖已结束')
              loadItem()
            }
          }
        })
        
        subscriptions.push(auctionSub, timerSub, eventsSub)
      } catch (error) {
        console.error('WebSocket setup failed:', error)
      }
    }
    
    onMounted(() => {
      loadItem()
      loadBids()
      setupWebSocket()
      
      timerInterval = setInterval(() => {
        updateTimeLeft()
      }, 1000)
      
      updateTimeLeft()
    })
    
    onUnmounted(() => {
      if (timerInterval) {
        clearInterval(timerInterval)
      }
      
      subscriptions.forEach(sub => {
        if (sub) sub.unsubscribe()
      })
    })
    
    return {
      item,
      bids,
      placeBidLoading,
      placeAutoBidLoading,
      creatingOrder,
      hasOrder,
      bidForm,
      timeLeft,
      minBidAmount,
      getStatusText,
      getStatusTagType,
      formatDateTime,
      placeBid,
      placeAutoBid,
      createOrder
    }
  }
}
</script>

<style scoped>
.auction-detail-page {
  max-width: 1400px;
  margin: 0 auto;
}

.breadcrumb {
  margin-bottom: 20px;
}

.detail-card, .price-card, .history-card {
  border-radius: 12px;
  margin-bottom: 20px;
}

.main-image {
  width: 100%;
  height: 400px;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 20px;
}

.main-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.item-title {
  font-size: 24px;
  margin: 0 0 10px 0;
  color: #303133;
}

.status-tag {
  margin-bottom: 15px;
}

.info-section {
  margin-top: 20px;
}

.info-section h3 {
  font-size: 16px;
  margin-bottom: 10px;
  color: #303133;
}

.description {
  color: #606266;
  line-height: 1.8;
  white-space: pre-wrap;
}

.price-header {
  text-align: center;
  padding: 20px 0;
  border-bottom: 1px solid #ebeef5;
}

.price-header h3 {
  font-size: 14px;
  color: #909399;
  margin-bottom: 10px;
}

.current-price {
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 5px;
}

.current-price .currency {
  font-size: 20px;
  color: #f56c6c;
  font-weight: 600;
}

.current-price .value {
  font-size: 42px;
  font-weight: 700;
  color: #f56c6c;
}

.price-details {
  padding: 20px 0;
  border-bottom: 1px solid #ebeef5;
}

.price-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
}

.price-row:last-child {
  margin-bottom: 0;
}

.price-row .label {
  color: #909399;
  font-size: 14px;
}

.price-row .value {
  color: #303133;
  font-weight: 600;
}

.price-row .value.highlight {
  color: #f56c6c;
  font-size: 16px;
}

.timer-section {
  padding: 20px 0;
  border-bottom: 1px solid #ebeef5;
  text-align: center;
}

.timer-label {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-bottom: 15px;
  font-size: 14px;
  color: #909399;
}

.timer-value {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
}

.time-unit {
  display: flex;
  flex-direction: column;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 10px 15px;
  border-radius: 8px;
  min-width: 50px;
}

.time-unit .number {
  font-size: 28px;
  font-weight: 700;
  color: white;
}

.time-unit .unit {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.8);
}

.separator {
  font-size: 28px;
  font-weight: 700;
  color: #f56c6c;
}

.bid-section {
  padding: 20px 0;
}

.bid-buttons {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 15px;
}

.auction-result {
  padding: 20px 0;
}

.result-info {
  margin-top: 15px;
}

.result-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 6px;
}

.result-row .label {
  color: #909399;
}

.result-row .value {
  font-weight: 600;
  color: #303133;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.bid-history {
  max-height: 400px;
  overflow-y: auto;
}

.bid-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.bid-item:last-child {
  border-bottom: none;
}

.bid-item.highest {
  background: #fdf6ec;
  padding: 12px;
  border-radius: 8px;
  margin: 0 -12px;
}

.bid-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.bid-detail {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.bidder-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.bidder-name {
  font-weight: 600;
  color: #303133;
}

.bid-time {
  font-size: 12px;
  color: #909399;
}

.bid-amount .amount {
  font-size: 18px;
  font-weight: 700;
  color: #f56c6c;
}
</style>
