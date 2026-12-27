# .\gradle.ps1 build (monta o mod)   .\gradle.ps1 runClient (abre o jogo)   .\gradle.ps1 runFotos (o jogo se testa sozinho, numa janela escondida)
param([string[]]$Tarefas = @('build'))
$env:GRADLE_USER_HOME="$env:USERPROFILE\.mcreator\gradle"; $env:JAVA_HOME='C:\Program Files\Pylo\MCreator\jdk'
Set-Location $PSScriptRoot
& .\gradlew.bat @Tarefas --console=plain
"SAIDA $LASTEXITCODE"
