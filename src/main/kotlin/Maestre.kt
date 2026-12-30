import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.TimeUnit

data class Maestre(
    val id: Int,
    val proceso: Process,
    val entrada: BufferedWriter,
    val salida: BufferedReader
)

fun lanzarMaestre(id: Int): Maestre {
    require(id > 0)
    val logs = Path.of("logs")
    Files.createDirectories(logs)
    val bin = Path.of(System.getProperty("java.home"), "bin")
    val java = if (Files.exists(bin.resolve("java.exe"))) {
        bin.resolve("java.exe")
    } else {
        bin.resolve("java")
    }
    val proceso = ProcessBuilder(
        java.toString(), "-cp", System.getProperty("java.class.path"),
        "MainKt", "maestre", id.toString()
    )
        .redirectError(ProcessBuilder.Redirect.appendTo(logs.resolve("maestre-$id.log").toFile()))
        .start()

    return Maestre(id, proceso, proceso.outputStream.bufferedWriter(Charsets.UTF_8),
        proceso.inputStream.bufferedReader(Charsets.UTF_8))
}

private fun escribir(maestre: Maestre, mensaje: String) {
    maestre.entrada.write(mensaje)
    maestre.entrada.newLine()
    maestre.entrada.flush()
}

fun enviar(maestre: Maestre, mensaje: String): String? {
    return try {
        escribir(maestre, mensaje)
        maestre.salida.readLine()
    } catch (e: IOException) {
        null
    }
}

fun cerrar(maestre: Maestre): String {
    val sinEstadisticas = "STATS ${maestre.id} no disponibles"
    return try {
        if (!maestre.proceso.isAlive) return sinEstadisticas
        escribir(maestre, "FIN")

        if (!maestre.proceso.waitFor(2, TimeUnit.SECONDS)) {
            maestre.proceso.destroyForcibly()
            return sinEstadisticas
        }

        maestre.salida.readLine()?.takeIf { it.startsWith("STATS ${maestre.id} ") }
            ?: sinEstadisticas
    } catch (e: IOException) {
        if (maestre.proceso.isAlive) maestre.proceso.destroyForcibly()
        sinEstadisticas
    } catch (e: InterruptedException) {
        maestre.proceso.destroyForcibly()
        Thread.currentThread().interrupt()
        sinEstadisticas
    } finally {
        liberarCanales(maestre)
    }
}

fun liberarCanales(maestre: Maestre) {
    runCatching { maestre.entrada.close() }
    runCatching { maestre.salida.close() }
}
