<template>
  <div class="api-doc-viewer">
    <div v-if="!apiDocJson" class="loading-state">
      未加载文档，请传入 apiDocJson prop
    </div>
    <div v-else class="doc-content">
      <h1>{{ apiDocJson.info.title }}</h1>
      <p class="version">版本：{{ apiDocJson.info.version }}</p>

      <div v-for="(methods, url) in apiDocJson.paths" :key="url" class="path-section">
        <h2 class="path-url">{{ url }}</h2>
        <div v-for="(method, methodName) in methods" :key="methodName" class="method-card">
          <span :class="['method-badge', methodName]">{{ methodName.toUpperCase() }}</span>
          <p class="summary">{{ method.summary }}</p>

          <div v-if="method.parameters && method.parameters.length">
            <h4 class="params-header">参数：</h4>
            <ul class="params-list">
              <li v-for="(param, index) in method.parameters" :key="index">
                <strong>{{ param.name }}</strong> ({{ param.in }})：{{ param.description || '无描述' }}
              </li>
            </ul>
          </div>

          <div v-if="method.responses">
            <h4 class="responses-header">响应：</h4>
            <ul class="responses-list">
              <li v-for="(response, status) in method.responses" :key="status">
                <strong>状态码 {{ status }}</strong>：{{ response.description || '无描述' }}
              </li>
            </ul>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { defineProps } from 'vue';

const props = defineProps({
  apiDocJson: {
    type: Object,
    required: false,
    default: null
  }
});
</script>

<style scoped>
/* 确保组件根元素可以独立滚动 */
.api-doc-viewer {
  height: 100%; /* 占据父容器的全部高度 */
  overflow-y: auto; /* 在这里处理垂直滚动 */
  padding-right: 15px; /* 增加右侧内边距，防止滚动条遮挡内容 */
}

.loading-state {
  text-align: center;
  margin-top: 50px;
  color: #888;
}

.doc-content {
  padding: 10px;
}

h1, h2, h4 {
  margin-bottom: 5px;
}

h1 {
  font-size: 2em;
  color: #333;
}

.version {
  color: #666;
  font-size: 0.9em;
  margin-bottom: 20px;
}

.path-section {
  border-left: 3px solid #007bff;
  padding-left: 15px;
  margin-bottom: 25px;
}

.path-url {
  font-family: monospace;
  background-color: #f4f4f4;
  padding: 5px;
  border-radius: 4px;
  font-size: 1.2em;
}

.method-card {
  border: 1px solid #ddd;
  border-radius: 6px;
  padding: 15px;
  margin-top: 10px;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.05);
}

.method-badge {
  display: inline-block;
  padding: 4px 8px;
  color: white;
  border-radius: 4px;
  font-weight: bold;
  font-size: 0.8em;
  margin-right: 10px;
}

.get { background-color: #4CAF50; }
.post { background-color: #f44336; }
.put { background-color: #ff9800; }
.delete { background-color: #607D8B; }

.summary {
  display: inline;
  font-style: italic;
  color: #555;
}

.params-header, .responses-header {
  margin-top: 15px;
  font-size: 1em;
  color: #333;
}

ul {
  list-style-type: none;
  padding-left: 0;
  margin-top: 5px;
}

li {
  background-color: #fafafa;
  border-left: 2px solid #ccc;
  padding: 8px 12px;
  margin-bottom: 5px;
  border-radius: 4px;
}
</style>