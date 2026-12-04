# H2VSENSE Monitor

![Kotlin](https://img.shields.io/badge/Kotlin-2.1-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-minSdk%2026-3DDC84?logo=android&logoColor=white)
![Testes](https://img.shields.io/badge/testes-12%20passando-brightgreen)

Aplicativo Android em **Kotlin + Jetpack Compose** para monitorar a concentração de hidrogênio (H₂) medida por um sensor industrial, com alertas por nível de risco.

Faz parte do ecossistema **H2VSENSE** (Peixoto Energy), que desenvolve detecção de vazamento de hidrogênio com IoT e TinyML.

<p align="center">
  <img src="docs/print.png" alt="H2VSENSE Monitor rodando no emulador" width="300">
</p>

## Funcionalidades

- **Monitor:** leitura em tempo real em ppm, nível de alerta (Normal / Atenção / Perigo), percentual do LIE (Limite Inferior de Explosividade) e gráfico das últimas leituras com as linhas de limiar.
- **Histórico:** lista das últimas 100 leituras, com horário e nível.
- **Ajustes:** limiares de alarme e intervalo de leitura configuráveis (o limiar de Perigo nunca fica abaixo do de Atenção).
- **Contador de alertas** da sessão (conta só quando o nível sai de Normal).
- **Pico da sessão:** maior concentração registrada, zerada ao limpar o histórico.
- **Vibração** ao entrar em nível de Perigo, só na transição e não a cada leitura (`VibratorManager` no Android 12+, `Vibrator` nas versões anteriores).

> Nesta versão, os dados vêm de um **simulador** (`SensorSimulator`), que gera ruído em torno de uma linha de base e vazamentos ocasionais. A interface `SensorSource` permite trocar o simulador por uma leitura real do ESP32 com o sensor MQ-8 (HTTP/MQTT).

## Referência técnica

- O LIE do hidrogênio é 4% em volume, ou **40.000 ppm**.
- Padrão do app: **Atenção a partir de 1.000 ppm** e **Perigo a partir de 4.000 ppm** (10% do LIE).

## Arquitetura

```
app/src/main/java/br/com/h2vsense/monitor/
├── MainActivity.kt          # Scaffold, navegação inferior e vibração no Perigo
├── data/
│   ├── SensorReading.kt     # Modelos, limiares e classificador de alerta
│   └── SensorSimulator.kt   # SensorSource + simulador
└── ui/
    ├── MonitorViewModel.kt  # Estado (StateFlow) e regras de negócio
    ├── theme/Theme.kt       # Cores e tema Material 3
    └── screens/             # Monitor, Histórico, Ajustes
```

- Padrão **MVVM**: a UI observa um `StateFlow<MonitorUiState>` com `collectAsStateWithLifecycle`.
- Regras de negócio (classificação, contador de alertas, pico e transição para Perigo) ficam no `ViewModel` e são cobertas por testes unitários.
- Eventos de uma vez só (vibração) seguem o padrão *flag no estado + consumo* (`pendingDangerVibration` / `consumeDangerVibration()`), disparados com `LaunchedEffect`.
- Gráfico desenhado com `Canvas` do Compose, sem bibliotecas externas.

## Tecnologias

Kotlin 2.1 · Jetpack Compose (Material 3) · Coroutines/Flow · ViewModel · JUnit 4 · Gradle 8.11 (AGP 8.7) · minSdk 26 · targetSdk 35

## Como executar

1. Abra a pasta no **Android Studio** (File → Open).
2. Se o Android Studio pedir, selecione o **JDK 21** como Gradle JVM (o Gradle 8.11 não roda com JDK 25).
3. Aguarde o Gradle sincronizar.
4. Crie ou selecione um emulador (Device Manager), ou conecte um celular com depuração USB, e clique em **Run ▶**.

### Testes unitários

12 testes (classificador de alertas, simulador e ViewModel). Rode pelo Gradle:

```bash
./gradlew testDebugUnitTest
```

Ou, no Android Studio, abra o painel **Gradle** → `app` → `Tasks` → `verification` → `testDebugUnitTest`.
O relatório fica em `app/build/reports/tests/testDebugUnitTest/index.html`.

## Próximos passos

- [ ] Ler dados reais do ESP32 + MQ-8 via HTTP ou MQTT
- [ ] Notificação push quando o nível chegar a Perigo (com o app em segundo plano)
- [ ] Persistir histórico com Room
- [ ] Exportar histórico em CSV
- [ ] Campos numéricos (ou passos fixos) para ajuste fino dos limiares

## Autor

Ednardo Pinheiro Peixoto — [GitHub](https://github.com/EDNARDOPPEIXOTO99) · [LinkedIn](https://linkedin.com/in/engednardopeixoto)
