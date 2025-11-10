// 模拟认证相关API
const mockAuth = {
  // 模拟登录接口
  login: function (username, password) {
    // 模拟登录验证
    if (username && password) {
      // 简单的验证逻辑，实际应用中应该更复杂
      const mockToken = `mock_token_${Date.now()}_${Math.random().toString(36).substr(2)}`
      return {
        code: 200,
        message: 'success',
        data: {
          token: mockToken,
          tokenType: 'Bearer',
          id: 2,
          username: username,
          nickname: username,
          email: username + '@example.com',
          avatar: null,
          status: 1,
          lastLoginTime: new Date().toISOString(),
          permissions: []
        },
        timestamp: Date.now()
      }
    } else {
      return {
        code: 401,
        message: '用户名或密码错误',
        data: null,
        timestamp: Date.now()
      }
    }
  }
}

export default mockAuth