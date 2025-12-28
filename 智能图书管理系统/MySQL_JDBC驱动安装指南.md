# MySQL JDBC 驱动安装指南

## 📋 问题说明

您需要下载并安装 MySQL JDBC 驱动才能连接数据库。

**文件路径：** `src/main/webapp/WEB-INF/lib/mysql-connector-j-8.0.x.jar`

---

## 🔽 方法一：从官网下载（推荐）

### 步骤1：访问下载页面

访问 MySQL 官方网站：
```
https://dev.mysql.com/downloads/connector/j/
```

或者直接访问中文页面：
```
https://dev.mysql.com/downloads/connector/j/8.0.html
```

### 步骤2：选择下载版本

1. 在页面中找到 **"Platform Independent"**（平台无关）选项
2. 点击 **"Download"** 按钮
3. 在下载页面，选择 **"No thanks, just start my download"**（无需登录直接下载）

### 步骤3：解压并复制文件

1. **下载的文件格式：** `mysql-connector-j-8.0.33.zip`（版本号可能不同）
2. **解压ZIP文件**，会看到以下结构：
   ```
   mysql-connector-j-8.0.33/
   ├── mysql-connector-j-8.0.33.jar  ← 这就是我们需要的文件
   └── 其他文件...
   ```
3. **复制 .jar 文件**到项目目录：
   ```
   复制：mysql-connector-j-8.0.33.jar
   到：src/main/webapp/WEB-INF/lib/mysql-connector-j-8.0.33.jar
   ```

---

## 🔽 方法二：从 Maven 中央仓库直接下载（快速）

### 直接下载链接

**MySQL Connector/J 8.0.33（推荐）：**
```
https://repo1.maven.org/maven2/mysql/mysql-connector-java/8.0.33/mysql-connector-java-8.0.33.jar
```

**其他版本：**
- 8.0.32: https://repo1.maven.org/maven2/mysql/mysql-connector-java/8.0.32/mysql-connector-java-8.0.32.jar
- 8.0.31: https://repo1.maven.org/maven2/mysql/mysql-connector-java/8.0.31/mysql-connector-java-8.0.31.jar

### 下载步骤

1. **右键点击上面的链接**，选择"另存为"
2. **保存文件名改为：** `mysql-connector-j-8.0.33.jar`
3. **保存位置：** `src/main/webapp/WEB-INF/lib/` 目录

**或者使用命令行下载（Windows PowerShell）：**

```powershell
# 切换到项目根目录
cd "C:\Users\18453\OneDrive\Desktop\智能图书管理系统"

# 创建lib目录（如果不存在）
New-Item -ItemType Directory -Path "src\main\webapp\WEB-INF\lib" -Force

# 下载JDBC驱动（使用PowerShell的Invoke-WebRequest）
Invoke-WebRequest -Uri "https://repo1.maven.org/maven2/mysql/mysql-connector-java/8.0.33/mysql-connector-java-8.0.33.jar" -OutFile "src\main\webapp\WEB-INF\lib\mysql-connector-j-8.0.33.jar"

# 验证文件是否下载成功
Get-ChildItem "src\main\webapp\WEB-INF\lib\"
```

---

## 🔽 方法三：使用 Maven（如果项目使用Maven）

如果您使用Maven管理项目，在 `pom.xml` 中添加依赖：

```xml
<dependencies>
    <dependency>
        <groupId>mysql</groupId>
        <artifactId>mysql-connector-java</artifactId>
        <version>8.0.33</version>
    </dependency>
</dependencies>
```

然后运行：
```bash
mvn clean install
```

---

## ✅ 安装验证

### 检查文件是否存在

安装完成后，确认以下文件存在：

```
src/main/webapp/WEB-INF/lib/mysql-connector-j-8.0.33.jar
```

**检查方法：**

1. **在文件管理器中查看**
   - 打开 `src/main/webapp/WEB-INF/lib/` 目录
   - 应该能看到 `mysql-connector-j-8.0.33.jar` 文件
   - 文件大小约为 2-3 MB

2. **使用命令行检查（Windows PowerShell）**
   ```powershell
   Get-ChildItem "src\main\webapp\WEB-INF\lib\*.jar"
   ```

