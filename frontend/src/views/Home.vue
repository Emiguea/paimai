<template>
  <div class="home-page">
    <el-row :gutter="20">
      <el-col :span="24">
        <div class="banner">
          <div class="banner-content">
            <h1>在线拍卖平台</h1>
            <p>参与公平、透明的在线竞拍活动，发现更多优质拍品</p>
            <el-button type="primary" size="large" @click="$router.push('/auctions/ongoing')">
              立即参与拍卖
              <el-icon><ArrowRight /></el-icon>
            </el-button>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon"><el-icon :size="40"><TrendCharts /></el-icon></div>
          <div class="stat-info">
            <div class="stat-number">{{ stats.ongoing }}</div>
            <div class="stat-label">正在拍卖</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon"><el-icon :size="40"><Calendar /></el-icon></div>
          <div class="stat-info">
            <div class="stat-number">{{ stats.upcoming }}</div>
            <div class="stat-label">即将开始</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon"><el-icon :size="40"><Checked /></el-icon></div>
          <div class="stat-info">
            <div class="stat-number">{{ stats.ended }}</div>
            <div class="stat-label">已成交</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon"><el-icon :size="40"><User /></el-icon></div>
          <div class="stat-info">
            <div class="stat-number">{{ stats.users }}</div>
            <div class="stat-label">活跃用户</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="featured-row">
      <el-col :span="24">
        <div class="section-header">
          <h2><el-icon><Fire /></el-icon> 热门拍卖</h2>
          <el-button link @click="$router.push('/auctions/ongoing')">
            查看更多 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
        <el-row :gutter="20">
          <el-col :span="6" v-for="item in featuredItems" :key="item.id">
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
                <div class="item-price">
                  <span class="price-label">当前价:</span>
                  <span class="price-value">¥{{ item.currentPrice?.toLocaleString() }}</span>
                </div>
                <div class="item-timer" v-if="item.status === 'ONGOING' && item.endTime">
                  <el-icon><Timer /></el-icon>
                  <span>{{ formatRemainingTime(item.endTime) }}</span>
                </div>
                <el-button type="primary" block @click="goToDetail(item.id)">
                  立即出价
                </el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, onMounted, onUnmounted } from 'vue'
import { itemApi } from '../api'

export default {
  name: 'Home',
  setup() {
    const stats = ref({
      ongoing: 0,
      upcoming: 0,
      ended: 0,
      users: 128
    })
    
    const featuredItems = ref([])
    let timerInterval = null
    
    const getStatusText = (status) => {
      const statusMap = {
        'DRAFT': '草稿',
        'PUBLISHED': '已发布',
        'ONGOING': '拍卖中',
        'ENDED': '已结束',
        'SOLD': '已成交',
        'CANCELLED': '已取消'
      }
      return statusMap[status] || status
    }
    
    const formatRemainingTime = (endTime) => {
      if (!endTime) return ''
      const end = new Date(endTime)
      const now = new Date()
      const diff = end - now
      
      if (diff <= 0) return '已结束'
      
      const hours = Math.floor(diff / (1000 * 60 * 60))
      const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60))
      const seconds = Math.floor((diff % (1000 * 60)) / 1000)
      
      return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`
    }
    
    const goToDetail = (id) => {
      window.location.href = `/auctions/${id}`
    }
    
    const loadData = async () => {
      try {
        const [ongoingRes, upcomingRes, endedRes] = await Promise.all([
          itemApi.getOngoing(),
          itemApi.getUpcoming(),
          itemApi.getEnded()
        ])
        
        stats.value.ongoing = ongoingRes.data?.length || 0
        stats.value.upcoming = upcomingRes.data?.length || 0
        stats.value.ended = endedRes.data?.filter(i => i.status === 'SOLD').length || 0
        
        featuredItems.value = [...(ongoingRes.data || [])].slice(0, 4)
      } catch (error) {
        console.error('Failed to load data:', error)
      }
    }
    
    onMounted(() => {
      loadData()
      
      timerInterval = setInterval(() => {
        featuredItems.value = [...featuredItems.value]
      }, 1000)
    })
    
    onUnmounted(() => {
      if (timerInterval) {
        clearInterval(timerInterval)
      }
    })
    
    return {
      stats,
      featuredItems,
      getStatusText,
      formatRemainingTime,
      goToDetail
    }
  }
}
</script>

<style scoped>
.home-page {
  max-width: 1400px;
  margin: 0 auto;
}

.banner {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 60px 40px;
  text-align: center;
  color: white;
  margin-bottom: 30px;
}

.banner h1 {
  font-size: 42px;
  margin-bottom: 15px;
  font-weight: 700;
}

.banner p {
  font-size: 18px;
  margin-bottom: 30px;
  opacity: 0.9;
}

.stats-row {
  margin-bottom: 30px;
}

.stat-card {
  text-align: center;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.stat-card .el-card__body {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 20px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.stat-info {
  text-align: left;
}

.stat-number {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.featured-row {
  margin-bottom: 30px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-header h2 {
  font-size: 22px;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 10px;
}

.item-card {
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s ease;
  cursor: pointer;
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
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  cursor: pointer;
}

.item-name:hover {
  color: #409eff;
}

.item-price {
  display: flex;
  align-items: baseline;
  gap: 5px;
  margin-bottom: 10px;
}

.price-label {
  font-size: 14px;
  color: #909399;
}

.price-value {
  font-size: 20px;
  font-weight: 700;
  color: #f56c6c;
}

.item-timer {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 14px;
  color: #f56c6c;
  margin-bottom: 15px;
  font-weight: 600;
}
</style>
