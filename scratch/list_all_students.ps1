$body = '{"identifier":"ADMIN001","password":"Jjcet@PlacementCell"}'
$res = Invoke-RestMethod -Uri 'http://localhost:8080/api/auth/login' -Method Post -Body $body -ContentType 'application/json'
$headers = @{ "Authorization" = "Bearer " + $res.token; "Content-Type" = "application/json" }

$allStudents = Invoke-RestMethod -Uri 'http://localhost:8080/api/admin/students' -Method Get -Headers $headers
Write-Host "Total students in DB:" $allStudents.data.Count
foreach ($s in $allStudents.data) {
    Write-Host "ID:" $s.id "Reg:" $s.registerNumber "Name:" $s.name "Sec:" $s.sectionName "Dept:" $s.departmentName
}
