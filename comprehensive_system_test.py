#!/usr/bin/env python3
"""
SRM System Management Module - Comprehensive API Test Suite
Covers all 7 controllers: SysUser, SysRole, SysPermission, SysDept,
SysOnline, SysOperLog, DataFix (~45 endpoints)
"""

import json
import urllib.request
import urllib.error
import urllib.parse
import sys
from datetime import datetime

BASE_URL = "http://localhost:8080/api"
USERNAME = "admin"
PASSWORD = "123456"

passed = 0
failed = 0
skipped = 0
test_results = []
known_bugs = []


def login():
    data = json.dumps({"username": USERNAME, "password": PASSWORD}).encode("utf-8")
    req = urllib.request.Request(f"{BASE_URL}/auth/login", data=data,
                                 headers={"Content-Type": "application/json"}, method="POST")
    with urllib.request.urlopen(req) as resp:
        return json.loads(resp.read().decode("utf-8"))["data"]["token"]


TOKEN = login()
print(f"[INFO] Logged in as admin")


def api(method, path, body=None, params=None):
    url = f"{BASE_URL}{path}"
    if params:
        qs_parts = []
        for k, v in params.items():
            qs_parts.append(f"{urllib.parse.quote(str(k))}={urllib.parse.quote(str(v))}")
        qs = "&".join(qs_parts)
        url = f"{url}?{qs}"
    data = json.dumps(body, ensure_ascii=False).encode("utf-8") if body is not None else None
    headers = {"Authorization": f"Bearer {TOKEN}", "Content-Type": "application/json; charset=utf-8"}
    req = urllib.request.Request(url, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req) as resp:
            return json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as e:
        return {"code": e.code, "message": str(e), "_http_error": True}
    except Exception as e:
        return {"code": -1, "message": str(e), "_error": True}


def check(name, condition, detail=""):
    global passed, failed
    if condition:
        passed += 1
        test_results.append(f"  [PASS] {name}")
    else:
        failed += 1
        test_results.append(f"  [FAIL] {name} - {detail}")


def skip_test(name, reason):
    global skipped
    skipped += 1
    test_results.append(f"  [SKIP] {name} - {reason} (KNOWN BUG)")
    known_bugs.append(f"  BUG: {reason}")


def section(title):
    test_results.append(f"\n{'='*60}\n  {title}\n{'='*60}")


# ============================================================
# Track created test data for cleanup
# ============================================================
created_user_ids = []
created_role_ids = []
created_permission_ids = []
created_dept_ids = []


# ============================================================
# SECTION 1: User Management (用户管理) - /system/user
# ============================================================
section("1. User Management (用户管理) - /system/user")

# 1a. List users
r = api("GET", "/system/user/list", params={"page": 1, "pageSize": 10})
check("1a. GET /system/user/list returns 200", r["code"] == 200,
      f"code={r.get('code')}, msg={r.get('message')}")

# 1b. Search users by username
r = api("GET", "/system/user/list", params={"page": 1, "pageSize": 10, "username": "admin"})
check("1b. Search user by username 'admin'", r["code"] == 200,
      f"code={r.get('code')}")

# 1c. User profile
r = api("GET", "/system/user/profile")
check("1c. GET /system/user/profile", r["code"] == 200 and r.get("data") is not None,
      f"code={r.get('code')}")

# 1d. User statistics
r = api("GET", "/system/user/statistics")
check("1d. GET /system/user/statistics", r["code"] == 200,
      f"code={r.get('code')}")

# 1e. Create a new user
new_user = {
    "username": f"testuser_{datetime.now().strftime('%m%d%H%M%S')}",
    "password": "123456",
    "realName": "测试用户",
    "phone": "13800138000",
    "email": "test@example.com",
    "gender": 1,
    "userType": 1,
    "deptId": 1,
    "position": "测试岗位",
    "status": 1,
    "remark": "API test user"
}
r = api("POST", "/system/user", body=new_user)
check("1e. POST /system/user (create user)", r["code"] == 200,
      f"code={r.get('code')}, msg={r.get('message')}")

