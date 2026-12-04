# Guia passo a passo: do zero até a inscrição no VibeDroid

**Meta:** ter o app **H2VSENSE Monitor** rodando no seu PC, publicado num repositório público no GitHub e com a inscrição enviada **antes de 13/12/2026, às 23h59**.

**Ritmo sugerido (com calma):**

| Dia | O que fazer | Tempo |
|---|---|---|
| 1 | Etapas 1 a 6: instalar, abrir e rodar o app | 2 a 3 h (boa parte é download) |
| 2 | Etapas 7 a 9: personalizar e publicar no GitHub | 2 h |
| 3 | Etapa 10: inscrição e Fit Cultural | 40 min |

---

## Etapa 1 — Conferir o computador

1. Veja a memória RAM: **Configurações → Sistema → Sobre → RAM instalada**. Anote; o formulário pergunta isso.
2. Deixe pelo menos **20 GB livres** no disco (Android Studio + SDK + emulador).
3. Para o emulador, a virtualização precisa estar ativa. Abra o **Gerenciador de Tarefas → Desempenho → CPU** e veja se aparece **"Virtualização: Habilitado"**.
   - Se estiver desabilitada, ative na BIOS (Intel VT-x ou AMD-V). Se não quiser mexer nisso, use seu celular Android no lugar do emulador (Etapa 5, opção B).

## Etapa 2 — Instalar o Git

1. Baixe em **git-scm.com/download/win** e instale com as opções padrão.
2. Abra o **Git Bash** e configure seu nome e e-mail (o mesmo da conta do GitHub):

```bash
git config --global user.name "Ednardo Pinheiro Peixoto"
git config --global user.email "ed.peixoto99@gmail.com"
```

## Etapa 3 — Instalar o Android Studio

1. Baixe em **developer.android.com/studio** e instale.
2. No primeiro uso, escolha **Standard** e aceite as licenças. Ele baixa o Android SDK e uma imagem de emulador. Deixe terminar, pode demorar.
3. Instale o plugin/assistente **Gemini** se ele oferecer. É a ferramenta usada no curso e vale treinar com ela.

## Etapa 4 — Abrir o projeto

1. Descompacte o `H2VSENSE-Monitor.zip` em uma pasta **sem espaços, sem acentos e fora do OneDrive**. Exemplo: `C:\Projetos\H2VSENSE-Monitor`.
2. No Android Studio: **File → Open** e selecione a pasta `H2VSENSE-Monitor` (a que contém `settings.gradle.kts`).
3. Se perguntar **"Trust project?"**, clique em **Trust Project**.
4. Aguarde o **Gradle Sync** terminar (barra inferior). Na primeira vez ele baixa o Gradle 8.11.1 e as bibliotecas, o que leva alguns minutos.
5. Se aparecer sugestão de **atualizar o Android Gradle Plugin**, pode **ignorar** por enquanto. O projeto foi configurado com versões estáveis que funcionam juntas.

> Se o Sync falhar, veja a seção **"Problemas comuns"** no fim deste guia.

## Etapa 5 — Preparar onde o app vai rodar

**Opção A: emulador**

1. Abra **Device Manager** (ícone de celular na lateral direita) → **+** → **Create Virtual Device**.
2. Escolha **Pixel 7** → imagem de sistema **API 35** (baixe se precisar) → **Finish**.

**Opção B: seu celular Android** (mais leve se o PC tiver 8 GB)

1. No celular: **Configurações → Sobre o telefone →** toque 7 vezes em **Número da versão** para liberar as Opções do desenvolvedor.
2. Em **Opções do desenvolvedor**, ative **Depuração USB**.
3. Conecte o cabo USB e aceite o aviso no celular. Ele aparece na lista de dispositivos do Android Studio.

## Etapa 6 — Rodar o app

1. No topo do Android Studio, confira se está selecionado **app** e o seu dispositivo.
2. Clique em **Run ▶** (ou `Shift + F10`).
3. O que você deve ver:
   - **Monitor:** um cartão verde com o valor em ppm mudando a cada segundo. De vez em quando o simulador cria um vazamento: o cartão fica **amarelo (Atenção)** ou **vermelho (Perigo)**, e o gráfico mostra o pico passando pelas linhas tracejadas.
   - **Histórico:** a lista das leituras.
   - **Ajustes:** sliders para mudar os limiares e o intervalo.
4. Rode os testes: no painel **Project**, clique com o botão direito em `app/src/test` → **Run 'Tests in ...'**. Os **9 testes** devem passar.

✅ Ao chegar aqui, você tem um app Android em Kotlin que executa.

## Etapa 7 — Deixe o app com a sua cara

Isso é importante: o curso e a matrícula vão olhar o **seu** repositório. Faça pelo menos 2 ou 3 mudanças suas, cada uma com seu próprio commit. Use o Gemini no Android Studio para ajudar. Isso já é treino do método do curso: especificar, deixar a IA codificar e conferir.

Sugestões, da mais fácil para a mais difícil:

1. **Nome do sensor:** em `MonitorScreen.kt`, troque `"Sensor MQ-8 · Galpão 01"` pelo nome que fizer sentido para você.
2. **Vibração no Perigo:** faça o celular vibrar quando o nível passar para Perigo. Peça ao Gemini: *"Quando o nível mudar para PERIGO, vibre o aparelho por 500 ms usando Vibrator/VibratorManager. Adicione a permissão VIBRATE no manifesto."*
3. **Valor máximo da sessão:** mostre na tela Monitor o maior ppm registrado na sessão.
4. **Notificação:** gere uma notificação quando chegar a Perigo (pede permissão POST_NOTIFICATIONS no Android 13+).

