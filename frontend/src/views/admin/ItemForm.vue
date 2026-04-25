<template>
  <div class="item-form-page">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item @click="$router.push('/')">首页</el-breadcrumb-item>
      <el-breadcrumb-item @click="$router.push('/admin/items')">拍品管理</el-breadcrumb-item>
      <el-breadcrumb-item>{{ isEdit ? '编辑拍品' : '新增拍品' }}</el-breadcrumb-item>
    </el-breadcrumb>

    <el-card>
      <template #header>
        <div class="card-header">
          <h3>{{ isEdit ? '编辑拍品' : '新增拍品' }}</h3>
        </div>
      </template>

      <el-form 
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        label-position="left"
        style="max-width: 800px;"
      >
        <el-form-item label="拍品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入拍品名称" maxlength="100" />
        </el-form-item>

        <el-form-item label="拍品描述" prop="description">
          <el-input 
            v-model="form.description" 
            type="textarea"
            :rows="5"
            placeholder="请输入拍品详细描述"
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="起拍价格" prop="startPrice">
          <el-input-number 
            v-model="form.startPrice" 
            :min="0"
            :precision="0"
            style="width: 100%"
            placeholder="请输入起拍价格"
          />
          <div class="form-tip">起拍价格必须大于0，单位：元</div>
        </el-form-item>

        <el-form-item label="加价幅度" prop="incrementPrice">
          <el-input-number 
            v-model="form.incrementPrice" 
            :min="0"
            :precision="0"
            style="width: 100%"
            placeholder="请输入加价幅度（默认100元）"
          />
          <div class="form-tip">每次出价的最低加价幅度，默认100元</div>
        </el-form-item>

        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            placeholder="选择开始时间"
            style="width: 100%"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DDTHH:mm:ss"
          />
          <div class="form-tip">不填则立即开始</div>
        </el-form-item>

        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            placeholder="选择结束时间"
            style="width: 100%"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DDTHH:mm:ss"
          />
          <div class="form-tip">请设置拍卖结束时间</div>
        </el-form-item>

        <el-form-item label="图片链接" prop="imageUrl">
          <el-input v-model="form.imageUrl" placeholder="请输入图片URL" />
          <div class="image-preview" v-if="form.imageUrl">
            <img :src="form.imageUrl" alt="预览" />
          </div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="submitForm" :loading="submitting">
            {{ isEdit ? '保存修改' : '提交拍品' }}
          </el-button>
          <el-button @click="resetForm">重置</el-button>
          <el-button @click="goBack">返回</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { itemApi } from '../../api'
import userStore from '../../store/userStore'
import { ElMessage } from 'element-plus'

export default {
  name: 'ItemForm',
  setup() {
    const route = useRoute()
    const router = useRouter()
    
    const formRef = ref(null)
    const submitting = ref(false)
    
    const isEdit = computed(() => !!route.params.id)
    
    const form = reactive({
      name: '',
      description: '',
      startPrice: 0,
      incrementPrice: 100,
      startTime: null,
      endTime: null,
      imageUrl: ''
    })
    
    const rules = {
      name: [
        { required: true, message: '请输入拍品名称', trigger: 'blur' },
        { min: 2, max: 100, message: '名称长度在2到100个字符', trigger: 'blur' }
      ],
      description: [
        { required: true, message: '请输入拍品描述', trigger: 'blur' },
        { min: 10, max: 2000, message: '描述长度在10到2000个字符', trigger: 'blur' }
      ],
      startPrice: [
        { required: true, message: '请输入起拍价格', trigger: 'blur' },
        { type: 'number', min: 1, message: '起拍价格必须大于0', trigger: 'blur' }
      ],
      endTime: [
        { required: true, message: '请选择结束时间', trigger: 'change' }
      ]
    }
    
    const loadItem = async () => {
      if (!isEdit.value) return
      
      try {
        const response = await itemApi.getById(route.params.id)
        const data = response.data
        
        form.name = data.name || ''
        form.description = data.description || ''
        form.startPrice = data.startPrice || 0
        form.incrementPrice = data.incrementPrice || 100
        form.startTime = data.startTime || null
        form.endTime = data.endTime || null
        form.imageUrl = data.imageUrl || ''
      } catch (error) {
        ElMessage.error('加载拍品信息失败')
      }
    }
    
    const submitForm = async () => {
      if (!formRef.value) return
      
      let sellerId
      try {
        sellerId = userStore.requireUserId()
      } catch (e) {
        ElMessage.error(e.message || '请先登录')
        return
      }
      
      await formRef.value.validate(async (valid) => {
        if (!valid) return
        
        submitting.value = true
        try {
          const itemData = {
            ...form,
            sellerId: sellerId
          }
          
          if (isEdit.value) {
            await itemApi.update(route.params.id, itemData)
            ElMessage.success('修改成功')
          } else {
            await itemApi.create(itemData)
            ElMessage.success('创建成功')
          }
          
          router.push('/admin/items')
        } catch (error) {
          ElMessage.error(error.response?.data || '操作失败')
        } finally {
          submitting.value = false
        }
      })
    }
    
    const resetForm = () => {
      if (formRef.value) {
        formRef.value.resetFields()
      }
    }
    
    const goBack = () => {
      router.push('/admin/items')
    }
    
    onMounted(() => {
      loadItem()
    })
    
    return {
      formRef,
      submitting,
      isEdit,
      form,
      rules,
      submitForm,
      resetForm,
      goBack
    }
  }
}
</script>

<style scoped>
.item-form-page {
  max-width: 1000px;
  margin: 0 auto;
}

.breadcrumb {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h3 {
  margin: 0;
  font-size: 18px;
  color: #303133;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}

.image-preview {
  margin-top: 15px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  padding: 10px;
  max-width: 300px;
}

.image-preview img {
  max-width: 100%;
  max-height: 200px;
  object-fit: contain;
}
</style>
