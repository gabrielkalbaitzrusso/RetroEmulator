package com.retroemulator.app.core.emulator

/**
 * Interface base para todos os emuladores
 */
interface EmulatorCore {

    /**
     * Inicializa o emulador
     */
    fun init(): Boolean

    /**
     * Carrega uma ROM
     */
    fun loadRom(romPath: String): Boolean

    /**
     * Executa um frame de emulação
     * @return true se executou com sucesso
     */
    fun runFrame(): Boolean

    /**
     * Reseta o emulador
     */
    fun reset()

    /**
     * Para o emulador
     */
    fun stop()

    /**
     * Salva o estado atual em um slot
     */
    fun saveState(slot: Int): ByteArray?

    /**
     * Carrega um estado de um slot
     */
    fun loadState(data: ByteArray): Boolean

    /**
     * Define o estado de um botão
     */
    fun setInput(button: EmulatorButton, pressed: Boolean)

    /**
     * Ativa/desativa fast forward
     */
    fun setFastForward(enabled: Boolean)

    /**
     * Obtém o buffer de áudio
     */
    fun getAudioBuffer(): ShortArray

    /**
     * Obtém o buffer de vídeo
     */
    fun getVideoBuffer(): IntArray

    /**
     * Largura da tela
     */
    fun getWidth(): Int

    /**
     * Altura da tela
     */
    fun getHeight(): Int

    /**
     * Verifica se uma ROM está carregada
     */
    fun isRomLoaded(): Boolean

    /**
     * Verifica se o emulador está rodando
     */
    fun isRunning(): Boolean
}

/**
 * Botões do emulador
 */
enum class EmulatorButton {
    // Controles direcionais
    UP,
    DOWN,
    LEFT,
    RIGHT,

    // Botões de ação principais
    A,
    B,

    // Botões secundários
    X,
    Y,

    // Botões de ombro
    L,
    R,

    // Botões de menu
    START,
    SELECT,

    // Turbo (opcional)
    TURBO_A,
    TURBO_B
}

/**
 * Callbacks para eventos do emulador
 */
interface EmulatorCallback {
    /**
     * Chamado quando o emulador salva uma conquista
     */
    fun onAchievementUnlocked(achievementId: Int, title: String, description: String, points: Int)

    /**
     * Chamado quando há um erro no emulador
     */
    fun onError(message: String)

    /**
     * Chamado quando o emulador precisa salvar automaticamente
     */
    fun onSaveStateRequested(slot: Int)
}
