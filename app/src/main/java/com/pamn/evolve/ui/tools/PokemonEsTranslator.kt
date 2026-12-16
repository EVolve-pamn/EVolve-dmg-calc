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
        return formatTitle(habilidad)
    }

    fun traducirMovimiento(movimiento: String?): String {
        if (movimiento.isNullOrBlank()) return ""
        return formatTitle(movimiento)
    }
}