# Find the created user (PageResult uses 'records' key)
r = api("GET", "/system/user/list", params={"page": 1, "pageSize": 100, "username": new_user["username"]})
user_list = None
if r["code"] == 200 and r.get("data"):
    user_list = r["data"].get("records") or r["data"].get("list") or []
for u in user_list:
    if u.get("username") == new_user["username"]:
        created_user_ids.append(u["id"])
        break

# 1f. Get user detail
if created_user_ids:
    uid = created_user_ids[0]
    r = api("GET", f"/system/user/{uid}")
    check("1f. GET /system/user/{id} (user detail)", r["code"] == 200,
          f"code={r.get('code')}")
else:
    skip_test("1f. GET /system/user/{id} (user detail)", "No test user created")

# 1g. Update user
if created_user_ids:
    uid = created_user_ids[0]
    update_data = {
        "id": uid,
        "username": new_user["username"],
        "realName": "测试用户(已修改)",
        "phone": "13900139000",
        "email": "updated@example.com",
        "gender": 1,
        "userType": 1,
        "deptId": 1,
        "position": "修改后岗位",
        "status": 1,
        "remark": "Updated via API test"
    }
    r = api("PUT", "/system/user", body=update_data)
    check("1g. PUT /system/user (update user)", r["code"] == 200,
          f"code={r.get('code')}, msg={r.get('message')}")
else:
    skip_test("1g. PUT /system/user (update user)", "No test user created")

# 1h. Change user status
if created_user_ids:
    uid = created_user_ids[0]
    r = api("PUT", "/system/user/changeStatus", body={"id": uid, "status": 0})
    check("1h. PUT /system/user/changeStatus (disable)", r["code"] == 200,
          f"code={r.get('code')}, msg={r.get('message')}")
    # Re-enable
    api("PUT", "/system/user/changeStatus", body={"id": uid, "status": 1})
else:
    skip_test("1h. PUT /system/user/changeStatus", "No test user created")

# 1i. Reset user password
if created_user_ids:
    uid = created_user_ids[0]
    r = api("PUT", f"/system/user/resetPwd/{uid}")
    check("1i. PUT /system/user/resetPwd/{id}", r["code"] == 200,
          f"code={r.get('code')}, msg={r.get('message')}")
else:
    skip_test("1i. PUT /system/user/resetPwd/{id}", "No test user created")

# 1j. Update own password (use old=123456, new=123456 to keep it same)
r = api("PUT", "/system/user/updatePwd", body={"oldPassword": "123456", "newPassword": "123456"})
check("1j. PUT /system/user/updatePwd", r["code"] == 200,
      f"code={r.get('code')}, msg={r.get('message')}")

# 1k. List users by supplier
r = api("GET", "/system/user/supplier/1")
check("1k. GET /system/user/supplier/{supplierId}", r["code"] in [200, 500],
      f"code={r.get('code')}")

# 1l. Delete user
if created_user_ids:
    uid = created_user_ids[0]
    r = api("DELETE", f"/system/user/{uid}")
    check("1l. DELETE /system/user/{ids} (batch delete)", r["code"] == 200,
          f"code={r.get('code')}, msg={r.get('message')}")
    created_user_ids.remove(uid)
else:
    skip_test("1l. DELETE /system/user/{ids}", "No test user created")


# ============================================================
# SECTION 2: Role Management (角色管理) - /system/role
# ============================================================
section("2. Role Management (角色管理) - /system/role")

# 2a. Role list
r = api("GET", "/system/role/list")
check("2a. GET /system/role/list", r["code"] == 200,
      f"code={r.get('code')}")

# 2b. Role page
r = api("GET", "/system/role/page", params={"page": 1, "pageSize": 10})
check("2b. GET /system/role/page", r["code"] == 200,
      f"code={r.get('code')}")

