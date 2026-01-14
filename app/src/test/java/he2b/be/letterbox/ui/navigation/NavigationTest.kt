package he2b.be.letterbox.ui.navigation

import org.junit.Test
import org.junit.Assert.*

/**
 * Tests unitaires pour la navigation
 * 
 * Ces tests vérifient la structure de navigation et les routes
 */
class NavigationTest {

    @Test
    fun `test Screen Home has correct route`() {
        assertEquals("home", Screen.Home.route)
    }

    @Test
    fun `test Screen Results has correct route`() {
        assertEquals("results", Screen.Results.route)
    }

    @Test
    fun `test Screen Collection has correct route`() {
        assertEquals("collection", Screen.Collection.route)
    }

    @Test
    fun `test Screen Settings has correct route`() {
        assertEquals("settings", Screen.Settings.route)
    }

    @Test
    fun `test Screen Detail has correct route`() {
        assertEquals("detail", Screen.Detail.route)
    }

    @Test
    fun `test Screen Scan has correct route`() {
        assertEquals("scan", Screen.Scan.route)
    }

    @Test
    fun `test all Screen routes are unique`() {
        val routes = listOf(
            Screen.Home.route,
            Screen.Results.route,
            Screen.Collection.route,
            Screen.Settings.route,
            Screen.Detail.route,
            Screen.Scan.route
        )
        
        // Vérifier qu'il n'y a pas de doublons
        val uniqueRoutes = routes.toSet()
        assertEquals(routes.size, uniqueRoutes.size)
    }

    @Test
    fun `test all Screen routes are non-empty`() {
        val screens = listOf(
            Screen.Home,
            Screen.Results,
            Screen.Collection,
            Screen.Settings,
            Screen.Detail,
            Screen.Scan
        )
        
        screens.forEach { screen ->
            assertTrue("Route should not be empty", screen.route.isNotEmpty())
        }
    }

    @Test
    fun `test Screen routes contain only lowercase and valid characters`() {
        val screens = listOf(
            Screen.Home,
            Screen.Results,
            Screen.Collection,
            Screen.Settings,
            Screen.Detail,
            Screen.Scan
        )
        
        val validPattern = Regex("^[a-z]+$")
        screens.forEach { screen ->
            assertTrue("Route '${screen.route}' should contain only lowercase letters", 
                screen.route.matches(validPattern))
        }
    }

    @Test
    fun `test Screen Home is a singleton`() {
        val home1 = Screen.Home
        val home2 = Screen.Home
        
        assertSame(home1, home2)
    }

    @Test
    fun `test Screen Results is a singleton`() {
        val results1 = Screen.Results
        val results2 = Screen.Results
        
        assertSame(results1, results2)
    }

    @Test
    fun `test Screen Collection is a singleton`() {
        val collection1 = Screen.Collection
        val collection2 = Screen.Collection
        
        assertSame(collection1, collection2)
    }

    @Test
    fun `test Screen Settings is a singleton`() {
        val settings1 = Screen.Settings
        val settings2 = Screen.Settings
        
        assertSame(settings1, settings2)
    }

    @Test
    fun `test Screen Detail is a singleton`() {
        val detail1 = Screen.Detail
        val detail2 = Screen.Detail
        
        assertSame(detail1, detail2)
    }

    @Test
    fun `test Screen Scan is a singleton`() {
        val scan1 = Screen.Scan
        val scan2 = Screen.Scan
        
        assertSame(scan1, scan2)
    }

    @Test
    fun `test Screen objects are different from each other`() {
        val screens = setOf(
            Screen.Home,
            Screen.Results,
            Screen.Collection,
            Screen.Settings,
            Screen.Detail,
            Screen.Scan
        )
        
        // 6 écrans différents
        assertEquals(6, screens.size)
    }

    @Test
    fun `test Screen sealed class hierarchy`() {
        val screen: Screen = Screen.Home
        
        // Vérifier qu'on peut utiliser Screen comme type de base
        assertTrue(screen is Screen)
        assertTrue(screen is Screen.Home)
    }

    @Test
    fun `test Screen can be used in when expression`() {
        val screen: Screen = Screen.Home
        
        val result = when (screen) {
            is Screen.Home -> "home"
            is Screen.Results -> "results"
            is Screen.Collection -> "collection"
            is Screen.Settings -> "settings"
            is Screen.Detail -> "detail"
            is Screen.Scan -> "scan"
        }
        
        assertEquals("home", result)
    }

    @Test
    fun `test Screen routes for navigation pattern matching`() {
        val homeRoute = Screen.Home.route
        val detailRoute = Screen.Detail.route
        
        // Simuler la navigation
        assertTrue(homeRoute == "home")
        assertTrue(detailRoute == "detail")
        
        // Vérifier qu'on peut utiliser ces routes pour la navigation
        val navPath = "/$homeRoute"
        assertEquals("/home", navPath)
    }
}
