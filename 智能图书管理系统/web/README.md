# 智能图书管理系统 - 前端页面

## 项目结构

```
web/
├── index.html                    # 首页
├── css/
│   └── style.css                # 自定义样式文件
├── js/
│   └── main.js                  # 主JavaScript文件
├── images/                      # 图片资源目录
└── pages/
    ├── user/                    # 用户相关页面
    │   ├── login.html          # 登录页面
    │   ├── register.html       # 注册页面
    │   └── profile.html         # 个人中心
    ├── book/                    # 图书相关页面
    │   ├── bookList.html       # 图书列表
    │   └── bookDetail.html     # 图书详情
    ├── borrow/                  # 借阅相关页面
    │   ├── borrowRecord.html   # 借阅记录
    │   ├── borrowConfirm.html  # 借阅确认
    │   └── returnConfirm.html  # 归还确认
    └── admin/                   # 管理员页面
        ├── adminDashboard.html # 管理员后台
        ├── bookManage.html     # 图书管理
        ├── bookAdd.html        # 添加图书
        ├── bookEdit.html       # 编辑图书
        ├── userManage.html     # 用户管理
        └── statistics.html     # 统计报表
```

## 页面说明

### 用户端页面

1. **首页 (index.html)**
   - 系统轮播图
   - 快速搜索功能
   - 热门图书推荐
   - 系统公告

2. **登录页面 (pages/user/login.html)**
   - 用户登录表单
   - 记住我功能
   - 注册链接

3. **注册页面 (pages/user/register.html)**
   - 用户注册表单
   - 表单验证
   - 登录链接

4. **图书列表 (pages/book/bookList.html)**
   - 图书搜索和筛选
   - 图书卡片展示
   - 分页功能

5. **图书详情 (pages/book/bookDetail.html)**
   - 图书详细信息
   - 借阅功能
   - 收藏功能

6. **借阅记录 (pages/borrow/borrowRecord.html)**
   - 当前借阅
   - 历史记录
   - 逾期记录
   - 续借和归还功能

7. **个人中心 (pages/user/profile.html)**
   - 个人信息管理
   - 密码修改

### 管理员页面

1. **管理员后台 (pages/admin/adminDashboard.html)**
   - 数据统计卡片
   - 快捷操作
   - 最近借阅记录

2. **图书管理 (pages/admin/bookManage.html)**
   - 图书列表
   - 搜索和筛选
   - 编辑和删除功能
   - 批量操作

3. **添加图书 (pages/admin/bookAdd.html)**
   - 图书信息录入表单

4. **编辑图书 (pages/admin/bookEdit.html)**
   - 图书信息编辑表单

5. **用户管理 (pages/admin/userManage.html)**
   - 用户列表
   - 用户搜索和筛选
   - 用户操作（查看、编辑、禁用）

6. **统计报表 (pages/admin/statistics.html)**
   - 借阅趋势图
   - 图书分类统计
   - 用户活跃度统计
   - 热门图书排行

## 技术栈

- **HTML5**: 页面结构
- **CSS3**: 样式设计
- **Bootstrap 5.3.0**: UI框架
- **Bootstrap Icons**: 图标库
- **JavaScript**: 交互功能

## 使用方法

### 1. 直接打开HTML文件

可以直接在浏览器中打开各个HTML文件进行预览。

### 2. 使用本地服务器（推荐）

由于使用了相对路径，建议使用本地服务器运行：

```bash
# 使用Python（如果已安装）
python -m http.server 8000

# 使用Node.js的http-server
npx http-server -p 8000

# 使用PHP
php -S localhost:8000
```

然后在浏览器中访问：`http://localhost:8000`

### 3. 集成到Java Web项目

将这些HTML文件转换为JSP文件，并集成到Tomcat服务器中。

## 功能特性

### 已实现功能

- ✅ 响应式设计（支持桌面、平板、手机）
- ✅ 导航栏和页脚组件
- ✅ 表单验证
- ✅ 搜索和筛选功能
- ✅ 分页功能
- ✅ 标签页切换
- ✅ 模态框和提示
- ✅ 基础交互功能

### 待集成功能

- ⏳ 后端API接口调用
- ⏳ 数据动态加载
- ⏳ 用户认证和授权
- ⏳ 图表数据可视化（可集成Chart.js或ECharts）
- ⏳ 文件上传功能
- ⏳ 实时数据更新

## 样式说明

### 颜色方案

- 主色调：蓝色 (#007bff)
- 成功色：绿色 (#28a745)
- 警告色：黄色 (#ffc107)
- 危险色：红色 (#dc3545)

### 响应式断点

- 移动端：< 768px
- 平板端：768px - 1199px
- 桌面端：≥ 1200px

## 注意事项

1. **路径问题**：所有页面使用相对路径，确保目录结构正确
2. **图片资源**：当前使用占位图，需要替换为实际图片
3. **数据模拟**：当前页面使用静态数据，需要连接后端API
4. **浏览器兼容**：建议使用现代浏览器（Chrome、Firefox、Edge等）

## 后续开发建议

1. 将HTML转换为JSP，集成后端数据
2. 添加AJAX异步请求功能
3. 实现Session管理
4. 添加图表库（Chart.js或ECharts）实现数据可视化
5. 优化移动端体验
6. 添加加载动画和错误处理
7. 实现文件上传功能
8. 添加数据导出功能

## 联系与支持

如有问题，请参考系统架构设计文档和页面结构详细设计文档。

