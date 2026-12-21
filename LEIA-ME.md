# IL-76 Mod (NeoForge 1.21.1)

## Compilar
1. Baixe o MDK oficial do NeoForge 1.21.1 (github.com/NeoForgeMDKs/MDK-1.21.1-ModDevGradle).
2. Copie a pasta `gradle/` e os arquivos `gradlew` / `gradlew.bat` do MDK para esta pasta.
3. Se der erro de versao, ajuste `neo_version` (gradle.properties) e a versao do plugin `net.neoforged.moddev` (build.gradle) para as do MDK.
4. Rode `gradlew build` -> o .jar sai em `build/libs/`. Teste com `gradlew runClient`.

## Como pilotar
- Pegue "Ilyushin IL-76" na aba Ferramentas (criativo) e clique no chao. Receita: 6 blocos de ferro + alto-forno.
- Clique direito para entrar (ate 6 jogadores; o primeiro pilota).
- W/S: acelerador (aumenta/diminui gradualmente)
- A/D: curva (no ar o aviao inclina)
- Olhe para cima/baixo para subir/descer (depois da velocidade de decolagem)
- Shift: sair. Bater no aviao: recolhe como item.
- Dica: use F5 (terceira pessoa).
