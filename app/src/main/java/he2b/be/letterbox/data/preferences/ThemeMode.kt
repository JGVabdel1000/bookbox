package he2b.be.letterbox.data.preferences

/**
 * Enumeration for application theme modes.
 * Values:
 * - SYSTEM: Follow device system theme setting
 * - LIGHT: Force light theme regardless of system setting
 * - DARK: Force dark theme regardless of system setting
 */
enum class ThemeMode {
    SYSTEM,  // Follow device system theme setting
    LIGHT,   // Force light theme
    DARK     // Force dark theme
}
