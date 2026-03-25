# 🚀 Guia de Desenvolvimento Futuro

## Próximos Passos Após as 3 Prioridades

---

## 🎯 Prioridade Máxima: Emulação Nativa C++

### Opção A: Usar Bibliotecas Existentes (Recomendado)

#### Ludo (Libretro em Go)
**Vantagens:**
- Já compilado
- Múltiplos cores
- Ativo maintenance

**Passos:**
1. Clonar repositório Ludo
2. Compilar como biblioteca Android
3. Criar JNI bindings
4. Integrar no projeto

**Repositório:** https://github.com/libretro/Ludo

#### mGBA (Nativo)
**Vantagens:**
- Excelente compatibilidade GBA
- License MPL 2.0 (permite uso comercial)
- Ativo desenvolvimento

**Passos:**
1. Clonar https://github.com/mgba-emu/mgba
2. Compilar para Android
3. Criar JNI wrapper
4. Integrar

#### Snes9x
**Vantagens:**
- Melhor emulador SNES
- Rápido e preciso

**Passos:**
1. Usar fork Android: https://github.com/snes9xgit/snes9x
2. Compilar como .so
3. JNI bindings

---

### Opção B: Implementar Do Zero (Não Recomendado)

**Tempo Estimado:** 4-6 meses  
**Complexidade:** Muito Alta

#### Componentes Necessários:
1. **CPU Emulation**
   - SNES: 65c816 (16-bit)
   - GBA: ARM7TDMI (32-bit)

2. **PPU (Graphics)**
   - SNES: Mode 1-7, sprites, backgrounds
   - GBA: Bitmap modes, sprites, affine

3. **APU (Audio)**
   - SNES: SPC700
   - GBA: Direct Sound

4. **Memory Mapping**
   - Bank switching
   - Save types

5. **Input Handling**
   - Controller protocols
   - Turbo buttons

---

## 📁 Estrutura de Diretórios Sugerida

```
app/src/main/
├── java/com/retroemulator/app/
│   └── (código Kotlin existente)
├── cpp/                          ⭐ NOVO
│   ├── CMakeLists.txt
│   ├── jni/
│   │   ├── emulator_jni.cpp     # Bindings JNI
│   │   └── audio_jni.cpp
│   ├── snes9x/                   # Ou mGBA
│   │   └── (código fonte do emulador)
│   └── audio/
│       └── audio_renderer.cpp   # OpenSL ES
```

---

## 🔧 CMakeLists.txt Template

```cmake
cmake_minimum_required(VERSION 3.4.1)

project("retroemulator")

# SNES9x Library
add_library(
    snes9x
    STATIC
    snes9x/apu.cpp
    snes9x/cpu.cpp
    snes9x/ppu.cpp
    # ... mais arquivos
)

# Audio Library
add_library(
    audio
    SHARED
    audio/audio_renderer.cpp
)

# JNI Bridge
add_library(
    emulator-jni
    SHARED
    jni/emulator_jni.cpp
)

# Link libraries
find_library(
    log-lib
    log
)

target_link_libraries(
    emulator-jni
    snes9x
    audio
    ${log-lib}
    android
)
```

---

## 🎮 JNI Bindings Template

```cpp
// emulator_jni.cpp
#include <jni.h>
#include "snes9x/snes9x.h"

extern "C" {

JNIEXPORT jboolean JNICALL
Java_com_retroemulator_app_emulators_snes_SnesEmulator_nativeInit(
    JNIEnv* env,
    jobject thiz
) {
    // Inicializar Snes9x
    return JNI_TRUE;
}

JNIEXPORT jboolean JNICALL
Java_com_retroemulator_app_emulators_snes_SnesEmulator_nativeLoadRom(
    JNIEnv* env,
    jobject thiz,
    jstring path
) {
    const char* romPath = env->GetStringUTFChars(path, 0);
    bool result = LoadROM(romPath);
    env->ReleaseStringUTFChars(path, romPath);
    return result ? JNI_TRUE : JNI_FALSE;
}

// ... mais bindings

}
```

---

## 🎨 Renderização OpenGL ES

### Game Loop Template

```kotlin
class EmulationThread(
    private val surface: SurfaceHolder,
    private val emulator: EmulatorCore
) : Thread(), SurfaceHolder.Callback {

    private var running = false
    private val targetFPS = 60
    private val frameTime = 1000L / targetFPS

    override fun run() {
        var lastFrameTime = System.currentTimeMillis()

        while (running) {
            val currentTime = System.currentTimeMillis()
            val elapsed = currentTime - lastFrameTime

            if (elapsed >= frameTime) {
                // Run emulation frame
                emulator.runFrame()

                // Render to surface
                renderFrame()

                lastFrameTime = currentTime
            } else {
                // Sleep para manter FPS
                Thread.sleep(frameTime - elapsed)
            }
        }
    }

    private fun renderFrame() {
        // OpenGL ES rendering
        val videoBuffer = emulator.getVideoBuffer()
        // Upload texture, draw quad, etc.
    }
}
```

---

## 🔊 Áudio (OpenSL ES)

### Template C++

