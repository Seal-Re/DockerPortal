<template>
  <div id="app">
    <Sidebar :menuItems="menuItems" />
    <div class="content">
      <router-view @add-tab="addTab" />
    </div>
  </div>
</template>

<script>
import Sidebar from './components/Sidebar.vue';

export default {
  name: 'App',
  components: {
    Sidebar
  },
  data() {
    return {
      // 菜单项数据
      menuItems: [
        { id: 1, name: '主页', path: '/' },
        { id: 2, name: '镜像列表', path: '/Docker' },
        { id: 3, name: '镜像操作', path: '/Images'},
        { id: 4, name: '镜像门户', path: '/Running'}
      ],
      // 计数器，用于为新标签生成唯一 ID
      tabCounter: 5
    };
  },
  methods: {
    // 增加新标签
    addTab(newTabData) {
      this.tabCounter++;
      const newTab = {
        id: this.tabCounter,
        name: newTabData.name,
        path: newTabData.path
      };
      this.menuItems.push(newTab);
      this.$router.push(newTab.path);
    }
  }
};
</script>

<style>
html, body {
  margin: 0;
  padding: 0;
  height: 100%;
  width: 100%;
}

#app {
  height: 100vh; 
}

.content {
  margin-left: 200px; 
  flex-grow: 1;
  height: 100%;
}

.content > div { 
  height: 100%;
  width: 100%;
  padding: 20px;
  overflow-y: auto;
  box-sizing: border-box; 
}
</style>