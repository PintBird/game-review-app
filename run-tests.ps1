$ErrorActionPreference = 'Stop'

$repoRoot = $PSScriptRoot
$toolsDirectory = Join-Path $repoRoot '.tools'
$outputDirectory = Join-Path $repoRoot 'out-test'
$junitVersion = '1.13.4'
$junitJar = Join-Path $toolsDirectory "junit-platform-console-standalone-$junitVersion.jar"
$junitUrl = "https://repo.maven.apache.org/maven2/org/junit/platform/junit-platform-console-standalone/$junitVersion/junit-platform-console-standalone-$junitVersion.jar"

New-Item -ItemType Directory -Path $toolsDirectory -Force | Out-Null
New-Item -ItemType Directory -Path $outputDirectory -Force | Out-Null

if (-not (Test-Path -LiteralPath $junitJar)) {
    Write-Host "Downloading JUnit Platform Console $junitVersion..."
    Invoke-WebRequest -Uri $junitUrl -OutFile $junitJar
}

$sourceFiles = @(
    Get-ChildItem -Path (Join-Path $repoRoot 'src\main\java') -Filter '*.java' -Recurse |
        ForEach-Object { $_.FullName }
    Get-ChildItem -Path (Join-Path $repoRoot 'src\test\java') -Filter '*.java' -Recurse |
        ForEach-Object { $_.FullName }
)

if ($sourceFiles.Count -eq 0) {
    throw 'No Java source files were found.'
}

& javac -cp $junitJar -d $outputDirectory @sourceFiles
if ($LASTEXITCODE -ne 0) {
    throw "javac failed with exit code $LASTEXITCODE."
}

& java -jar $junitJar execute --class-path $outputDirectory --select-class lootbox.Nfr1SearchPerformanceTest
if ($LASTEXITCODE -ne 0) {
    throw "JUnit failed with exit code $LASTEXITCODE."
}
