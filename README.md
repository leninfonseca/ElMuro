# El Muro: Sistema de Cuervos Mensajeros

Práctica de Programación de Servicios y Procesos de 2.º DAM. El Lord Comandante reparte órdenes entre procesos hijos escritos en Kotlin.

## Protocolo
- `CASA nombre`: devuelve `OK lema` o un mensaje de error.
- `FIN`: devuelve `STATS id correctos errores` y termina con código 0.
- `TRAICION`: registra la ejecución en stderr y termina con código 7 sin respuesta.
- stdout queda reservado a las respuestas del maestre; stderr se redirige a `logs/maestre-id.log`.

## Distribución y recuperación

Las órdenes se asignan por round-robin mediante el resto de dividir el índice de la orden entre el número de maestres. Cada hijo se lanza con `ProcessBuilder` y utiliza una conexión independiente de entrada y salida. Si desaparece su respuesta, se obtiene el código de salida, se cierran los canales y se crea un sustituto con el mismo identificador. Los contadores del sustituto empiezan en cero.

Una orden `FIN` en el fichero cierra su maestre de forma controlada y repone el proceso para mantener el reparto; no se contabiliza como traición si termina correctamente. En el cierre final se esperan como máximo dos segundos a cada maestre; si no responde, se fuerza la terminación y se informa de que las estadísticas no están disponibles.

## Compilación y ejecución

Proyecto Gradle con Kotlin/JVM y JDK 21.

Con Gradle:
```bash
gradle build
gradle run --args="maestre 1"
gradle run --args="comandar pruebas/ordenes_enunciado.txt 3"
gradle run --args="comandar pruebas/ordenes_propio.txt 3"
```

Con el compilador de Kotlin:
```bash
kotlinc src/main/kotlin/*.kt -include-runtime -d ElMuro.jar
java -jar ElMuro.jar maestre 1
java -jar ElMuro.jar comandar pruebas/ordenes_enunciado.txt 3
```

Los archivos de prueba cubren las casas conocidas y desconocidas, el cierre controlado y la sustitución tras una traición.
