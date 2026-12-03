$body = '{"identifier":"ADMIN001","password":"Jjcet@PlacementCell"}'
$res = Invoke-RestMethod -Uri 'http://localhost:8080/api/auth/login' -Method Post -Body $body -ContentType 'application/json'
$headers = @{ "Authorization" = "Bearer " + $res.token; "Content-Type" = "application/json" }

# Check departments and sections
$depts = Invoke-RestMethod -Uri 'http://localhost:8080/api/admin/departments' -Method Get -Headers $headers
Write-Host "Departments:"
foreach ($d in $depts.data) {
    Write-Host "Dept ID:" $d.id "Code:" $d.code "Name:" $d.name
    $secRes = Invoke-RestMethod -Uri ("http://localhost:8080/api/admin/departments/" + $d.id + "/sections") -Method Get -Headers $headers
    foreach ($s in $secRes.data) {
        Write-Host "   Section ID:" $s.id "Name:" $s.sectionName
    }
}
