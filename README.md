# H2VSENSE Monitor

Aplicativo Android em **Kotlin + Jetpack Compose** para monitorar a concentração de hidrogênio (H₂) medida por um sensor industrial, com alertas por nível de risco.

Faz parte do ecossistema **H2VSENSE** (Peixoto Energy), que desenvolve detecção de vazamento de hidrogênio com IoT e TinyML.

## Funcionalidades

- **Monitor:** leitura em tempo real em ppm, nível de alerta (Normal / Atenção / Perigo), percentual do LIE (Limite Inferior de Explosividade) e gráfico das últimas leituras com as linhas de limiar.
- **Histórico:** lista das últimas 100 leituras, com horário e nível.
- **Ajustes:** limiares de alarme e intervalo de leitura configuráveis.
- Contador de alertas da sessão (conta só quando o nível sai de Normal).

> Nesta versão, os dados vêm de um **simulador** (`SensorSimulator`), que gera ruído em torno de uma linha de base e vazamentos ocasionais. A interface `SensorSource` permite trocar o simulador por uma leitura real do ESP32 com o sensor MQ-8 (HTTP/MQTT).

## Referência técnica

- O LIE do hidrogênio é 4% em volume, ou **40.000 ppm**.
- Padrão do app: **Atenção a partir de 1.000 ppm** e **Perigo a partir de 4.000 ppm** (10% do LIE).

## Arquitetura

```
app/src/main/java/br/com/h2vsense/monitor/
├── MainActivity.kt          # Scaffold, barra de navegação inferior
├── data/
│   ├── SensorReading.kt     # Modelos, limiares e classificador de alerta
│   └── SensorSimulator.kt   # SensorSource + simulador
└── ui/
    ├── MonitorViewModel.kt  # Estado (StateFlow) e regras de negócio
    ├── theme/Theme.kt       # Cores e tema Material 3
    └── screens/             # Monitor, Histórico, Ajustes
```

- Padrão **MVVM**: a UI observa um `StateFlow<MonitorUiState>` com `collectAsStateWithLifecycle`.
- Gráfico desenhado com `Canvas` do Compose, sem bibliotecas externas.

## Tecnologias

Kotlin 2.1 · Jetpack Compose (Material 3) · Coroutines/Flow · ViewModel · JUnit 4 · minSdk 26 · targetSdk 35

## Como executar

1. Abra a pasta no **Android Studio** (File → Open).
2. Aguarde o Gradle sincronizar.
3. Crie ou selecione um emulador (Device Manager) e clique em **Run ▶**.

Testes unitários: clique com o botão direito em `app/src/test` → **Run 'Tests in ...'**, ou rode `./gradlew test` no terminal.

## Próximos passos

- [ ] Ler dados reais do ESP32 + MQ-8 via HTTP ou MQTT
- [ ] Notificação push quando o nível chegar a Perigo
- [ ] Persistir histórico com Room
- [ ] Exportar histórico em CSV

## Autor

Ednardo Pinheiro Peixoto — [GitHub](https://github.com/EDNARDOPPEIXOTO99) · [LinkedIn](https://linkedin.com/in/engednardopeixoto)
