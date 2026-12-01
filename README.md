# EVolve - Pokémon Damage Calculator

## Model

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
    }

    class Move {
        - **int** id
        - **str** name
        - **int** basePower
        - **int** accuracy
        - **str**[] flags
    }

    class Ability {
        - **int** id
        - **str** name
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

    class Item {
        - **int** id
        - **str** name
        - **str**[] flags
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

    Nature --> Stats : stat changes

    Team o-- "1..6" Pokemon
    
    PokeBox o-- "*" Pokemon
```

### Restrictions
- The moves a Pokémon can learn must be part of its `learnset`. 