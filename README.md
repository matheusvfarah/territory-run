# Territory Run

App Android de corrida estilo Paper.io. Você sai correndo, o GPS desenha o seu trajeto no mapa e, quando você fecha um laço, a área dentro dele vira território seu.

Trabalho individual da faculdade (UEMG). Usa só o GPS do celular.

## Como funciona

- O GPS vai marcando por onde você passa e desenha o rastro colorido na tela
- Fechou um laço? A área vira território conquistado e rende pontos
- Quanto maior a área e mais longe você corre, mais pontos
- Cada corrida fica salva no histórico

## Tecnologias

- Kotlin
- Jetpack Compose
- FusedLocationProvider (GPS)
- Room (histórico)

## Como rodar

1. Abre a pasta no Android Studio
2. Espera o Gradle sincronizar
3. Roda no celular ou no emulador (dá pra simular GPS nos controles do emulador)

Ou pelo terminal:

```
./gradlew assembleDebug
```

## Status

Em construção.
