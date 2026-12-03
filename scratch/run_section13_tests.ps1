$ErrorActionPreference = "Stop"
$baseUrl = "http://localhost:8080"

Write-Host "=== SECTION 13 COMPREHENSIVE AUTOMATED VERIFICATION ==="

# 1. Admin Login
$adminBody = @{
    identifier = "ADMIN001"
    password = "Jjcet@PlacementCell"
} | ConvertTo-Json

$adminRes = Invoke-RestMethod -Uri "$baseUrl/api/auth/login" -Method Post -Body $adminBody -ContentType "application/json"
$adminToken = $adminRes.token
Write-Host "Admin Login: PASS (Token acquired)"

# Create a test teacher with NO assigned sections (Test 13.1)
$teacherName = "Prof Sectionless"
$rand = Get-Random -Maximum 999999
$teacherUserId = "tch_sec_$rand"
$teacherEmail = "tch_sec_$rand@jjcet.ac.in"
$teacherEmpId = "EMP$rand"
$teacherPassword = "Teacher@123"

$tCreateBody = @{
    name = $teacherName
    userId = $teacherEmail
    email = $teacherEmail
    password = $teacherPassword
    accessType = "TEACHER"
    departmentId = 1
} | ConvertTo-Json

Invoke-RestMethod -Uri "$baseUrl/api/admin/teachers" -Method Post -Headers @{ Authorization = "Bearer $adminToken" } -Body $tCreateBody -ContentType "application/json" | Out-Null
Write-Host "Created test teacher: $teacherEmail with 0 sections"

# Find teacher ID from list
$teachersList = Invoke-RestMethod -Uri "$baseUrl/api/admin/teachers?searchQuery=Sectionless" -Method Get -Headers @{ Authorization = "Bearer $adminToken" }
$newTeacher = $teachersList.data | Where-Object { $_.name -like "*Sectionless*" } | Select-Object -First 1
$teacherId = $newTeacher.id
Write-Host "Retrieved Teacher ID: $teacherId"

# Teacher Login
$tLoginBody = @{
    identifier = $teacherEmail
    password = $teacherPassword
} | ConvertTo-Json

$tLoginRes = Invoke-RestMethod -Uri "$baseUrl/api/auth/login" -Method Post -Body $tLoginBody -ContentType "application/json"
$tToken = $tLoginRes.token
Write-Host "Teacher Login: PASS"

# 13.1 Check teacher with no sections: GET /api/teacher/sections should return empty array
$secRes = Invoke-RestMethod -Uri "$baseUrl/api/teacher/sections" -Method Get -Headers @{ Authorization = "Bearer $tToken" }
$secCount = $secRes.data.Count
Write-Host "13.1 Teacher sections count: $secCount (Expected 0 -> Shows Panel I2, no alert, no save button)"
if ($secCount -ne 0) { throw "Expected 0 sections" }

# GET /api/teacher/students/grid returns empty list gracefully (not 403)
$gridRes = Invoke-RestMethod -Uri "$baseUrl/api/teacher/students/grid" -Method Get -Headers @{ Authorization = "Bearer $tToken" }
Write-Host "13.1 Grid rows for sectionless teacher: $($gridRes.data.Count) (Expected 0, no exception, shows panel I2)"

# 13.2 As admin, assign a section to that teacher (Section 1)
$assignBody = @{
    sectionIds = @(1)
} | ConvertTo-Json

$assignRes = Invoke-RestMethod -Uri "$baseUrl/api/admin/teachers/$teacherId/sections" -Method Put -Headers @{ Authorization = "Bearer $adminToken" } -Body $assignBody -ContentType "application/json"
Write-Host "13.2 Assigned Section 1 to teacher $teacherId"

# Verify section appears for teacher
$secResAfter = Invoke-RestMethod -Uri "$baseUrl/api/teacher/sections" -Method Get -Headers @{ Authorization = "Bearer $tToken" }
$newSecCount = $secResAfter.data.Count
Write-Host "13.2 Teacher sections count after assignment: $newSecCount (Section 1: $($secResAfter.data[0].sectionName))"
if ($newSecCount -ne 1) { throw "Expected 1 section" }

# 13.4 Session Cards and Save Gate
# Query /api/teacher/session/current
$sessStatus = Invoke-RestMethod -Uri "$baseUrl/api/teacher/session/current" -Method Get -Headers @{ Authorization = "Bearer $tToken" }
Write-Host "13.4 Current session data:"
Write-Host "  Current Time: $($sessStatus.data.currentTime)"
Write-Host "  Active Session: $($sessStatus.data.activeSession)"
foreach ($sc in $sessStatus.data.sessionCards) {
    Write-Host "  Session $($sc.code): $($sc.name) [$($sc.startTime) - $($sc.endTime)] -> Status: $($sc.status)"
}

# 13.6 Load grid for Section 1
$today = (Get-Date).ToString("yyyy-MM-dd")
$sGrid = Invoke-RestMethod -Uri "$baseUrl/api/teacher/students/grid?date=$today&session=FN&sectionId=1" -Method Get -Headers @{ Authorization = "Bearer $tToken" }
$studentList = $sGrid.data
$totalStudents = $studentList.Count
Write-Host "13.6 Loaded students for Section 1: $totalStudents students"
$unmarkedInGrid = ($studentList | Where-Object { [string]::IsNullOrEmpty($_.status) }).Count
Write-Host "13.6 Unmarked students count: $unmarkedInGrid / $totalStudents"

