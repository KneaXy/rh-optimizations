# Builds the mod without Gradle, using the libraries of an existing Forge 1.16.5-36.2.42 client installation.
# Needs a JDK between 9 and 25 in PATH (javac must support "--release 8").
# Also needs the RHSkillable 1.7 jar, which is not included here.
param([Parameter(Mandatory)][string]$RHSkillable, [string]$Libraries = "$env:USERPROFILE\curseforge\minecraft\Install\libraries")
$ErrorActionPreference = 'Stop'
$RHSkillable = (Resolve-Path -LiteralPath $RHSkillable).Path
Set-Location -LiteralPath $PSScriptRoot

$name = 'RH-Optimizations-1.1.1-forge-1.16.5.jar'
$forge = 'net\minecraftforge\forge\1.16.5-36.2.42\forge-1.16.5-36.2.42'
$paths = @(
    "$forge.jar"
    "$forge-client.jar"
    "$forge-universal.jar"
    'net\minecraft\client\1.16.5-20210115.111550\client-1.16.5-20210115.111550-srg.jar'
    'net\minecraftforge\eventbus\4.0.0\eventbus-4.0.0.jar'
    'net\minecraftforge\forgespi\3.2.0\forgespi-3.2.0.jar'
    'org\spongepowered\mixin\0.8.4\mixin-0.8.4.jar'
    'org\apache\commons\commons-lang3\3.8.1\commons-lang3-3.8.1.jar'
    'com\google\guava\guava\21.0\guava-21.0.jar'
    'com\mojang\datafixerupper\4.0.26\datafixerupper-4.0.26.jar'
    'com\mojang\brigadier\1.0.17\brigadier-1.0.17.jar'
    'com\electronwill\night-config\core\3.6.3\core-3.6.3.jar'
) | ForEach-Object { Join-Path $Libraries $_ }
$tree = Get-ChildItem (Join-Path $Libraries 'org\ow2\asm\asm-tree') -Recurse -Filter 'asm-tree-9*.jar' | Select-Object -Last 1 -ExpandProperty FullName
if (!$tree) { throw 'ASM 9 not found in the libraries folder' }
$missing = $paths | Where-Object { !(Test-Path -LiteralPath $_) }
if ($missing) { throw "Missing libraries. Install and start Forge 1.16.5-36.2.42 once, or use -Libraries:`n$($missing -join "`n")" }

Remove-Item build -Recurse -Force -ErrorAction SilentlyContinue
New-Item -ItemType Directory build\classes | Out-Null
$sources = Get-ChildItem src -Recurse -Filter *.java | ForEach-Object FullName
javac --release 8 -encoding UTF-8 '-Xlint:-options' -proc:none -cp (($paths + $tree + $RHSkillable) -join ';') -d build\classes $sources
if ($LASTEXITCODE) { throw 'Compilation failed' }
Copy-Item LICENSE build\classes\LICENSE_kneaxyrhopt.txt
jar cfm "build\$name" manifest.mf -C build\classes . -C resources .
if ($LASTEXITCODE) { throw 'Packaging failed' }
Write-Output "Built: build\$name"