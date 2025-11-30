# 主测试脚本 - 运行所有API测试

import sys
import os

# 添加当前目录到Python路径
sys.path.append(os.path.dirname(os.path.abspath(__file__)))

from test_utils import run_test_group
from test_auth import auth_tests
from test_apps import apps_tests
from test_users import users_tests
from test_menus import menus_tests
from test_test_apis import test_apis_tests

def main():
    print("\n" + "="*60)
    print("       Spring Demo API 自动化测试套件")
    print("="*60)
    print("\n测试开始时间: " + str(__import__("datetime").datetime.now()))
    print("\n")
    
    total_passed = 0
    total_tests = 0
    
    # 按模块运行测试
    print("\n" + "-"*60)
    passed, count = run_test_group("测试接口模块 (Test APIs)", test_apis_tests)
    total_passed += passed
    total_tests += count
    
    print("\n" + "-"*60)
    passed, count = run_test_group("应用管理模块 (Apps)", apps_tests)
    total_passed += passed
    total_tests += count
    
    print("\n" + "-"*60)
    passed, count = run_test_group("认证模块 (Auth)", auth_tests)
    total_passed += passed
    total_tests += count
    
    print("\n" + "-"*60)
    passed, count = run_test_group("用户管理模块 (Users)", users_tests)
    total_passed += passed
    total_tests += count
    
    print("\n" + "-"*60)
    passed, count = run_test_group("菜单模块 (Menus)", menus_tests)
    total_passed += passed
    total_tests += count
    
    # 打印总体测试结果
    print("\n" + "="*60)
    print(f"       测试结果汇总: {total_passed}/{total_tests} 通过")
    
    success_rate = (total_passed / total_tests) * 100 if total_tests > 0 else 0
    print(f"       通过率: {success_rate:.2f}%")
    
    if total_passed == total_tests:
        print("       状态: ✓ 全部测试通过")
    else:
        print("       状态: ✗ 有测试失败，请检查")
    
    print("="*60)
    print("\n测试结束时间: " + str(__import__("datetime").datetime.now()))
    print("\n")
    
    # 返回退出码
    return 0 if total_passed == total_tests else 1

if __name__ == "__main__":
    try:
        exit_code = main()
        sys.exit(exit_code)
    except KeyboardInterrupt:
        print("\n\n测试被用户中断")
        sys.exit(1)
    except Exception as e:
        print(f"\n\n测试过程中出现错误: {str(e)}")
        import traceback
        traceback.print_exc()
        sys.exit(1)
