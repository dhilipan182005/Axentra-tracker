$body = '{"identifier":"ADMIN001","password":"Jjcet@PlacementCell"}'
$res = Invoke-RestMethod -Uri 'http://localhost:8080/api/auth/login' -Method Post -Body $body -ContentType 'application/json'
$headers = @{ "Authorization" = "Bearer " + $res.token; "Content-Type" = "application/json" }

# 1. Update department 1 departmentCode to 901
$deptBody = @{ name = "TEST-CSE"; departmentCode = "901" } | ConvertTo-Json
$deptRes = Invoke-RestMethod -Uri 'http://localhost:8080/api/admin/departments/1/rename' -Method Put -Body $deptBody -Headers $headers
Write-Host "Updated Dept 1 code to 901:" $deptRes.data.departmentCode

# 2. Check or create teacher
$teachers = Invoke-RestMethod -Uri 'http://localhost:8080/api/admin/teachers' -Method Get -Headers $headers
$targetTeacher = $teachers.data | Where-Object { $_.email -eq "test.teacher@jjcet.ac.in" }

if ($null -eq $targetTeacher) {
    Write-Host "Creating dedicated test teacher: test.teacher@jjcet.ac.in / Teacher@123"
    $createBody = @{
        name = "Test Teacher"
        userId = "test.teacher@jjcet.ac.in"
        email = "test.teacher@jjcet.ac.in"
        password = "Teacher@123"
        accessType = "TEACHER"
        gender = "MALE"
        departmentId = 1
    } | ConvertTo-Json
    
    $createRes = Invoke-RestMethod -Uri 'http://localhost:8080/api/admin/teachers' -Method Post -Body $createBody -Headers $headers
    Write-Host "Created teacher response:" ($createRes | ConvertTo-Json)
}

# Refresh teacher list and ensure target teacher has 0 assigned sections initially (Test 13.1)
$teachers = Invoke-RestMethod -Uri 'http://localhost:8080/api/admin/teachers' -Method Get -Headers $headers
$targetTeacher = $teachers.data | Where-Object { $_.email -eq "test.teacher@jjcet.ac.in" }
Write-Host "Target teacher ID:" $targetTeacher.id "Sections:" $targetTeacher.assignedSectionsCount

# Reset assigned sections to empty for initial test 13.1
$secBody = @{ sectionIds = @() } | ConvertTo-Json
Invoke-RestMethod -Uri ("http://localhost:8080/api/admin/teachers/" + $targetTeacher.id + "/sections") -Method Put -Body $secBody -Headers $headers
Write-Host "Cleared sections for teacher ID:" $targetTeacher.id

# 3. Create students in Section 1 up to 12 students total
$currStudents = Invoke-RestMethod -Uri 'http://localhost:8080/api/admin/students?sectionId=1' -Method Get -Headers $headers
Write-Host "Current students in Section 1:" $currStudents.data.Count
$existingCount = $currStudents.data.Count

for ($i = $existingCount + 1; $i -le 12; $i++) {
    $numStr = $i.ToString("D3")
    $reg = "811323901" + $numStr
    $name = "Student " + $i
    $stBody = @{
        name = $name
        registerNumber = $reg
        gender = "MALE"
        departmentId = 1
        year = 2
        sectionId = 1
        hosteller = $false
        eveningClassEnabled = $false
        active = $true
    } | ConvertTo-Json
    try {
        Invoke-RestMethod -Uri 'http://localhost:8080/api/admin/students' -Method Post -Body $stBody -Headers $headers
        Write-Host "Created student $reg - $name"
    } catch {
        Write-Host ("Failed to create student " + $reg + ": " + $_.Exception.Message)
    }
}

# Check final count in section 1
$finalStudents = Invoke-RestMethod -Uri 'http://localhost:8080/api/admin/students?sectionId=1' -Method Get -Headers $headers
Write-Host "Final student count in section 1:" $finalStudents.data.Count
foreach ($st in $finalStudents.data) {
    Write-Host "   ID:" $st.id "Reg:" $st.registerNo "Name:" $st.name
}
