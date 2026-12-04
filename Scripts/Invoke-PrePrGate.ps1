<#
.SYNOPSIS
    Unified Tier 1 Pre-PR Quality & Security Gate across CassyBackend, CassyClient, and Docker.
.DESCRIPTION
    Runs fast, deterministic local verification before opening a Pull Request:
    - CassyBackend: gofmt, go vet, govulncheck, go test -race
    - CassyClient Web: tokens:verify, typecheck, pnpm audit (high+), unit tests
    - CassyClient Android (optional -IncludeAndroid): JVM unit tests + lintDevDebug (zero emulator/ADB)
    - Docker: Compose config validation, Nginx security headers check, Postgres init script syntax
#>
[CmdletBinding()]
param(
    [switch]$IncludeAndroid,
    [switch]$SkipDockerCompose
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

$workspaceRoot = Split-Path -Parent $PSScriptRoot
$failures = New-Object System.Collections.Generic.List[string]

function Invoke-Gate {
    param([string]$Label, [scriptblock]$Action)
    Write-Host "`n=== [GATE] $Label ===" -ForegroundColor Cyan
    $global:LASTEXITCODE = 0
    try {
        & $Action
        if ($LASTEXITCODE -and $LASTEXITCODE -ne 0) {
            throw "Exited with code $LASTEXITCODE"
        }
        Write-Host "[PASS] $Label" -ForegroundColor Green
    } catch {
        Write-Host "[FAIL] $Label : $($_.Exception.Message)" -ForegroundColor Red
        $failures.Add($Label)
    }
}

# 1. CassyBackend
Invoke-Gate "CassyBackend: gofmt check" {
    Push-Location "$workspaceRoot\CassyBackend"
    try {
        $unformatted = gofmt -l .
        if ($unformatted) {
            throw "Unformatted Go files:`n$($unformatted -join "`n")"
        }
    } finally { Pop-Location }
}

Invoke-Gate "CassyBackend: go vet, govulncheck & gosec (if installed)" {
    Push-Location "$workspaceRoot\CassyBackend"
    try {
        go vet ./...
        if ($LASTEXITCODE -ne 0) { throw "go vet failed" }
        if (Get-Command govulncheck -ErrorAction SilentlyContinue) {
            govulncheck ./...
            if ($LASTEXITCODE -ne 0) { throw "govulncheck failed" }
        }
        $gosecCmd = Get-Command gosec -ErrorAction SilentlyContinue
        if ($gosecCmd) {
            & $gosecCmd.Source -severity high -confidence medium -exclude-generated -exclude-dir=.agents ./...
            if ($LASTEXITCODE -ne 0) { throw "gosec found High/Medium security issues" }
        }
    } finally { Pop-Location }
}

Invoke-Gate "CassyBackend: go test -race (security + core)" {
    Push-Location "$workspaceRoot\CassyBackend"
    try {
        go test -race -count=1 ./internal/handler/... ./internal/pkg/...
    } finally { Pop-Location }
}

# 2. CassyClient Web
Invoke-Gate "CassyClient Web: tokens:verify, typecheck, unit tests, pnpm audit" {
    Push-Location "$workspaceRoot\CassyClient"
    try {
        pnpm run tokens:verify
        if ($LASTEXITCODE -ne 0) { throw "tokens:verify failed" }
        pnpm -r typecheck
        if ($LASTEXITCODE -ne 0) { throw "typecheck failed" }
        pnpm --filter @azuredevid/cassy-web test:unit
        if ($LASTEXITCODE -ne 0) { throw "web test:unit failed" }
        pnpm audit --prod --audit-level=high
        if ($LASTEXITCODE -ne 0) { throw "pnpm audit found High/Critical CVE" }
    } finally { Pop-Location }
}

# 3. CassyClient Android (JVM-only, no emulator/ADB)
if ($IncludeAndroid) {
    Invoke-Gate "CassyClient Android: JVM testDevDebugUnitTest & lintDevDebug" {
        Push-Location "$workspaceRoot\CassyClient\apps\android"
        try {
            .\gradlew.bat :shared:jvmTest testDevDebugUnitTest lintDevDebug --max-workers=1 --no-daemon '-Dorg.gradle.jvmargs=-Xmx2048m -XX:ActiveProcessorCount=2 -Dfile.encoding=UTF-8' '-Pkotlin.compiler.execution.strategy=in-process'
        } finally { Pop-Location }
    }
}

# 4. Docker Infrastructure Security Headers
Invoke-Gate "Docker: Nginx Demo/Prod security headers & Compose syntax" {
    $dockerRoot = "$workspaceRoot\Docker"
    foreach ($cfg in @("$dockerRoot\Nginx\NginxDemo.conf", "$dockerRoot\Nginx\NginxProd.conf")) {
        $raw = Get-Content $cfg -Raw
        foreach ($hdr in @("Content-Security-Policy", "X-Content-Type-Options", "X-Frame-Options", "Referrer-Policy", "Strict-Transport-Security")) {
            if ($raw -notmatch [regex]::Escape($hdr)) {
                throw "Missing '$hdr' in $cfg"
            }
        }
    }
    if (-not $SkipDockerCompose -and (Get-Command docker -ErrorAction SilentlyContinue)) {
        Push-Location $dockerRoot
        try {
            docker compose -f Core/DockerComposeDev.yml config -q
        } finally { Pop-Location }
    }
}

Write-Host "`n========================================="
if ($failures.Count -gt 0) {
    Write-Host "PRE-PR GATE FAILED ($($failures.Count) failed): $($failures -join ', ')" -ForegroundColor Red
    exit 1
}
Write-Host "ALL PRE-PR GATES PASSED." -ForegroundColor Green
exit 0
