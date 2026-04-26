<template>
  <div class="docker-images-container p-6 bg-gray-50 min-h-screen overflow-x-hidden">
    <el-card class="box-card">
      <template #header>
        <div class="card-header flex justify-between items-center">
          <span class="text-lg font-bold">Docker 镜像列表</span>
          <div class="flex items-center space-x-4">
            <el-input 
              v-model="searchQuery" 
              placeholder="输入镜像ID或名称进行查找" 
              clearable
              class="w-64"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            
          </div>
        </div>
      </template>

      <div v-if="loading" class="text-center py-10">
        <div class="el-loading-spinner">
          <svg viewBox="25 25 50 50" class="circular">
            <circle cx="50" cy="50" r="20" fill="none" class="path"></circle>
          </svg>
        </div>
        <p class="text-gray-500 mt-4">正在从后端获取数据，请稍候...</p>
      </div>

      <div v-else class="table-container overflow-x-auto rounded-lg shadow-md">
        <el-table 
          :data="pagedAndFilteredImages" 
          style="min-width: 1200px;" 
          class="rounded-lg shadow-md"
          stripe 
          border
        >
          <el-table-column 
            prop="Id" 
            label="ID" 
            width="120"
            resizable
            class-name="font-mono text-xs"
          >
            <template #default="scope">
              <el-tooltip :content="scope.row.Id" placement="top">
                <span>{{ scope.row.Id.substring(0, 10) }}...</span>
              </el-tooltip>
            </template>
          </el-table-column>
          
          <el-table-column 
            prop="Names" 
            label="名称" 
            width="200"
            resizable
            class-name="font-medium"
          >
            <template #default="scope">
              <el-tag
                v-for="name in scope.row.Names"
                :key="name"
                type="info"
                effect="plain"
                class="mr-1 mb-1"
              >
                {{ name }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column 
            prop="Image" 
            label="镜像" 
            width="250"
            resizable
            class-name="font-medium"
          />

          <el-table-column 
            prop="ImageID" 
            label="镜像ID" 
            width="120"
            resizable
            class-name="font-mono text-xs"
          >
            <template #default="scope">
              <el-tooltip :content="scope.row.ImageID" placement="top">
                <span>{{ scope.row.ImageID ? scope.row.ImageID.substring(0, 10) + '...' : '' }}</span>
              </el-tooltip>
            </template>
          </el-table-column>

          <el-table-column 
            prop="Status" 
            label="运行状态" 
            width="150" 
            resizable
          />

          <el-table-column 
            prop="Web" 
            label="网络" 
            width="200"
            resizable
          >
            <template #default="scope">
              <div 
                v-for="port in scope.row.Ports" 
                :key="port.PrivatePort" 
                class="flex flex-col border-b border-gray-200 py-1 last:border-b-0"
              >
                <div class="flex items-center">
                  <span class="w-1/4 text-xs font-bold text-gray-500">IP:</span>
                  <el-tag type="info" size="small">{{ port.IP }}</el-tag>
                </div>
                <div class="flex items-center">
                  <span class="w-1/4 text-xs font-bold text-gray-500">私有端口:</span>
                  <el-tag type="success" size="small">{{ port.PrivatePort }}</el-tag>
                </div>
                <div class="flex items-center">
                  <span class="w-1/4 text-xs font-bold text-gray-500">公共端口:</span>
                  <el-tag type="success" size="small">{{ port.PublicPort }}</el-tag>
                </div>
                <div class="flex items-center">
                  <span class="w-1/4 text-xs font-bold text-gray-500">类型:</span>
                  <el-tag type="warning" size="small">{{ port.Type }}</el-tag>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column 
            prop="Labels" 
            label="标签" 
            width="200"
            resizable
          >
            <template #default="scope">
              <el-tag
                v-for="(value, key) in scope.row.Labels"
                :key="key"
                type="warning"
                effect="plain"
                class="mr-1 mb-1"
              >
                {{ key }}: {{ value }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column 
            prop="State" 
            label="状态" 
            width="100"
            resizable
          />

          <el-table-column 
            fixed="right" 
            label="操作" 
            width="100"
          >
            <template #default="scope">
              <el-button type="info" size="small" @click="showDetails(scope.row)">
                启动镜像
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>



      <div class = "containerflex">
        <div v-if="filteredImages.length > 0" class="pagination-container mt-4 flex justify-center">
          <el-pagination
            background
            layout="prev, pager, next, total"
            :total="filteredImages.length"
            :page-size="pageSize"
            v-model:current-page="currentPage"
            @current-change="handlePageChange"
          />
        </div>
      
        
        <el-button 
          type="primary" 
          :loading="loading" 
          @click="fetchImages" 
          class="transition-all duration-300 transform hover:scale-105"
        >
          {{ loading ? '查询中...' : '刷新镜像' }}
        </el-button>
      
      </div>

      <el-empty 
        v-if="!loading && filteredImages.length === 0" 
        description="未找到任何镜像数据"
      />
    </el-card>

    <el-dialog 
        v-model="dialogVisible" 
        title="启动镜像" 
        width="60%"
        >
        <el-form 
            v-if="selectedImage" 
            label-width="120px" 
            class="dialog-form"
        >
            <el-form-item label="镜像名称">
            <el-input v-model="selectedImage.imageName" />
            </el-form-item>
            <el-form-item label="容器名称">
            <el-input v-model="selectedImage.containerName" />
            </el-form-item>
            <el-form-item label="公共端口">
            <el-input-number v-model="selectedImage.publicPort" :min="1" :max="65535" />
            </el-form-item>
            <el-form-item label="私有端口">
            <el-input-number v-model="selectedImage.privatePort" :min="1" :max="65535" />
            </el-form-item>
        </el-form>

        <template #footer>
            <span class="dialog-footer">
            <el-button @click="dialogVisible = false">取消</el-button>
            <el-button type="primary" @click="startContainer">启动</el-button>
            </span>
        </template>
        </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import axios from 'axios';
import { ElMessage, ElPagination } from 'element-plus';
import { Search } from '@element-plus/icons-vue';

import 'element-plus/es/components/table/style/css';
import 'element-plus/es/components/card/style/css';
import 'element-plus/es/components/button/style/css';
import 'element-plus/es/components/tag/style/css';
import 'element-plus/es/components/tooltip/style/css';
import 'element-plus/es/components/loading/style/css';
import 'element-plus/es/components/empty/style/css';
import 'element-plus/es/components/dialog/style/css';
import 'element-plus/es/components/pagination/style/css';
import 'element-plus/es/components/input/style/css'; 
import 'element-plus/es/components/icon/style/css';  

const selectedImage = ref(null);

const loading = ref(false);
const imagesData = ref([]);
const dialogVisible = ref(false);
const selectedContainer = ref(null);

const searchQuery = ref('');//search

const currentPage = ref(1);//page
const pageSize = ref(5);

const filteredImages = computed(() => {
  if (!searchQuery.value) {
    return imagesData.value;
  }
  const query = searchQuery.value.toLowerCase();
  return imagesData.value.filter(item => 
    (item.Id && item.Id.toLowerCase().includes(query)) ||
    (item.Names && item.Names.some(name => name.toLowerCase().includes(query))) ||
    (item.Image && item.Image.toLowerCase().includes(query))
  );
});

// 计算属性，用于处理分页后的筛选数据
const pagedAndFilteredImages = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return filteredImages.value.slice(start, end);
});

