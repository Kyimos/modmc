$ErrorActionPreference = 'Stop'
$base = 'https://raw.githubusercontent.com/FabricMC/fabric-example-mod/1.21'
New-Item -ItemType Directory -Force -Path 'gradle/wrapper' | Out-Null
New-Item -ItemType Directory -Force -Path 'src/main/resources/assets/modmc' | Out-Null
# Binaire : URL github/raw (plus fiable que raw.githubusercontent pour certains pare-feu)
Invoke-WebRequest -Uri 'https://github.com/FabricMC/fabric-example-mod/raw/1.21/gradle/wrapper/gradle-wrapper.jar' -OutFile 'gradle/wrapper/gradle-wrapper.jar' -UseBasicParsing
Invoke-WebRequest -Uri "$base/gradlew" -OutFile 'gradlew'
Invoke-WebRequest -Uri "$base/src/main/resources/assets/modid/icon.png" -OutFile 'src/main/resources/assets/modmc/icon.png'
Write-Host 'gradle-wrapper.jar, gradlew et icon.png installes.'
