import axios from 'axios'

const request = axios.create({
  baseURL: '/',
  timeout: 10000,
})

// 响应拦截器：统一处理后端标准响应体 { code, message, data }
request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 200) {
      console.error('API Error:', res.message)
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return response
  },
  (error) => {
    console.error('Network Error:', error)
    return Promise.reject(error)
  },
)

export default request