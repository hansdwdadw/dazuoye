# MySQL JDBC 驱动下载脚本
# 使用方法：右键 -> 使用PowerShell运行

$ErrorActionPreference = "Stop"

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "MySQL JDBC 驱动自动下载脚本" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""

# 设置路径
$libDir = "src\main\webapp\WEB-INF\lib"
$jarFile = Join-Path $libDir "mysql-connector-j-8.0.33.jar"
$downloadUrls = @(
    "https://repo1.maven.org/maven2/mysql/mysql-connector-java/8.0.33/mysql-connector-java-8.0.33.jar",
    "https://downloads.mysql.com/archives/get/p/3/file/mysql-connector-java-8.0.33.jar"
)

# 检查并创建lib目录
if (-not (Test-Path $libDir)) {
    Write-Host "创建lib目录..." -ForegroundColor Yellow
    New-Item -ItemType Directory -Path $libDir -Force | Out-Null
    Write-Host "[✓] lib目录创建成功" -ForegroundColor Green
}

# 检查文件是否已存在
if (Test-Path $jarFile) {
    $fileInfo = Get-Item $jarFile
    Write-Host "[✓] JDBC驱动文件已存在" -ForegroundColor Green
    Write-Host "文件位置: $jarFile" -ForegroundColor Cyan
    Write-Host "文件大小: $([math]::Round($fileInfo.Length / 1KB, 2)) KB" -ForegroundColor Cyan
    Write-Host ""
    Read-Host "按Enter键退出"
    exit 0
}

Write-Host "正在下载MySQL JDBC驱动..." -ForegroundColor Yellow
Write-Host ""

$downloaded = $false
foreach ($url in $downloadUrls) {
    try {
        Write-Host "尝试从以下地址下载..." -ForegroundColor Yellow
        Write-Host $url -ForegroundColor Gray
        Write-Host ""
        
        Invoke-WebRequest -Uri $url -OutFile $jarFile -UseBasicParsing
        
        if (Test-Path $jarFile) {
            $fileInfo = Get-Item $jarFile
            $fileSizeMB = [math]::Round($fileInfo.Length / 1MB, 2)
            
            if ($fileSizeMB -gt 1) {
                Write-Host "[✓] 下载成功！" -ForegroundColor Green
                Write-Host ""
                Write-Host "============================================" -ForegroundColor Cyan
                Write-Host "文件信息:" -ForegroundColor Cyan
                Write-Host "  位置: $jarFile" -ForegroundColor White
                Write-Host "  大小: $fileSizeMB MB" -ForegroundColor White
                Write-Host "============================================" -ForegroundColor Cyan
                Write-Host ""
                Write-Host "下一步操作：" -ForegroundColor Yellow
                Write-Host "1. 重新编译项目" -ForegroundColor White
                Write-Host "2. 启动Tomcat服务器" -ForegroundColor White
                Write-Host "3. 测试数据库连接" -ForegroundColor White
                Write-Host ""
                $downloaded = $true
                break
            } else {
                Remove-Item $jarFile -Force
                Write-Host "[×] 下载的文件太小，可能不完整，尝试下一个地址..." -ForegroundColor Red
                Write-Host ""
            }
        }
    } catch {
        Write-Host "[×] 下载失败: $($_.Exception.Message)" -ForegroundColor Red
        Write-Host ""
        continue
    }
}

if (-not $downloaded) {
    Write-Host "============================================" -ForegroundColor Red
    Write-Host "[×] 自动下载失败" -ForegroundColor Red
    Write-Host "============================================" -ForegroundColor Red
    Write-Host ""
    Write-Host "请手动下载MySQL JDBC驱动：" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "方法1 - Maven中央仓库（推荐）：" -ForegroundColor Cyan
    Write-Host "  https://repo1.maven.org/maven2/mysql/mysql-connector-java/8.0.33/mysql-connector-java-8.0.33.jar" -ForegroundColor White
    Write-Host ""
    Write-Host "方法2 - MySQL官网：" -ForegroundColor Cyan
    Write-Host "  https://dev.mysql.com/downloads/connector/j/" -ForegroundColor White
    Write-Host "  选择 Platform Independent 版本" -ForegroundColor White
    Write-Host ""
    Write-Host "下载后，将文件保存到：" -ForegroundColor Yellow
    Write-Host "  $jarFile" -ForegroundColor White
    Write-Host ""
}

Read-Host "按Enter键退出"

