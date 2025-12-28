@echo off
chcp 65001 >nul
echo ============================================
echo MySQL JDBC 驱动自动下载脚本
echo ============================================
echo.

set "LIB_DIR=src\main\webapp\WEB-INF\lib"
set "JAR_FILE=%LIB_DIR%\mysql-connector-j-8.0.33.jar"
set "DOWNLOAD_URL=https://repo1.maven.org/maven2/mysql/mysql-connector-java/8.0.33/mysql-connector-java-8.0.33.jar"

REM 检查lib目录是否存在
if not exist "%LIB_DIR%" (
    echo 创建lib目录...
    mkdir "%LIB_DIR%"
)

REM 检查文件是否已存在
if exist "%JAR_FILE%" (
    echo [✓] JDBC驱动文件已存在: %JAR_FILE%
    echo.
    pause
    exit /b 0
)

echo 正在下载MySQL JDBC驱动...
echo 下载地址: %DOWNLOAD_URL%
echo.

REM 使用PowerShell下载文件
powershell -Command "try { Invoke-WebRequest -Uri '%DOWNLOAD_URL%' -OutFile '%JAR_FILE%' -UseBasicParsing; Write-Host '[✓] 下载成功!' } catch { Write-Host '[×] 下载失败:' $_.Exception.Message; Write-Host ''; Write-Host '请手动下载:' '%DOWNLOAD_URL%'; Write-Host '保存到:' '%JAR_FILE%' }"

if exist "%JAR_FILE%" (
    echo.
    echo ============================================
    echo [✓] MySQL JDBC驱动下载完成！
    echo 文件位置: %JAR_FILE%
    echo.
    for %%A in ("%JAR_FILE%") do echo 文件大小: %%~zA 字节
    echo ============================================
    echo.
    echo 下一步：
    echo 1. 重新编译项目
    echo 2. 启动Tomcat
    echo 3. 测试数据库连接
    echo.
) else (
    echo.
    echo ============================================
    echo [×] 自动下载失败，请手动下载
    echo ============================================
    echo.
    echo 手动下载步骤：
    echo 1. 访问: %DOWNLOAD_URL%
    echo 2. 右键"另存为"，保存为: mysql-connector-j-8.0.33.jar
    echo 3. 将文件复制到: %LIB_DIR%
    echo.
    echo 或者访问官网下载：
    echo https://dev.mysql.com/downloads/connector/j/
    echo 选择 Platform Independent 版本
    echo.
)

pause

