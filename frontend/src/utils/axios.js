// src/utils/axios.js
import axios from 'axios';

const service = axios.create({
  baseURL: '/docker', 
  // 请求超时时间
  timeout: 5000 
});

service.interceptors.request.use(
  config => {
    return config;
  },
  error => {
    console.log(error);
    return Promise.reject(error);
  }
);

service.interceptors.response.use(
  response => {
    // 处理响应数据
    return response;
  },
  error => {
    console.log('响应错误:', error);
    return Promise.reject(error);
  }
);

export default service;