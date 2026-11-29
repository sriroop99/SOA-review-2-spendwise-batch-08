# SpendWise PS033 - Microservices Launch Script for PowerShell
Write-Host "=========================================================================" -ForegroundColor Cyan
Write-Host "  SpendWise PS033 - Corporate Financial Expense Analytics" -ForegroundColor Cyan
Write-Host "  Hackathon Review 1: Spring Boot & Spring Cloud Microservices" -ForegroundColor Cyan
Write-Host "=========================================================================`n" -ForegroundColor Cyan

$baseDir = "D:\review 2 soa\PS033"

$services = @(
    @{ Name = "Eureka Server"; Dir = "eurekaserver"; Port = 8761; Delay = 10 },
    @{ Name = "Auth Service"; Dir = "authservice"; Port = 8081; Delay = 5 },
    @{ Name = "Category Service"; Dir = "categoryservice"; Port = 8083; Delay = 5 },
    @{ Name = "Expense Service"; Dir = "expenseservice"; Port = 8082; Delay = 5 },
    @{ Name = "Report Service"; Dir = "reportservice"; Port = 8084; Delay = 5 },
    @{ Name = "API Gateway"; Dir = "apigateway"; Port = 8080; Delay = 2 }
)

$i = 1
foreach ($svc in $services) {
    Write-Host "[$i/6] Starting $($svc.Name) on port $($svc.Port)..." -ForegroundColor Yellow
    $svcPath = Join-Path $baseDir $svc.Dir
    Start-Process -FilePath "cmd.exe" -ArgumentList "/k cd /d `"$svcPath`" && mvnw.cmd spring-boot:run"
    Start-Sleep -Seconds $svc.Delay
    $i++
}

Write-Host "`nAll 6 services have been launched!" -ForegroundColor Green
Write-Host "- Eureka Dashboard: http://localhost:8761" -ForegroundColor White
Write-Host "- API Gateway:      http://localhost:8080`n" -ForegroundColor White
