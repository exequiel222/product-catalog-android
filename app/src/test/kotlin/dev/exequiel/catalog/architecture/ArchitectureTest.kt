package dev.exequiel.catalog.architecture

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Las reglas de dependencia de docs/ARCHITECTURE.md, comprobadas sobre los
 * imports del código: sin esto se cumplirían sólo por convención.
 *
 * Lee los fuentes como texto, sin librerías: alcanza con los imports porque el
 * proyecto no usa nombres completos en el cuerpo del código.
 */
class ArchitectureTest {

    private val sources: List<SourceFile> = File(SOURCE_ROOT).walkTopDown()
        .filter { it.extension == "kt" }
        .map { file ->
            SourceFile(
                path = file.relativeTo(File(SOURCE_ROOT)).invariantSeparatorsPath,
                imports = file.readLines().filter { it.startsWith("import ") }.map { it.removePrefix("import ").trim() },
            )
        }
        .toList()

    @Test
    fun `the sources are found`() {
        // Si cambia la carpeta, los demás tests pasarían sin revisar nada.
        assert(sources.size > 50) { "Se encontraron ${sources.size} archivos en $SOURCE_ROOT" }
    }

    @Test
    fun `domain does not depend on frameworks nor on the other layers`() {
        val frameworks = listOf("android.", "androidx.", "retrofit2.", "okhttp3.", "kotlinx.serialization.", "coil3.")
        assertNoViolations(
            sources.filter { "/domain/" in "/${it.path}" }.flatMap { file ->
                file.imports
                    .filter { import -> frameworks.any(import::startsWith) || import.isAppLayer("data") || import.isAppLayer("presentation") }
                    .map { "${file.path} → $it" }
            },
        )
    }

    @Test
    fun `presentation never uses data`() {
        assertNoViolations(
            sources.filter { "/presentation/" in "/${it.path}" }.flatMap { file ->
                file.imports.filter { it.isAppLayer("data") }.map { "${file.path} → $it" }
            },
        )
    }

    @Test
    fun `a feature only uses the domain of another feature`() {
        assertNoViolations(
            sources.filter { it.path.startsWith("feature/") }.flatMap { file ->
                val ownFeature = file.path.split("/")[1]
                file.imports
                    .filter { it.startsWith(FEATURE_PACKAGE) }
                    .filter { import ->
                        val (feature, layer) = import.removePrefix(FEATURE_PACKAGE).split(".")
                        feature != ownFeature && layer != "domain"
                    }
                    .map { "${file.path} → $it" }
            },
        )
    }

    @Test
    fun `core does not know the features`() {
        assertNoViolations(
            sources.filter { it.path.startsWith("core/") }.flatMap { file ->
                file.imports.filter { it.startsWith(FEATURE_PACKAGE) }.map { "${file.path} → $it" }
            },
        )
    }

    private fun String.isAppLayer(layer: String): Boolean = startsWith(APP_PACKAGE) && ".$layer." in this

    private fun assertNoViolations(violations: List<String>) {
        assertEquals("Imports que rompen las reglas de docs/ARCHITECTURE.md", emptyList<String>(), violations)
    }

    private data class SourceFile(val path: String, val imports: List<String>)

    private companion object {
        // Los tests unitarios corren con la carpeta del módulo como directorio de trabajo.
        const val SOURCE_ROOT = "src/main/kotlin/dev/exequiel/catalog"
        const val APP_PACKAGE = "dev.exequiel.catalog."
        const val FEATURE_PACKAGE = "dev.exequiel.catalog.feature."
    }
}
