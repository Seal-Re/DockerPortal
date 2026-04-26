<template>
  <div class="content-card">
    <div v-if="loading" class="loading-state">加载中...</div>
    <div v-else-if="!pageContent || Object.keys(pageContent).length === 0">
      <p>没有找到可用的配置信息。</p>
    </div>
    <div v-else class="content-wrapper">
      <h1 class="imageName">镜像名 {{ pageContent.imageName }}</h1>

      <div class="main-content-row">
        <div v-if="pageContent.url" class="iframe-container">
          <p class="interConfig">访问地址：{{ pageContent.url }}</p>
          <iframe
            :src="pageContent.url"
            class="responsive-iframe"
            frameborder="0">
          </iframe>
        </div>

        <div v-if="parsedOpenApiDoc" class="api-doc-container">
          <hr/>
          <h2 class="title">OpenAPI 文档</h2>
          <ApiDocViewer :api-doc-json="parsedOpenApiDoc" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue';
import axios from 'axios';
import { ElMessage } from 'element-plus';
import ApiDocViewer from '@/components/ApiDocViewer.vue';

const props = defineProps({
  id: String,
});

const pageContent = ref({});
const parsedOpenApiDoc = ref(null);
const loading = ref(true);

const fetchConfigs = async (id) => {
  loading.value = true;
  pageContent.value = {};
  parsedOpenApiDoc.value = null;
  try {
    const response = await axios.get("/docker/getConfig", {
      params: {
        imageId: id,
      }
    });
    if (response.data) {
      if (typeof response.data.interConfig === 'string') {
        try {
          parsedOpenApiDoc.value = JSON.parse(response.data.interConfig);
        } catch (e) {
          console.error("无法解析 interConfig 为 JSON:", e);
        }
      }

      if (response.data.url && !response.data.url.startsWith('http')) {
        response.data.url = `https://${response.data.url}`;
      }

      pageContent.value = response.data;
      console.log(response.data);
      ElMessage.success('配置获取成功！');
    } else {
      console.error('失败:', response);
      ElMessage.warning('后端返回数据为空或格式不正确');
    }
  } catch (error) {
    console.error('获取配置失败:', error);
    ElMessage.error(`获取配置失败: ${error.message}`);
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  if (props.id) {
    fetchConfigs(props.id);
  }
});

watch(() => props.id, (newId) => {
  if (newId) {
    fetchConfigs(newId);
  }
});
</script>

<style scoped>
.content-card {
  width: 100%;
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
  height:100%;
  box-sizing: border-box;
}

.content-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.loading-state,
.no-content-state {
  text-align: center;
  margin-top: 50px;
}

.main-content-row {
  display: flex;
  flex: 1;
  gap: 20px;
  overflow: hidden;
}

.imageName {
  font-size: 2em;
  text-align: center;
  color: #333;
  margin-bottom: 10px;
  padding: 15px 20px;
  background-color: #dad9d9;
  border-radius: 8px; 
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1); 
  flex-shrink: 0;
}

.interConfig {
  color: #333;
  margin-bottom: 10px;
  padding: 5px 20px;
  background-color: #f3f3f3;
  border-radius: 10px; 
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1); 
  flex-shrink: 0;
}

.iframe-container {
  flex: 3;
  display: flex;
  flex-direction: column;
  min-width: 400px;
}

.responsive-iframe {
  flex: 1;
  aspect-ratio:4 / 3;
  width: 100%;
}

.api-doc-container {
  flex: 2;
  overflow-y: auto; /* 允许垂直滚动 */
  padding-left: 20px;
  box-shadow: -2px 0 5px rgba(0, 0, 0, 0.1);
}


.title {
  color: #333;
  font-size: 24px;
  margin-bottom: 10px;
  text-align: center;
}
</style>