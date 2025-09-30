import kotlinx.coroutines.*
import java.util.*

fun main() = runBlocking {
    val scanner = Scanner(System.`in`)
    var continuar = true

    // Inicializar el sistema
    GestorPrestamos.inicializarCatalogo()

    println("=== SISTEMA DE GESTIÓN BOOKSMART ===")

    while (continuar) {
        try {
            println("\n--- MENÚ PRINCIPAL ---")
            println("1. Ver catálogo de libros")
            println("2. Realizar préstamo")
            println("3. Generar reporte de préstamos")
            println("4. Salir")
            print("Seleccione una opción: ")

            when (scanner.nextInt()) {
                1 -> mostrarCatalogo()
                2 -> realizarPrestamo(scanner)
                3 -> GestorPrestamos.generarReportePrestamos()
                4 -> {
                    continuar = false
                    println("¡Gracias por usar BookSmart!")
                }
                else -> println("Opción inválida")
            }
        } catch (e: InputMismatchException) {
            println("Error: Debe ingresar un número válido")
            scanner.next() // Limpiar buffer
        } catch (e: Exception) {
            println("Error inesperado: ${e.message}")
        }
    }
}

private fun mostrarCatalogo() {
    GestorPrestamos.mostrarCatalogo()
}

private suspend fun realizarPrestamo(scanner: Scanner) {
    try {
        // Mostrar catálogo
        GestorPrestamos.mostrarCatalogo()

        // Seleccionar libro
        print("Seleccione el número del libro a prestar: ")
        val numeroLibro = scanner.nextInt()

        val libro = GestorPrestamos.seleccionarLibro(numeroLibro)
        if (libro == null) {
            println("Libro no encontrado")
            return
        }

        // Seleccionar tipo de usuario
        println("\n--- TIPO DE USUARIO ---")
        println("1. Estudiante (10% descuento)")
        println("2. Docente (15% descuento)")
        println("3. Externo (0% descuento)")
        print("Seleccione tipo de usuario: ")

        val tipoUsuario = when (scanner.nextInt()) {
            1 -> GestorPrestamos.TipoUsuario.ESTUDIANTE
            2 -> GestorPrestamos.TipoUsuario.DOCENTE
            3 -> GestorPrestamos.TipoUsuario.EXTERNO
            else -> {
                println("Tipo de usuario inválido, usando EXTERNO por defecto")
                GestorPrestamos.TipoUsuario.EXTERNO
            }
        }

        // Ingresar días de retraso (si aplica)
        print("Ingrese días de retraso (0 si no hay retraso): ")
        val diasRetraso = scanner.nextInt()

        // Cálculos
        val subtotal = libro.costoFinal()
        val descuento = GestorPrestamos.calcularDescuento(tipoUsuario)
        val multa = GestorPrestamos.calcularMulta(libro, diasRetraso)
        val total = subtotal * (1 - descuento) + multa

        // Mostrar resumen
        println("\n--- RESUMEN DEL PRÉSTAMO ---")
        println("Libro: ${libro.descripcion()}")
        println("Subtotal: $${subtotal.toInt()}")
        println("Descuento (${(descuento * 100).toInt()}%): $${(subtotal * descuento).toInt()}")
        println("Multa por retraso: $${multa.toInt()}")
        println("TOTAL: $${total.toInt()}")

        // Procesar préstamo de forma asíncrona
        println("\nProcesando préstamo...")
        val estado = GestorPrestamos.procesarPrestamo(libro)

        // Manejar estado usando when (con sealed class)
        when (estado) {
            is EstadoPrestamo.Pendiente -> println("Préstamo en proceso...")
            is EstadoPrestamo.EnPrestamo -> println("✅ Préstamo realizado exitosamente!")
            is EstadoPrestamo.Devuelto -> println("Libro devuelto")
            is EstadoPrestamo.Error -> println("❌ Error: ${estado.mensaje}")
        }

    } catch (e: InputMismatchException) {
        println("Error: Debe ingresar un número válido")
        scanner.next() // Limpiar buffer
    } catch (e: Exception) {
        println("Error durante el préstamo: ${e.message}")
    }
}