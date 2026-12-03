$baseUrl = "http://localhost:8080"
$tLoginBody = @{
    identifier = "tch_sec_940435@jjcet.ac.in"
    password = "Teacher@123"
} | ConvertTo-Json

$tToken = (Invoke-RestMethod -Uri "$baseUrl/api/auth/login" -Method Post -Body $tLoginBody -ContentType "application/json").token

Write-Host "--- Testing Closed Session Save Rejection (AN session) ---"
$anBody = "[" + (@{
    studentId = 1
    session = "AN"
    status = "P"
    date = (Get-Date).ToString("yyyy-MM-dd")
} | ConvertTo-Json) + "]"

try {
    Invoke-RestMethod -Uri "$baseUrl/api/teacher/attendance/bulk" -Method Post -Headers @{ Authorization = "Bearer $tToken" } -Body $anBody -ContentType "application/json"
    Write-Host "FAILED: Save was allowed during closed AN session!"
} catch {
    $stream = $_.Exception.Response.GetResponseStream()
    $reader = New-Object System.IO.StreamReader($stream)
    $respJson = $reader.ReadToEnd()
    Write-Host "PASS: Server rejected closed session saving:"
    Write-Host $respJson
}
