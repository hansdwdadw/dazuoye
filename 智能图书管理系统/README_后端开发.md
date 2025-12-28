# 智能图书管理系统 - 后端开发说明

## 项目结构

```
智能图书管理系统/
├── sql/                              # SQL脚本
│   ├── database.sql                  # 数据库创建脚本
│   └── init_data.sql                 # 初始数据脚本
├── src/
│   └── main/
│       ├── java/
│       │   └── com/library/
│       │       ├── model/            # 实体类
│       │       │   ├── User.java
│       │       │   ├── Book.java
│       │       │   ├── Category.java
│       │       │   └── BorrowRecord.java
│       │       ├── dao/              # 数据访问层
│       │       │   ├── UserDAO.java
│       │       │   ├── BookDAO.java
│       │       │   ├── BorrowRecordDAO.java
│       │       │   └── CategoryDAO.java
│       │       ├── service/          # 业务逻辑层
│       │       │   ├── UserService.java
│       │       │   ├── BookService.java
│       │       │   └── BorrowService.java
│       │       ├── controller/       # 控制器层（Servlet）
│       │       │   ├── LoginServlet.java
│       │       │   ├── RegisterServlet.java
│       │       │   └── BookListServlet.java
│       │       ├── util/             # 工具类
│       │       │   ├── DBUtil.java
│       │       │   ├── StringUtil.java
│       │       │   ├── DateUtil.java
│       │       │   └── MD5Util.java
│       │       └── filter/           # 过滤器
│       │           ├── EncodingFilter.java
│       │           └── LoginFilter.java
│       ├── resources/
│       │   └── db.properties        # 数据库配置文件
│       └── webapp/
│           ├── WEB-INF/
│           │   └── web.xml           # Web配置文件
│           └── ...                   # 前端页面文件
└── web/                              # 前端页面（已创建）
```

## 环境要求

- JDK 21
- MySQL 8.0
- Tomcat 10.x（或兼容的Servlet容器）
- MySQL JDBC驱动（mysql-connector-java-8.0.x.jar）

## 部署步骤

### 1. 创建数据库

```bash
# 登录MySQL
mysql -u root -p

# 执行SQL脚本
source sql/database.sql
source sql/init_data.sql
```

或者直接在MySQL客户端中执行SQL文件。

### 2. 配置数据库连接

编辑 `src/main/resources/db.properties` 文件：

```properties
db.url=jdbc:mysql://localhost:3306/library_db?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
db.username=root
db.password=你的MySQL密码
```

### 3. 添加MySQL驱动

将MySQL JDBC驱动jar包放到 `src/main/webapp/WEB-INF/lib/` 目录下。

下载地址：https://dev.mysql.com/downloads/connector/j/

### 4. 编译项目

如果使用IDE（如IntelliJ IDEA或Eclipse）：
1. 导入项目
2. 配置项目为Web项目
3. 添加Tomcat服务器
4. 部署并运行

如果使用命令行：
```bash
# 编译Java文件
javac -cp "tomcat/lib/*:webapp/WEB-INF/lib/*" -d classes src/main/java/com/library/**/*.java

# 打包WAR文件
jar cvf library.war -C webapp .
```

### 5. 部署到Tomcat

1. 将项目部署到Tomcat的webapps目录
2. 启动Tomcat
3. 访问 http://localhost:8080/library

## API接口说明

### 用户相关

- `POST /user/login` - 用户登录
  - 参数：username, password
  - 成功：跳转到首页或管理员后台
  - 失败：返回登录页并显示错误信息

- `POST /user/register` - 用户注册
  - 参数：username, password, realName, gender, phone, email
  - 成功：跳转到登录页
  - 失败：返回注册页并显示错误信息

### 图书相关

- `GET /book/list` - 获取图书列表（JSON）
  - 参数：keyword, categoryId, sortBy, page, pageSize
  - 返回：JSON格式的图书列表

## 默认账号

### 管理员
- 用户名：admin
- 密码：admin123

### 普通用户
- 用户名：user001
- 密码：user123

## 注意事项

1. **密码加密**：当前使用MD5加密，实际项目中建议使用BCrypt等更安全的加密方式
2. **事务管理**：借阅和归还操作应该使用事务，当前代码已简化处理
3. **异常处理**：建议添加更完善的异常处理机制
4. **日志记录**：建议添加日志记录功能（如Log4j或SLF4J）
5. **连接池**：当前使用简单的连接管理，建议使用连接池（如HikariCP）

## 后续开发建议

1. 完善其他Servlet（图书详情、借阅、归还等）
2. 添加JSON处理库（如Jackson或Gson）用于API响应
3. 实现分页功能的完整支持
4. 添加数据验证和异常处理
5. 实现文件上传功能（图书封面）
6. 添加日志记录
7. 实现连接池管理
8. 添加单元测试

## 常见问题

### Q: 数据库连接失败？
A: 检查：
1. MySQL服务是否启动
2. 数据库名称、用户名、密码是否正确
3. MySQL JDBC驱动是否正确添加
4. 时区设置是否正确

### Q: 中文乱码？
A: 确保：
1. 数据库字符集为utf8mb4
2. 所有Java文件编码为UTF-8
3. web.xml中配置了字符编码过滤器
4. 请求和响应都设置了UTF-8编码

### Q: 404错误？
A: 检查：
1. Servlet的@WebServlet注解路径是否正确
2. web.xml配置是否正确
3. 项目是否正确部署到Tomcat

