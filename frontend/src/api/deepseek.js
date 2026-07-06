import axios from './axios'

/**
 * DeepSeek AI 对话接口
 * 
 * 功能说明：
 * - 单轮问答：发送问题，获取AI回答
 * - 健康检查：验证DeepSeek服务是否可用
 */

// DeepSeek API 封装
export const deepSeekApi = {
  /**
   * 发送问题给DeepSeek AI
   * @param {string} question - 用户的问题
   * @returns {Promise} 包含AI回答的Promise
   */
  chat: (question) => {
    return axios.post('/api/deepseek/chat', { question })
  },

  /**
   * 健康检查
   * @returns {Promise} 包含健康状态的Promise
   */
  health: () => {
    return axios.get('/api/deepseek/health')
  }
}

export default deepSeekApi
