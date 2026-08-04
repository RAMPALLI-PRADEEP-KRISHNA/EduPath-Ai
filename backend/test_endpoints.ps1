$base = "http://localhost:8080"
$results = @()
$timestamp = Get-Date -Format "yyyy-MM-dd HH:mm:ss"

function Test-Endpoint {
    param($Method, $Url, $Body, $Headers, $TestName)
    try {
        $params = @{ Uri = $Url; Method = $Method; ContentType = "application/json" }
        if ($Body) { $params.Body = $Body }
        if ($Headers) { $params.Headers = $Headers }
        $response = Invoke-RestMethod @params
        Write-Host "PASS: $TestName" -ForegroundColor Green
        return @{ Name = $TestName; Status = "PASS"; Response = ($response | ConvertTo-Json -Depth 5 -Compress) }
    } catch {
        $statusCode = $_.Exception.Response.StatusCode
        $errorBody = ""
        try {
            $reader = [System.IO.StreamReader]::new($_.Exception.Response.GetResponseStream())
            $errorBody = $reader.ReadToEnd()
            $reader.Close()
        } catch {}
        
        if ($TestName -match "expect 403" -and $statusCode -eq "Forbidden") {
            Write-Host "PASS: $TestName" -ForegroundColor Green
            return @{ Name = $TestName; Status = "PASS"; StatusCode = "$statusCode"; Error = $errorBody }
        }

        Write-Host "FAIL: $TestName - $statusCode $errorBody" -ForegroundColor Red
        return @{ Name = $TestName; Status = "FAIL"; StatusCode = "$statusCode"; Error = $errorBody }
    }
}

Write-Host "`n========== EDUPATH AI ENDPOINT TESTS ==========`n" -ForegroundColor Cyan

# Use unique email to avoid conflicts
$email = "verify_$(Get-Random)@test.com"

# 1. Register
$r = Test-Endpoint -Method POST -Url "$base/api/v1/auth/register" -Body "{`"email`":`"$email`",`"password`":`"TestPass123!`",`"fullName`":`"Verify Student`",`"currentClass`":10,`"board`":`"CBSE`",`"state`":`"Karnataka`"}" -TestName "1. POST /api/v1/auth/register"
$results += $r
$token = ($r.Response | ConvertFrom-Json).accessToken
$authHeaders = @{ Authorization = "Bearer $token" }

# 2. Login
$r = Test-Endpoint -Method POST -Url "$base/api/v1/auth/login" -Body "{`"email`":`"$email`",`"password`":`"TestPass123!`"}" -TestName "2. POST /api/v1/auth/login"
$results += $r
$token = ($r.Response | ConvertFrom-Json).accessToken
$authHeaders = @{ Authorization = "Bearer $token" }

# 3. Get Student Profile
$r = Test-Endpoint -Method GET -Url "$base/api/v1/students/me" -Headers $authHeaders -TestName "3. GET /api/v1/students/me"
$results += $r

# 4. Get Questions
$r = Test-Endpoint -Method GET -Url "$base/api/v1/questions" -TestName "4. GET /api/v1/questions"
$results += $r

# 5. Start Quiz Session
$r = Test-Endpoint -Method POST -Url "$base/api/v1/quiz-sessions" -Headers $authHeaders -TestName "5. POST /api/v1/quiz-sessions"
$results += $r
$sessionId = ($r.Response | ConvertFrom-Json).id

# 6. Get Quiz Sessions (History)
$r = Test-Endpoint -Method GET -Url "$base/api/v1/quiz-sessions" -Headers $authHeaders -TestName "6. GET /api/v1/quiz-sessions"
$results += $r

# 7. Get Quiz Session by ID
$r = Test-Endpoint -Method GET -Url "$base/api/v1/quiz-sessions/$sessionId" -Headers $authHeaders -TestName "7. GET /api/v1/quiz-sessions/{id}"
$results += $r

# 7.5 Get Next Question
$r = Test-Endpoint -Method GET -Url "$base/api/v1/quiz-sessions/$sessionId/next-question" -Headers $authHeaders -TestName "7.5 GET /api/v1/quiz-sessions/{id}/next-question"
$results += $r

# 8. Save Answers
$r = Test-Endpoint -Method POST -Url "$base/api/v1/quiz-sessions/$sessionId/answers" -Headers $authHeaders -Body '{"answers":[{"questionId":1,"selectedOptionIndex":0},{"questionId":2,"selectedOptionIndex":1}]}' -TestName "8. POST /api/v1/quiz-sessions/{id}/answers"
$results += $r

# 9. Submit Quiz Session
$r = Test-Endpoint -Method POST -Url "$base/api/v1/quiz-sessions/$sessionId/submit" -Headers $authHeaders -TestName "9. POST /api/v1/quiz-sessions/{id}/submit"
$results += $r

# 10. Get Recommendations
$r = Test-Endpoint -Method GET -Url "$base/api/v1/recommendations/$sessionId" -Headers $authHeaders -TestName "10. GET /api/v1/recommendations/{sessionId}"
$results += $r

# 11. Get Dashboard
$r = Test-Endpoint -Method GET -Url "$base/api/v1/dashboard" -Headers $authHeaders -TestName "11. GET /api/v1/dashboard"
$results += $r

# Auth guard tests
Write-Host "`n--- Auth Guard Tests ---`n" -ForegroundColor Yellow
$r = Test-Endpoint -Method GET -Url "$base/api/v1/students/me" -TestName "12. GET /students/me (no JWT) -> expect 403"
$results += $r
$r = Test-Endpoint -Method GET -Url "$base/api/v1/dashboard" -TestName "13. GET /dashboard (no JWT) -> expect 403"
$results += $r

# Summary
Write-Host "`n========== RESULTS SUMMARY ==========`n" -ForegroundColor Cyan
$pass = ($results | Where-Object { $_.Status -eq "PASS" }).Count
$fail = ($results | Where-Object { $_.Status -eq "FAIL" }).Count
Write-Host "Total: $($results.Count)  Pass: $pass  Fail: $fail`n"

foreach ($r in $results) {
    $color = if ($r.Status -eq "PASS") { "Green" } else { "Red" }
    $detail = if ($r.Status -eq "PASS") { "" } else { " -> $($r.StatusCode) $($r.Error)" }
    Write-Host "$($r.Status): $($r.Name)$detail" -ForegroundColor $color
}
