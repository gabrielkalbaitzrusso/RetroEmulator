# 🚀 Guia de Build - Retro Emulator Android

## Pré-requisitos

### 1. Android Studio
- Android Studio Hedgehog (2023.1.1) ou superior
- JDK 17

### 2. NDK e CMake
No Android Studio:
1. Tools → SDK Manager → SDK Tools
2. Instalar:
   - ✅ NDK (Side by side) 25.0.8775105
   - ✅ CMake 3.22.1
   - ✅ LLDB

### 3. Variáveis de Ambiente (Opcional)
```bash
# Windows (PowerShell)
$env:ANDROID_NDK_HOME = "$env:ANDROID_HOME\ndk\25.0.8775105"

# Linux/macOS
export ANDROID_NDK_HOME=$ANDROID_HOME/ndk/25.0.8775105
```

---

## 📦 Build Steps

### Opção 1: Android Studio (Recomendado)

1. **Abrir projeto**
   - File → Open → Selecionar pasta `RetroEmulator/`
   - Aguardar Gradle sync

2. **Configurar NDK**
   - File → Project Structure → SDK Location
   - Verificar NDK path está correto

3. **Build**
   - Build → Make Project
   - Ou Ctrl+F9 (Windows) / Cmd+F9 (Mac)

4. **Run**
   - Conectar dispositivo Android ou iniciar emulador
   - Run → Run 'app'
   - Ou Shift+F10 (Windows) / Ctrl+R (Mac)

### Opção 2: Command Line

```bash
# Navegar para pasta do projeto
cd RetroEmulator

# Build debug
./gradlew assembleDebug

# Build release
./gradlew assembleRelease

# Install no dispositivo
./gradlew installDebug

# Clean build
./gradlew clean assembleDebug
```

---

## 🔧 Configuração NDK

### O build.gradle já configura:
```kotlin
ndk {
    abiFilters += listOf("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
}

externalNativeBuild {
    cmake {
        path = file("src/main/cpp/CMakeLists.txt")
        version = "3.22.1"
    }
}
```

### Estrutura C++:
```
app/src/main/cpp/
├── CMakeLists.txt          # Configuração CMake
├── jni/
│   ├── emulator_jni.cpp    # Bindings principais
│   ├── snes_jni.cpp        # SNES bindings
│   └── gba_jni.cpp         # GBA bindings
├── audio/
│   └── audio_renderer.cpp  # OpenSL ES audio
├── video/
│   └── video_renderer.cpp  # OpenGL ES video
├── snes9x/                 # (Clonar aqui)
└── mgba/                   # (Clonar aqui)
```

---

## 📥 Clonar Emuladores (Opcional)

### Para emulação real, clone os repositórios:

### mGBA (GBA)
```bash
cd app/src/main/cpp
git clone https://github.com/mgba-emu/mgba.git
cd mgba
git checkout 0.10.2  # Versão estável
```

### Snes9x (SNES)
```bash
cd app/src/main/cpp
git clone https://github.com/snes9xgit/snes9x.git
cd snes9x
git checkout 1.63  # Versão estável
```

**NOTA:** Após clonar, atualize o `CMakeLists.txt` para incluir os arquivos fonte reais.

---

## 🐛 Troubleshooting

### Erro: "NDK not found"
**Solução:**
1. Tools → SDK Manager → SDK Tools
2. Instalar NDK (Side by side)
3. File → Project Structure → SDK Location
4. Selecionar NDK path

### Erro: "CMake not found"
**Solução:**
1. Tools → SDK Manager → SDK Tools
2. Instalar CMake

### Erro: "Build tools out of date"
**Solução:**
1. Tools → SDK Manager → SDK Tools
2. Atualizar Android SDK Build-Tools

### Erro: "Native build failed"
**Solução:**
1. Build → Clean Project
2. Build → Rebuild Project
3. Verificar logs em Build → Analyze

### Erro: "ABI not supported"
**Solução:**
Verificar se dispositivo/emulador suporta ABI selecionada:
-armeabi-v7a: Quase todos dispositivos Android
- arm64-v8a: Dispositivos modernos (64-bit)
- x86/x86_64: Emuladores

---

## 📊 Build Output

### APKs gerados:
```
app/build/outputs/apk/debug/app-debug.apk
app/build/outputs/apk/release/app-release-unsigned.apk
```

### Native libraries:
```
app/build/intermediates/cmake/debug/obj/
├── armeabi-v7a/libemulator-jni.so
├── arm64-v8a/libemulator-jni.so
├── x86/libemulator-jni.so
└── x86_64/libemulator-jni.so
```

---

## ⚡ Build Otimizada

### Para build mais rápida:
```bash
# Build apenas para uma ABI
./gradlew assembleDebug -PabiFilters=armeabi-v7a

# Build sem testes
./gradlew assembleDebug -x test

# Build em paralelo
./gradlew assembleDebug --parallel --max-workers=4
```

### Configurar gradle.properties:
```properties
org.gradle.jvmargs=-Xmx4096m -Dfile.encoding=UTF-8
org.gradle.parallel=true
org.gradle.caching=true
org.gradle.configureondemand=true
android.enableBuildScriptClasspathCheck=false
```

---

## 🧪 Testes

### Run testes:
```bash
# Testes unitários
./gradlew test

# Testes de instrumentação
./gradlew connectedAndroidTest

# Testes com coverage
./gradlew jacocoTestReport
```

---

## 📱 Deploy

### Instalar em dispositivo:
```bash
# Via ADB
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Via Gradle
./gradlew installDebug

# Instalar em múltiplos dispositivos
adb -s <device1> install -r app-debug.apk
adb -s <device2> install -r app-debug.apk
```

---

## 🔑 Assinar Release Build

### 1. Criar keystore:
```bash
keytool -genkey -v -keystore retro-emulator.keystore -alias retro-emulator -keyalg RSA -keysize 2048 -validity 10000
```

### 2. Configurar signing no build.gradle:
```kotlin
android {
    signingConfigs {
        create("release") {
            storeFile = file("retro-emulator.keystore")
            storePassword = "your_password"
            keyAlias = "retro-emulator"
            keyPassword = "your_password"
        }
    }
    
    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
        }
    }
}
```

---

## 📝 Notas Importantes

1. **Primeiro build** pode demorar 5-10 minutos (download de dependências)
2. **Builds subsequentes** são mais rápidas (cache)
3. **NDK build** adiciona 1-2 minutos ao build time
4. **Recomendado:** Usar dispositivo físico para testes de performance

---

**Última atualização:** 2026-03-25  
**Versão:** 1.0.0
