<template>
  <div class="auction-list-page">
    <div class="page-header">
      <h2>{{ pageTitle }}</h2>
      <el-input
        v-model="searchKeyword"
        placeholder="搜索拍品名称或描述"
        style="width: 300px"
        clearable
        @clear="searchItems"
        @keyup.enter="searchItems"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
    </div>

    <el-row :gutter="20" v-if="items.length > 0">
      <el-col :span="6" v-for="item in filteredItems" :key="item.id">
        <el-card class="item-card" :body-style="{ padding: '0' }">
          <div class="item-image">
            <img :src="item.imageUrl || 'data:image/svg+xml,<svg xmlns=%22http://www.w3.org/2000/svg%22 width=%22300%22 height=%22200%22><rect fill=%22%23f0f0f0%22 width=%22300%22 height=%22200%22/><text x=%22150%22 y=%22100%22 text-anchor=%22middle%22 dy=%22.3em%22 fill=%22%23999%22>暂无图片</text></svg>'" 
                 :alt="item.name" />
            <div class="item-status" :class="item.status.toLowerCase()">
              {{ getStatusText(item.status) }}
            </div>
          </div>
          <div class="item-content">
            <h3 class="item-name" @click="goToDetail(item.id)">{{ item.name }}</h3>
            <p class="item-desc">{{ item.description?.substring(0, 50) || '暂无描述' }}{{ item.description?.length > 50 ? '...' : '' }}</p>
            <div class="item-price">
              <div class="price-row">
                <span class="price-label">起拍价:</span>
                <span class="price-value small">¥{{ item.startPrice?.toLocaleString() }}</span>
              </div>
              <div class="price-row">
                <span class="price-label">当前价:</span>
                <span class="price-value">¥{{ item.currentPrice?.toLocaleString() }}</span>
              </div>
              <div class="price-row">
                <span class="price-label">加价幅度:</span>
                <span class="price-value small">¥{{ item.incrementPrice?.toLocaleString() || '100' }}</span>
              </div>
            </div>
            <div class="item-time" v-if="item.startTime || item.endTime">
              <div class="time-row" v-if="item.status === 'ONGOING' && item.endTime">
                <el-icon><Timer /></el-icon>
                <span class="time-label">剩余时间:</span>
                <span class="time-value countdown">{{ formatRemainingTime(item.endTime) }}</span>
              </div>
              <div class="time-row" v-else-if="item.status === 'PUBLISHED' && item.startTime">
                <el-icon><Calendar /></el-icon>
                <span class="time-label">开始时间:</span>
                <span class="time-value">{{ formatDateTime(item.startTime) }}</span>
              </div>
              <div class="time-row" v-else-if="item.endTime">
                <el-icon><Clock /></el-icon>
                <span class="time-label">结束时间:</span>
                <span class="time-value">{{ formatDateTime(item.endTime) }}</span>
              </div>
            </div>
            <el-button 
              type="primary" 
              block 
              @click="goToDetail(item.id)"
              :disabled="item.status === 'DRAFT' || item.status === 'CANCELLED'"
            >
              {{ getActionText(item.status) }}
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-empty v-else description="暂无拍品数据">
      <el-button type="primary" @click="loadItems">刷新页面</el-button>
    </el-empty>
  </div>
</template>

<script>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import { itemApi } from '../api'

export default {
  name: 'AuctionList',
  setup() {
    const route = useRoute()
    const items = ref([])
    const searchKeyword = ref('')
    let timerInterval = null
    
    const pageTitle = computed(() => {
      const titles = {
        'ongoing': '正在拍卖',
        'upcoming': '即将开始',
        'ended': '已结束'
      }
      return titles[route.meta.status] || '拍卖大厅'
    })
    
    const filteredItems = computed(() => {
      if (!searchKeyword.value) {
        return items.value
      }
      const keyword = searchKeyword.value.toLowerCase()
      return items.value.filter(item => 
        item.name?.toLowerCase().includes(keyword) || 
        item.description?.toLowerCase().includes(keyword)
      )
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
    
    const getActionText = (status) => {
      const actionMap = {
        'DRAFT': '暂未上架',
        'PUBLISHED': '即将开始',
        'ONGOING': '立即出价',
        'ENDED': '查看详情',
        'SOLD': '查看详情',
        'CANCELLED': '已取消'
      }
      return actionMap[status] || '查看详情'
    }
    
    const formatDateTime = (date) => {
      if (!date) return ''
      const d = new Date(date)
      return d.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    }
    
    const formatRemainingTime = (endTime) => {
      if (!endTime) return ''
      const end = new Date(endTime)
      const now = new Date()
      const diff = end - now
      
      if (diff <= 0) return '已结束'
      
      const days = Math.floor(diff / (1000 * 60 * 60 * 24))
      const hours = Math.floor((diff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60))
      const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60))
      const seconds = Math.floor((diff % (1000 * 60)) / 1000)
      
      if (days > 0) {
        return `${days}天 ${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`
      }
      return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`
    }
    
    const goToDetail = (id) => {
      window.location.href = `/auctions/${id}`
    }
    
    const searchItems = () => {
    }
    
    const loadItems = async () => {
      try {
        let response
        switch (route.meta.status) {
          case 'ongoing':
            response = await itemApi.getOngoing()
            break
          case 'upcoming':
            response = await itemApi.getUpcoming()
            break
          case 'ended':
            response = await itemApi.getEnded()
            break
          default:
            response = await itemApi.getAll()
        }
        items.value = response.data || []
      } catch (error) {
        console.error('Failed to load items:', error)
      }
    }
    
    onMounted(() => {
      loadItems()
      
      timerInterval = setInterval(() => {
        items.value = [...items.value]
      }, 1000)
    })
    
    onUnmounted(() => {
      if (timerInterval) {
        clearInterval(timerInterval)
      }
    })
    
    return {
      items,
      searchKeyword,
      pageTitle,
      filteredItems,
      getStatusText,
      getActionText,
      formatDateTime,
      formatRemainingTime,
      goToDetail,
      searchItems,
      loadItems
    }
  }
}
</script>

<style scoped>
.auction-list-page {
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
}

.page-header h2 {
  font-size: 24px;
  color: #303133;
  margin: 0;
}

.item-card {
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s ease;
  margin-bottom: 20px;
}

.item-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.15);
}

.item-image {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.item-status {
  position: absolute;
  top: 10px;
  right: 10px;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  color: white;
}

.item-status.ongoing {
  background: #f56c6c;
  animation: pulse 2s infinite;
}

.item-status.published {
  background: #409eff;
}

.item-status.ended, .item-status.sold {
  background: #67c23a;
}

.item-status.cancelled {
  background: #909399;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.7; }
}

.item-content {
  padding: 15px;
}

.item-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  cursor: pointer;
}

.item-name:hover {
  color: #409eff;
}

.item-desc {
  font-size: 13px;
  color: #909399;
  margin-bottom: 12px;
  height: 18px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-price {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 10px;
  margin-bottom: 10px;
}

.price-row {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-bottom: 5px;
}

.price-row:last-child {
  margin-bottom: 0;
}

.price-label {
  font-size: 13px;
  color: #909399;
}

.price-value {
  font-size: 18px;
  font-weight: 700;
  color: #f56c6c;
}

.price-value.small {
  font-size: 14px;
}

.item-time {
  margin-bottom: 12px;
}

.time-row {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 13px;
}

.time-label {
  color: #909399;
}

.time-value {
  color: #303133;
  font-weight: 500;
}

.time-value.countdown {
  color: #f56c6c;
  font-weight: 700;
}
</style>
