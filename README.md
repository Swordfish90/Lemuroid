# Lemuroid Dimm

<p align="center">
  <img src="lemuroid-app/src/main/res/mipmap-xxxhdpi/lemuroid_launcher.png" alt="Ícone do Lemuroid" width="128">
</p>

<p align="center">
  <strong>Emulação de consoles no Android, com integração ARMSX2 para PlayStation 2.</strong>
</p>

<p align="center">
  <a href="https://github.com/dimmstz/Lemuroid/actions/workflows/build-apk.yml">
    <img src="https://github.com/dimmstz/Lemuroid/actions/workflows/build-apk.yml/badge.svg?branch=master" alt="Android CI">
  </a>
  <a href="https://github.com/dimmstz/Lemuroid/releases">
    <img src="https://img.shields.io/github/v/release/dimmstz/Lemuroid?include_prereleases&label=release" alt="Latest release">
  </a>
  <a href="https://github.com/dimmstz/Lemuroid/blob/master/COPYING">
    <img src="https://img.shields.io/badge/license-GPL--3.0-blue.svg" alt="GPL-3.0">
  </a>
</p>

**Lemuroid Dimm** é uma versão de desenvolvimento baseada no projeto open source [Lemuroid](https://github.com/Swordfish90/Lemuroid). O objetivo é manter a experiência de emulação Android do projeto original e integrar melhorias específicas desta distribuição, incluindo o core ARMSX2 para jogos de PlayStation 2.

> Este repositório é uma bifurcação independente. Não é uma versão oficial do projeto upstream.


## Sobre o Lemuroid

O Lemuroid é um projeto open source de emulação para Android baseado no [Libretro](https://www.libretro.com/), com foco em facilidade de uso, integração com o Android e experiência simples para o usuário. O projeto surgiu a partir do [Retrograde](https://github.com/retrograde/retrograde-android) e tornou-se independente, integrando o [LibretroDroid](https://github.com/Swordfish90/LibretroDroid).

| Captura de tela 1 | Captura de tela 2 | Captura de tela 3 |
|---|---|---|
| ![Tela inicial](https://github.com/Swordfish90/Lemuroid/blob/master/fastlane/metadata/android/en-US/images/phoneScreenshots/1.jpg) | ![Biblioteca](https://github.com/Swordfish90/Lemuroid/blob/master/fastlane/metadata/android/en-US/images/phoneScreenshots/2.jpg) | ![Jogo](https://github.com/Swordfish90/Lemuroid/blob/master/fastlane/metadata/android/en-US/images/phoneScreenshots/3.jpg) |

## Downloads

- **[Últimas Releases](https://github.com/dimmstz/Lemuroid/releases)** — versões publicadas, notas e arquivos disponíveis.
- **[Builds do GitHub Actions](https://github.com/dimmstz/Lemuroid/actions/workflows/build-apk.yml)** — APKs de teste gerados pela integração contínua.
- **[Build #124 — versão de referência](https://github.com/dimmstz/Lemuroid/actions/runs/46389823831)** — execução concluída com sucesso, commit `e2e06541c34032faa05685869b0db3948490f437`.

A build #124 disponibiliza o artefato `Lemuroid-1.18.0-dev.124-debug`. É uma compilação **debug**, destinada a testes; não deve ser confundida com um APK de produção assinado.

## O que o projeto oferece

- Interface Android para organizar e executar jogos compatíveis com os cores incluídos.
- Biblioteca de jogos com identificação e indexação de ROMs.
- Estados de salvamento e carregamento rápido.
- Controles por toque e suporte a controles físicos.
- Suporte a Android TV.
- Integração experimental com ARMSX2 para emulação de PlayStation 2.
- Ajustes e correções específicos desta distribuição.

A compatibilidade depende do core, do formato do jogo e do dispositivo. O suporte a PS2 é experimental e pode exigir BIOS obtida legalmente pelo próprio usuário.

## Sistemas emulados

A lista abaixo reúne os sistemas documentados pelo Lemuroid upstream e os cores Libretro associados. A disponibilidade efetiva pode variar conforme a variante compilada, os cores incluídos nesta branch e a compatibilidade do dispositivo.

- Atari 2600 (A26) — [Stella](https://docs.libretro.com/library/stella/)
- Atari 7800 (A78) — [ProSystem](https://docs.libretro.com/library/prosystem/)
- Atari Lynx — [Handy](https://docs.libretro.com/library/handy/)
- Nintendo Entertainment System (NES) — [FCEUmm](https://docs.libretro.com/library/fceumm/)
- Super Nintendo (SNES) — [Snes9x](https://docs.libretro.com/library/snes9x/)
- Game Boy (GB) e Game Boy Color (GBC) — [Gambatte](https://docs.libretro.com/library/gambatte/)
- Game Boy Advance (GBA) — [mGBA](https://docs.libretro.com/library/mgba/)
- Sega Genesis / Mega Drive — [Genesis Plus GX](https://docs.libretro.com/library/genesis_plus_gx/)
- Sega CD / Mega CD — [Genesis Plus GX](https://docs.libretro.com/library/genesis_plus_gx/)
- Sega Master System (SMS) — [Genesis Plus GX](https://docs.libretro.com/library/genesis_plus_gx/)
- Sega Game Gear (GG) — [Genesis Plus GX](https://docs.libretro.com/library/genesis_plus_gx/)
- Nintendo 64 (N64) — [Mupen64Plus](https://docs.libretro.com/library/mupen64plus/)
- PlayStation (PS1/PSX) — [PCSX-ReARMed](https://docs.libretro.com/library/pcsx_rearmed/)
- **PlayStation 2 (PS2) — suporte experimental via [ARMSX2](https://github.com/ARMSX2/ARMSX2), integrado nesta distribuição**
- PlayStation Portable (PSP) — [PPSSPP](https://docs.libretro.com/library/ppsspp/)
- Arcade / FinalBurn Neo — [FBNeo](https://github.com/libretro/FBNeo/)
- Nintendo DS (NDS) — [DeSmuME](https://docs.libretro.com/library/desmume/) / [melonDS](https://docs.libretro.com/library/melonds/)
- NEC PC Engine (PCE) — [Beetle PCE Fast](https://docs.libretro.com/library/beetle_pce_fast/)
- Neo Geo Pocket (NGP) e Neo Geo Pocket Color (NGC) — [Beetle NeoPop](https://docs.libretro.com/library/beetle_neopop/)
- WonderSwan (WS) e WonderSwan Color (WSC) — [Beetle Cygne](https://docs.libretro.com/library/beetle_cygne/)
- Nintendo 3DS — [Citra](https://docs.libretro.com/library/citra/)

**Observação sobre PS2:** a emulação de PlayStation 2 é experimental nesta distribuição. Compatibilidade e desempenho variam conforme o jogo e o hardware; alguns títulos podem apresentar falhas ou não iniciar. Quando solicitado pelo core, utilize uma BIOS obtida legalmente do seu próprio console.

Consulte também a documentação geral dos [cores Libretro](https://docs.libretro.com/).


## Recursos

- Suporte a Android TV.
- Varredura, identificação e organização da biblioteca de ROMs.
- Salvamento automático e restauração de estados dos jogos.
- Salvamento e carregamento rápido (*quick save/load*).
- Suporte a ROMs compactadas em ZIP, conforme o core e o formato.
- Controles por toque otimizados e personalizáveis (tamanho e posição).
- Compatibilidade com controles físicos (*gamepads*).
- Multiplayer local, quando suportado pelo sistema/core.
- Entrada por movimento/inclinação (*tilt input*), quando suportada.
- Simulação de tela LCD/CRT.
- Modo HD, quando disponível no core.
- Sincronização de saves na nuvem, conforme a configuração e os serviços disponíveis.

Os recursos dependem da versão, da configuração e do suporte oferecido por cada core. Recursos descritos no projeto upstream podem não estar habilitados em todas as variantes desta distribuição.

## Idiomas e traduções

O Lemuroid é um projeto traduzível pela comunidade. Para contribuir com traduções, acesse o [projeto Lemuroid no Crowdin](https://crowdin.com/project/lemuroid).

## Compilar localmente

### Requisitos

- JDK 17
- Android SDK Platform 35
- Android Build Tools 34.0.0
- Android NDK 27.2.12479018
- CMake 3.22.1
- Git com suporte a submódulos

### APK debug

```bash
git clone --recurse-submodules https://github.com/dimmstz/Lemuroid.git
cd Lemuroid
./gradlew --no-daemon :lemuroid-app:assembleFreeDynamicDebug
```

O APK é gerado em:

```
lemuroid-app/build/outputs/apk/freeDynamic/debug/
```

### APK release e AAB

```bash
./gradlew --no-daemon :lemuroid-app:assembleFreeDynamicRelease
./gradlew --no-daemon :lemuroid-app:bundleFreeDynamicRelease
```

A variante release requer o keystore de assinatura configurado localmente. Não compartilhe chaves privadas nem senhas.

## GitHub Actions e versionamento

O workflow único `.github/workflows/build-apk.yml` centraliza compilação, validação e publicação:

- Pull requests: compilam e validam o APK debug, sem permissão de escrita no repositório.
- Push em `integration/armsx2-lemuroid` ou `master`: gera build, tag de desenvolvimento e GitHub Release pré-lançamento.
- Push de uma tag `v*`: compila a versão indicada pela tag e publica a Release correspondente.
- Cada APK passa por verificação de assinatura, alinhamento e identificação do pacote.
- Os artefatos incluem checksums SHA-256.

Para anexar APK release assinado e AAB, configure os secrets de Actions `RELEASE_KEYSTORE` e `RELEASE_KEYSTORE_PASSPHRASE`. Sem esses secrets, a automação disponibiliza apenas o APK debug e informa essa condição no resumo da execução.

### Publicar a build histórica #124

O workflow também possui um modo manual protegido para publicar **somente** o artefato original da build #124:

1. Abra **Actions → Android CI and Releases → Run workflow**.
2. Selecione a branch `fix/armsx2-landscape-fullscreen-viewport`.
3. Informe `46389823831` em `source_run_id`.
4. Mantenha `v1.18.0-dev.124` em `release_tag`.

A automação confere o número da execução, o status de sucesso, a branch, o commit e o nome do artefato antes de criar a tag e a Release. Qualquer execução diferente — inclusive a #125 — é rejeitada.

## Estrutura e branches

- `master`: branch padrão do repositório.
- `integration/armsx2-lemuroid`: integração de desenvolvimento do ARMSX2.
- `fix/armsx2-landscape-fullscreen-viewport`: correção de viewport em paisagem; a build #124 está associada ao commit de referência indicado acima.

## Créditos e licença

Este projeto deriva do [Lemuroid de Swordfish90](https://github.com/Swordfish90/Lemuroid) e utiliza componentes e cores de terceiros. Consulte os arquivos de licença e avisos de cada dependência. O código deste repositório está sob GPL-3.0, conforme o arquivo [COPYING](COPYING).