### 验证驱动是否可用

1. **重新编译项目**
   - 在IDE中：Build → Rebuild Project
   - 或使用Maven：`mvn clean compile`

2. **启动Tomcat服务器**

3. **访问测试页面**
   ```
   http://localhost:8080/test/db
   ```
   
   如果看到 "✅ 数据库连接成功！"，说明驱动安装成功！

---

## 📁 最终目录结构

安装完成后，您的项目结构应该是：

```
智能图书管理系统/
├── src/
│   └── main/
│       ├── resources/
│       │   └── db.properties  ← 数据库配置（已配置）
│       └── webapp/
│           └── WEB-INF/
│               ├── lib/
│               │   └── mysql-connector-j-8.0.33.jar  ← JDBC驱动（需安装）
│               └── web.xml
└── sql/
    ├── database.sql
    └── init_data.sql
```

---

## ❌ 常见问题

### 问题1：下载的文件名不对

**现象：** 下载的文件可能是 `mysql-connector-java-8.0.33.jar` 而不是 `mysql-connector-j-8.0.33.jar`

**解决：** 两种文件名都可以使用，只要文件扩展名是 `.jar` 即可。

### 问题2：找不到lib目录

**解决：** 
- lib目录已为您创建在 `src/main/webapp/WEB-INF/lib/`
- 如果看不到，可能是IDE的视图设置问题，直接在文件管理器中查看

### 问题3：下载速度慢

**解决：** 
- 使用Maven中央仓库链接（方法二）通常下载速度更快
- 或者使用国内镜像站点

### 问题4：文件下载后无法识别

**解决：**
- 确保下载的是 `.jar` 文件，不是 `.zip` 或其他格式
- 如果下载的是ZIP，需要先解压再复制其中的 `.jar` 文件

---

## 🚀 快速安装脚本

如果您想快速安装，可以使用以下PowerShell脚本：

```powershell
# 保存为 install-mysql-driver.ps1 并运行

$projectRoot = "C:\Users\18453\OneDrive\Desktop\智能图书管理系统"
$libDir = Join-Path $projectRoot "src\main\webapp\WEB-INF\lib"
$jarFile = Join-Path $libDir "mysql-connector-j-8.0.33.jar"
$downloadUrl = "https://repo1.maven.org/maven2/mysql/mysql-connector-java/8.0.33/mysql-connector-java-8.0.33.jar"

# 创建lib目录
if (-not (Test-Path $libDir)) {
    New-Item -ItemType Directory -Path $libDir -Force | Out-Null
    Write-Host "✅ 创建lib目录成功" -ForegroundColor Green
}

# 下载驱动
if (-not (Test-Path $jarFile)) {
    Write-Host "正在下载MySQL JDBC驱动..." -ForegroundColor Yellow
    try {
        Invoke-WebRequest -Uri $downloadUrl -OutFile $jarFile -UseBasicParsing
        Write-Host "✅ 下载成功！" -ForegroundColor Green
        Write-Host "文件位置: $jarFile" -ForegroundColor Cyan
    } catch {
        Write-Host "❌ 下载失败: $_" -ForegroundColor Red
        Write-Host "请手动下载: $downloadUrl" -ForegroundColor Yellow
    }
} else {
    Write-Host "✅ JDBC驱动已存在: $jarFile" -ForegroundColor Green
}

# 验证文件
if (Test-Path $jarFile) {
    $fileInfo = Get-Item $jarFile
    Write-Host "`n文件信息:" -ForegroundColor Cyan
    Write-Host "  文件名: $($fileInfo.Name)"
    Write-Host "  文件大小: $([math]::Round($fileInfo.Length / 1MB, 2)) MB"
    Write-Host "  创建时间: $($fileInfo.CreationTime)"
}
```

---

## 📝 下一步

安装完JDBC驱动后，请：

1. ✅ 确认 `db.properties` 中的密码已正确设置（您已设置为 `050425`）
2. ✅ 确认MySQL服务已启动
3. ✅ 确认数据库 `library_db` 已创建
4. ✅ 重新编译项目
5. ✅ 启动Tomcat并测试连接

如有任何问题，请参考《数据库连接测试步骤.md》文档。