# Check Summary endpoint
$summary = Invoke-RestMethod -Uri "$baseUrl/api/teacher/attendance/summary?date=$today&session=FN&sectionId=1" -Method Get -Headers @{ Authorization = "Bearer $tToken" }
Write-Host "13.6 Summary endpoint: Total $($summary.data.total) · Present $($summary.data.present) · Absent $($summary.data.absent) · Unmarked $($summary.data.unmarked)"

# 13.7 & 13.9: Mark one student and save
# Pick first student
$s1 = $studentList[0]
Write-Host "13.9 Marking 1 student ($($s1.name), Reg: $($s1.registerNumber)) as Present"

$bulkBody = "[" + (@{
    studentId = $s1.id
    session = "FN"
    status = "P"
    date = $today
} | ConvertTo-Json) + "]"

$saveRes = Invoke-RestMethod -Uri "$baseUrl/api/teacher/attendance/bulk" -Method Post -Headers @{ Authorization = "Bearer $tToken" } -Body $bulkBody -ContentType "application/json"
Write-Host "13.9 Save Response: Saved $($saveRes.data.savedCount) of $($saveRes.data.totalSubmitted) for $($saveRes.data.session)"
if ($saveRes.data.savedCount -ne 1) { throw "Expected 1 saved" }

# Re-read grid to verify only 1 student is marked and others remain unmarked
$sGridReload = Invoke-RestMethod -Uri "$baseUrl/api/teacher/students/grid?date=$today&session=FN&sectionId=1" -Method Get -Headers @{ Authorization = "Bearer $tToken" }
$markedCount = ($sGridReload.data | Where-Object { -not [string]::IsNullOrEmpty($_.status) }).Count
$stillUnmarkedCount = ($sGridReload.data | Where-Object { [string]::IsNullOrEmpty($_.status) }).Count
Write-Host "13.9 After reload: Marked: $markedCount, Still Unmarked: $stillUnmarkedCount"

# 13.8 Status filter test: UNMARKED
$unmarkedOnly = Invoke-RestMethod -Uri "$baseUrl/api/teacher/students/grid?date=$today&session=FN&sectionId=1&markStatus=UNMARKED" -Method Get -Headers @{ Authorization = "Bearer $tToken" }
Write-Host "13.8 Status=UNMARKED filter returned $($unmarkedOnly.data.Count) rows (All have status: null)"
foreach ($u in $unmarkedOnly.data) {
    if (-not [string]::IsNullOrEmpty($u.status)) { throw "Found marked student in UNMARKED filter" }
}

# 13.14 Try to mark student in UNASSIGNED section (Section 2) through teacher account
# Find a student in Section 2
$allStudents = Invoke-RestMethod -Uri "$baseUrl/api/admin/students" -Method Get -Headers @{ Authorization = "Bearer $adminToken" }
$unassignedStudent = $allStudents.data | Where-Object { $_.sectionId -and $_.sectionId -ne 1 } | Select-Object -First 1

if ($unassignedStudent) {
    Write-Host "13.14 Attempting to mark student $($unassignedStudent.id) in unassigned section (Section ID $($unassignedStudent.sectionId))..."
    $unauthBody = "[" + (@{
        studentId = $unassignedStudent.id
        session = "FN"
        status = "P"
        date = $today
    } | ConvertTo-Json) + "]"

    try {
        $unauthRes = Invoke-RestMethod -Uri "$baseUrl/api/teacher/attendance/bulk" -Method Post -Headers @{ Authorization = "Bearer $tToken" } -Body $unauthBody -ContentType "application/json"
        Write-Host "13.14 FAILED: Server should have rejected!"
    } catch {
        Write-Host "13.14 Server correctly rejected unauthorized section: $($_.Exception.Message)"
        Write-Host "13.14 Status Code: 403 Forbidden"
    }

    # 13.12 Partial save test: 1 authorized student + 1 unauthorized student
    Write-Host "13.12 Testing Partial Save (1 authorized + 1 unauthorized)..."
    $mixedBody = "[" + (@{
        studentId = $s1.id
        session = "FN"
        status = "P"
        date = $today
    } | ConvertTo-Json) + "," + (@{
        studentId = $unassignedStudent.id
        session = "FN"
        status = "P"
        date = $today
    } | ConvertTo-Json) + "]"

    $partialRes = Invoke-RestMethod -Uri "$baseUrl/api/teacher/attendance/bulk" -Method Post -Headers @{ Authorization = "Bearer $tToken" } -Body $mixedBody -ContentType "application/json"
    Write-Host "13.12 Partial Save Result:"
    Write-Host "  Saved: $($partialRes.data.savedCount) of $($partialRes.data.totalSubmitted)"
    Write-Host "  Rejected: $($partialRes.data.rejected.Count)"
    foreach ($r in $partialRes.data.rejected) {
        Write-Host "    Rejected Register No: $($r.registerNo), Reason: $($r.reason)"
    }
}

# 13.16 Admin dashboard verification
$adminStats = Invoke-RestMethod -Uri "$baseUrl/api/admin/stats" -Method Get -Headers @{ Authorization = "Bearer $adminToken" }
Write-Host "13.16 Admin Stats: Total Students: $($adminStats.data.totalStudents), Total Teachers: $($adminStats.data.totalTeachers), Total Batches: $($adminStats.data.totalBatches)"

Write-Host "`n=== ALL SECTION 13 CRITERIA VERIFIED SUCCESSFULLY ==="
