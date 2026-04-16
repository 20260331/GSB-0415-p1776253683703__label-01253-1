import axios from "axios";
import { ElMessage } from "element-plus";
import router from "@/router";

// 创建axios实例
const request = axios.create({
  baseURL: "/api",
  timeout: 10000,
  headers: {
    "Content-Type": "application/json;charset=UTF-8",
  },
});

// 防止重复跳转登录页
let isRedirecting = false;

// 处理登录过期，跳转登录页
const handleAuthExpired = () => {
  if (isRedirecting) return;
  isRedirecting = true;

  localStorage.removeItem("token");
  localStorage.removeItem("userInfo");

  // 避免在登录页重复跳转
  if (router.currentRoute.value.path !== "/login") {
    ElMessage.warning("登录已过期，请重新登录");
    router.push("/login");
  }

  // 重置标志，允许下次跳转
  setTimeout(() => {
    isRedirecting = false;
  }, 1000);
};

// 请求拦截器
request.interceptors.request.use(
  (config) => {
    // 添加Token
    const token = localStorage.getItem("token");
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    console.error("请求错误：", error);
    return Promise.reject(error);
  },
);

// 响应拦截器
request.interceptors.response.use(
  (response) => {
    const { code, message, data } = response.data;

    // 成功响应
    if (code === 200) {
      return data;
    }

    // 未认证 - Token过期或无效
    if (code === 401) {
      handleAuthExpired();
      return Promise.reject(new Error(message));
    }

    // 无权限
    if (code === 403) {
      ElMessage.error(message || "无权限访问");
      return Promise.reject(new Error(message));
    }

    // 其他错误
    ElMessage.error(message || "操作失败");
    return Promise.reject(new Error(message));
  },
  (error) => {
    console.error("响应错误：", error);

    if (error.response) {
      const { status } = error.response;
      if (status === 401) {
        handleAuthExpired();
      } else if (status === 403) {
        ElMessage.error("无权限访问");
      } else if (status === 404) {
        ElMessage.error("请求的资源不存在");
      } else if (status === 500) {
        ElMessage.error("服务器内部错误");
      } else {
        ElMessage.error("网络请求失败");
      }
    } else if (error.message.includes("timeout")) {
      ElMessage.error("请求超时，请稍后重试");
    } else if (error.message.includes("Network Error")) {
      ElMessage.error("网络连接失败，请检查网络");
    } else {
      ElMessage.error("未知错误");
    }

    return Promise.reject(error);
  },
);

export default request;
