package com.pamn.evolve.ui.tools

object PokemonEsTranslator {

    private fun cleanName(raw: String): String {
        return raw.trim().lowercase().replace('_', '-').replace(Regex("\\s+"), "-")
    }

    fun formatTitle(str: String): String {
        if (str.isBlank()) return str
        return str.split(Regex("[\\s-]+")).joinToString(" ") { word ->
            word.lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        }
    }

    private val natureTranslations = mapOf(
        "hardy" to "Rara",
        "lonely" to "Huraña",
        "brave" to "Audaz",
        "adamant" to "Firme",
        "naughty" to "Pícara",
        "bold" to "Osada",
        "docile" to "Dócil",
        "relaxed" to "Plácida",
        "impish" to "Agitada",
        "lax" to "Floja",
        "timid" to "Miedosa",
        "hasty" to "Activa",
        "serious" to "Seria",
        "jolly" to "Alegre",
        "naive" to "Ingenua",
        "modest" to "Modesta",
        "mild" to "Afable",
        "quiet" to "Mansa",
        "bashful" to "Tímida",
        "rash" to "Alocada",
        "calm" to "Serena",
        "gentle" to "Amable",
        "sassy" to "Grosera",
        "careful" to "Cauta",
        "quirky" to "Rara",
        // Spanish inputs fallback
        "firme" to "Firme",
        "modesta" to "Modesta",
        "alegre" to "Alegre",
        "miedosa" to "Miedosa",
        "osada" to "Osada",
        "serena" to "Serena",
        "cauta" to "Cauta",
        "agitada" to "Agitada",
        "plácida" to "Plácida",
        "placida" to "Plácida",
        "audaz" to "Audaz",
        "mansa" to "Mansa",
        "activa" to "Activa",
        "huraña" to "Huraña",
        "hurana" to "Huraña",
        "pícara" to "Pícara",
        "picara" to "Pícara",
        "floja" to "Floja",
        "ingenua" to "Ingenua",
        "afable" to "Afable",
        "tímida" to "Tímida",
        "timida" to "Tímida",
        "alocada" to "Alocada",
        "amable" to "Amable",
        "grosera" to "Grosera",
        "dócil" to "Dócil",
        "docil" to "Dócil",
        "rara" to "Rara"
    )

    private val itemTranslations = mapOf(
        "choice-band" to "Cinta Elegida",
        "choice band" to "Cinta Elegida",
        "cinta elegida" to "Cinta Elegida",
        "choice-specs" to "Gafas Elegidas",
        "choice specs" to "Gafas Elegidas",
        "gafas elegidas" to "Gafas Elegidas",
        "choice-scarf" to "Pañuelo Elegido",
        "choice scarf" to "Pañuelo Elegido",
        "pañuelo elegido" to "Pañuelo Elegido",
        "panuelo elegido" to "Pañuelo Elegido",
        "life-orb" to "Vidasfera",
        "life orb" to "Vidasfera",
        "vidasfera" to "Vidasfera",
        "leftovers" to "Restos",
        "restos" to "Restos",
        "assault-vest" to "Chaleco Asalto",
        "assault vest" to "Chaleco Asalto",
        "chaleco asalto" to "Chaleco Asalto",
        "expert-belt" to "Cinta Experto",
        "expert belt" to "Cinta Experto",
        "cinta experto" to "Cinta Experto",
        "focus-sash" to "Banda Focus",
        "focus sash" to "Banda Focus",
        "banda focus" to "Banda Focus"
    )

    private val abilityTranslations = mapOf(
        "overgrow" to "Espesura",
        "blaze" to "Mar Llamas",
        "torrent" to "Torrente",
        "shield-dust" to "Polvo Escudo",
        "shed-skin" to "Mudar",
        "compound-eyes" to "Ojo Compuesto",
        "swarm" to "Enjambre",
        "keen-eye" to "Vista Lince",
        "run-away" to "Fuga",
        "intimidate" to "Intimidación",
        "static" to "Electricidad Estática",
        "sand-veil" to "Velo Arena",
        "synchronize" to "Sincronía",
        "levitate" to "Levitación",
        "pressure" to "Presión",
        "thick-fat" to "Sebo",
        "chlorophyll" to "Clorofila",
        "huge-power" to "Potencia",
        "pure-power" to "Energía Pura",
        "guts" to "Agallas",
        "multiscale" to "Compensación",
        "technician" to "Experto",
        "adaptability" to "Adaptable",
        "shadow-shield" to "Guardia Espectro",
        "flash-fire" to "Absorbe Fuego",
        "water-absorb" to "Absorbe Agua",
        "storm-drain" to "Colector",
        "dry-skin" to "Piel Seca",
        "volt-absorb" to "Absorbe Electricidad",
        "lightning-rod" to "Pararrayos",
        "motor-drive" to "Electromotor"
    )

    private val moveTranslations = mapOf(
        "thunderbolt" to "Rayo",
        "flamethrower" to "Lanzallamas",
        "ice-beam" to "Rayo Hielo",
        "earthquake" to "Terremoto",
        "surf" to "Surf",
        "close-combat" to "Abocajarro",
        "dragon-claw" to "Garra Dragón",
        "stone-edge" to "Roca Afilada",
        "swords-dance" to "Danza Espada",
        "shadow-ball" to "Bola Sombra",
        "psychic" to "Psíquico",
        "scald" to "Escaldar",
        "u-turn" to "Ida y Vuelta",
        "volt-switch" to "Voltiocambio",
        "roost" to "Respiro",
        "recover" to "Recuperación",
        "protect" to "Protección",
        "substitute" to "Sustituto",
        "toxic" to "Tóxico",
        "stealth-rock" to "Trampa Rocas",
        "knock-off" to "Desarme",
        "facade" to "Imagen",
        "hex" to "Infortunio",
        "venoshock" to "Carga Tóxica",
        "acrobatics" to "Acróbata",
        "body-press" to "Plancha Corporal",
        "psyshock" to "Psicocarga",
        "psystrike" to "Onda Mental",
        "secret-sword" to "Espada Santa"
    )

    fun traducirNaturaleza(naturaleza: String?): String {
        if (naturaleza.isNullOrBlank()) return ""
        val key = cleanName(naturaleza)
        return natureTranslations[key] ?: formatTitle(naturaleza)
    }

    fun traducirObjeto(objeto: String?): String {
        if (objeto.isNullOrBlank() || objeto.equals("Sin objeto", ignoreCase = true) || objeto.equals("None", ignoreCase = true)) {
            return "Sin objeto"
        }
        val key = cleanName(objeto)
        return itemTranslations[key] ?: formatTitle(objeto)
    }

    fun traducirHabilidad(habilidad: String?): String {
        if (habilidad.isNullOrBlank() || habilidad.equals("Desconocida", ignoreCase = true)) {
            return "Desconocida"
        }
        val key = cleanName(habilidad)
        return abilityTranslations[key] ?: formatTitle(habilidad)
    }

    fun traducirMovimiento(movimiento: String?): String {
        if (movimiento.isNullOrBlank()) return ""
        val key = cleanName(movimiento)
        return moveTranslations[key] ?: formatTitle(movimiento)
    }
}
