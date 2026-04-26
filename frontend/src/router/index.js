import { createRouter, createWebHistory } from 'vue-router';

import Home from '@/views/Home/AppIndex.vue';
import Docker from '@/views/Docker/AppIndex.vue';
import DynamicTab from '@/views/DynamicTab/AppIndex.vue';
import Images from '@/views/Images/AppIndex.vue';
import Running from '@/views/Running/AppIndex.vue';


const routes = [
  { 
    path: '/', 
    component: Home 
  },
  { 
    path: '/Docker', 
    component: Docker 
  },
  { 
    path: '/Images', 
    component: Images 
  },
  {
    path: '/Running',
    component: Running
  },
  { 
    path: '/monitor/:id', 
    component: DynamicTab, 
    props: true 
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes 
});

export default router;
