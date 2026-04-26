<template>
  <div class="sidebar">
    <ul>
      <li v-for="item in menuItems" :key="item.id">
        <router-link :to="item.path">{{ item.name }}</router-link>
      </li>
    </ul>
  </div>
</template>

<script>
export default {
  name: 'Sidebar',
  // 接收父组件传递过来的数据
  props: {
    menuItems: {
      type: Array,
      required: true
    }
  }
};
</script>

<style scoped>
.sidebar {
  width: 200px;
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  background-color: #333;
  color: white;
  box-shadow: 2px 0 5px rgba(0, 0, 0, 0.1);
  transition: width 0.3s;
}
.sidebar ul {
  list-style: none;
  padding: 0;
  margin: 0;
}
.sidebar ul li {
  padding: 15px 20px;
  transition: background-color 0.3s;
}
.sidebar ul li:hover {
  background-color: #575757;
}
.sidebar ul li a,
.sidebar ul li .router-link-active {
  color: white;
  text-decoration: none;
  display: block;
}
.router-link-active {
  background-color: #575757;
}
</style>
