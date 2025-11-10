// 模拟菜单API数据
const mockMenus = {
  // 获取当前用户菜单
  getCurrentUserMenus: function () {
    console.log('mockMenus.getCurrentUserMenus 被调用');
    const menuList = [
      {
        "id": 1,
        "name": "首页",
        "code": "dashboard",
        "path": "/dashboard",
        "component": "dashboard/index",
        "icon": "home",
        "parentId": 0,
        "module": "系统",
        "sort": 1,
        "children": []
      },
      {
        "id": 2,
        "name": "用户管理",
        "code": "user_manage",
        "path": "/users",
        "component": "user/index",
        "icon": "user",
        "parentId": 0,
        "module": "系统",
        "sort": 2,
        "children": []
      },
      {
        "id": 3,
        "name": "角色管理",
        "code": "role_manage",
        "path": "/roles",
        "component": "role/index",
        "icon": "role",
        "parentId": 0,
        "module": "系统",
        "sort": 3,
        "children": []
      },
      {
        "id": 5,
        "name": "内容管理",
        "code": "content_manage",
        "path": "/content",
        "component": "content/index",
        "icon": "content",
        "parentId": 0,
        "module": "内容",
        "sort": 4,
        "children": []
      },
      {
        "id": 7,
        "name": "统计分析",
        "code": "statistics",
        "path": "/statistics",
        "component": "statistics/index",
        "icon": "chart",
        "parentId": 0,
        "module": "数据",
        "sort": 5,
        "children": []
      }
    ];
    console.log('生成菜单数据:', JSON.stringify(menuList, null, 2));
    return {
      code: 200,
      message: 'success',
      data: menuList,
      timestamp: Date.now()
    };
  },
  
  // 处理token验证失败的情况
  handleTokenError: function () {
    console.log('mockMenus.handleTokenError 被调用');
    return {
      code: 401,
      message: 'token无效或已过期',
      data: null,
      timestamp: Date.now()
    };
  }
};

export default mockMenus