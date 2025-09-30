import kotlinx.coroutines.*
import kotlin.random.Random

object GestorPrestamos {
    private val catalogo = mutableListOf<Libro>()
    private val librosPrestados = mutableListOf<Libro>()

    enum class TipoUsuario { ESTUDIANTE, DOCENTE, EXTERNO }

    fun inicializarCatalogo() {
        catalogo.clear()

        // Datos de prueba sugeridos
        catalogo.addAll(listOf(
            LibroFisico("Estructuras de Datos", "Goodrich", 12990.0, 7, false),
            LibroFisico("Diccionario Enciclopédico", "Varios", 15990.0, 0, true),
            LibroDigital("Programación en Kotlin", "JetBrains", 9990.0, 10, true),
            LibroDigital("Algoritmos Básicos", "Cormen", 11990.0, 10, false)
        ))
    }

    fun mostrarCatalogo() {
        println("=== CATÁLOGO DE LIBROS ===")
        catalogo.forEachIndexed { index, libro ->
            println("${index + 1}. ${libro.descripcion()} - Días préstamo: ${libro.diasPrestamo}")
        }
        println()
    }

    fun seleccionarLibro(indice: Int): Libro? {
        return try {
            catalogo.getOrNull(indice - 1)
        } catch (e: Exception) {
            null
        }
    }

    fun calcularDescuento(tipoUsuario: TipoUsuario): Double {
        return when (tipoUsuario) {
            TipoUsuario.ESTUDIANTE -> 0.10
            TipoUsuario.DOCENTE -> 0.15
            TipoUsuario.EXTERNO -> 0.0
        }
    }

    fun calcularMulta(libro: Libro, diasRetraso: Int): Double {
        if (diasRetraso <= 0) return 0.0
        return libro.precioBase * 0.02 * diasRetraso
    }

    suspend fun procesarPrestamo(libro: Libro): EstadoPrestamo {
        return try {
            // Validaciones
            if (libro.precioBase < 0) {
                throw IllegalArgumentException("Precio no puede ser negativo")
            }
            if (libro.diasPrestamo < 0) {
                throw IllegalArgumentException("Días de préstamo no pueden ser negativos")
            }
            if (!libro.puedePrestarse()) {
                throw IllegalStateException("Este libro no se puede prestar")
            }

            // Simular procesamiento asíncrono
            delay(3000)

            // Simular éxito o error aleatorio (para demostrar manejo de estados)
            if (Random.nextDouble() < 0.8) {
                librosPrestados.add(libro)
                EstadoPrestamo.EnPrestamo
            } else {
                EstadoPrestamo.Error("Error en el sistema al procesar el préstamo")
            }

        } catch (e: Exception) {
            EstadoPrestamo.Error(e.message ?: "Error desconocido")
        }
    }

    fun generarReportePrestamos() {
        println("=== REPORTE DE PRÉSTAMOS ===")

        if (librosPrestados.isEmpty()) {
            println("No hay libros prestados")
            return
        }

        // Operaciones funcionales con colecciones
        val totalPrecio = librosPrestados.sumOf { it.costoFinal() }
        val librosFisicos = librosPrestados.filterIsInstance<LibroFisico>()
        val librosDigitales = librosPrestados.filterIsInstance<LibroDigital>()

        println("Libros prestados: ${librosPrestados.size}")
        println("Total valor: $${totalPrecio.toInt()}")
        println("Libros físicos: ${librosFisicos.size}")
        println("Libros digitales: ${librosDigitales.size}")

        println("\nDetalle de libros prestados:")
        librosPrestados.map { it.descripcion() }.forEachIndexed { index, desc ->
            println("${index + 1}. $desc")
        }
    }

    fun obtenerLibrosPrestados(): List<Libro> = librosPrestados.toList()
}