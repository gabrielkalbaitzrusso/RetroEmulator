# 🧪 Checklist de Testes - Retro Emulator

## 📋 Testes das 3 Prioridades Implementadas

---

## ✅ Prioridade 3: RetroAchievements Tracking

### Pré-requisitos
- [ ] Ter conta no RetroAchievements (retroachievements.org)
- [ ] App compilado e instalado
- [ ] Pelo menos 1 ROM adicionada

### Testes de Login
- [ ] Abrir Settings → RetroAchievements
- [ ] Inserir username e password
- [ ] Clicar em "Entrar"
- [ ] Verificar mensagem "Conectado como {username}"
- [ ] Verificar botão "Logout" aparece

### Testes de Identificação de Jogo
- [ ] Adicionar ROM conhecida (ex: Super Mario World)
- [ ] Verificar se hash MD5 foi calculado
- [ ] Verificar se RetroAchievement Game ID foi identificado
- [ ] Verificar se conquistas foram carregadas

### Testes de Tracking em Tempo Real
- [ ] Iniciar jogo
- [ ] Aguardar 30 segundos
- [ ] Verificar polling ocorreu (log ou toast)
- [ ] Verificar conquistas desbloqueadas aparecem
- [ ] Verificar notificação toast ao desbloquear conquista

### Testes de Background Sync
- [ ] Fechar app
- [ ] Aguardar WorkManager rodar (até 15 min)
- [ ] Verificar conquistas sincronizadas no banco
- [ ] Reabrir app e verificar conquistas

### Critérios de Aceite
- [ ] Login funciona com conta real
- [ ] Jogos são identificados por hash
- [ ] Conquistas carregam corretamente
- [ ] Polling roda a cada 30 segundos
- [ ] Notificações aparecem ao desbloquear
- [ ] Sync em background funciona

---

## ✅ Prioridade 2: Google Drive Sync

### Pré-requisitos
- [ ] Ter conta Google
- [ ] App compilado e instalado
- [ ] Permissões de armazenamento concedidas

### Testes de Login Google
- [ ] Abrir Settings → Google Drive Sync
- [ ] Clicar em "Conecte ao Google Drive"
- [ ] Selecionar conta Google
- [ ] Conceder permissões
- [ ] Verificar email aparece na tela
- [ ] Verificar botão "Desconectar" aparece

### Testes de Upload
- [ ] Criar save state no jogo (slot 0)
- [ ] Verificar upload foi acionado
- [ ] Acessar Google Drive → App Data
- [ ] Verificar pasta "RetroEmulator" existe
- [ ] Verificar pasta "saves" existe
- [ ] Verificar arquivo {gameId}_slot_0.state existe

### Testes de Download
- [ ] Fazer upload de save em dispositivo A
- [ ] Instalar app em dispositivo B
- [ ] Fazer login com mesma conta Google
- [ ] Ativar sync
- [ ] Verificar save foi baixado
- [ ] Carregar save e verificar funciona

### Testes de Listagem
- [ ] Criar múltiplos saves (slots 0-5)
- [ ] Fazer upload de todos
- [ ] Verificar no Drive todos os arquivos aparecem
- [ ] Listar saves no app e verificar contagem

### Testes de Delete
- [ ] Deletar save no app
- [ ] Verificar arquivo foi removido do Drive
- [ ] Verificar UI atualiza corretamente

### Testes de Sync
- [ ] Criar saves locais sem cloud
- [ ] Ativar sync
- [ ] Verificar upload automático
- [ ] Verificar contagem de arquivos uploadados

### Critérios de Aceite
- [ ] Login Google funciona
- [ ] Upload de saves funciona
- [ ] Download de saves funciona
- [ ] Listagem correta
- [ ] Delete remove do Drive
- [ ] Sync automático funciona
- [ ] Cross-device sync funciona

---

## ✅ Prioridade 1: Estrutura de Emulação

### Testes de Interface
- [ ] EmulatorCore interface está definida
- [ ] Todos os métodos estão declarados
- [ ] EmulatorButton enum tem todos os botões
- [ ] SnesEmulator implementa interface
- [ ] GbaEmulator implementa interface

### Testes de Stubs
- [ ] `init()` retorna true
- [ ] `loadRom()` retorna true (qualquer path)
- [ ] `runFrame()` retorna false (ROM não carregada)
- [ ] `saveState()` retorna ByteArray vazio
- [ ] `loadState()` retorna false
- [ ] `setInput()` não crasha
- [ ] `getWidth()` retorna 256 (SNES) ou 240 (GBA)
- [ ] `getHeight()` retorna 224 (SNES) ou 160 (GBA)

### Testes de Mapeamento
- [ ] Botões genéricos mapeiam para SNES
- [ ] Botões genéricos mapeiam para GBA
- [ ] Botões ausentes são ignorados

### Critérios de Aceite
- [ ] Interface completa
- [ ] Stubs não crasham
- [ ] Valores de retorno são válidos
- [ ] Pronto para receber implementação C++

---

## 🎯 Testes de Integração Geral

### Fluxo Completo
- [ ] Adicionar ROM via seletor de arquivos
- [ ] ROM aparece na biblioteca
- [ ] ROM é válida (extensão correta)
- [ ] Hash MD5 é calculado
- [ ] Sync RetroAchievements é acionado
- [ ] Conquistas são carregadas
- [ ] Iniciar jogo
- [ ] Controles na tela respondem
- [ ] Save state funciona
- [ ] Load state funciona
- [ ] RetroAchievements polling roda
- [ ] Google Drive sync é acionado

### Testes de UI
- [ ] MainActivity navega corretamente
- [ ] EmulatorActivity abre em fullscreen
- [ ] SettingsActivity abre todas as telas
- [ ] LoginActivity RA funciona
- [ ] GoogleDriveLoginActivity funciona
- [ ] Back button funciona em todas telas
- [ ] UI não crasha com rotação de tela

### Testes de Database
- [ ] Game é inserido corretamente
- [ ] SaveState é inserido corretamente
- [ ] Achievement é inserido corretamente
- [ ] Flow emite atualizações
- [ ] Queries retornam dados corretos
- [ ] Foreign keys funcionam

### Testes de Permissões
- [ ] Storage permission é solicitada
- [ ] Internet permission funciona
- [ ] Google Sign-In permission funciona
- [ ] Drive API scopes estão corretos

---

## 📊 Critérios de Sucesso

### MVP Funcional (85%)
- [x] Estrutura completa
- [x] Database funcional
- [x] UI navegável
- [x] RetroAchievements tracking
- [x] Google Drive sync
- [ ] Emulação nativa (pendente C++)

### Pronto para Produção (100%)
- [ ] Emulação C++ funcional
- [ ] Renderização 60fps
- [ ] Áudio funcional
- [ ] Controller Bluetooth
- [ ] Testes unitários
- [ ] Testes de UI automatizados

---

## 🐛 Bugs Conhecidos

### Para Investigar
- [ ] Performance em dispositivos antigos
- [ ] Memory leaks no EmulatorActivity
- [ ] Sync conflicts no Google Drive
- [ ] Polling RA quando offline

---

**Status dos Testes:** Aguardando execução em dispositivo real  
**Próximo:** Executar todos os testes e reportar bugs
