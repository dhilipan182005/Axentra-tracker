$body = '{"identifier":"ADMIN001","password":"Jjcet@PlacementCell"}'
$res = Invoke-RestMethod -Uri 'http://localhost:8080/api/auth/login' -Method Post -Body $body -ContentType 'application/json'
$headers = @{ "Authorization" = "Bearer " + $res.token; "Content-Type" = "application/json" }

$students = Invoke-RestMethod -Uri 'http://localhost:8080/api/admin/students?sectionId=1' -Method Get -Headers $headers
Write-Host "Students count in section 1:" $students.data.Count
foreach ($s in $students.data) {
    Write-Host "ID:" $s.id "RegNo:" $s.registerNumber "Name:" $s.studentName "Section:" $s.sectionName
}
