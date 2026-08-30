@echo off
chcp 65001 >nul
title springboot-pdf-stop

echo [INFO] 正在停止 springboot-pdf 服务（端口 8080）...

set "found=0"
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8080" ^| findstr "LISTENING"') do (
    if not "%%a"=="0" (
        echo [INFO] 结束进程 PID: %%a
        taskkill /F /PID %%a >nul 2>&1
        set "found=1"
    )
)

if "%found%"=="1" (
    echo [INFO] 服务已停止。
) else (
    echo [WARN] 未发现监听 8080 端口的进程，服务可能未在运行。
)
pause
