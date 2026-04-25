<template>
  <div class="item-management-page">
    <div class="page-header">
      <h2>拍品管理</h2>
      <el-button type="primary" @click="goToCreate">
        <el-icon><Plus /></el-icon>
        新增拍品
      </el-button>
    </div>

    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm">
        <el-form-item label="状态">
          <el-select v-model="filterForm.status" placeholder="全部状态" clearable @change="loadItems">
            <el-option label="草稿" value="DRAFT" />
            <el-option label="已发布" value="PUBLISHED" />
            <el-option label="拍卖中" value="ONGOING" />
            <el-option label="已结束" value="ENDED" />
            <el-option label="已成交" value="SOLD" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input 
            v-model="filterForm.keyword" 
            placeholder="搜索拍品名称" 
            clearable
            @clear="loadItems"
            @keyup.enter="loadItems"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadItems">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table :data="items" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="拍品信息" min-width="200">
          <template #default="scope">
            <div class="item-info-cell">
              <div class="item-thumbnail">
                <img :src="scope.row.imageUrl || 'data:image/svg+xml,<svg xmlns=%22http://www.w3.org/2000/svg%22 width=%2260%22 height=%2260%22><rect fill=%22%23f0f0f0%22 width=%2260%22 height=%2260%22/><text x=%2230%22 y=%2232%22 text-anchor=%22middle%22 dy=%22.3em%22 fill=%22%23999%22 font-size=%2212%22>暂无</text></svg>'" 
                     :alt="scope.row.name" />
              </div>
              <div class="item-detail">
                <div class="item-name">{{ scope.row.name }}</div>
                <div class="item-desc">{{ scope.row.description?.substring(0, 30) }}...</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="起拍价" width="120">
          <template #default="scope">
            <span class="price">¥{{ scope.row.startPrice?.toLocaleString() }}</span>
          </template>
        </el-table-column>
        <el-table-column label="当前价" width="120">
          <template #default="scope">
            <span class="price highlight">¥{{ scope.row.currentPrice?.toLocaleString() }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)" size="small">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="拍卖时间" width="250">
          <template #default="scope">
            <div class="time-info">
              <div class="time-row">
                <span class="time-label">开始:</span>
                <span>{{ formatDateTime(scope.row.startTime) }}</span>
              </div>
              <div class="time-row">
                <span class="time-label">结束:</span>
                <span>{{ formatDateTime(scope.row.endTime) }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="scope">
            <el-button 
              type="primary" 
              link 
              size="small"
              @click="goToEdit(scope.row.id)"
            >
              编辑
            </el-button>
            <el-button 
              type="primary" 
              link 
              size="small"
              :disabled="scope.row.status !== 'DRAFT'"
              @click="handlePublish(scope.row)"
            >
              发布
            </el-button>
            <el-button 
              type="success" 
              link 
              size="small"
              :disabled="scope.row.status !== 'PUBLISHED'"
              @click="handleStart(scope.row)"
            >
              开始
            </el-button>
            <el-button 
              type="warning" 
              link 
              size="small"
              :disabled="scope.row.status !== 'ONGOING'"
              @click="handleEnd(scope.row)"
            >
              结束
            </el-button>
            <el-button 
              type="danger" 
              link 
              size="small"
              :disabled="scope.row.status === 'ONGOING'"
              @click="handleDelete(scope.row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { itemApi } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'ItemManagement',
  setup() {
    const router = useRouter()
    const items = ref([])
    const loading = ref(false)
    
    const filterForm = reactive({
      status: '',
      keyword: ''
    })
    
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
      if (!date) return '-'
      const d = new Date(date)
      return d.toLocaleString('zh-CN', {
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    }
    
    const goToCreate = () => {
      router.push('/admin/items/create')
    }
    
    const goToEdit = (id) => {
      router.push(`/admin/items/${id}/edit`)
    }
    
    const loadItems = async () => {
      loading.value = true
      try {
        const response = await itemApi.getAll()
        let data = response.data || []
        
        if (filterForm.status) {
          data = data.filter(item => item.status === filterForm.status)
        }
        
        if (filterForm.keyword) {
          const keyword = filterForm.keyword.toLowerCase()
          data = data.filter(item => 
            item.name?.toLowerCase().includes(keyword) ||
            item.description?.toLowerCase().includes(keyword)
          )
        }
        
        items.value = data
      } catch (error) {
        ElMessage.error('加载拍品列表失败')
      } finally {
        loading.value = false
      }
    }
    
    const resetFilter = () => {
      filterForm.status = ''
      filterForm.keyword = ''
      loadItems()
    }
    
    const handlePublish = async (row) => {
      try {
        await ElMessageBox.confirm('确定要发布该拍品吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        await itemApi.publish(row.id)
        ElMessage.success('发布成功')
        loadItems()
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(error.message || '发布失败')
        }
      }
    }
    
    const handleStart = async (row) => {
      try {
        await ElMessageBox.confirm('确定要开始该拍卖吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        await itemApi.start(row.id)
        ElMessage.success('拍卖已开始')
        loadItems()
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(error.message || '操作失败')
        }
      }
    }
    
    const handleEnd = async (row) => {
      try {
        await ElMessageBox.confirm('确定要结束该拍卖吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        await itemApi.end(row.id)
        ElMessage.success('拍卖已结束')
        loadItems()
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(error.message || '操作失败')
        }
      }
    }
    
    const handleDelete = async (row) => {
      try {
        await ElMessageBox.confirm('确定要删除该拍品吗？此操作不可恢复。', '警告', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'error'
        })
        
        await itemApi.delete(row.id)
        ElMessage.success('删除成功')
        loadItems()
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(error.message || '删除失败')
        }
      }
    }
    
    onMounted(() => {
      loadItems()
    })
    
    return {
      items,
      loading,
      filterForm,
      getStatusText,
      getStatusTagType,
      formatDateTime,
      goToCreate,
      goToEdit,
      loadItems,
      resetFilter,
      handlePublish,
      handleStart,
      handleEnd,
      handleDelete
    }
  }
}
</script>

<style scoped>
.item-management-page {
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 22px;
  margin: 0;
  color: #303133;
}

.filter-card {
  margin-bottom: 20px;
}

.item-info-cell {
  display: flex;
  align-items: center;
  gap: 12px;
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
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.item-name {
  font-weight: 600;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-desc {
  font-size: 12px;
  color: #909399;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.price {
  font-weight: 500;
  color: #303133;
}

.price.highlight {
  color: #f56c6c;
  font-weight: 600;
}

.time-info {
  font-size: 12px;
}

.time-row {
  display: flex;
  gap: 4px;
}

.time-label {
  color: #909399;
}
</style>
