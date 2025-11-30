from http_client import http_client
from config import DEFAULT_USER, TEST_USER

def login(username=None, password=None):
    """
    登录并返回token
    :param username: 用户名
    :param password: 密码
    :return: token字符串
    """
    if username is None:
        username = DEFAULT_USER["username"]
    if password is None:
        password = DEFAULT_USER["password"]
    
    # 清除之前的token
    http_client.remove_token()
    
    # 发送登录请求
    data, status_code = http_client.post("/auth/login", {
        "username": username,
        "password": password
    })
    
    # 提取token
    if status_code == 200 and isinstance(data, dict) and "data" in data:
        token = data["data"].get("token")
        if token:
            http_client.set_token(token)
            print(f"成功登录用户: {username}, 获取到token")
            return token
    
    print(f"登录失败，状态码: {status_code}, 响应: {data}")
    return None

def logout():
    """
    登出（清除token）
    """
    http_client.remove_token()
    print("已清除认证信息")

def assert_response_success(response, status_code=200):
    """
    断言响应成功
    :param response: 响应数据
    :param status_code: 期望的状态码
    :return: 是否成功
    """
    if isinstance(response, dict):
        # 检查统一响应格式
        if "code" in response and "message" in response:
            code = response["code"]
            # 注意：ApiResponse中定义了0和200都可能表示成功
            if code in [0, 200]:
                return True
            else:
                print(f"响应失败: code={code}, message={response['message']}")
                return False
    
    # 对于非统一格式的响应，只检查状态码是否为200
    return status_code == 200

def print_test_result(test_name, success):
    """
    打印测试结果
    :param test_name: 测试名称
    :param success: 是否成功
    """
    status = "✓ PASSED" if success else "✗ FAILED"
    print(f"\n[TEST] {test_name}: {status}")
    return success

def run_test_group(test_group_name, test_functions):
    """
    运行一组测试
    :param test_group_name: 测试组名称
    :param test_functions: 测试函数列表
    :return: (通过数量, 总数量)
    """
    print(f"\n========== {test_group_name} ==========")
    passed = 0
    total = len(test_functions)
    
    for test_func in test_functions:
        # 确保每个测试前都有正确的认证状态
        logout()
        try:
            success = test_func()
            if success:
                passed += 1
        except Exception as e:
            print(f"\n[TEST] {test_func.__name__}: ✗ ERROR - {str(e)}")
    
    print(f"\n========== {test_group_name} SUMMARY: {passed}/{total} passed ==========")
    return passed, total