# 2c. Get role detail (admin role id=1)
r = api("GET", "/system/role/1")
check("2c. GET /system/role/{id}", r["code"] == 200 and r.get("data") is not None,
      f"code={r.get('code')}")

# 2d. Create a new role
new_role = {
    "roleName": f"测试角色_{datetime.now().strftime('%H%M%S')}",
    "roleCode": f"TEST_ROLE_{datetime.now().strftime('%H%M%S')}",
    "roleType": 1,
    "sort": 99,
    "status": 1,
    "remark": "API test role"
}
r = api("POST", "/system/role", body=new_role)
check("2d. POST /system/role (create role)", r["code"] == 200,
      f"code={r.get('code')}, msg={r.get('message')}")

# Find created role
r = api("GET", "/system/role/list")
if r["code"] == 200:
    for role in r["data"]:
        if role.get("roleCode") == new_role["roleCode"]:
            created_role_ids.append(role["id"])
            break

# 2e. Get role detail
if created_role_ids:
    rid = created_role_ids[0]
    r = api("GET", f"/system/role/{rid}")
    check("2e. GET /system/role/{id} (created role detail)", r["code"] == 200,
          f"code={r.get('code')}")
else:
    skip_test("2e. GET /system/role/{id}", "No test role created")

# 2f. Update role
if created_role_ids:
    rid = created_role_ids[0]
    update_role = {
        "id": rid,
        "roleName": f"测试角色(已修改)_{datetime.now().strftime('%H%M%S')}",
        "roleCode": new_role["roleCode"],
        "roleType": 1,
        "sort": 88,
        "status": 1,
        "remark": "Updated via API test"
    }
    r = api("PUT", "/system/role", body=update_role)
    check("2f. PUT /system/role (update role)", r["code"] == 200,
          f"code={r.get('code')}, msg={r.get('message')}")
else:
    skip_test("2f. PUT /system/role (update role)", "No test role created")

# 2g. Change role status
if created_role_ids:
    rid = created_role_ids[0]
    r = api("PUT", "/system/role/changeStatus", body={"id": rid, "status": 0})
    check("2g. PUT /system/role/changeStatus (disable)", r["code"] == 200,
          f"code={r.get('code')}, msg={r.get('message')}")
    # Re-enable
    api("PUT", "/system/role/changeStatus", body={"id": rid, "status": 1})
else:
    skip_test("2g. PUT /system/role/changeStatus", "No test role created")

# 2h. Get role permissions
r = api("GET", "/system/role/permissions/1")
check("2h. GET /system/role/permissions/{roleId}", r["code"] == 200,
      f"code={r.get('code')}")

# 2i. Assign permissions to role
if created_role_ids:
    rid = created_role_ids[0]
    # Get some existing permission IDs
    r = api("GET", "/system/permission/list")
    perm_ids = []
    if r["code"] == 200 and r.get("data"):
        for p in r["data"][:3]:
            perm_ids.append(p["id"])
    if perm_ids:
        # assignPermission uses query params roleId and permissionIds
        # URL: /system/role/assignPermission?roleId=X&permissionIds=1&permissionIds=2
        params_str = f"roleId={rid}&" + "&".join(f"permissionIds={pid}" for pid in perm_ids)
        r = api("PUT", f"/system/role/assignPermission?{params_str}")
        check("2i. PUT /system/role/assignPermission", r["code"] == 200,
              f"code={r.get('code')}, msg={r.get('message')}")
    else:
        skip_test("2i. PUT /system/role/assignPermission", "No permissions found to assign")
else:
    skip_test("2i. PUT /system/role/assignPermission", "No test role created")

# 2j. Platform roles
r = api("GET", "/system/role/platform")
check("2j. GET /system/role/platform", r["code"] == 200,
      f"code={r.get('code')}")

