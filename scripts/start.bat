@echo off
chcp 65001 >nul
title springboot-pdf

echo [INFO] 正在启动 springboot-pdf 服务...

rem 切换到项目根目录（脚本的上一级目录）
cd /d "%~dp0.."

if not exist "target\springboot-pdf-1.0.0.jar" (
    echo [INFO] 未发现 jar 包，开始构建...
    call mvn clean package -DskipTests -q
    if errorlevel 1 (
        echo [ERROR] 构建失败，请检查 Maven 环境和代码。
        pause
        exit /b 1
    )
)

if exist "logs" rd /s /q "logs"
mkdir logs

echo [INFO] 启动服务（端口 8080），日志输出到 logs\app.log
start "springboot-pdf" /min java -jar target\springboot-pdf-1.0.0.jar > logs\app.log 2>&1

timeout /t 8 /nobreak >nul

netstat -ano | findstr ":8080 .*LISTENING" >nul 2>&1
if %errorlevel%==0 (
    echo [INFO] 服务启动成功！访问: http://localhost:8080/api/users
) else (
    echo [WARN] 服务可能仍在启动中，请稍后查看 logs\app.log
)
pause