// 处理页码改变事件
const handlePageChange = (newPage) => {
  currentPage.value = newPage;
};

// 在组件挂载后自动加载数据
onMounted(() => {
  fetchImages();
});

/**
 * 格式化创建时间的时间戳
 */
function formatCreatedTime(timestamp) {
  if (!timestamp) return 'N/A';
  const date = new Date(timestamp * 1000);
  return date.toLocaleString();
}

/**
 * 格式化字节大小
 */
function formatBytes(bytes) {
  if (bytes === null || bytes === undefined) return 'N/A';
  if (bytes === 0) return '0 B';
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB'];
  const i = parseInt(Math.floor(Math.log(bytes) / Math.log(1024)), 10);
  if (i === 0) return `${bytes} ${sizes[i]}`;
  return `${(bytes / (1024 ** i)).toFixed(1)} ${sizes[i]}`;
}

/**
 * 异步获取 Docker 镜像列表
 */
const fetchImages = async () => {
  loading.value = true;
  imagesData.value = [];
  try {
    const response = await axios.get('/docker/images');
    if (response.data && Array.isArray(response.data)) {
      imagesData.value = response.data;
      ElMessage.success('镜像数据获取成功！');
      currentPage.value = 1; // 重新获取数据后，重置回第一页
    } else {
      console.error('失败:', response);
      ElMessage.warning('后端返回数据格式不正确');
    }
  } catch (error) {
    console.error('获取镜像数据失败:', error);
    ElMessage.error(`获取数据失败: ${error.message}`);
  } finally {
    loading.value = false;
  }
};

