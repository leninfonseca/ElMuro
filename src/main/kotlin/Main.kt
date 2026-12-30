import java.nio.file.Path
import kotlin.system.exitProcess

fun main(args: Array<String>) {
    try {
        when {
            args.size == 2 && args[0] == "maestre" -> {
                val id = args[1].toInt()
                require(id > 0)
                exitProcess(ejecutarMaestre(id))
            }
            args.size == 3 && args[0] == "comandar" -> {
                comandar(Path.of(args[1]), args[2].toInt())
            }
            else -> {
                System.err.println("Uso: maestre <id> o comandar <fichero> <numMaestres>")
                exitProcess(1)
            }
        }
    } catch (e: Exception) {
        System.err.println("Error: ${e.message}")
        exitProcess(1)
    }
}
