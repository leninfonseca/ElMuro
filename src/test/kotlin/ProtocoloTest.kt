import kotlin.test.Test
import kotlin.test.assertEquals

class ProtocoloTest {
    @Test
    fun resuelveLasCincoCasas() {
        assertEquals("OK Winter is Coming", resolverCasa("CASA Stark"))
        assertEquals("OK Hear Me Roar", resolverCasa("CASA Lannister"))
        assertEquals("OK Fire and Blood", resolverCasa("CASA Targaryen"))
        assertEquals("OK Ours is the Fury", resolverCasa("CASA Baratheon"))
        assertEquals("OK We Do Not Sow", resolverCasa("CASA Greyjoy"))
    }

    @Test
    fun distingueUnaCasaDesconocidaDeUnaOrdenIncorrecta() {
        assertEquals("ERROR casa desconocida", resolverCasa("CASA Bolton"))
        assertEquals("ERROR orden incorrecta", resolverCasa("CASA"))
        assertEquals("ERROR orden incorrecta", resolverCasa("HOLA Stark"))
        assertEquals("ERROR orden incorrecta", resolverCasa(""))
    }
}
