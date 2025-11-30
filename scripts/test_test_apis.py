from http_client import http_client
from test_utils import assert_response_success, print_test_result

def test_ping_api():
    """测试基础ping接口"""
    # 导入login和logout函数
    from test_utils import login, logout
    
    # 先登录获取认证
    if not login():
        return print_test_result("test_ping_api", False)
    
    response, status_code = http_client.get("/ping")
    
    # 清除认证信息
    logout()
    
    # ping接口直接返回字符串 "pong"
    success = (status_code == 200 and response == "pong")
    
    return print_test_result("test_ping_api", success)

def test_test_ping_api():
    """测试/test/ping接口"""
    response, status_code = http_client.get("/test/ping")
    
    success = assert_response_success(response, status_code)
    # 检查返回的数据
    if success and isinstance(response, dict) and "data" in response:
        success = (response["data"] == "pong")
    
    return print_test_result("test_test_ping_api", success)

def test_test_info_api():
    """测试/test/info接口"""
    response, status_code = http_client.get("/test/info")
    
    success = assert_response_success(response, status_code)
    
    return print_test_result("test_test_info_api", success)

def test_test_error_api():
    """测试/test/error接口"""
    response, status_code = http_client.get("/test/error")
    
    # error接口可能返回200状态码，但响应体中有错误代码
    success = False
    if isinstance(response, dict) and "code" in response:
        success = (response["code"] != 200 and response["code"] != 0)
    
    return print_test_result("test_test_error_api", success)

# 测试函数列表
test_apis_tests = [
    test_ping_api,
    test_test_ping_api,
    test_test_info_api,
    test_test_error_api
]
