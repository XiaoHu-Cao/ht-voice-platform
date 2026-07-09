$root = Split-Path -Parent $PSScriptRoot
$javaFiles = Get-ChildItem -Path $root -Recurse -Filter "*.java"

foreach ($file in $javaFiles) {
    $content = Get-Content -Path $file.FullName -Raw -Encoding UTF8
    if ($content -match '@author\s+Xiaohu') { continue }

    if ($content -match '(?m)^/\*\*') {
        $content = $content -replace '(?m)^(\s*\*/)', "`r`n * @author Xiaohu`r`n`$1"
    } elseif ($content -match '(?m)^package\s+') {
        $header = "/**`r`n * @author Xiaohu`r`n */`r`n`r`n"
        $content = $header + $content
    } else {
        continue
    }

    [System.IO.File]::WriteAllText($file.FullName, $content.TrimEnd() + [Environment]::NewLine)
}

Write-Host "Done"
