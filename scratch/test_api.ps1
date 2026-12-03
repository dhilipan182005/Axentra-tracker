$body = '{"identifier":"ADMIN001","password":"Jjcet@PlacementCell"}'
$res = Invoke-RestMethod -Uri 'http://localhost:8080/api/auth/login' -Method Post -Body $body -ContentType 'application/json'
Write-Host "Admin Login Success. Token:" ($res.token.Substring(0, 20) + "...")
$headers = @{ "Authorization" = "Bearer " + $res.token }
$teachers = Invoke-RestMethod -Uri 'http://localhost:8080/api/admin/teachers' -Method Get -Headers $headers
Write-Host "Teachers count:" $teachers.data.Count
foreach ($t in $teachers.data) {
    Write-Host "ID:" $t.id "Name:" $t.name "EmpID:" $t.employeeId "Email:" $t.email "Sections:" $t.assignedSectionsCount
}
$sections = Invoke-RestMethod -Uri 'http://localhost:8080/api/admin/sections' -Method Get -Headers $headers -ErrorAction SilentlyContinue
if ($null -eq $sections) {
    $depts = Invoke-RestMethod -Uri 'http://localhost:8080/api/admin/departments' -Method Get -Headers $headers
    Write-Host "Departments:" $depts.data.Count
}