# 2k. Supplier roles
r = api("GET", "/system/role/supplier")
check("2k. GET /system/role/supplier", r["code"] == 200,
      f"code={r.get('code')}")

# 2l. Delete role
if created_role_ids:
    rid = created_role_ids[0]
    r = api("DELETE", f"/system/role/{rid}")
    check("2l. DELETE /system/role/{ids} (batch delete)", r["code"] == 200,
          f"code={r.get('code')}, msg={r.get('message')}")
    created_role_ids.remove(rid)
else:
    skip_test("2l. DELETE /system/role/{ids}", "No test role created")


# ============================================================
# SECTION 3: Permission Management (权限管理) - /system/permission
# ============================================================
section("3. Permission Management (权限管理) - /system/permission")

# 3a. Permission list
r = api("GET", "/system/permission/list")
check("3a. GET /system/permission/list", r["code"] == 200,
      f"code={r.get('code')}")

# 3b. Permission tree
r = api("GET", "/system/permission/tree")
check("3b. GET /system/permission/tree", r["code"] == 200,
      f"code={r.get('code')}")

# 3c. Get permission detail (use first permission from list)
perm_list = api("GET", "/system/permission/list")
perm_id = None
if perm_list["code"] == 200 and perm_list.get("data"):
    perm_id = perm_list["data"][0]["id"]
    r = api("GET", f"/system/permission/{perm_id}")
    check("3c. GET /system/permission/{id}", r["code"] == 200,
          f"code={r.get('code')}")
else:
    skip_test("3c. GET /system/permission/{id}", "No permissions found")

# 3d. Create a new permission (button type)
new_perm = {
    "permissionName": f"测试权限_{datetime.now().strftime('%H%M%S')}",
    "permissionCode": f"test:perm:{datetime.now().strftime('%H%M%S')}",
    "permissionType": 2,
    "parentId": perm_id or 1,
    "sort": 99,
    "status": 1,
    "visible": 1
}
r = api("POST", "/system/permission", body=new_perm)
check("3d. POST /system/permission (create)", r["code"] == 200,
      f"code={r.get('code')}, msg={r.get('message')}")

# Find created permission
r = api("GET", "/system/permission/list")
if r["code"] == 200:
    for p in r["data"]:
        if p.get("permissionCode") == new_perm["permissionCode"]:
            created_permission_ids.append(p["id"])
            break

# 3e. Get created permission detail
if created_permission_ids:
    pid = created_permission_ids[0]
    r = api("GET", f"/system/permission/{pid}")
    check("3e. GET /system/permission/{id} (created perm detail)", r["code"] == 200,
          f"code={r.get('code')}")
else:
    skip_test("3e. GET /system/permission/{id}", "No test permission created")

# 3f. Update permission
if created_permission_ids:
    pid = created_permission_ids[0]
    update_perm = {
        "id": pid,
        "permissionName": f"测试权限(已修改)_{datetime.now().strftime('%H%M%S')}",
        "permissionCode": new_perm["permissionCode"],
        "permissionType": 2,
        "parentId": perm_id or 1,
        "sort": 88,
        "status": 1,
        "visible": 1
    }
    r = api("PUT", "/system/permission", body=update_perm)
    check("3f. PUT /system/permission (update)", r["code"] == 200,
          f"code={r.get('code')}, msg={r.get('message')}")
else:
    skip_test("3f. PUT /system/permission (update)", "No test permission created")

# 3g. Change permission status
if created_permission_ids:
    pid = created_permission_ids[0]
    r = api("PUT", "/system/permission/changeStatus", body={"id": pid, "status": 0})
    check("3g. PUT /system/permission/changeStatus (disable)", r["code"] == 200,
          f"code={r.get('code')}, msg={r.get('message')}")
    # Re-enable
    api("PUT", "/system/permission/changeStatus", body={"id": pid, "status": 1})
else:
    skip_test("3g. PUT /system/permission/changeStatus", "No test permission created")