Depois de cada mudança, rode o app e os testes de novo.

## Etapa 8 — Criar o repositório no GitHub

1. Entre em **github.com** → **New repository**.
2. Preencha:
   - **Repository name:** `H2VSENSE-Monitor`
   - **Description:** `App Android (Kotlin + Jetpack Compose) para monitoramento de vazamento de hidrogênio — H2VSENSE`
   - **Public** ✅ (obrigatório: o edital exige link acessível)
   - **Não** marque "Add a README", ".gitignore" nem licença (o projeto já tem).
3. Clique em **Create repository**.

## Etapa 9 — Enviar o código (commits)

Abra o **Git Bash** dentro da pasta do projeto (botão direito na pasta → **Open Git Bash here**). Também dá pelo **Terminal** do Android Studio.

**Primeiro commit:** o projeto base.

```bash
git init
git branch -M main
git add .
git commit -m "feat: projeto inicial do H2VSENSE Monitor (Compose, MVVM, simulador)"
git remote add origin https://github.com/EDNARDOPPEIXOTO99/H2VSENSE-Monitor.git
git push -u origin main
```

> No primeiro `push`, o Windows abre uma janela de login do GitHub. Autorize pelo navegador.

**Um commit por mudança sua:** faça isso para cada personalização da Etapa 7.

```bash
git add .
git commit -m "feat: vibração ao entrar em nível de perigo"
git push
```

**Bônus: usar uma branch**, para mostrar que você sabe fazer commit, branch e push (é o que a autodeclaração pede).

```bash
git checkout -b feature/valor-maximo
# ... faz a mudança ...
git add .
git commit -m "feat: exibe valor máximo da sessão"
git push -u origin feature/valor-maximo
```

Depois, no GitHub, abra um **Pull Request** da branch para `main` e faça o **merge**.

**Opcional, mas valoriza:** tire um print do app rodando, salve em `docs/print.png` e acrescente no README a linha `![App rodando](docs/print.png)`. Depois faça commit e push.

✅ Confira abrindo **github.com/EDNARDOPPEIXOTO99/H2VSENSE-Monitor** numa aba anônima. Tem que abrir sem login.

## Etapa 10 — Fazer a inscrição

Site: **tic-hub.irede.org.br** → Inscreva-se. Prazo: **até 13/12/2026, às 23h59 (horário de Brasília)**.

**Etapa 3/4 — Perfil técnico:**

| Campo | O que colocar |
|---|---|
| Grau de instrução | Pós-graduação completa |
| Situação profissional | Trabalho na área de TI (ou Autônomo(a), se preferir) |
| Curso ou área | Engenharia Civil; Especialização em Ciência de Dados e IA |
| Cargo atual | Fundador e CEO — Peixoto Energy / H2VSENSE |
| Link do GitHub | `https://github.com/EDNARDOPPEIXOTO99` |
| Link do app Android | `https://github.com/EDNARDOPPEIXOTO99/H2VSENSE-Monitor` |
| Tempo com Android | **Menos de 6 meses** (seja honesto) |
| Nível em Compose | Básico |
| RAM | A faixa que você anotou na Etapa 1 |

**Autodeclarações:** marque só o que for verdade **no dia**. A de "app Android em Kotlin que executa" você só marca depois de concluir a Etapa 6. Confira também a agenda do hackathon (**22/03 a 02/04/2027**) e as 5 h semanais antes de marcar.

**Etapa 4/4 — Fit Cultural:** são 15 questões objetivas, e é **isso que define a classificação**. Responda com calma, pensando no alinhamento com os objetivos do curso (programar com IA de forma disciplinada), no interesse pela área de TIC e na sua disponibilidade.

Depois de enviar, **salve o comprovante** ou tire um print da confirmação.

## Etapa 11 — Depois da inscrição

| Data | O que acontece |
|---|---|
| 16/12 | Resultado preliminar |
| 17/12, até 23h59 | Prazo de recurso (e-mail `suporte-pu12@irede.org.br`, assunto `[RECURSO AO EDITAL 16/2026]`) |
| 21/12 | Resultado final |
| 04/01 a 11/01/2027 | **Matrícula:** documentos + confirmação de que os links do GitHub e do app são seus e estão acessíveis |
| 13/01/2027 | Início das aulas |

⚠️ **Não apague nem torne privado o repositório** até o fim da matrícula. Fique de olho no e-mail (inclusive no spam).

---

## Problemas comuns

| Sintoma | O que fazer |
|---|---|
| Sync falha com "SDK location not found" | **File → Project Structure → SDK Location** e aponte para o SDK (normalmente `C:\Users\<você>\AppData\Local\Android\Sdk`). |
| Erro de versão do Java/JDK | **Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK** → escolha **jbr-17** ou **jbr-21** (o que vem com o Android Studio). |
| Sync demora muito ou dá timeout | Internet instável. Clique em **Try Again**; o download continua de onde parou. |
| Emulador não abre / "HAXM/Hypervisor" | Ative a virtualização (Etapa 1) ou use o celular (Etapa 5, opção B). |
| PC fica muito lento com o emulador | Feche o navegador e use o celular via USB. |
| Ofereceu atualizar AGP/Kotlin e quebrou | Volte a versão em `gradle/libs.versions.toml` (agp = 8.7.3, kotlin = 2.1.0) e faça Sync de novo. |
| `git push` pede senha e recusa | O GitHub não aceita a senha da conta no terminal. Use a janela de login do navegador (Git Credential Manager) ou crie um **Personal Access Token**. |
| Celular não aparece | Troque o cabo (alguns só carregam) e aceite o aviso de "Permitir depuração USB". |
