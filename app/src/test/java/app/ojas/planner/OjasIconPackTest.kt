package app.ojas.planner

import app.ojas.planner.ui.components.OjasIcon
import app.ojas.planner.ui.components.OjasIconRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OjasIconPackTest {

    @Test
    fun iconPack_containsAll64IconsWithValidSvgLayersAndPaths() {
        assertEquals(64, OjasIcon.entries.size)
        OjasIcon.entries.forEach { icon ->
            assertTrue("Icon ${icon.name} should have layers", OjasIconRegistry.layerCount(icon) > 0)
        }
        val validatedCount = OjasIconRegistry.validateAllPaths()
        assertTrue("Expected > 200 validated vector primitives across 64 icons", validatedCount > 200)
    }
}
