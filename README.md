# EVolve - Pokémon Damage Calculator

Aplicación Android *offline-first* orientada al entorno competitivo de **Pokémon**, que permite gestionar una caja de ejemplares personalizada, configurar estadísticas al detalle, planificar equipos con análisis de debilidades y simular cálculos de daño 1v1 sin depender de conexión a internet tras su configuración inicial.

## Funcionalidades principales

* **Mi Caja (`ui.caja`):** Listado visual de Pokémon guardados con búsqueda, filtros, duplicado rápido, alta de nuevos ejemplares y reordenación táctil mediante gestos de arrastrar y soltar (*drag & drop*).
* **Editor de Pokémon (`ui.edit`):** Configuración detallada de nivel, naturaleza, habilidad, objeto competitivo, movimientos, IVs y EVs (respetando el límite de 252 por estadística y 510 en total), con cálculo reactivo en tiempo real de las estadísticas finales.
* **Equipos de Combate (`ui.equipos`):** Creación y gestión de alineaciones de hasta seis Pokémon (con nomenclatura por defecto `"Equipo de Combate <N>"`) junto con análisis automático de debilidades defensivas y cobertura del equipo.
* **Calculadora de Daño 1v1 (`ui.calculadora`):** Simulación interactiva de enfrentamientos teniendo en cuenta estadísticas finales, tipos, efectividad, STAB, clima, objetos, habilidades y modificadores de combate.
* **Soporte PokePaste (`ui.tools`):** Importación y exportación de equipos y ejemplares en formato de texto plano estándar compatible con simuladores competitivos como *Pokémon Showdown*.

## Capturas de pantalla

| Mi Caja | Editor de Pokémon (EVs / IVs) |
| :---: | :---: |
| ![Mi Caja](imgs/01-caja.jpg)| ![Editor de Pokémon](imgs/02-editar.jpg) |

| Equipos de Combate | Calculadora de Daño |
| :---: | :---: |
| ![Equipos](imgs/03-equipo.jpg)| ![Calculadora](imgs/04-calc.jpg) |

## Tecnologías y dependencias

El proyecto está desarrollado en **Kotlin** sobre **Android Jetpack** y gestionado con **Gradle (Kotlin DSL)** y **KSP** (*Kotlin Symbol Processing*).

| Tecnología / Biblioteca | Versión | Propósito en el proyecto |
| :--- | :---: | :--- |
| **Jetpack Compose BOM & Material 3** | `libs.versions.toml` | Interfaz gráfica declarativa (`ui`, `ui-graphics`, `material3`, `activity-compose`) y tema visual corporativo (`#FF6B2B`). |
| **AndroidX Room (`runtime`, `ktx`)** | `2.8.5` | Persistencia relacional SQLite *offline-first* (16 tablas, migraciones `1->2`, `2->3`, `3->4`) compilada con KSP. |
| **AndroidX Lifecycle (`viewmodel-compose`)** | `2.10.0` | Gestión del ciclo de vida y exposición reactiva de estado mediante `ViewModel` y `StateFlow`. |
| **Coil (`coil-compose`)** | `3.3.0` | Carga asíncrona y caché en memoria/disco de sprites de Pokémon. |
| **Navigation Compose** | `2.9.8` | Dependencia base declarada en el módulo para soporte de navegación en Compose. |
| **JUnit 4** | `libs.versions.toml` | Pruebas unitarias en JVM (`DamageCalculatorTest`, `PokePasteTest`). |
| **AndroidX Test / Espresso** | `libs.versions.toml` | Pruebas instrumentadas en dispositivo/emulador (`UserPokemonRepositoryTest`). |

## Resumen de la arquitectura

La aplicación implementa el patrón **MVVM** (*Model-View-ViewModel*) combinado con **Flujo de Datos Unidireccional (UDF)** y una estrategia **offline-first**:

* **Capa de vista (`ui`):** Pantallas declarativas en Jetpack Compose que observan estados inmutables (`StateFlow`) y notifican acciones al `ViewModel`.
* **Capa de estado (`ViewModel`):** Transforma los flujos reactivos de Room en objetos `UiState` y ejecuta operaciones asíncronas en `viewModelScope`.
* **Lógica pura (`ui.tools`):** Componentes deterministas en Kotlin puro sin dependencias de Android ni Compose (`DamageCalculator`, `PokePasteParser`, `PokePasteExporter`), lo que permite testearlos directamente en la JVM.
* **Capa de datos (`data`):** Encapsula el acceso a PokeAPI (`PokemonRepository`), la sincronización por lotes (`CatalogRoomRepository`), la gestión de usuario (`UserDataRepository`) y la base de datos local SQLite (`AppDatabase` con `CatalogDao` y `UserDataDao`).

