#!/usr/bin/env python3
"""
Chat模块的独立测试脚本，不依赖于项目中的测试工具
"""

import requests
import json

# 测试配置
BASE_URL = "http://localhost:8080"
# 使用可用的用户凭证
DEFAULT_USER = {
    "username": "dallby",
    "password": "1q2w3e"
}

def login():
    """登录获取token"""
    url = f"{BASE_URL}/api/auth/login"
    response = requests.post(url, json={
        "username": DEFAULT_USER["username"],
        "password": DEFAULT_USER["password"]
    })
    
    if response.status_code == 200:
        data = response.json()
        # 检查响应中的code字段，判断登录是否成功
        if "code" in data and data["code"] == 200 and "data" in data and data["data"] is not None and "token" in data["data"]:
            return data["data"]["token"]
    return None

def print_test_result(test_name, success):
    """打印测试结果"""
    status = "✓ PASS" if success else "✗ FAIL"
    print(f"{status} {test_name}")
    return success

def test_send_message():
    """测试发送消息并获取AI回复"""
    print("\n=== 测试: test_send_message ===")
    # 先登录获取token
    token = login()
    if not token:
        print("登录失败，无法继续测试")
        return print_test_result("test_send_message", False)
    
    print("登录成功，开始发送消息")
    # 发送消息
    url = f"{BASE_URL}/api/chat/message"
    headers = {
        "Authorization": f"Bearer {token}",
        "Content-Type": "application/json"
    }
    response = requests.post(url, json={
        "content": "你好",
        "sessionId": None  # 新建会话
    }, headers=headers)
    
    print(f"发送消息响应状态码: {response.status_code}")
    success = response.status_code == 200
    # 检查返回的数据结构
    if success:
        data = response.json()
        success = ("data" in data and isinstance(data["data"], dict) and 
                  "id" in data["data"] and "content" in data["data"] and 
                  "role" in data["data"] and "sessionId" in data["data"])
    
    return print_test_result("test_send_message", success)

def test_get_sessions():
    """测试获取用户的所有会话"""
    # 先登录获取token
    token = login()
    if not token:
        return print_test_result("test_get_sessions", False)
    
    # 获取会话列表
    url = f"{BASE_URL}/api/chat/sessions"
    headers = {
        "Authorization": f"Bearer {token}",
        "Content-Type": "application/json"
    }
    response = requests.get(url, headers=headers)
    
    success = response.status_code == 200
    # 检查返回的数据结构
    if success:
        data = response.json()
        success = ("data" in data and isinstance(data["data"], list))
    
    return print_test_result("test_get_sessions", success)

def test_get_messages():
    """测试获取会话中的所有消息"""
    # 先登录获取token
    token = login()
    if not token:
        return print_test_result("test_get_messages", False)
    
    headers = {
        "Authorization": f"Bearer {token}",
        "Content-Type": "application/json"
    }
    
    # 先创建一个会话并发送消息
    url = f"{BASE_URL}/api/chat/message"
    response = requests.post(url, json={
        "content": "测试消息",
        "sessionId": None  # 新建会话
    }, headers=headers)
    
    session_id = None
    if response.status_code == 200:
        data = response.json()
        if "data" in data and "sessionId" in data["data"]:
            session_id = data["data"]["sessionId"]
    
    if not session_id:
        return print_test_result("test_get_messages", False)
    
    # 获取会话中的消息
    url = f"{BASE_URL}/api/chat/sessions/{session_id}/messages"
    response = requests.get(url, headers=headers)
    
    success = response.status_code == 200
    # 检查返回的数据结构
    if success:
        data = response.json()
        success = ("data" in data and isinstance(data["data"], list))
    
    return print_test_result("test_get_messages", success)

def test_delete_session():
    """测试删除会话"""
    # 先登录获取token
    token = login()
    if not token:
        return print_test_result("test_delete_session", False)
    
    headers = {
        "Authorization": f"Bearer {token}",
        "Content-Type": "application/json"
    }
    
    # 先创建一个会话
    url = f"{BASE_URL}/api/chat/message"
    response = requests.post(url, json={
        "content": "测试消息",
        "sessionId": None  # 新建会话
    }, headers=headers)
    
    session_id = None
    if response.status_code == 200:
        data = response.json()
        if "data" in data and "sessionId" in data["data"]:
            session_id = data["data"]["sessionId"]
    
    if not session_id:
        return print_test_result("test_delete_session", False)
    
    # 删除会话
    url = f"{BASE_URL}/api/chat/sessions/{session_id}"
    response = requests.delete(url, headers=headers)
    
    success = response.status_code == 200
    
    return print_test_result("test_delete_session", success)

def test_update_session_title():
    """测试更新会话标题"""
    # 先登录获取token
    token = login()
    if not token:
        return print_test_result("test_update_session_title", False)
    
    headers = {
        "Authorization": f"Bearer {token}",
        "Content-Type": "application/json"
    }
    
    # 先创建一个会话
    url = f"{BASE_URL}/api/chat/message"
    response = requests.post(url, json={
        "content": "测试消息",
        "sessionId": None  # 新建会话
    }, headers=headers)
    
    session_id = None
    if response.status_code == 200:
        data = response.json()
        if "data" in data and "sessionId" in data["data"]:
            session_id = data["data"]["sessionId"]
    
    if not session_id:
        return print_test_result("test_update_session_title", False)
    
    # 更新会话标题
    new_title = "测试会话标题"
    url = f"{BASE_URL}/api/chat/sessions/{session_id}/title"
    response = requests.put(url, data=new_title, headers=headers)
    
    success = response.status_code == 200
    
    return print_test_result("test_update_session_title", success)

def test_send_message_unauthorized():
    """测试未授权发送消息"""
    # 不登录，直接发送消息
    url = f"{BASE_URL}/api/chat/message"
    headers = {
        "Content-Type": "application/json"
    }
    response = requests.post(url, json={
        "content": "你好",
        "sessionId": None
    }, headers=headers)
    
    # 未授权应该返回401状态码
    success = response.status_code == 401
    
    return print_test_result("test_send_message_unauthorized", success)

def test_get_sessions_unauthorized():
    """测试未授权获取会话列表"""
    # 不登录，直接获取会话列表
    url = f"{BASE_URL}/api/chat/sessions"
    headers = {
        "Content-Type": "application/json"
    }
    response = requests.get(url, headers=headers)
    
    # 未授权应该返回401状态码
    success = response.status_code == 401
    
    return print_test_result("test_get_sessions_unauthorized", success)

def run_all_tests():
    """运行所有测试"""
    print("=" * 50)
    print("开始运行Chat模块测试")
    print("=" * 50)
    
    tests = [
        test_send_message,
        test_get_sessions,
        test_get_messages,
        test_delete_session,
        test_update_session_title,
        test_send_message_unauthorized,
        test_get_sessions_unauthorized
    ]
    
    passed = 0
    failed = 0
    
    for test_func in tests:
        if test_func():
            passed += 1
        else:
            failed += 1
    
    print("=" * 50)
    print(f"测试完成: 共 {len(tests)} 个测试，通过 {passed} 个，失败 {failed} 个")
    print("=" * 50)
    
    return failed == 0

if __name__ == "__main__":
    success = run_all_tests()
    exit(0 if success else 1)
