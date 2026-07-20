# ResolveAI System Bootstrap and Run Script for Windows PowerShell
$ErrorActionPreference = "Stop"

# 1. Configure Java Environment from Eclipse JRE
$jdkPath = "C:\Users\Shravani1712\.p2\pool\plugins\org.eclipse.justj.openjdk.hotspot.jre.full.win32.x86_64_21.0.7.v20250502-0916\jre"
$env:JAVA_HOME = $jdkPath
$env:PATH = "$jdkPath\bin;$env:PATH"

Write-Host "--------------------------------------------------------" -ForegroundColor Cyan
Write-Host "ResolveAI Grievance Platform - Starting Environment Setup" -ForegroundColor Cyan
Write-Host "Using Java SDK at: $jdkPath" -ForegroundColor Gray
Write-Host "--------------------------------------------------------" -ForegroundColor Cyan

# Verify Java executable
$oldPreference = $ErrorActionPreference
$ErrorActionPreference = "Continue"
try {
    $javaVer = & java -version 2>&1
    Write-Host "Verified Java installation:" -ForegroundColor Green
    Write-Host ($javaVer | Out-String) -ForegroundColor Gray
} catch {
    Write-Error "Failed to verify Java execution at the specified path."
}
$ErrorActionPreference = $oldPreference

# 2. Check and Setup Maven
$dataDir = Join-Path $PSScriptRoot "data"
$mavenDir = Join-Path $dataDir "maven"
$mvnCmd = Join-Path $mavenDir "apache-maven-3.9.5\bin\mvn.cmd"

if (!(Test-Path $dataDir)) {
    New-Item -ItemType Directory -Path $dataDir | Out-Null
}

if (!(Test-Path $mvnCmd)) {
    Write-Host "Local Maven not found. Downloading Apache Maven 3.9.5..." -ForegroundColor Yellow
    $zipPath = Join-Path $dataDir "maven.zip"
    
    # Download Maven ZIP
    Invoke-WebRequest -Uri "https://archive.apache.org/dist/maven/maven-3/3.9.5/binaries/apache-maven-3.9.5-bin.zip" -OutFile $zipPath
    
    Write-Host "Extracting Maven package..." -ForegroundColor Yellow
    # Extract ZIP
    Expand-Archive -Path $zipPath -DestinationPath $mavenDir
    
    # Cleanup ZIP
    Remove-Item $zipPath
    Write-Host "Maven installed successfully inside data/maven/ folder." -ForegroundColor Green
} else {
    Write-Host "Found local Maven installation at: $mavenDir" -ForegroundColor Green
}

# Verify Maven executable
$oldPreference = $ErrorActionPreference
$ErrorActionPreference = "Continue"
try {
    $mvnVer = & $mvnCmd -version
    Write-Host "Verified Maven installation:" -ForegroundColor Green
    Write-Host ($mvnVer | Out-String) -ForegroundColor Gray
} catch {
    Write-Error "Failed to run Maven from local path: $mvnCmd"
}
$ErrorActionPreference = $oldPreference

# 3. Compile and Package Project
Write-Host "Compiling and building Spring Boot application jar..." -ForegroundColor Yellow
& $mvnCmd clean package -DskipTests

# 4. Start Application
$jarPath = Join-Path $PSScriptRoot "target\resolveai-system-1.0.0-SNAPSHOT.jar"
if (Test-Path $jarPath) {
    Write-Host "--------------------------------------------------------" -ForegroundColor Green
    Write-Host "Build Successful! Starting application server on port 8080..." -ForegroundColor Green
    Write-Host "Navigate to http://localhost:8080/ when server starts." -ForegroundColor Green
    Write-Host "Press Ctrl+C in this terminal to stop the application." -ForegroundColor Gray
    Write-Host "--------------------------------------------------------" -ForegroundColor Green
    java -jar $jarPath
} else {
    Write-Error "Failed to find built JAR file at: $jarPath"
}