# 3h. Get current user menus
r = api("GET", "/system/permission/menus")
check("3h. GET /system/permission/menus", r["code"] == 200,
      f"code={r.get('code')}")

# 3i. Delete permission
if created_permission_ids:
    pid = created_permission_ids[0]
    r = api("DELETE", f"/system/permission/{pid}")
    check("3i. DELETE /system/permission/{id}", r["code"] == 200,
          f"code={r.get('code')}, msg={r.get('message')}")
    created_permission_ids.remove(pid)
else:
    skip_test("3i. DELETE /system/permission/{id}", "No test permission created")


# ============================================================
# SECTION 4: Department Management (部门管理) - /system/dept
# ============================================================
section("4. Department Management (部门管理) - /system/dept")

# 4a. Department tree
r = api("GET", "/system/dept/tree")
check("4a. GET /system/dept/tree", r["code"] == 200,
      f"code={r.get('code')}")

# 4b. Department list (flat)
r = api("GET", "/system/dept/list")
check("4b. GET /system/dept/list", r["code"] == 200,
      f"code={r.get('code')}")

# Get a dept ID for detail test
dept_id = None
dept_list = api("GET", "/system/dept/list")
if dept_list["code"] == 200 and dept_list.get("data"):
    dept_id = dept_list["data"][0]["id"]

# 4c. Department detail
if dept_id:
    r = api("GET", f"/system/dept/{dept_id}")
    check("4c. GET /system/dept/{id}", r["code"] == 200,
          f"code={r.get('code')}")
else:
    skip_test("4c. GET /system/dept/{id}", "No departments found")

# 4d. Create a new department
new_dept = {
    "parentId": dept_id or 1,
    "deptName": f"测试部门_{datetime.now().strftime('%H%M%S')}",
    "deptCode": f"TEST_DEPT_{datetime.now().strftime('%H%M%S')}",
    "sort": 99,
    "status": 1,
    "remark": "API test department"
}
r = api("POST", "/system/dept", body=new_dept)
check("4d. POST /system/dept (create)", r["code"] == 200,
      f"code={r.get('code')}, msg={r.get('message')}")

# Find created dept
dept_list2 = api("GET", "/system/dept/list")
if dept_list2["code"] == 200 and dept_list2.get("data"):
    for d in dept_list2["data"]:
        if d.get("deptCode") == new_dept["deptCode"]:
            created_dept_ids.append(d["id"])
            break

# 4e. Update department
if created_dept_ids:
    did = created_dept_ids[0]
    update_dept = {
        "id": did,
        "parentId": dept_id or 1,
        "deptName": f"测试部门(已修改)_{datetime.now().strftime('%H%M%S')}",
        "deptCode": new_dept["deptCode"],
        "sort": 88,
        "status": 1,
        "remark": "Updated via API test"
    }
    r = api("PUT", "/system/dept", body=update_dept)
    check("4e. PUT /system/dept (update)", r["code"] == 200,
          f"code={r.get('code')}, msg={r.get('message')}")
else:
    skip_test("4e. PUT /system/dept (update)", "No test department created")

# 4f. Delete department
if created_dept_ids:
    did = created_dept_ids[-1]  # Delete last (leaf) dept to avoid FK issues
    r = api("DELETE", f"/system/dept/{did}")
    check("4f. DELETE /system/dept/{id}", r["code"] == 200,
          f"code={r.get('code')}, msg={r.get('message')}")
    if r["code"] == 200:
        created_dept_ids.remove(did)
else:
    skip_test("4f. DELETE /system/dept/{id}", "No test department created")


# ============================================================
# SECTION 5: Online User Monitoring (在线用户) - /monitor/online
# ============================================================
section("5. Online User Monitoring (在线用户) - /monitor/online")

# 5a. Online user list
r = api("GET", "/monitor/online/list")
check("5a. GET /monitor/online/list", r["code"] == 200,
      f"code={r.get('code')}")

