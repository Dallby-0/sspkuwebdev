from http_client import http_client
from test_utils import login, logout, assert_response_success, print_test_result
from config import DEFAULT_USER, TEST_USER, TEST_DATA

def test_login_success():
    """测试登录成功"""
    response, status_code = http_client.post("/auth/login", {
        "username": DEFAULT_USER["username"],
        "password": DEFAULT_USER["password"]
    })
    
    success = assert_response_success(response, status_code)
    # 检查返回的数据是否包含token和用户信息
    if success and isinstance(response, dict) and "data" in response:
        data = response["data"]
        success = ("token" in data and "id" in data and "username" in data)
    
    return print_test_result("test_login_success", success)

def test_login_failure():
    """测试登录失败 - 用户名或密码错误"""
    response, status_code = http_client.post("/auth/login", {
        "username": DEFAULT_USER["username"],
        "password": "wrongpassword"
    })
    
    # 登录失败应该返回401状态码
    success = (status_code == 401)
    if isinstance(response, dict) and "code" in response:
        success = success and (response["code"] in [401])
    
    return print_test_result("test_login_failure", success)

def test_register_new_user():
    """测试用户注册 - 注册新用户"""
    # 使用测试数据中的新用户信息
    new_user = TEST_DATA["new_user"]
    
    response, status_code = http_client.post("/auth/register", {
        "username": new_user["username"],
        "password": new_user["password"]
    })
    
    success = assert_response_success(response, status_code)
    
    return print_test_result("test_register_new_user", success)

def test_register_existing_user():
    """测试用户注册 - 注册已存在的用户"""
    response, status_code = http_client.post("/auth/register", {
        "username": DEFAULT_USER["username"],
        "password": "anypassword"
    })
    
    # 注册已存在用户应该返回400状态码
    success = (status_code == 400)
    if isinstance(response, dict) and "code" in response:
        success = success and (response["code"] == 400)
    
    return print_test_result("test_register_existing_user", success)

def test_get_user_info():
    """测试获取用户信息 - 需要认证"""
    # 先登录获取token
    if not login():
        return print_test_result("test_get_user_info", False)
    
    # 发送请求
    response, status_code = http_client.get("/user/info")
    
    success = assert_response_success(response, status_code)
    # 检查返回的数据结构
    if success and isinstance(response, dict) and "data" in response:
        data = response["data"]
        success = ("id" in data and "username" in data and "status" in data)
    
    return print_test_result("test_get_user_info", success)

def test_get_user_info_unauthorized():
    """测试未授权获取用户信息"""
    logout()  # 确保没有token
    
    response, status_code = http_client.get("/user/info")
    
    # 未授权应该返回401状态码
    success = (status_code == 401)
    if isinstance(response, dict) and "code" in response:
        success = success and (response["code"] == 401)
    
    return print_test_result("test_get_user_info_unauthorized", success)

# 测试函数列表
auth_tests = [
    test_login_success,
    test_login_failure,
    test_register_new_user,
    test_register_existing_user,
    test_get_user_info,
    test_get_user_info_unauthorized
]
