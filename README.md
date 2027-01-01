# DeltaBlade

**Matamarcianos arcade original** inspirado en clásicos como Galaga. Desarrollado con Java 21 y el motor de juegos [FXGL](https://github.com/AlmasB/FXGL).

![Java](https://img.shields.io/badge/Java-21-orange)
![FXGL](https://img.shields.io/badge/FXGL-21.1-blue)
![License](https://img.shields.io/badge/License-MIT-green)

> 🇪🇸 Español · 🇬🇧 [English version below](#-english)

---

## Índice
- [Versión mínima de Java](#-versión-mínima-de-java)
- [Requisitos](#requisitos)
- [Cómo ejecutarlo](#cómo-ejecutarlo)
- [JAR ejecutable](#jar-ejecutable)
- [Instaladores (Mac, Windows, Linux)](#instaladores-mac-windows-linux)
- [GitHub Packages (Maven)](#github-packages-maven)
- [Idioma del juego](#idioma-del-juego)
- [Récords globales](#récords-globales)
- [Cómo se juega](#cómo-se-juega)
- [Mecánicas del juego](#mecánicas-del-juego)
- [Pruebas y calidad](#pruebas-y-calidad)
- [Pipeline de CI/CD](#pipeline-de-cicd)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Editor de explosiones](#-editor-de-explosiones)
- [Compilación](#compilación)
- [Documentación del código (Javadoc)](#documentación-del-código-javadoc)
- [Arquitectura](#arquitectura)
- [Tecnologías](#tecnologías)
- [Créditos](#créditos)

---

## ☕ Versión mínima de Java

**DeltaBlade necesita Java 21 o superior** para compilar y ejecutarse.

### Motivo
El código usa los métodos `getFirst()` y `getLast()` de `java.util.List`, que se añadieron en **Java 21** con las colecciones secuenciadas ([JEP 431](https://openjdk.org/jeps/431)):

| Fichero | Uso |
|---|---|
| `HighScoreStore.java` | `table.getLast()` |
| `DeltaBladeApp.java` | `table.getFirst()` |
| `MusicCatalog.java` | `tracks.getFirst()` (2 veces) |

### Cómo se ha comprobado
Compilando el proyecto con versiones anteriores de Java:

| Comando | Resultado |
|---|---|
| `mvn clean compile -Dmaven.compiler.release=17` | ❌ 4 errores: `cannot find symbol: method getFirst()/getLast()` |
| `mvn clean compile -Dmaven.compiler.release=20` | ❌ los mismos 4 errores |
| `mvn clean compile -Dmaven.compiler.release=21` | ✅ BUILD SUCCESS |

### Comprobación automática
El `pom.xml` incluye `maven-enforcer-plugin`, que en la fase `validate` comprueba que se usa **Java 21+** y **Maven 3.6.3+**. Con una versión inferior, la compilación se detiene con este mensaje:

```
DeltaBlade necesita Java 21 o superior (usa List.getFirst()/getLast(), añadidos en Java 21).
```

Para comprobarlo:
```bash
mvn validate
```

---

## Requisitos
- **JDK 21** o superior
- **Maven 3.6.3** o superior

## Cómo ejecutarlo
```bash
mvn javafx:run
```

En macOS, el juego desactiva automáticamente el renderizado Metal por compatibilidad. Si aun así hay problemas de visualización, prueba:
```bash
mvn javafx:run -Djavafx.options="-Dprism.order=sw"
```

O como alternativa:
```bash
mvn compile exec:java
```

## JAR ejecutable
`mvn package` genera un JAR que incluye todas las dependencias (con `maven-shade-plugin`), así que se puede ejecutar sin IDE desde cualquier carpeta:
```bash
mvn package
java -jar target/deltablade-<versión>.jar
```
El JAR incluye las librerías nativas de JavaFX del sistema operativo en el que se compila, por lo que funciona en ese mismo sistema.

## Instaladores (Mac, Windows, Linux)
La versión se toma del `pom.xml`. Los paquetes se llaman `DeltaBlade-<versión>-<so>-<arquitectura>`.

Compilación local para el sistema actual (necesita JDK 21 con `jpackage`):
```bash
mvn -Pdist verify
```
Resultado: `target/dist/`

- macOS: `.dmg` (sin firmar: después de descargarlo, usa `Installieren.command` dentro del DMG, o `xattr -cr` sobre el DMG/la app si Gatekeeper dice que está "dañado")
- Windows: `.exe` (necesita [WiX 3](https://wixtoolset.org/))
- Linux: `.deb` (necesita `fakeroot`), tarball para Arch y `.AppImage`

Las tres plataformas se compilan con GitHub Actions al [publicar una versión](#publicar-una-versión) (etapa 6 del [pipeline](#pipeline-de-cicd)) o lanzando a mano el workflow **Package**.

## GitHub Packages (Maven)
Cada versión se publica también como artefacto Maven en [GitHub Packages](https://github.com/Andreaavr/DeltaBlade/packages), para poder usarla como dependencia en otro proyecto. Lo hace `mvn deploy` en la última etapa del [pipeline](#pipeline-de-cicd) al [publicar una versión](#publicar-una-versión).

GitHub pide autenticarse para descargar paquetes, aunque sean públicos. Para usar DeltaBlade desde otro proyecto:

1. Crea un token en [GitHub → Settings → Developer settings → Personal access tokens (classic)](https://github.com/settings/tokens) con el permiso `read:packages`.
2. Añade el token a tu `~/.m2/settings.xml` (nunca a un fichero del repositorio):
   ```xml
   <settings>
     <servers>
       <server>
         <id>github</id>
         <username>TU_USUARIO</username>
         <password>TU_TOKEN</password>
       </server>
     </servers>
   </settings>
   ```
3. Añade el repositorio y la dependencia al `pom.xml` del otro proyecto, con la versión que quieras:
   ```xml
   <repositories>
     <repository>
       <id>github</id>
       <url>https://maven.pkg.github.com/andreaavr/DeltaBlade</url>
     </repository>
   </repositories>

   <dependencies>
     <dependency>
       <groupId>deltablade</groupId>
       <artifactId>deltablade</artifactId>
       <version>VERSIÓN</version>
     </dependency>
   </dependencies>
   ```

El JAR publicado se compila en Linux. Para jugar en Windows o macOS, usa los [instaladores](#instaladores-mac-windows-linux).

## Idioma del juego
El juego está disponible en **español** (por defecto) e **inglés**. El idioma se cambia en **OPCIONES → IDIOMA** y se aplica al reiniciar el juego.

Los textos están en `src/main/resources/i18n/`:
- `messages_es.properties`: español
- `messages_en.properties`: inglés

## Récords globales
La tabla de récords global se descarga siempre, pero para **enviar** un récord hace falta la clave HMAC compartida con el servidor. Por seguridad, esa clave **no está en el código fuente**: se lee de la configuración al arrancar el juego.

| Opción | Ejemplo |
|---|---|
| Variable de entorno | `export DELTABLADE_HS_SECRET=clave` y después `java -jar target/deltablade-<versión>.jar` |
| Propiedad del sistema | `java -Ddeltablade.hs.secret=clave -jar target/deltablade-<versión>.jar` |

Si no se configura, el juego funciona igual y guarda los récords en local; solo se desactiva el envío a la tabla global. En el servidor (`server/scoreboard.php`) la clave se lee de la variable de entorno `DELTABLADE_HS_SECRET`.

## Cómo se juega
- **Mover**: flechas (← →) o A/D
- **Disparar**: Espacio o X
- **Reiniciar**: R (después de perder)
- **Opciones**: ESC

## Mecánicas del juego

### Sistema de oleadas
- **Entrada en escuadrón**: los enemigos entran en grupos siguiendo trayectorias curvas y después se colocan en formación.
- **Bonus de combo de escuadrón**: si destruyes un escuadrón entero antes de que se coloque en formación, ganas puntos extra.
- **Ataques en picado**: una vez en formación, los enemigos pueden lanzarse en picado hacia el jugador.

### Combate
- **Munición limitada**: empiezas con 5 disparos simultáneos. Se libera un hueco cuando una bala impacta o sale de la pantalla.
- **Explosiones**: animaciones de explosión en pixel-art al impactar las balas y al destruir enemigos o al jugador.
- **Mejoras de arma**: recoge los objetos dorados (W) para mejorar el arma:
  - Grado 1: disparo simple
  - Grado 2: disparo doble
  - Grado 3: disparo triple
- **Munición extra**: los objetos cian (+) aumentan la capacidad (máximo 12).
- **Penalización**: al recibir un impacto, el arma baja un grado (mínimo grado 1).

### Enemigos
- **Básico (rojo)**: enemigo normal, 1 impacto.
- **Rápido (verde)**: ágil y veloz, 1 impacto.
- **Resistente (morado)**: blindado, necesita 3 impactos.

### Supervivencia
- **Vidas**: 3 vidas en total.
- **Invulnerabilidad**: unos instantes de protección después de recibir un impacto.

## Pruebas y calidad
```bash
mvn test      # pruebas unitarias con JUnit 5
mvn verify    # pruebas + cobertura con JaCoCo (mínimo 70 % de líneas) + Checkstyle
```

## Pipeline de CI/CD
El workflow **Pipeline CI/CD** (`.github/workflows/pipeline.yml`) llama en orden al resto de workflows y ejecuta cada etapa solo cuando hace falta. Cada etapa espera a la anterior: si una falla, las siguientes no se ejecutan.

| Etapa | Workflow | Qué hace | Artefactos |
|---|---|---|---|
| 1. Compilación y tests | `maven.yml` | `mvn verify` (JUnit, JaCoCo, Checkstyle, PMD y SpotBugs) y compilación con Java 21 y 25 en Linux, Windows y macOS | `informe-jacoco`, `informe-pmd`, `informe-spotbugs` |
| 2. SonarQube | `sonar.yml` | Análisis en el SonarQube local | — |
| 3. OWASP Dependency-Check | `dependency-check.yml` | Vulnerabilidades conocidas en las dependencias (falla con CVSS ≥ 7) | `informe-owasp` |
| 4. Javadoc | `javadoc.yml` | Genera el Javadoc y lo publica en GitHub Pages | `github-pages` |
| 5. JAR e imagen Docker | `jar-docker.yml` | JAR ejecutable (Linux) e imagen Docker, analizada con Trivy | `DeltaBlade-jar-linux`, `DeltaBlade-docker`, `informe-trivy` |
| 6. Instaladores nativos | `package.yml` | Instaladores para macOS, Windows y Linux | `DeltaBlade-mac-aarch64`, `DeltaBlade-win-x64`, `DeltaBlade-linux-x64` |
| 7. GitHub Packages | `publish.yml` | Publica el JAR en el repositorio Maven con `mvn deploy` | Paquete `deltablade:deltablade` |

El resultado y los artefactos se ven en la pestaña **Actions**.

### Qué se ejecuta en cada caso
| Etapa | Push a otra rama o pull request | Push a `main` | Etiqueta `v*` | Cada semana | Pipeline a mano en `main` |
|---|:---:|:---:|:---:|:---:|:---:|
| 1. Compilación y tests | ✅ | ✅ | ✅ | — | ✅ |
| 2. SonarQube | — | ✅ | — | — | ✅ |
| 3. OWASP Dependency-Check | — | Si cambia el `pom.xml` | — | ✅ | ✅ |
| 4. Javadoc | — | ✅ | — | — | ✅ |
| 5. JAR e imagen Docker (con Trivy) | — | ✅ | ✅ | ✅ | ✅ |
| 6. Instaladores nativos | — | — | ✅ y se crea la release | — | ✅ |
| 7. GitHub Packages | — | — | ✅ | — | — |
| CodeQL (workflow aparte) | ✅ | ✅ | — | ✅ | — |

- Si un push o una pull request **solo cambia documentación** (`*.md` o `docs/`), no se ejecuta nada.
- Análisis semanales: OWASP, los lunes a las 6:23 UTC; CodeQL, los miércoles a las 6:41; imagen Docker con Trivy, los viernes a las 6:17.
- Cualquier etapa, salvo la 7, se puede lanzar suelta desde **Actions**, eligiendo su workflow y pulsando **Run workflow**.

### Controles de calidad y seguridad
| Control | Herramienta | Cuándo | Falla si… | Dónde se ve |
|---|---|---|---|---|
| Cobertura | JaCoCo | Cada push y pull request | Las clases de lógica bajan del 70 % de líneas | Artefacto `informe-jacoco` |
| Estilo | Checkstyle | Cada push y pull request | Hay algún incumplimiento | Registro del workflow |
| Código fuente | PMD | Cada push y pull request | Hay avisos de prioridad 1 o 2 | Artefacto `informe-pmd` |
| Bytecode | SpotBugs | Cada push y pull request | Hay avisos sin evaluar | Artefacto `informe-spotbugs` |
| Seguridad del código (SAST) | CodeQL | Cada push y pull request, y cada semana | — | [Security → Code scanning](https://github.com/Andreaavr/DeltaBlade/security/code-scanning) |
| Calidad global | SonarQube | Push a `main` | — | SonarQube local |
| Dependencias | OWASP Dependency-Check | Si cambia el `pom.xml` en `main`, y cada semana | Alguna vulnerabilidad tiene CVSS ≥ 7 | Artefacto `informe-owasp` |
| Imagen Docker | Trivy | Al generar la imagen, y cada semana | — | [Security → Code scanning](https://github.com/Andreaavr/DeltaBlade/security/code-scanning) y artefacto `informe-trivy` |

Los cuatro primeros forman el *quality gate* de Maven: se comprueban con `mvn verify`, también en local. La evaluación de los resultados está en [docs/analisis-estatico.md](docs/analisis-estatico.md).

### Análisis de seguridad con CodeQL
El workflow **CodeQL** (`.github/workflows/codeql.yml`) busca vulnerabilidades en el código Java (SAST). Los resultados se publican en [Security → Code scanning](https://github.com/Andreaavr/DeltaBlade/security/code-scanning).

Encontrar alertas no hace fallar el workflow: solo falla si hay un error de configuración o el código no compila. Más detalles en [docs/analisis-estatico.md](docs/analisis-estatico.md#4-codeql).

### Publicar una versión
Las versiones se publican con el workflow **Release** (`.github/workflows/release.yml`): **Actions → Release → Run workflow**, sobre `main`, eligiendo el tipo de versión.

| Tipo | Ejemplo con `1.0.9-SNAPSHOT` en el `pom.xml` | Cuándo usarlo |
|---|---|---|
| `parche` | `1.0.9` | Correcciones |
| `menor` | `1.1.0` | Funcionalidades nuevas |
| `mayor` | `2.0.0` | Cambios grandes o incompatibles |

A partir de ahí todo es automático:
1. `maven-release-plugin` pone la versión en el `pom.xml`, ejecuta `mvn clean verify` y crea la etiqueta `vX.Y.Z`. Si algo falla, no se sube nada.
2. Deja en `main` la siguiente versión de desarrollo (por ejemplo, `1.0.10-SNAPSHOT`).
3. Lanza el pipeline sobre la etiqueta, que genera los instaladores.
4. Publica la [release](https://github.com/Andreaavr/DeltaBlade/releases) con los instaladores y el changelog, que se genera con las pull requests incluidas desde la versión anterior.
5. Publica el JAR en [GitHub Packages](#github-packages-maven).

La versión del `pom.xml` no se cambia a mano.

### Configuración necesaria en GitHub
| Qué | Dónde | Para qué |
|---|---|---|
| Runner *self-hosted* encendido, con SonarQube en `http://localhost:9000` | **Settings → Actions → Runners** | Etapa 2. Si está apagado, el pipeline se queda esperando |
| Secreto `SONAR_TOKEN` | **Settings → Secrets and variables → Actions** | Etapa 2 |
| Secreto `NVD_API_KEY` ([se pide gratis](https://nvd.nist.gov/developers/request-an-api-key)) | **Settings → Secrets and variables → Actions** | Etapa 3 |
| *Source*: **GitHub Actions** | **Settings → Pages** | Etapa 4 |

### Usar la imagen Docker
Descarga y descomprime el artefacto `DeltaBlade-docker` y cárgala con:
```bash
docker load -i deltablade-docker.tar.gz
```

---

## Estructura del proyecto

```
DeltaBlade/
├── pom.xml                              # Configuración de Maven (FXGL 21.1)
├── checkstyle.xml                       # Convención de estilo del código
├── src/main/java/deltablade/
│   ├── DeltaBladeApp.java               # Aplicación principal de FXGL
│   ├── Launcher.java                    # Punto de entrada del JAR ejecutable
│   ├── I18n.java                        # Traducción de los textos (español/inglés)
│   ├── DeltaBladeFactory.java           # Fábrica de entidades (aparición de objetos)
│   ├── WaveManager.java                 # Aparición de escuadrones y sistema de combos
│   ├── EntityType.java                  # Enumerado de tipos de entidad
│   ├── GameVars.java                    # Variables y constantes del juego
│   ├── EmbeddedTextures.java            # Decodificador de PNG (solo RGBA de 8 bits)
│   ├── components/
│   │   ├── PlayerComponent.java         # Movimiento del jugador, disparo e invulnerabilidad
│   │   ├── EnemyComponent.java          # IA enemiga: entrada, formación y picado
│   │   ├── BulletComponent.java         # Movimiento de los proyectiles
│   │   ├── PickupComponent.java         # Comportamiento de los objetos recogibles
│   │   └── ExplosionComponent.java      # Reproducción de animaciones de sprites
│   └── tools/
│       └── ExplosionEditor.java         # Editor independiente de explosiones
├── src/main/resources/                  # Recursos (texturas, música, textos i18n)
└── src/test/java/deltablade/            # Pruebas unitarias (JUnit 5)
```

---

## 🎆 Editor de explosiones

Herramienta independiente para diseñar explosiones procedurales en pixel-art y exportarlas como hojas de sprites animadas.

Las explosiones ya están integradas en el juego mediante `ExplosionComponent`. Este editor sirve para crear efectos de explosión personalizados.

### Cómo abrir el editor
```bash
mvn javafx:run -Pexplosions
```

### Funciones
- **Vista previa en directo a 60 fps** con renderizado *nearest-neighbor* (estilo pixel-art).
- **Parámetros**: duración, número de fotogramas, tamaño de fotograma (32/48/64/96), número de partículas, tamaño a lo largo de la vida, degradado de color (núcleo/medio/humo), gravedad, velocidad hacia fuera y rozamiento.
- **Capas activables**: fuego, chispas, humo y onda expansiva.
- **Ajustes predefinidos**: impacto (chispas pequeñas), nave (fuego medio y restos), resistente (naranja más grande), jefe (grande y con varias capas), plasma (cian/magenta) y chispas.
- **Reproducción**: reproducir, pausar, reiniciar, avanzar fotograma a fotograma y bucle.
- **Semilla**: explosiones reproducibles mediante el campo de semilla y el botón de aleatorio.

### Exportar
1. **Hoja de sprites**: pulsa "Exportar hoja de sprites..." → guarda un PNG y un JSON con los metadatos.
2. **Fotogramas sueltos**: pulsa "Exportar fotogramas..." → guarda PNG numerados y un JSON.

Los PNG exportados son **RGBA de 8 bits, sin entrelazado** (tipo de color 6), compatibles con `EmbeddedTextures.decodePng()` del juego.

### Integración en el juego
Las explosiones se reproducen con `ExplosionComponent`. Para añadir hojas personalizadas, inclúyelas en `EmbeddedTextures` con claves como `explosion_custom.png` y créalas con:
```java
spawn("explosion", new SpawnData(x, y).put("variant", "custom"));
```

---

## Compilación

```bash
# Solo compilar
mvn compile

# Compilar sin mensajes (no muestra nada si va bien)
mvn -q compile

# Empaquetar como JAR
mvn package

# Compilación limpia e instalación
mvn clean install
```

## Documentación del código (Javadoc)
La documentación de las clases y métodos del proyecto está publicada en GitHub Pages:

**📖 [andreaavr.github.io/DeltaBlade](https://andreaavr.github.io/DeltaBlade/)**

Se actualiza automáticamente con cada push a `main` (salvo si solo cambia documentación): la genera y publica el workflow `javadoc.yml`, que es la etapa 4 del [pipeline](#pipeline-de-cicd). También se puede publicar a mano desde la pestaña **Actions → Javadoc → Run workflow**.

Para generarla en local:
```bash
mvn javadoc:javadoc
```
Resultado: `target/reports/apidocs/index.html`

Toda clase, constructor y método público o protegido debe tener su comentario Javadoc. Checkstyle lo comprueba en `mvn verify`, y el build falla si falta alguno.

## Arquitectura

Construido con el sistema Entidad-Componente de FXGL:

- **GameApplication**: clase principal del juego, que extiende `GameApplication` de FXGL.
- **WaveManager**: controla la aparición de escuadrones, sus trayectorias de entrada y los bonus de combo.
- **EntityFactory**: crea las entidades del juego (jugador, enemigos, balas y objetos).
- **Componentes**: comportamiento modular asociado a las entidades.
  - `PlayerComponent`: movimiento, disparo e invulnerabilidad.
  - `EnemyComponent`: máquina de estados (ENTERING → FORMATION → DIVING).
  - `BulletComponent`: física de los proyectiles.
  - `PickupComponent`: animación y efectos de los objetos recogibles.

### Estados de los enemigos
1. **ENTERING**: vuela por una trayectoria curva hasta su hueco en la formación.
2. **FORMATION**: se mantiene en su posición y puede lanzarse en picado al azar.
3. **DIVING**: ataca hacia la posición del jugador.

### Funcionalidades añadidas
Sobre esta arquitectura se han incorporado:
- Tienda entre oleadas
- Escudos
- Jefes finales
- Mecánica de recogida de bonus (*scoop*)
- Efectos de sonido y música
- Minijuegos
- Selector de idioma (español/inglés)

---

## Tecnologías

- **[FXGL](https://github.com/AlmasB/FXGL)**: librería de juegos para JavaFX, de Almas Baimagambetov
- **JavaFX 21**: gráficos e interfaz
- **Java 21**: lenguaje

---

## Créditos

### Recursos de pixel-art
Los sprites de pixel-art del juego proceden del **Space Shooter Pack** de **RGS_Dev (Raphael Gonçalves)**.

- **Paquete**: [Space Shooter Pack - Pixel Art 2D by RGS_Dev](https://rgsdev.itch.io/space-shooter-pack-pixel-art-2d-by-rgsdev)
- **Licencia**: uso libre en juegos. No se permite revenderlos ni redistribuirlos como paquete de recursos.

---

*DeltaBlade es un juego original desarrollado con FXGL y recursos de pixel-art de RGS_Dev.*

---
---

# 🇬🇧 English

**Original arcade shooter game** inspired by classic space shooters like Galaga. Built with Java 21 and the [FXGL](https://github.com/AlmasB/FXGL) game engine.

---

## Table of Contents
- [Minimum Java Version](#-minimum-java-version)
- [Requirements](#requirements)
- [How to Run](#how-to-run)
- [Executable JAR](#executable-jar)
- [Installers (Mac, Windows, Linux)](#installers-mac-windows-linux)
- [GitHub Packages (Maven)](#github-packages-maven-1)
- [Game Language](#game-language)
- [Global High Scores](#global-high-scores)
- [How to Play](#how-to-play)
- [Game Features](#game-features)
- [Tests and Quality](#tests-and-quality)
- [CI/CD Pipeline](#cicd-pipeline)
- [Project Structure](#project-structure)
- [Explosion Editor](#-explosion-editor)
- [Building](#building)
- [Code Documentation (Javadoc)](#code-documentation-javadoc)
- [Architecture](#architecture)
- [Technologies](#technologies)
- [Credits](#credits)

---

## ☕ Minimum Java Version

**DeltaBlade requires Java 21 or higher** to compile and run.

### Reason
The code uses the `getFirst()` and `getLast()` methods of `java.util.List`, which were added in **Java 21** with Sequenced Collections ([JEP 431](https://openjdk.org/jeps/431)):

| File | Usage |
|---|---|
| `HighScoreStore.java` | `table.getLast()` |
| `DeltaBladeApp.java` | `table.getFirst()` |
| `MusicCatalog.java` | `tracks.getFirst()` (twice) |

### How it was verified
By compiling the project with earlier Java versions:

| Command | Result |
|---|---|
| `mvn clean compile -Dmaven.compiler.release=17` | ❌ 4 errors: `cannot find symbol: method getFirst()/getLast()` |
| `mvn clean compile -Dmaven.compiler.release=20` | ❌ the same 4 errors |
| `mvn clean compile -Dmaven.compiler.release=21` | ✅ BUILD SUCCESS |

### Automatic check
The `pom.xml` includes `maven-enforcer-plugin`, which checks in the `validate` phase that **Java 21+** and **Maven 3.6.3+** are used. With an earlier version, the build stops with this message:

```
DeltaBlade necesita Java 21 o superior (usa List.getFirst()/getLast(), añadidos en Java 21).
```

To check it:
```bash
mvn validate
```

---

## Requirements
- **JDK 21** or higher
- **Maven 3.6.3** or higher

## How to Run
```bash
mvn javafx:run
```

The game automatically disables Metal rendering on macOS for compatibility. If you still experience rendering issues, you can try:
```bash
mvn javafx:run -Djavafx.options="-Dprism.order=sw"
```

Or alternatively:
```bash
mvn compile exec:java
```

## Executable JAR
`mvn package` builds a JAR that includes all dependencies (with `maven-shade-plugin`), so it can be run without an IDE from any folder:
```bash
mvn package
java -jar target/deltablade-<version>.jar
```
The JAR includes the JavaFX native libraries of the operating system it is built on, so it runs on that same system.

## Installers (Mac, Windows, Linux)
The version comes from `pom.xml`. Packages are named `DeltaBlade-<version>-<os>-<arch>`.

Local build for the current OS (needs JDK 21 with `jpackage`):
```bash
mvn -Pdist verify
```
Output: `target/dist/`

- macOS: `.dmg` (unsigned: after download use `Installieren.command` in the DMG, or `xattr -cr` on the DMG/app if Gatekeeper says it is "damaged")
- Windows: `.exe` (needs [WiX 3](https://wixtoolset.org/))
- Linux: `.deb` (needs `fakeroot`), Arch tarball and `.AppImage`

All three platforms are built by GitHub Actions when a [version is published](#publishing-a-version) (stage 6 of the [pipeline](#cicd-pipeline)) or by running the **Package** workflow manually.

## GitHub Packages (Maven)
Every version is also published as a Maven artifact on [GitHub Packages](https://github.com/Andreaavr/DeltaBlade/packages), so it can be used as a dependency in another project. `mvn deploy` does this in the last stage of the [pipeline](#cicd-pipeline) when a [version is published](#publishing-a-version).

GitHub requires authentication to download packages, even public ones. To use DeltaBlade from another project:

1. Create a token in [GitHub → Settings → Developer settings → Personal access tokens (classic)](https://github.com/settings/tokens) with the `read:packages` scope.
2. Add the token to your `~/.m2/settings.xml` (never to a file in the repository):
   ```xml
   <settings>
     <servers>
       <server>
         <id>github</id>
         <username>YOUR_USERNAME</username>
         <password>YOUR_TOKEN</password>
       </server>
     </servers>
   </settings>
   ```
3. Add the repository and the dependency to the other project's `pom.xml`, with the version you want:
   ```xml
   <repositories>
     <repository>
       <id>github</id>
       <url>https://maven.pkg.github.com/andreaavr/DeltaBlade</url>
     </repository>
   </repositories>

   <dependencies>
     <dependency>
       <groupId>deltablade</groupId>
       <artifactId>deltablade</artifactId>
       <version>VERSION</version>
     </dependency>
   </dependencies>
   ```

The published JAR is built on Linux. To play on Windows or macOS, use the [installers](#installers-mac-windows-linux).

## Game Language
The game is available in **Spanish** (default) and **English**. The language is changed in **OPTIONS → LANGUAGE** and applies after restarting the game.

The texts are in `src/main/resources/i18n/`:
- `messages_es.properties`: Spanish
- `messages_en.properties`: English

## Global High Scores
The global high score table is always downloaded, but **submitting** a score needs the HMAC key shared with the server. For security, that key is **not in the source code**: it is read from the configuration when the game starts.

| Option | Example |
|---|---|
| Environment variable | `export DELTABLADE_HS_SECRET=key` and then `java -jar target/deltablade-<version>.jar` |
| System property | `java -Ddeltablade.hs.secret=key -jar target/deltablade-<version>.jar` |

If it is not configured, the game works normally and keeps scores locally; only submitting to the global table is disabled. On the server (`server/scoreboard.php`) the key is read from the `DELTABLADE_HS_SECRET` environment variable.

## How to Play
- **Move**: Arrow keys (← →) or A/D
- **Fire**: Space or X
- **Restart**: R (after Game Over)
- **Options**: ESC

## Game Features

### Wave System
- **Squad Entry**: enemies fly in as squads along curved paths and then settle into formation.
- **Squad Combo Bonus**: destroy an entire incoming squad before it settles into formation to earn bonus points.
- **Diving Attacks**: once in formation, enemies may dive toward the player.

### Combat
- **Limited Ammo**: you start with 5 simultaneous bullets. A slot frees up when a bullet hits or leaves the screen.
- **Explosions**: pixel-art explosion animations play on bullet hits and when enemies or the player are destroyed.
- **Weapon Upgrades**: collect golden pickups (W) to upgrade your weapon:
  - Grade 1: single shot
  - Grade 2: double shot
  - Grade 3: triple shot
- **Extra Ammo**: cyan pickups (+) increase capacity (maximum 12).
- **Death Penalty**: getting hit drops the weapon by one grade (minimum grade 1).

### Enemies
- **Basic (red)**: standard enemy, 1 hit.
- **Fast (green)**: quick and agile, 1 hit.
- **Tough (purple)**: armored, takes 3 hits.

### Survival
- **Lives**: 3 lives in total.
- **Invulnerability**: a brief moment of protection after getting hit.

## Tests and Quality
```bash
mvn test      # unit tests with JUnit 5
mvn verify    # tests + JaCoCo coverage (minimum 70 % of lines) + Checkstyle
```

## CI/CD Pipeline
The **Pipeline CI/CD** workflow (`.github/workflows/pipeline.yml`) calls the other workflows in order and runs each stage only when it is needed. Each stage waits for the previous one: if one fails, the following ones do not run.

| Stage | Workflow | What it does | Artifacts |
|---|---|---|---|
| 1. Build and tests | `maven.yml` | `mvn verify` (JUnit, JaCoCo, Checkstyle, PMD and SpotBugs) and builds with Java 21 and 25 on Linux, Windows and macOS | `informe-jacoco`, `informe-pmd`, `informe-spotbugs` |
| 2. SonarQube | `sonar.yml` | Analysis on the local SonarQube server | — |
| 3. OWASP Dependency-Check | `dependency-check.yml` | Known vulnerabilities in dependencies (fails with CVSS ≥ 7) | `informe-owasp` |
| 4. Javadoc | `javadoc.yml` | Generates the Javadoc and publishes it to GitHub Pages | `github-pages` |
| 5. JAR and Docker image | `jar-docker.yml` | Executable JAR (Linux) and Docker image, scanned with Trivy | `DeltaBlade-jar-linux`, `DeltaBlade-docker`, `informe-trivy` |
| 6. Native installers | `package.yml` | Installers for macOS, Windows and Linux | `DeltaBlade-mac-aarch64`, `DeltaBlade-win-x64`, `DeltaBlade-linux-x64` |
| 7. GitHub Packages | `publish.yml` | Publishes the JAR to the Maven repository with `mvn deploy` | `deltablade:deltablade` package |

Results and artifacts are in the **Actions** tab.

### What runs in each case
| Stage | Push to another branch or pull request | Push to `main` | `v*` tag | Weekly | Pipeline run manually on `main` |
|---|:---:|:---:|:---:|:---:|:---:|
| 1. Build and tests | ✅ | ✅ | ✅ | — | ✅ |
| 2. SonarQube | — | ✅ | — | — | ✅ |
| 3. OWASP Dependency-Check | — | If `pom.xml` changes | — | ✅ | ✅ |
| 4. Javadoc | — | ✅ | — | — | ✅ |
| 5. JAR and Docker image (with Trivy) | — | ✅ | ✅ | ✅ | ✅ |
| 6. Native installers | — | — | ✅ and the release is created | — | ✅ |
| 7. GitHub Packages | — | — | ✅ | — | — |
| CodeQL (separate workflow) | ✅ | ✅ | — | ✅ | — |

- If a push or pull request **only changes documentation** (`*.md` or `docs/`), nothing runs.
- Weekly analyses: OWASP on Mondays at 6:23 UTC, CodeQL on Wednesdays at 6:41, and the Docker image with Trivy on Fridays at 6:17.
- Any stage except stage 7 can be run on its own from **Actions**, by choosing its workflow and clicking **Run workflow**.

### Quality and Security Controls
| Control | Tool | When | Fails if… | Where to see it |
|---|---|---|---|---|
| Coverage | JaCoCo | Every push and pull request | Logic classes drop below 70 % of lines | `informe-jacoco` artifact |
| Style | Checkstyle | Every push and pull request | There is any violation | Workflow log |
| Source code | PMD | Every push and pull request | There are priority 1 or 2 warnings | `informe-pmd` artifact |
| Bytecode | SpotBugs | Every push and pull request | There are unreviewed warnings | `informe-spotbugs` artifact |
| Code security (SAST) | CodeQL | Every push and pull request, and weekly | — | [Security → Code scanning](https://github.com/Andreaavr/DeltaBlade/security/code-scanning) |
| Overall quality | SonarQube | Push to `main` | — | Local SonarQube server |
| Dependencies | OWASP Dependency-Check | If `pom.xml` changes on `main`, and weekly | Any vulnerability has CVSS ≥ 7 | `informe-owasp` artifact |
| Docker image | Trivy | When the image is built, and weekly | — | [Security → Code scanning](https://github.com/Andreaavr/DeltaBlade/security/code-scanning) and `informe-trivy` artifact |

The first four are the Maven quality gate: `mvn verify` checks them, also locally. The results are reviewed in [docs/analisis-estatico.md](docs/analisis-estatico.md) (in Spanish).

### Security Analysis with CodeQL
The **CodeQL** workflow (`.github/workflows/codeql.yml`) looks for vulnerabilities in the Java code (SAST). Results are published in [Security → Code scanning](https://github.com/Andreaavr/DeltaBlade/security/code-scanning).

Finding alerts does not make the workflow fail: it only fails on a configuration error or if the code does not compile. More details (in Spanish) in [docs/analisis-estatico.md](docs/analisis-estatico.md#4-codeql).

### Publishing a Version
Versions are published with the **Release** workflow (`.github/workflows/release.yml`): **Actions → Release → Run workflow**, on `main`, choosing the version type.

| Type | Example with `1.0.9-SNAPSHOT` in `pom.xml` | When to use it |
|---|---|---|
| `parche` (patch) | `1.0.9` | Fixes |
| `menor` (minor) | `1.1.0` | New features |
| `mayor` (major) | `2.0.0` | Large or breaking changes |

Everything else is automatic:
1. `maven-release-plugin` sets the version in `pom.xml`, runs `mvn clean verify` and creates the `vX.Y.Z` tag. If anything fails, nothing is pushed.
2. It leaves the next development version on `main` (for example, `1.0.10-SNAPSHOT`).
3. It runs the pipeline on the tag, which builds the installers.
4. It publishes the [release](https://github.com/Andreaavr/DeltaBlade/releases) with the installers and the changelog, generated from the pull requests merged since the previous version.
5. It publishes the JAR to [GitHub Packages](#github-packages-maven-1).

The version in `pom.xml` is not changed by hand.

### Required GitHub configuration
| What | Where | Used by |
|---|---|---|
| Self-hosted runner online, with SonarQube at `http://localhost:9000` | **Settings → Actions → Runners** | Stage 2. If it is offline, the pipeline keeps waiting |
| `SONAR_TOKEN` secret | **Settings → Secrets and variables → Actions** | Stage 2 |
| `NVD_API_KEY` secret ([free request](https://nvd.nist.gov/developers/request-an-api-key)) | **Settings → Secrets and variables → Actions** | Stage 3 |
| *Source*: **GitHub Actions** | **Settings → Pages** | Stage 4 |

### Using the Docker image
Download and unzip the `DeltaBlade-docker` artifact and load it with:
```bash
docker load -i deltablade-docker.tar.gz
```

---

## Project Structure

```
DeltaBlade/
├── pom.xml                              # Maven build configuration (FXGL 21.1)
├── checkstyle.xml                       # Code style convention
├── src/main/java/deltablade/
│   ├── DeltaBladeApp.java               # Main FXGL application
│   ├── Launcher.java                    # Entry point of the executable JAR
│   ├── I18n.java                        # Text translation (Spanish/English)
│   ├── DeltaBladeFactory.java           # Entity factory (spawning)
│   ├── WaveManager.java                 # Squad spawning and combo system
│   ├── EntityType.java                  # Entity type enum
│   ├── GameVars.java                    # Game variables and constants
│   ├── EmbeddedTextures.java            # PNG decoder (8-bit RGBA only)
│   ├── components/
│   │   ├── PlayerComponent.java         # Player movement, firing and invulnerability
│   │   ├── EnemyComponent.java          # Enemy AI: entry, formation and diving
│   │   ├── BulletComponent.java         # Projectile movement
│   │   ├── PickupComponent.java         # Collectible behavior
│   │   └── ExplosionComponent.java      # Animated sprite strip playback
│   └── tools/
│       └── ExplosionEditor.java         # Standalone explosion editor
├── src/main/resources/                  # Resources (textures, music, i18n texts)
└── src/test/java/deltablade/            # Unit tests (JUnit 5)
```

---

## 🎆 Explosion Editor

A standalone tool for authoring procedural pixel-art explosions and exporting them as animated sprite sheets.

Explosions are already integrated in the game through `ExplosionComponent`. This editor is used to create custom explosion effects.

### How to open the editor
```bash
mvn javafx:run -Pexplosions
```

### Features
- **Live 60 fps preview** with nearest-neighbor rendering (pixel-art style).
- **Parameters**: duration, frame count, frame size (32/48/64/96), particle count, size over lifetime, color gradient (core/mid/smoke), gravity, outward velocity and drag.
- **Layer toggles**: fire, sparks, smoke and shockwave.
- **Presets**: hit (tiny sparks), ship (medium fire and debris), tough (fatter orange), boss (big and multi-layer), plasma (cyan/magenta) and sparks.
- **Playback**: play, pause, restart, frame scrubbing and loop.
- **Seed**: reproducible explosions through the seed field and the randomize button.

### Exporting
1. **Sprite sheet**: click "Exportar hoja de sprites..." → saves a PNG and a JSON with the metadata.
2. **Individual frames**: click "Exportar fotogramas..." → saves numbered PNGs and a JSON.

Exported PNGs are **8-bit RGBA, non-interlaced** (color type 6), compatible with the game's `EmbeddedTextures.decodePng()`.

### In-Game Integration
Explosions are played through `ExplosionComponent`. To add custom sheets, embed them in `EmbeddedTextures` with keys like `explosion_custom.png` and spawn them with:
```java
spawn("explosion", new SpawnData(x, y).put("variant", "custom"));
```

---

## Building

```bash
# Compile only
mvn compile

# Quiet compile (no output on success)
mvn -q compile

# Package as JAR
mvn package

# Clean build and install
mvn clean install
```

## Code Documentation (Javadoc)
The documentation of the project's classes and methods is published on GitHub Pages:

**📖 [andreaavr.github.io/DeltaBlade](https://andreaavr.github.io/DeltaBlade/)**

It is updated automatically on every push to `main` (unless only documentation changes): the `javadoc.yml` workflow, stage 4 of the [pipeline](#cicd-pipeline), generates and publishes it. It can also be published manually from **Actions → Javadoc → Run workflow**.

To generate it locally:
```bash
mvn javadoc:javadoc
```
Output: `target/reports/apidocs/index.html`

Every public or protected class, constructor and method must have a Javadoc comment. Checkstyle enforces this in `mvn verify`, and the build fails if any is missing.

## Architecture

Built with FXGL's Entity-Component system:

- **GameApplication**: main game class, extending FXGL's `GameApplication`.
- **WaveManager**: controls squad spawning, entry paths and combo bonuses.
- **EntityFactory**: creates game entities (player, enemies, bullets and pickups).
- **Components**: modular behavior attached to entities.
  - `PlayerComponent`: movement, firing and invulnerability.
  - `EnemyComponent`: state machine (ENTERING → FORMATION → DIVING).
  - `BulletComponent`: projectile physics.
  - `PickupComponent`: collectible animation and effects.

### Enemy States
1. **ENTERING**: flies along a curved path toward its slot in the formation.
2. **FORMATION**: holds its position and may dive at random.
3. **DIVING**: attacks toward the player's position.

### Added Features
On top of this architecture, the following have been added:
- Shop between waves
- Shields
- Boss enemies
- Bonus collection mechanic (*scoop*)
- Sound effects and music
- Minigames
- Language selector (Spanish/English)

---

## Technologies

- **[FXGL](https://github.com/AlmasB/FXGL)**: JavaFX game library by Almas Baimagambetov
- **JavaFX 21**: graphics and UI
- **Java 21**: language

---

## Credits

### Pixel Art Assets
The pixel art sprites used in this game are from the **Space Shooter Pack** by **RGS_Dev (Raphael Gonçalves)**.

- **Asset Pack**: [Space Shooter Pack - Pixel Art 2D by RGS_Dev](https://rgsdev.itch.io/space-shooter-pack-pixel-art-2d-by-rgsdev)
- **License**: free to use in games. Do not resell or redistribute as an asset pack.

---

*DeltaBlade is an original game built with FXGL and pixel art assets by RGS_Dev.*