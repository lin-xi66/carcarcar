@echo off
chcp 65001 >nul
echo ============================================
echo   汽车租赁系统 - JMeter 性能测试启动脚本
echo ============================================
echo.

set JAVA_HOME=C:\Users\27722\tools\jdk-17.0.14+7
set JMETER_HOME=C:\Users\27722\apache-jmeter-5.6.3
set PATH=%JAVA_HOME%\bin;%JMETER_HOME%\bin;%PATH%

echo [INFO] Java:
java -version 2>&1 | findstr /i "version"
echo.

echo [INFO] JMeter:
jmeter --version 2>&1 | findstr /i "5.6"
echo.

echo [INFO] 测试计划: jmeter\car-rental-performance-test.jmx
echo [INFO] 测试报告将输出到 jmeter\report\
echo.

REM 创建报告目录
if not exist "jmeter\report" mkdir jmeter\report

echo [1] 运行 GUI 模式（可视化调试）
echo [2] 运行 CLI 模式（生成 HTML 报告，推荐压测）
echo [3] 仅运行单接口测试（线程组1）
echo [4] 仅运行并发测试（线程组2-5）
echo.
set /p choice=请选择运行模式 (1/2/3/4):

if "%choice%"=="1" (
    echo [INFO] 启动 JMeter GUI 模式...
    jmeter -t jmeter\car-rental-performance-test.jmx
) else if "%choice%"=="2" (
    echo [INFO] 启动 JMeter CLI 模式（非GUI），结果输出到 jmeter\report\...
    set TIMESTAMP=%date:~0,4%%date:~5,2%%date:~8,2%_%time:~0,2%%time:~3,2%
    set TIMESTAMP=%TIMESTAMP: =0%
    jmeter -n -t jmeter\car-rental-performance-test.jmx -l jmeter\report\result-%TIMESTAMP%.jtl -e -o jmeter\report\html-%TIMESTAMP%
    echo.
    echo [INFO] 测试完成！报告已生成到 jmeter\report\html-%TIMESTAMP%\index.html
    pause
) else if "%choice%"=="3" (
    echo [INFO] 仅运行单接口测试...
    set TIMESTAMP=%date:~0,4%%date:~5,2%%date:~8,2%_%time:~0,2%%time:~3,2%
    set TIMESTAMP=%TIMESTAMP: =0%
    jmeter -n -t jmeter\car-rental-performance-test.jmx -l jmeter\report\single-%TIMESTAMP%.jtl -J "01-单接口性能测试" -e -o jmeter\report\single-%TIMESTAMP%
    echo.
    echo [INFO] 测试完成！
    pause
) else if "%choice%"=="4" (
    echo [INFO] 仅运行并发测试...
    set TIMESTAMP=%date:~0,4%%date:~5,2%%date:~8,2%_%time:~0,2%%time:~3,2%
    set TIMESTAMP=%TIMESTAMP: =0%
    jmeter -n -t jmeter\car-rental-performance-test.jmx -l jmeter\report\concurrent-%TIMESTAMP%.jtl -e -o jmeter\report\concurrent-%TIMESTAMP%
    echo.
    echo [INFO] 测试完成！
    pause
) else (
    echo 无效选择，请重新运行。
    pause
)
