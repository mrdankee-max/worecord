package com.worecord.annotations

/**
 * Annotates the entrypoint of a plugin, used by manifest.json generation
 */
@Target(AnnotationTarget.CLASS)
annotation class WoreCordPlugin(
    /**
     * Prompts the user to restart WoreCord after:
     * - Enabling manually
     * - Disabling manually
     * - Updating
     * - Uninstalling
     */
    val requiresRestart: Boolean = false
)
