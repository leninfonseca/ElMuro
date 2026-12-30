import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.TimeUnit

fun comandar(fichero: Path, numMaestres: Int) {
    require(numMaestres > 0) { "El número de maestres debe ser positivo" }
    require(Files.isRegularFile(fichero)) { "No existe el fichero indicado: $fichero" }
    val maestres = mutableListOf<Maestre>()
    var ordenes = 0
    var caidos = 0

    fun sustituir(indice: Int, cuentaCaida: Boolean): Maestre {
        val anterior = maestres[indice]
        if (anterior.proceso.isAlive && !anterior.proceso.waitFor(2, TimeUnit.SECONDS)) {
            anterior.proceso.destroyForcibly()
            anterior.proceso.waitFor()
        }
        val codigo = anterior.proceso.exitValue()
        liberarCanales(anterior)
        if (cuentaCaida) caidos++
        val nuevo = lanzarMaestre(anterior.id)
        maestres[indice] = nuevo
        val estado = if (cuentaCaida) "trabajador caído" else "cierre controlado"
        println("[T${anterior.id}] $estado (código $codigo), relanzado PID ${nuevo.proceso.pid()}")
        return nuevo
    }

    try {
        repeat(numMaestres) { maestres.add(lanzarMaestre(it + 1)) }
        println("Lanzados $numMaestres maestres")

        Files.newBufferedReader(fichero, Charsets.UTF_8).use { lector ->
            lector.forEachLine { linea ->
                val indice = ordenes % numMaestres
                ordenes++
                var maestre = maestres[indice]
                if (!maestre.proceso.isAlive) maestre = sustituir(indice, true)

                if (linea.trim() == "FIN") {
                    val estadisticas = cerrar(maestre)
                    println("[T${maestre.id}] FIN -> $estadisticas")
                    // FIN en el archivo cierra esa instancia normalmente; se repone para conservar el reparto.
                    val cierreNormal = !maestre.proceso.isAlive && maestre.proceso.exitValue() == 0
                    sustituir(indice, !cierreNormal)
                } else {
                    val respuesta = enviar(maestre, linea)
                    if (respuesta == null) {
                        println("[T${maestre.id}] $linea -> maestre caído")
                        sustituir(indice, true)
                    } else {
                        println("[T${maestre.id}] $linea -> $respuesta")
                    }
                }
            }
        }

        println("Resumen:")
        for (maestre in maestres) {
            val estadisticas = cerrar(maestre)
            val codigo = if (maestre.proceso.isAlive) "sin salida" else maestre.proceso.exitValue().toString()
            println("$estadisticas (código $codigo)")
        }
        println("Órdenes leídas: $ordenes")
        println("Maestres caídos: $caidos")
    } finally {
        for (maestre in maestres) {
            if (maestre.proceso.isAlive) cerrar(maestre)
        }
    }
}
