import requests
import json
from config import BASE_URL, TIMEOUT

class HttpClient:
    def __init__(self):
        self.base_url = BASE_URL
        self.headers = {
            "Content-Type": "application/json",
            "Accept": "application/json"
        }
        self.token = None
    
    def set_token(self, token):
        """设置认证令牌"""
        self.token = token
        self.headers["Authorization"] = f"Bearer {token}"
    
    def remove_token(self):
        """移除认证令牌"""
        self.token = None
        if "Authorization" in self.headers:
            del self.headers["Authorization"]
    
    def _request(self, method, endpoint, **kwargs):
        """通用请求方法"""
        url = f"{self.base_url}{endpoint}"
        
        # 添加超时设置
        kwargs.setdefault("timeout", TIMEOUT)
        
        # 序列化JSON数据
        if "json" in kwargs and kwargs["json"] is not None:
            kwargs["json"] = kwargs["json"]
        
        print(f"\n{method.upper()} {url}")
        print(f"Headers: {self.headers}")
        if "json" in kwargs:
            print(f"Request Body: {kwargs['json']}")
        
        try:
            response = requests.request(method, url, headers=self.headers, **kwargs)
            
            # 尝试解析JSON响应
            try:
                response_data = response.json()
            except json.JSONDecodeError:
                response_data = response.text
            
            print(f"Status Code: {response.status_code}")
            print(f"Response: {response_data}")
            
            # 根据用户提示，response已经是data，不需要额外判断请求是否成功
            # 直接返回响应数据和状态码
            return response_data, response.status_code
            
        except requests.exceptions.RequestException as e:
            print(f"Request Error: {e}")
            return None, 500
    
    def get(self, endpoint, params=None):
        """GET请求"""
        return self._request("GET", endpoint, params=params)
    
    def post(self, endpoint, data=None):
        """POST请求"""
        return self._request("POST", endpoint, json=data)
    
    def put(self, endpoint, data=None):
        """PUT请求"""
        return self._request("PUT", endpoint, json=data)
    
    def delete(self, endpoint, data=None):
        """DELETE请求"""
        return self._request("DELETE", endpoint, json=data)

# 创建全局HTTP客户端实例
http_client = HttpClient()