```text
com.pamn.evolve
├── MainActivity.kt
├── data
│   ├── local/              # AppDatabase (v4, 16 tablas), DAOs, entidades y converters
│   ├── model/              # GameModels.kt (tipos, estadísticas, categorías)
│   ├── repository/         # CatalogRoomRepository, UserDataRepository
│   ├── PokemonCatalogEntries.kt
│   ├── PokemonRepository.kt
│   └── PokemonSpecies.kt
└── ui
    ├── caja/               # MiCajaScreen, CajaViewModel, AnadirPokemonBottomSheet
    ├── edit/               # EditarPokemonScreen, EditarPokemonViewModel
    ├── equipos/            # EquiposScreen, EquiposViewModel
    ├── calculadora/        # CalculadoraScreen, CalculadoraViewModel
    ├── tools/              # DamageCalculator, PokePasteParser, PokePasteExporter
    ├── navigation/         # AppNavigation, EvolveBottomBar
    ├── components/         # Componentes reutilizables de UI
    └── theme/              # Color, Theme, Typex
```


## Modelo

```mermaid
classDiagram
    class Pokemon["Pokémon"] {
        - **int** id
        - **str** nickname
        - **int** level
    }

    class Species {
        - **int** id
        - **str** name
    }

    class Type {
        <<enum>>
        Bug
        Dark
        Dragon
        Electric
        Fairy
        Fighting
        Fire
        Flying
        Ghost
        Grass
        Ground
        Ice
        Normal
        Poison
        Psychic
        Rock
        Steel
        Water
        Shadow
        Stellar
        Unknown
    }

    class Move {
        - **int** id
        - **str** name
        - **int** PP
        - **int** basePower
        - **int** accuracy
        - **int** priority
        - **str** effect
        - **str**[] flags
    }

    class Ability {
        - **int** id
        - **str** name
        - **str** effect
    }

    class Nature {
        - **int** id
        - **str** name
    }

    class Category {
        <<enum>>
        Physical
        Special
        Status
    }

    class Stats {
        - **int** hp
        - **int** atk
        - **int** def
        - **int** spa
        - **int** spd
        - **int** spe
    }
    class StatKey {
        <<enum>>
        hp
        atk
        def
        spa
        spd
        spe
    }

    class Item {
        - **int** id
        - **str** name
        - **str** category
        - **str** effect
        - **str**[] attributes
    }

    class Team {
        - **int** id
        - **str** name
    }
    
    class Gender {
        <<enum>>
        Male
        Female
        No Gender
    }

    class PokeBox["Pokémon Box"] { }

    Species --> "1..2" Type : types
    Species --> "*" Move : learnset
    Species --> "1" Stats
    Species --> "1..3" Ability: abilities
    Species --> "1..2" Gender
    
    Pokemon --> "1" Species
    Pokemon --> "1..4" Move : moves
    Pokemon --> "1" Ability
    Pokemon --> "1" Stats : IVs
    Pokemon --> "1" Stats : EVs
    Pokemon --> "0..1" Item
    Pokemon --> "1" Nature
    Pokemon --> "1" Gender

    Move --> "1" Type
    Move --> "1" Category

    Nature --> StatKey : increased stat
    Nature --> StatKey : decreased stat

    Team o-- "1..6" Pokemon
    
    PokeBox o-- "*" Pokemon
```

## Requisitos, configuración y ejecución

### Requisitos previos

* **Android Studio:** Versión *Rabbit* (o superior compatible con AGP del proyecto).
* **JDK:** Java 11 o superior.
* **SDK de Android:**
  * `minSdk = 28` (Android 9 Pie o superior)
  * `targetSdk = 37` (Android 17)
* **Conexión a internet:** Necesaria únicamente en el primer arranque para descargar y cachear el catálogo inicial desde PokeAPI.

### Compilación y ejecución desde Android Studio

1. Conecta un dispositivo físico Android (API 28+) con depuración USB activada o inicia un emulador.
2. Selecciona el dispositivo en la barra superior y pulsa **Run** (`Shift + F10`).


## Autores

* **Daniel Hernández Sánchez**
* **Jesús Toro del Dedo**