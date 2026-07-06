Write-Host "=== 启动后端服务 ===" -ForegroundColor Green
$backendPath = "c:\Users\breeze\Desktop\kebi-supermarket\backend"
cd $backendPath

Write-Host "启动后端..." -ForegroundColor Yellow
$backendProcess = Start-Process java -ArgumentList "-jar","target\supermarket-1.0.0.jar" -PassThru
Write-Host "后端进程ID: $($backendProcess.Id)" -ForegroundColor Cyan

Start-Sleep -Seconds 15

Write-Host "`n=== 检查后端端口 ===" -ForegroundColor Green
$backendPort = netstat -ano | Select-String ":8787"
if ($backendPort) {
    Write-Host "后端服务已在端口 8787 运行" -ForegroundColor Green
} else {
    Write-Host "后端服务可能还在启动中..." -ForegroundColor Yellow
}

Write-Host "`n=== 启动前端服务 ===" -ForegroundColor Green
$frontendPath = "c:\Users\breeze\Desktop\kebi-supermarket\frontend"
cd $frontendPath

$env:PATH = "D:\project;D:\project\node_modules\.bin;$env:PATH"
Write-Host "启动前端..." -ForegroundColor Yellow
Write-Host "`n=== 服务启动完成 ===" -ForegroundColor Green
Write-Host "后端: http://localhost:8787" -ForegroundColor Cyan
Write-Host "前端: http://localhost:5176" -ForegroundColor Cyan
Write-Host "`n请在新窗口中运行: cd c:\Users\breeze\Desktop\kebi-supermarket\frontend; npm run dev" -ForegroundColor Yellow