/**
 * 点击“启动镜像”按钮，打开对话框并设置选中的容器数据
 */
const showDetails = (row) => {
  // 从行数据中提取所需的信息
  const imageTag = row.Image || (row.Names && row.Names[0]);
  const publicPort = row.Ports?.[0]?.PublicPort || null;
  const privatePort = row.Ports?.[0]?.PrivatePort || null;

  // 初始化 selectedImage 对象，containerName 为空字符串
  selectedImage.value = {
    imageName: imageTag, // 完整的镜像名称，包含 tag
    containerName: '',
    publicPort: publicPort,
    privatePort: privatePort
  };

  dialogVisible.value = true;
};

/**
 * 发送请求启动镜像
 */
/**
 * 发送请求启动镜像
 */
const startContainer = async () => {
    if (!selectedImage.value) {
        ElMessage.error('启动数据不完整，请重新尝试。');
        return;
    }

    const { imageName, containerName, publicPort, privatePort } = selectedImage.value;

    if (!imageName || !containerName || !publicPort || !privatePort) {
        ElMessage.error('镜像名称、容器名称或端口不能为空。');
        return;
    }

    const payload = {
        dockerImages: [{
            imageName: imageName,
            containerName: containerName,
            hostPort: publicPort,
            containerPort: privatePort
        }]
    };
    
    // 显示加载中提示
    const loadingMessage = ElMessage.info({
        message: '正在启动容器，请稍候...',
        duration: 0,
        icon: 'Loading',
    });

    try {
        const response = await axios.post('/docker/start', payload);

        if (response.data) {
            ElMessage.success('容器启动成功！');
            fetchImages();//刷新数据
        } else {
            ElMessage.warning('容器启动失败，请检查后端日志。');
        }

    } catch (error) {
        console.error('启动容器失败:', error);
        const errorMessage = error.response?.data?.message || '容器启动失败，请检查网络或后端服务。';
        ElMessage.error(errorMessage);
    } finally {
        loadingMessage.close();
        dialogVisible.value = false;//关闭
    }
};

</script>

<style scoped>
.docker-images-container {
  font-family: 'Inter', sans-serif;
}
.box-card {
  border-radius: 12px;
}
.table-container {
  width: 100%;
}
.detail-list {
  list-style: none;
  padding: 0;
  max-height: 500px;
  overflow-y: auto;
}
.detail-item {
  line-height: 1.6;
  padding: 8px 0;
  border-bottom: 1px dashed #e4e7ed;
  word-wrap: break-word;
  word-break: break-all;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center; /* 垂直居中 */
}
.containerflex {
  display: flex;
  justify-content: space-between;
  align-items: center; /* 垂直居中 */
  margin-top: 20px;
}
</style>