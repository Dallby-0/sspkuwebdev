#!/usr/bin/env python3
"""
独立的登录测试脚本，用于调试登录问题
"""

import requests

# 测试配置
BASE_URL = "http://localhost:8080"
# 尝试使用普通用户，管理员可能被锁定
TEST_USER = {
    "username": "dallby",
    "password": "1q2w3e"
}

def test_login():
    """测试登录功能"""
    print("=== 登录测试 ===")
    
    # 构建登录请求
    url = f"{BASE_URL}/api/auth/login"
    print(f"请求URL: {url}")
    print(f"请求方法: POST")
    print(f"请求数据: {TEST_USER}")
    
    try:
        # 发送登录请求
        response = requests.post(url, json=TEST_USER, timeout=5)
        
        print(f"\n响应状态码: {response.status_code}")
        print(f"响应头: {dict(response.headers)}")
        print(f"响应内容: {response.text}")
        
        # 尝试解析JSON响应
        if response.status_code == 200:
            try:
                data = response.json()
                print(f"\n解析后的响应数据: {data}")
                
                if "data" in data and "token" in data["data"]:
                    print(f"\n✅ 登录成功！获取到token: {data['data']['token'][:20]}...")
                    return True
                else:
                    print(f"\n❌ 登录失败：响应数据中没有token")
                    return False
            except ValueError:
                print(f"\n❌ 登录失败：响应不是有效的JSON格式")
                return False
        else:
            print(f"\n❌ 登录失败：状态码 {response.status_code}")
            return False
    except requests.exceptions.RequestException as e:
        print(f"\n❌ 登录失败：请求异常 - {e}")
        return False

if __name__ == "__main__":
    success = test_login()
    exit(0 if success else 1)
