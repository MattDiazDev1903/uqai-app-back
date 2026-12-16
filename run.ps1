$jdk21 = Get-ChildItem "C:\Program Files\Eclipse Adoptium\jdk-21*" -Directory -ErrorAction SilentlyContinue |
    Sort-Object Name -Descending |
    Select-Object -First 1

if ($jdk21) {
    $env:JAVA_HOME = $jdk21.FullName
    $env:Path = "$env:JAVA_HOME\bin;$env:Path"
}

Push-Location $PSScriptRoot
try {
    & "$PSScriptRoot\mvnw.cmd" spring-boot:run @args
}
finally {
    Pop-Location
}
