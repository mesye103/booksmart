open class Libro(
    val titulo: String,
    val autor: String,
    val precioBase: Double,
    val diasPrestamo: Int
) {
    open fun costoFinal(): Double = precioBase

    open fun descripcion(): String = "$titulo - $autor ($${precioBase.toInt()})"

    open fun puedePrestarse(): Boolean = diasPrestamo > 0
}

class LibroFisico(
    titulo: String,
    autor: String,
    precioBase: Double,
    diasPrestamo: Int,
    val esReferencia: Boolean
) : Libro(titulo, autor, precioBase, diasPrestamo) {

    override fun costoFinal(): Double {
        return if (esReferencia) precioBase * 1.1 else precioBase
    }

    override fun descripcion(): String {
        val tipo = if (esReferencia) "Referencia" else "Préstamo normal"
        return "${super.descripcion()} - Físico ($tipo)"
    }

    override fun puedePrestarse(): Boolean {
        return !esReferencia && diasPrestamo > 0
    }
}

class LibroDigital(
    titulo: String,
    autor: String,
    precioBase: Double,
    diasPrestamo: Int,
    val drm: Boolean
) : Libro(titulo, autor, precioBase, diasPrestamo) {

    override fun costoFinal(): Double {
        return if (drm) precioBase * 0.9 else precioBase
    }

    override fun descripcion(): String {
        val restriccion = if (drm) "Con DRM" else "Sin DRM"
        return "${super.descripcion()} - Digital ($restriccion)"
    }

    override fun puedePrestarse(): Boolean {
        return diasPrestamo > 0
    }
}