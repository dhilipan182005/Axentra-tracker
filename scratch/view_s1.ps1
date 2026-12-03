$body = '{"identifier":"ADMIN001","password":"Jjcet@PlacementCell"}'
$res = Invoke-RestMethod -Uri 'http://localhost:8080/api/auth/login' -Method Post -Body $body -ContentType 'application/json'
$headers = @{ "Authorization" = "Bearer " + $res.token }
$s1 = Invoke-RestMethod -Uri 'http://localhost:8080/api/admin/students' -Method Get -Headers $headers
$s1.data | ConvertTo-Json -Depth 3
