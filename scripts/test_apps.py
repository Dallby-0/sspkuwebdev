from http_client import http_client
from test_utils import login, logout, assert_response_success, print_test_result
from config import TEST_DATA

def test_get_all_apps():
    """测试获取所有应用列表"""
    # 先登录获取认证
    if not login():
        return print_test_result("test_get_all_apps", False)
    
    response, status_code = http_client.get("/apps")
    
    # 清除认证信息
    logout()
    
    success = assert_response_success(response, status_code)
    # 检查返回的数据结构
    if success and isinstance(response, dict) and "data" in response:
        data = response["data"]
        success = isinstance(data, list)
    
    return print_test_result("test_get_all_apps", success)

def test_get_apps_by_category():
    """测试按分类获取应用"""
    # 先登录获取认证
    if not login():
        return print_test_result("test_get_apps_by_category", False)
    
    category = TEST_DATA["test_app_category"]
    response, status_code = http_client.get(f"/apps/category/{category}")
    
    # 清除认证信息
    logout()
    
    success = assert_response_success(response, status_code)
    # 检查返回的数据结构
    if success and isinstance(response, dict) and "data" in response:
        data = response["data"]
        success = isinstance(data, list)
    
    return print_test_result("test_get_apps_by_category", success)

def test_get_apps_raw():
    """测试获取原始应用数据"""
    # 先登录获取认证
    if not login():
        return print_test_result("test_get_apps_raw", False)
    
    response, status_code = http_client.get("/apps-raw")
    
    # 清除认证信息
    logout()
    
    # 注意：raw接口直接返回数组，不使用统一响应格式
    success = (status_code == 200 and isinstance(response, list))
    
    return print_test_result("test_get_apps_raw", success)

def test_apps_raw_exception():
    """测试应用原始接口的异常处理"""
    # 先登录获取认证
    if not login():
        return print_test_result("test_apps_raw_exception", False)
    
    response, status_code = http_client.get("/apps-raw/boom")
    
    # 清除认证信息
    logout()
    
    # 异常接口可能返回401或500状态码
    success = (status_code == 401 or status_code == 500)
    if isinstance(response, dict) and "code" in response:
        success = success and (response["code"] == 401 or response["code"] == 500)
    
    return print_test_result("test_apps_raw_exception", success)

# 测试函数列表
apps_tests = [
    test_get_all_apps,
    test_get_apps_by_category,
    test_get_apps_raw,
    test_apps_raw_exception
]
