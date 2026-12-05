# Territory Run

App Android de corrida estilo Paper.io. Você sai correndo, o GPS desenha o seu trajeto na tela e, quando você fecha um laço, a área dentro dele vira território seu.

Trabalho individual da faculdade (UEMG). Usa só o GPS do celular. Sem câmera, sem microfone, sem giroscópio, sem internet e sem chave de API.

## Prints

<p>
  <img src="docs/prints/01-corrida.png" width="23%" alt="Tela de corrida" />
  <img src="docs/prints/02-territorio.png" width="23%" alt="Território conquistado" />
  <img src="docs/prints/03-historico.png" width="23%" alt="Histórico" />
  <img src="docs/prints/04-debug.png" width="23%" alt="Tela de debug" />
</p>

Da esquerda pra direita: tela de corrida, território conquistado no meio da corrida, histórico e a tela de debug.

## Como funciona

- A tela é um radar em Canvas do Compose (fundo claro com destaques neon, grade de 10 m). Não tem mapa de ruas. A câmera fica sempre centrada em você
- O GPS vai marcando por onde você passa e o rastro aparece em neon
- Fechou um laço? A área dentro dele vira território conquistado, com uma animação de "pop", e a trilha recomeça do ponto onde fechou
- Quanto maior a área e mais longe você corre, mais pontos
- Ao parar, a corrida é salva no histórico (Room)

### Regras do jogo

- Ponto de GPS válido: precisão melhor que 25 m e pelo menos 3 m de deslocamento desde o último ponto
- O laço fecha quando o ponto novo chega a menos de 15 m de um ponto antigo da trilha. Os 5 últimos pontos são ignorados (pra não fechar em si mesmo) e o laço precisa de pelo menos 8 pontos
- Laço com menos de 100 m² é descartado
- Área calculada com Shoelace, em metros, numa projeção local ao redor do primeiro ponto da corrida
- Pontos = área em m² / 10 + distância em m / 100

## Tela de debug

Pra mostrar tudo funcionando sem sair de casa tem a aba **Debug** na barra de baixo:

- **Iniciar andando na mão**: você anda pelo mapa segurando as setas (norte, sul, leste e oeste). Dá pra escolher a velocidade: andando (1,5 m/s), correndo (3,5 m/s) ou turbo (10 m/s)
- **Rota automática**: o app injeta uma rota falsa, um quadrado de 60 m e depois um círculo de 40 m de raio, com um ponto a cada 5 m
- **Sinal ruim**: chave que manda precisão de 40 m, e o app ignora os pontos (mostra a regra de precisão funcionando)
- Painel com a posição em metros, quantidade de pontos na trilha, territórios, precisão e quanto falta pra fechar o laço
- Um mini mapa mostra a mesma trilha e os mesmos territórios da corrida

Os pontos do debug passam pelo mesmo caminho do GPS real (mesma interface `FonteDePontos`), só muda de onde eles vêm. Também dá pra usar o botão pequeno "modo simulador" na tela de corrida, que solta a rota automática direto de lá.

## Tecnologias

- Kotlin
- Jetpack Compose (Material 3)
- FusedLocationProvider (play-services-location)
- Room (histórico), com KSP
- Navigation Compose
- ViewModel e StateFlow

## Como rodar

1. Abre a pasta no Android Studio
2. Espera o Gradle sincronizar
3. Roda no celular ou no emulador (no emulador dá pra simular GPS nos controles estendidos, ou usar a aba Debug)

Pelo terminal (precisa de um JDK, o do Android Studio serve):

```
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

Requisitos: minSdk 26, compileSdk 36.

## Estrutura do projeto

```
app/src/main/java/com/matheusvfarah/territoryrun/
  MainActivity.kt              intro, permissão e navegação
  ui/
    AppNav.kt                  NavHost e barra de baixo
    theme/                     cores neon e tema claro
    screens/                   RunScreen, HistoryScreen, DebugScreen, PermissaoScreen, IntroScreen
    components/                TrailCanvas (radar), StatCard, BotaoNeon, BarraNeon
  data/
    location/                  LocationTracker (GPS real), SimuladorDeRota e FonteManual (debug)
    db/                        Room: RunEntity, RunDao, AppDatabase
  domain/
    Geo.kt                     lat/lon para metros e distância (haversine)
    LoopDetector.kt            detecta quando o rastro fecha um laço
    PolygonArea.kt             área por Shoelace
    RotaSimulada.kt            rota fake do simulador
  vm/
    RunViewModel.kt            estado da corrida (trilha, territórios, pontos, tempo)
    HistoryViewModel.kt        lista de corridas salvas
```

## Testes

Testes unitários em `app/src/test` para a distância (Geo), a área (um quadrado de 100 m x 100 m dá cerca de 10000 m²), o detector de laço (fecha num quadrado, não fecha em linha reta) e a rota do simulador.

## Observação

Os prints foram tirados num emulador Android 30 usando o modo simulador e a tela de debug. O GPS real (FusedLocationProvider) ainda não foi testado numa corrida de verdade na rua.