```cpp
// audio_renderer.cpp
#include <SLES/OpenSLES.h>
#include <SLES/OpenSLES_Android.h>

class AudioRenderer {
private:
    SLObjectItf engineObject;
    SLEngineItf engineEngine;
    SLObjectItf outputMixObject;
    SLObjectItf playerObject;
    SLPlayItf playerPlay;
    SLAndroidSimpleBufferQueueItf playerBufferQueue;

public:
    void Init() {
        // Create OpenSL ES engine
        slCreateEngine(&engineObject, 0, nullptr, 0, nullptr, nullptr);
        (*engineObject)->Realize(engineObject, SL_BOOLEAN_FALSE);
        (*engineObject)->GetInterface(engineObject, SL_IID_ENGINE, &engineEngine);

        // Create output mix
        // Create audio player
        // Register buffer queue callback
    }

    void PlayFrame(const short* samples, int numSamples) {
        // Enqueue samples to buffer queue
        (*playerBufferQueue)->Enqueue(
            playerBufferQueue,
            samples,
            numSamples * sizeof(short)
        );
    }
};
```

---

## 🕹️ Controller Bluetooth

### Detectar Controllers

```kotlin
class ControllerManager(private val context: Context) {

    private val inputManager = context.getSystemService(Context.INPUT_SERVICE) as InputManager

    fun getConnectedControllers(): List<InputDevice> {
        return inputManager.inputDeviceIds
            .mapNotNull { inputManager.getInputDevice(it) }
            .filter { it.supportsSource(InputDevice.SOURCE_GAMEPAD) }
    }

    fun mapButton(keyCode: Int): EmulatorButton {
        return when (keyCode) {
            KeyEvent.KEYCODE_BUTTON_A -> EmulatorButton.B
            KeyEvent.KEYCODE_BUTTON_B -> EmulatorButton.A
            KeyEvent.KEYCODE_BUTTON_X -> EmulatorButton.Y
            KeyEvent.KEYCODE_BUTTON_Y -> EmulatorButton.X
            KeyEvent.KEYCODE_BUTTON_L1 -> EmulatorButton.L
            KeyEvent.KEYCODE_BUTTON_R1 -> EmulatorButton.R
            KeyEvent.KEYCODE_BUTTON_START -> EmulatorButton.START
            KeyEvent.KEYCODE_BUTTON_SELECT -> EmulatorButton.SELECT
            KeyEvent.KEYCODE_DPAD_UP -> EmulatorButton.UP
            KeyEvent.KEYCODE_DPAD_DOWN -> EmulatorButton.DOWN
            KeyEvent.KEYCODE_DPAD_LEFT -> EmulatorButton.LEFT
            KeyEvent.KEYCODE_DPAD_RIGHT -> EmulatorButton.RIGHT
            else -> throw IllegalArgumentException("Unknown button")
        }
    }
}
```

---

## 📊 Roadmap Sugerido

### Semana 1-2: Setup NDK
- [ ] Configurar ambiente NDK
- [ ] Criar estrutura cpp/
- [ ] Escrever CMakeLists.txt
- [ ] Compilar "Hello World" nativo

### Semana 3-6: Emulador C++
- [ ] Escolher emulador (mGBA recomendado)
- [ ] Compilar para Android
- [ ] Criar JNI bindings básicos
- [ ] Testar carregamento de ROM

### Semana 7-9: Renderização
- [ ] Implementar game loop
- [ ] OpenGL ES rendering
- [ ] Input handling
- [ ] Performance optimization

### Semana 10-11: Áudio
- [ ] OpenSL ES setup
- [ ] Buffer management
- [ ] Sync áudio-vídeo

### Semana 12: Testes
- [ ] Testar em dispositivos reais
- [ ] Performance profiling
- [ ] Bug fixes
- [ ] Polish

---

## 🛠️ Ferramentas Recomendadas

### Desenvolvimento
- Android Studio Arctic Fox+
- NDK r25+
- CMake 3.22+
- Android SDK 34

### Debugging
- Android Profiler
- Perfetto (performance)
- OpenGL ES Debugger
- LLDB (native debugging)

### Testing
- JUnit (unit tests)
- Espresso (UI tests)
- Dispositivos reais (múltiplos)

---

## 📚 Recursos de Aprendizado

### NDK/JNI
- [Android NDK Guide](https://developer.android.com/ndk/guides)
- [JNI Specification](https://docs.oracle.com/javase/8/docs/technotes/guides/jni/)
- [Learning Android NDK](https://www.packtpub.com/product/learning-android-ndk/9781785881701)

### OpenGL ES
- [OpenGL ES Programming Guide](https://developer.android.com/develop/ui/views/graphics/opengl)
- [Learn OpenGL ES](https://learnopengl.com/)

### Emulação
- [Emulation64 Forum](https://www.emulation64.com/)
- [Libretro Docs](https://docs.libretro.com/)
- [mGBA Documentation](https://mgba.io/)

---

## ⚠️ Armadilhas Comuns

### Performance
- ❌ Alocar memória no game loop
- ❌ JNI calls excessivos
- ❌ Garbage collection durante emulação
- ✅ Usar object pools
- ✅ Batch JNI calls
- ✅ Pre-allocate buffers

### Áudio
- ❌ Buffer muito pequeno (crackling)
- ❌ Buffer muito grande (latency)
- ✅ 1024-2048 samples é sweet spot
- ✅ Usar threads dedicadas

### Renderização
- ❌ Upload texture every frame
- ❌ Sync issues
- ✅ Use PBOs (Pixel Buffer Objects)
- ✅ Double buffering

---

## 🎯 Métricas de Sucesso

### Performance Targets
- 60 FPS constante
- < 16ms frame time
- < 50ms audio latency
- < 100ms input latency

### Qualidade
- Zero crashes
- Zero memory leaks
- < 1% frame drops
- 90%+ test coverage

---

**Próximo Marco:** Emulação nativa funcional rodando jogos reais  
**Timeline:** 10-16 semanas para MVP 100% funcional
