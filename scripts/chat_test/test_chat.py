from http_client import http_client
from test_utils import login, logout, assert_response_success, print_test_result
from config import DEFAULT_USER

def test_send_message():
    """测试发送消息并获取AI回复"""
    # 先登录获取token
    if not login():
        return print_test_result("test_send_message", False)
    
    # 发送消息
    response, status_code = http_client.post("/api/chat/message", {
        "content": "你好",
        "sessionId": None  # 新建会话
    })
    
    success = assert_response_success(response, status_code)
    # 检查返回的数据结构
    if success and isinstance(response, dict) and "data" in response:
        data = response["data"]
        success = ("id" in data and "content" in data and "role" in data and "sessionId" in data)
    
    return print_test_result("test_send_message", success)

def test_get_sessions():
    """测试获取用户的所有会话"""
    # 先登录获取token
    if not login():
        return print_test_result("test_get_sessions", False)
    
    # 获取会话列表
    response, status_code = http_client.get("/api/chat/sessions")
    
    success = assert_response_success(response, status_code)
    # 检查返回的数据结构
    if success and isinstance(response, dict) and "data" in response:
        data = response["data"]
        success = isinstance(data, list)
    
    return print_test_result("test_get_sessions", success)

def test_get_messages():
    """测试获取会话中的所有消息"""
    # 先登录获取token
    if not login():
        return print_test_result("test_get_messages", False)
    
    # 先创建一个会话并发送消息
    response, status_code = http_client.post("/api/chat/message", {
        "content": "测试消息",
        "sessionId": None  # 新建会话
    })
    
    session_id = None
    if isinstance(response, dict) and "data" in response:
        data = response["data"]
        if "sessionId" in data:
            session_id = data["sessionId"]
    
    if not session_id:
        return print_test_result("test_get_messages", False)
    
    # 获取会话中的消息
    response, status_code = http_client.get(f"/api/chat/sessions/{session_id}/messages")
    
    success = assert_response_success(response, status_code)
    # 检查返回的数据结构
    if success and isinstance(response, dict) and "data" in response:
        data = response["data"]
        success = isinstance(data, list)
    
    return print_test_result("test_get_messages", success)

def test_delete_session():
    """测试删除会话"""
    # 先登录获取token
    if not login():
        return print_test_result("test_delete_session", False)
    
    # 先创建一个会话
    response, status_code = http_client.post("/api/chat/message", {
        "content": "测试消息",
        "sessionId": None  # 新建会话
    })
    
    session_id = None
    if isinstance(response, dict) and "data" in response:
        data = response["data"]
        if "sessionId" in data:
            session_id = data["sessionId"]
    
    if not session_id:
        return print_test_result("test_delete_session", False)
    
    # 删除会话
    response, status_code = http_client.delete(f"/api/chat/sessions/{session_id}")
    
    success = assert_response_success(response, status_code)
    
    return print_test_result("test_delete_session", success)

def test_update_session_title():
    """测试更新会话标题"""
    # 先登录获取token
    if not login():
        return print_test_result("test_update_session_title", False)
    
    # 先创建一个会话
    response, status_code = http_client.post("/api/chat/message", {
        "content": "测试消息",
        "sessionId": None  # 新建会话
    })
    
    session_id = None
    if isinstance(response, dict) and "data" in response:
        data = response["data"]
        if "sessionId" in data:
            session_id = data["sessionId"]
    
    if not session_id:
        return print_test_result("test_update_session_title", False)
    
    # 更新会话标题
    new_title = "测试会话标题"
    response, status_code = http_client.put(f"/api/chat/sessions/{session_id}/title", new_title)
    
    success = assert_response_success(response, status_code)
    
    return print_test_result("test_update_session_title", success)

def test_send_message_unauthorized():
    """测试未授权发送消息"""
    logout()  # 确保没有token
    
    # 发送消息
    response, status_code = http_client.post("/api/chat/message", {
        "content": "你好",
        "sessionId": None
    })
    
    # 未授权应该返回401状态码
    success = (status_code == 401)
    if isinstance(response, dict) and "code" in response:
        success = success and (response["code"] == 401)
    
    return print_test_result("test_send_message_unauthorized", success)

def test_get_sessions_unauthorized():
    """测试未授权获取会话列表"""
    logout()  # 确保没有token
    
    # 获取会话列表
    response, status_code = http_client.get("/api/chat/sessions")
    
    # 未授权应该返回401状态码
    success = (status_code == 401)
    if isinstance(response, dict) and "code" in response:
        success = success and (response["code"] == 401)
    
    return print_test_result("test_get_sessions_unauthorized", success)

# 测试函数列表
chat_tests = [
    test_send_message,
    test_get_sessions,
    test_get_messages,
    test_delete_session,
    test_update_session_title,
    test_send_message_unauthorized,
    test_get_sessions_unauthorized
]
