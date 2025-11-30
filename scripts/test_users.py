from http_client import http_client
from test_utils import login, logout, assert_response_success, print_test_result

def test_get_all_users():
    """测试获取所有用户列表 - 需要认证"""
    # 先登录获取token
    if not login():
        return print_test_result("test_get_all_users", False)
    
    response, status_code = http_client.get("/users")
    
    success = assert_response_success(response, status_code)
    # 检查返回的数据结构
    if success and isinstance(response, dict) and "data" in response:
        data = response["data"]
        success = isinstance(data, list)
    
    return print_test_result("test_get_all_users", success)

def test_get_user_by_id():
    """测试根据ID获取用户信息 - 需要认证"""
    # 先登录获取token
    if not login():
        return print_test_result("test_get_user_by_id", False)
    
    # 假设ID为1的用户存在
    user_id = 1
    response, status_code = http_client.get(f"/users/{user_id}")
    
    success = assert_response_success(response, status_code)
    # 检查返回的数据结构
    if success and isinstance(response, dict) and "data" in response:
        data = response["data"]
        success = (isinstance(data, dict) and "id" in data and data["id"] == user_id)
    
    return print_test_result("test_get_user_by_id", success)

def test_get_nonexistent_user():
    """测试获取不存在的用户 - 需要认证"""
    # 先登录获取token
    if not login():
        return print_test_result("test_get_nonexistent_user", False)
    
    # 使用一个很大的ID，确保不存在
    nonexistent_id = 9999
    response, status_code = http_client.get(f"/users/{nonexistent_id}")
    
    # 应该返回404状态码
    success = (status_code == 404)
    if isinstance(response, dict) and "code" in response:
        success = success and (response["code"] == 404)
    
    return print_test_result("test_get_nonexistent_user", success)

def test_get_users_unauthorized():
    """测试未授权获取用户列表"""
    logout()  # 确保没有token
    
    response, status_code = http_client.get("/users")
    
    # 未授权应该返回401状态码
    success = (status_code == 401)
    if isinstance(response, dict) and "code" in response:
        success = success and (response["code"] == 401)
    
    return print_test_result("test_get_users_unauthorized", success)

# 测试函数列表
users_tests = [
    test_get_all_users,
    test_get_user_by_id,
    test_get_nonexistent_user,
    test_get_users_unauthorized
]