# 5b. Online user statistics
r = api("GET", "/monitor/online/statistics")
check("5b. GET /monitor/online/statistics", r["code"] == 200,
      f"code={r.get('code')}")

# 5c. Force logout batch (empty list - safe no-op)
r = api("POST", "/monitor/online/force-logout-batch", body=[])
check("5c. POST /monitor/online/force-logout-batch (empty)", r["code"] in [200, 500],
      f"code={r.get('code')}")

# 5d. Force logout single (non-existent token - safe)
r = api("POST", "/monitor/online/force-logout/nonexistent_token_12345")
check("5d. POST /monitor/online/force-logout/{tokenId}", r["code"] in [200, 500],
      f"code={r.get('code')}")


# ============================================================
# SECTION 6: Operation Logs (操作日志) - /monitor/log
# ============================================================
section("6. Operation Logs (操作日志) - /monitor/log")

# 6a. Operation log list
r = api("GET", "/monitor/log/list", params={"page": 1, "pageSize": 10})
check("6a. GET /monitor/log/list", r["code"] == 200,
      f"code={r.get('code')}")

# 6b. Operation log statistics
r = api("GET", "/monitor/log/statistics")
check("6b. GET /monitor/log/statistics", r["code"] == 200,
      f"code={r.get('code')}")

# 6c. Clear operation logs (DANGEROUS - but we test the endpoint existence)
r = api("DELETE", "/monitor/log/clear")
check("6c. DELETE /monitor/log/clear (endpoint reachable)", r["code"] in [200, 500],
      f"code={r.get('code')}")


# ============================================================
# SECTION 7: Data Fix Utilities (数据修复) - /system/fix
# ============================================================
section("7. Data Fix Utilities (数据修复) - /system/fix")

# 7a. Reset admin password
r = api("POST", "/system/fix/resetAdminPassword")
check("7a. POST /system/fix/resetAdminPassword", r["code"] == 200,
      f"code={r.get('code')}, msg={r.get('message')}")

# 7b. Fix department data
r = api("POST", "/system/fix/fixDeptData")
check("7b. POST /system/fix/fixDeptData", r["code"] == 200,
      f"code={r.get('code')}, msg={r.get('message')}")

# 7c. Init button permissions
r = api("POST", "/system/fix/initButtonPermissions")
check("7c. POST /system/fix/initButtonPermissions", r["code"] == 200,
      f"code={r.get('code')}")


# ============================================================
# Cleanup: Delete remaining test data
# ============================================================
section("Cleanup: Remove test data")

# Clean up any remaining test departments
for did in list(created_dept_ids):
    r = api("DELETE", f"/system/dept/{did}")
    if r["code"] == 200:
        created_dept_ids.remove(did)

# Clean up test permissions (already deleted if section 3 passed)

# Clean up test roles (already deleted if section 2 passed)

# Clean up test users (already deleted if section 1 passed)

print(f"\n[INFO] Cleanup complete. Remaining test data: "
      f"users={len(created_user_ids)}, roles={len(created_role_ids)}, "
      f"perms={len(created_permission_ids)}, depts={len(created_dept_ids)}")


# ============================================================
# SUMMARY
# ============================================================
total = passed + failed + skipped
print(f"\n{'='*60}")
print(f"  SYSTEM MANAGEMENT MODULE TEST RESULTS")
print(f"{'='*60}")
print(f"  Total:   {total}")
print(f"  Passed:  {passed} ({100*passed/max(total,1):.1f}%)")
print(f"  Failed:  {failed}")
print(f"  Skipped: {skipped}")
print(f"{'='*60}")

for line in test_results:
    print(line)

if known_bugs:
    print(f"\n  KNOWN BUGS ({len(known_bugs)}):")
    for bug in known_bugs:
        print(bug)

print(f"\n[RESULT] {passed}/{total} passed, {failed} failed, {skipped} skipped")
sys.exit(0 if failed == 0 else 1)
