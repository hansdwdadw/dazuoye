MySQL JDBC 驱动安装说明
==========================

本目录用于存放MySQL JDBC驱动程序。

需要文件：
- mysql-connector-j-8.0.x.jar

下载方法：
---------
1. 官方下载地址（推荐）：
   https://dev.mysql.com/downloads/connector/j/

2. 下载步骤：
   a) 访问上述网址
   b) 选择 "Platform Independent"（平台无关）版本
   c) 下载 ZIP 压缩包（如 mysql-connector-j-8.0.33.zip）
   d) 解压ZIP文件
   e) 找到 mysql-connector-j-8.0.33.jar 文件
   f) 将 .jar 文件复制到此目录（lib/）

3. 备用下载地址（Maven中央仓库）：
   https://repo1.maven.org/maven2/mysql/mysql-connector-java/8.0.33/mysql-connector-java-8.0.33.jar
   （直接下载，无需解压）

文件要求：
---------
- 文件名格式：mysql-connector-j-8.0.x.jar 或 mysql-connector-java-8.0.x.jar
- 版本：建议使用 8.0.x 版本（兼容MySQL 8.0）
- 文件大小：约 2-3 MB

安装后的目录结构应该是：
WEB-INF/
  ├── lib/
  │   ├── mysql-connector-j-8.0.33.jar  ← 驱动文件（必须有）
  │   └── README_JDBC驱动说明.txt       ← 本说明文件（可删除）
  └── web.xml

验证安装：
---------
1. 确认 .jar 文件在此目录中
2. 重新编译项目
3. 启动Tomcat
4. 访问测试页面：http://localhost:8080/test/db

如有问题，请参考《数据库连接测试步骤.md》文档。

