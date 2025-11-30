from http_client import http_client
from test_utils import login, logout, assert_response_success, print_test_result

def test_get_current_user_menus():
    """测试获取当前用户菜单 - 需要认证"""
    # 先登录获取token
    if not login():
        return print_test_result("test_get_current_user_menus", False)
    
    response, status_code = http_client.get("/menus/current")
    
    success = assert_response_success(response, status_code)
    # 检查返回的数据结构
    if success and isinstance(response, dict) and "data" in response:
        data = response["data"]
        success = isinstance(data, list)
    
    return print_test_result("test_get_current_user_menus", success)

def test_get_menus_unauthorized():
    """测试未授权获取菜单"""
    logout()  # 确保没有token
    
    response, status_code = http_client.get("/menus/current")
    
    # 未授权应该返回401状态码
    success = (status_code == 401)
    if isinstance(response, dict) and "code" in response:
        success = success and (response["code"] == 401)
    
    return print_test_result("test_get_menus_unauthorized", success)

# 测试函数列表
menus_tests = [
    test_get_current_user_menus,
    test_get_menus_unauthorized
]
