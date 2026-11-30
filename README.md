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

A disponibilidade depende dos cores compilados na variante e da compatibilidade de cada dispositivo.

- Atari
- Nintendo Entertainment System (NES)
- Super Nintendo (SNES)
- Game Boy / Game Boy Color
- Game Boy Advance
- Sega Mega Drive / Genesis
- Nintendo 64
- PlayStation (PS1)
- **PlayStation 2 (PS2) — suporte experimental via ARMSX2 nesta distribuição**
- PlayStation Portable (PSP)
- Nintendo DS
- Outros sistemas disponibilizados pelos cores Libretro incluídos na compilação.

O suporte a PS2 depende da integração ARMSX2, da compatibilidade do jogo e do desempenho do aparelho. Alguns jogos podem apresentar falhas ou não funcionar. A emulação pode exigir BIOS obtida legalmente pelo próprio usuário.

Consulte a documentação dos cores em [Libretro Docs](https://docs.libretro.com/) e a documentação do [ARMSX2](https://github.com/ARMSX2/ARMSX2).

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
