#!/usr/bin/env python3
"""
运行chat模块的测试脚本
"""

from test_chat import chat_tests

def run_all_tests():
    """运行所有测试"""
    print("=" * 50)
    print("开始运行Chat模块测试")
    print("=" * 50)
    
    passed = 0
    failed = 0
    
    for test_func in chat_tests:
        if test_func():
            passed += 1
        else:
            failed += 1
    
    print("=" * 50)
    print(f"测试完成: 共 {len(chat_tests)} 个测试，通过 {passed} 个，失败 {failed} 个")
    print("=" * 50)
    
    return failed == 0

if __name__ == "__main__":
    success = run_all_tests()
    exit(0 if success else 1)
