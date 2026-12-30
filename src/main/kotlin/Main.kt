import kotlin.system.exitProcess

fun main(args: Array<String>) {
    if (args.size == 2 && args[0] == "maestre") {
        val id = args[1].toIntOrNull()
        if (id != null && id > 0) {
            exitProcess(ejecutarMaestre(id))
        }
    }

    System.err.println("Uso: maestre <id>")
    exitProcess(1)
}
