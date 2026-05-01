# 系统管理模块增强

## 更新内容

本次更新为SRM系统添加了完整的系统管理功能，参考OA系统的实现：

### 1. 新增功能模块

#### 1.1 部门管理
- 部门树形结构管理
- 支持无限层级
- 部门增删改查
- 部门负责人设置
- 部门状态管理

#### 1.2 在线用户监控
- 实时在线用户列表
- 在线用户统计（PC端/移动端）
- 强制用户下线
- 用户详情查看

#### 1.3 操作日志
- 操作日志记录
- 日志分页查询
- 日志统计分析
- 日志导出
- 日志清空

### 2. 增强功能

#### 2.1 用户管理增强
- 添加部门关联
- 添加分配角色功能
- 优化查询条件

#### 2.2 新增菜单权限
- 部门管理菜单及按钮权限
- 在线用户菜单及按钮权限
- 操作日志菜单及按钮权限

## 数据库更新

执行以下SQL脚本更新数据库：

```bash
mysql -u root -p srm_huangjiaxiaohu < patch_system_management.sql
```

## 文件清单

### 后端文件

**实体类：**
- `SysDept.java` - 部门实体
- `SysOperLog.java` - 操作日志实体
- `SysLoginLog.java` - 登录日志实体

**DTO/VO：**
- `DeptSaveDTO.java` - 部门保存DTO
- `DeptVO.java` - 部门VO
- `OperLogQueryDTO.java` - 操作日志查询DTO
- `OperLogStatisticsVO.java` - 操作日志统计VO
- `OnlineUserVO.java` - 在线用户VO
- `OnlineUserStatisticsVO.java` - 在线用户统计VO

**Mapper：**
- `SysDeptMapper.java`
- `SysOperLogMapper.java`
- `SysLoginLogMapper.java`

**Service：**
- `SysDeptService.java`
- `SysDeptServiceImpl.java`
- `SysOperLogService.java`
- `SysOperLogServiceImpl.java`
- `SysOnlineService.java`
- `SysOnlineServiceImpl.java`

**Controller：**
- `SysDeptController.java`
- `SysOperLogController.java`
- `SysOnlineController.java`

### 前端文件

**页面组件：**
- `src/views/system/dept/index.vue` - 部门管理页面
- `src/views/system/online/index.vue` - 在线用户页面
- `src/views/system/log/index.vue` - 操作日志页面

**API接口：**
- `src/api/system.js` - 新增部门、在线用户、操作日志API

**路由配置：**
- `src/router/index.js` - 新增路由配置

## 权限配置

新增权限编码：

### 部门管理
- `system:dept` - 部门管理菜单
- `system:dept:add` - 新增部门
- `system:dept:edit` - 编辑部门
- `system:dept:remove` - 删除部门

### 在线用户
- `system:online` - 在线用户菜单
- `system:online:forceLogout` - 强制下线

### 操作日志
- `system:log` - 操作日志菜单
- `system:log:query` - 日志查询
- `system:log:export` - 日志导出
- `system:log:clear` - 日志清空

## 使用说明

1. 执行数据库补丁脚本
2. 重启后端服务
3. 刷新前端页面
4. 系统管理菜单下将显示新增的模块

## 注意事项

1. 在线用户功能依赖Redis存储用户会话信息
2. 操作日志默认记录所有接口操作
3. 强制下线功能会清除用户的登录Token
