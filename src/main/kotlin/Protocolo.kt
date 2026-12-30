private val lemas = mapOf(
    "Stark" to "Winter is Coming",
    "Lannister" to "Hear Me Roar",
    "Targaryen" to "Fire and Blood",
    "Baratheon" to "Ours is the Fury",
    "Greyjoy" to "We Do Not Sow"
)

fun resolverCasa(linea: String): String {
    val partes = linea.trim().split(Regex("\\s+"))
    if (partes.size != 2 || partes[0] != "CASA") {
        return "ERROR orden incorrecta"
    }

    val lema = lemas[partes[1]]
    return if (lema != null) "OK $lema" else "ERROR casa desconocida"
}

fun ejecutarMaestre(id: Int): Int {
    var correctos = 0
    var errores = 0
    val entrada = System.`in`.bufferedReader(Charsets.UTF_8)

    while (true) {
        val linea = entrada.readLine() ?: return 0
        when (linea.trim()) {
            "FIN" -> {
                println("STATS $id $correctos $errores")
                System.out.flush()
                return 0
            }
            "TRAICION" -> {
                System.err.println("[T$id] El maestre ha sido ejecutado por traición")
                return 7
            }
            else -> {
                val respuesta = resolverCasa(linea)
                if (respuesta.startsWith("OK ")) {
                    correctos++
                } else {
                    errores++
                }
                System.err.println("[T$id] $linea -> $respuesta")
                println(respuesta)
                System.out.flush()
            }
        }
    }
}
