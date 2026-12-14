# FramePacing 1.0

Mod client-side para Minecraft 1.8.9 (Forge 11.15.1.2318). Sem menus, comandos ou configuração.

## O que faz
Substitui o limitador de FPS do jogo (`Display.sync`) por um agendador com prazos em
`System.nanoTime()`: grade de tempo sem deriva, espera híbrida (sleep + yield) e
recuperação sem rajadas depois de um travamento.

## Quando atua

| Configuração | Comportamento |
|---|---|
| Limite de FPS definido, VSync desligado | FramePacing controla o intervalo |
| VSync ligado | Comportamento original do jogo |
| FPS ilimitado | Nenhuma espera; o mod não atua |

## Monitores e G-Sync / FreeSync
O intervalo vem do seu limite de FPS, então vale para qualquer taxa de atualização.
O mod não lê nem altera Hz ou resolução e nunca cria um limite próprio.
Java 8 e LWJGL 2 não informam se G-Sync/FreeSync está ativo; o mod não tenta adivinhar.
Para VRR, o ajuste usual é um limite um pouco abaixo dos Hz (ex.: 140 em 144 Hz),
escolhido por você. O controle do jogo vai só até 255 FPS antes de "Ilimitado".

## Limites
Não elimina travamentos causados por CPU, GPU, chunks, disco, Garbage Collector ou drivers.
Se o OptiFine ou outro mod já tiver removido a chamada a `Display.sync`, nada é alterado
(veja `FramePacing` no log).

## Instalar
Copie `FramePacing-1.0.jar` para `.minecraft/mods`.

## Compilar
**Pelo GitHub:** envie o projeto para um repositório; aba Actions > build > Artifacts.

**Local:** JDK 8 e JDK 17, Gradle 8.8. Com o Java 17 ativo e `JAVA_HOME_8_X64`
apontando para o JDK 8: `gradle build`. Saída em `build/libs/`.
