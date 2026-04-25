<template>
  <div class="my-bids-page">
    <div class="page-header">
      <h2>我的竞价</h2>
      <el-tabs v-model="activeTab" @tab-click="loadBids">
        <el-tab-pane label="全部竞价" name="all" />
        <el-tab-pane label="进行中" name="active" />
        <el-tab-pane label="已胜出" name="won" />
        <el-tab-pane label="已出局" name="outbid" />
      </el-tabs>
    </div>

    <el-card v-if="bids.length > 0">
      <el-table :data="bids" stripe>
        <el-table-column label="拍品信息" min-width="250">
          <template #default="scope">
            <div class="item-info-cell" @click="goToAuction(scope.row.itemId)">
              <div class="item-thumbnail">
                <img :src="scope.row.item?.imageUrl || 'data:image/svg+xml,<svg xmlns=%22http://www.w3.org/2000/svg%22 width=%2260%22 height=%2260%22><rect fill=%22%23f0f0f0%22 width=%2260%22 height=%2260%22/><text x=%2230%22 y=%2232%22 text-anchor=%22middle%22 dy=%22.3em%22 fill=%22%23999%22>暂无</text></svg>'" 
                     :alt="scope.row.item?.name" />
              </div>
              <div class="item-detail">
                <div class="item-name">{{ scope.row.item?.name || '拍品 #' + scope.row.itemId }}</div>
                <div class="bid-time">出价时间: {{ formatDateTime(scope.row.bidTime) }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="出价金额" width="150">
          <template #default="scope">
            <span class="bid-amount">¥{{ scope.row.bidAmount?.toLocaleString() }}</span>
          </template>
        </el-table-column>
        <el-table-column label="出价状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)" size="small">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="当前价格" width="150">
          <template #default="scope">
            <span class="current-price">¥{{ scope.row.item?.currentPrice?.toLocaleString() || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="scope">
            <el-button 
              type="primary" 
              link 
              size="small"
              @click="goToAuction(scope.row.itemId)"
            >
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-empty v-else description="暂无竞价记录">
      <el-button type="primary" @click="$router.push('/auctions/ongoing')">
        去参与拍卖
      </el-button>
    </el-empty>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { bidApi, itemApi } from '../../api'
import userStore from '../../store/userStore'
import { ElMessage } from 'element-plus'

export default {
  name: 'MyBids',
  setup() {
    const router = useRouter()
    const bids = ref([])
    const activeTab = ref('all')
    const loading = ref(false)
    
    const getStatusText = (status) => {
      const statusMap = {
        'ACTIVE': '进行中',
        'OUTBID': '已出局',
        'WON': '已胜出',
        'CANCELLED': '已取消'
      }
      return statusMap[status] || status
    }
    
    const getStatusTagType = (status) => {
      const typeMap = {
        'ACTIVE': 'primary',
        'OUTBID': 'info',
        'WON': 'success',
        'CANCELLED': 'danger'
      }
      return typeMap[status] || 'info'
    }
    
    const formatDateTime = (date) => {
      if (!date) return '-'
      const d = new Date(date)
      return d.toLocaleString('zh-CN')
    }
    
    const goToAuction = (itemId) => {
      router.push(`/auctions/${itemId}`)
    }
    
    const loadBids = async () => {
      let bidderId
      try {
        bidderId = userStore.requireUserId()
      } catch (e) {
        ElMessage.error(e.message || '请先登录')
        return
      }
      
      loading.value = true
      try {
        const response = await bidApi.getByBidder(bidderId)
        let data = response.data || []
        
        if (activeTab.value !== 'all') {
          const statusMap = {
            'active': ['ACTIVE'],
            'won': ['WON'],
            'outbid': ['OUTBID']
          }
          const statuses = statusMap[activeTab.value] || []
          if (statuses.length > 0) {
            data = data.filter(bid => statuses.includes(bid.status))
          }
        }
        
        for (const bid of data) {
          try {
            const itemResponse = await itemApi.getById(bid.itemId)
            bid.item = itemResponse.data
          } catch (e) {
            console.error('Failed to load item for bid:', bid.id)
          }
        }
        
        bids.value = data
      } catch (error) {
        ElMessage.error('加载竞价记录失败')
      } finally {
        loading.value = false
      }
    }
    
    onMounted(() => {
      loadBids()
    })
    
    return {
      bids,
      activeTab,
      loading,
      getStatusText,
      getStatusTagType,
      formatDateTime,
      goToAuction,
      loadBids
    }
  }
}
</script>

<style scoped>
.my-bids-page {
  max-width: 1200px;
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

.item-info-cell {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
}

.item-info-cell:hover .item-name {
  color: #409eff;
}

.item-thumbnail {
  width: 60px;
  height: 60px;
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
  font-weight: 600;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color 0.3s ease;
}

.bid-time {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.bid-amount {
  font-size: 16px;
  font-weight: 600;
  color: #f56c6c;
}

.current-price {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
}
</style>
