package cn.enaium.swing.sample.gallery

import cn.enaium.swing.components.JFileChooserFileSystem
import cn.enaium.swing.components.JFileEntry
import cn.enaium.swing.components.MemoryFileChooserFileSystem

/**
 * The in-memory document tree used by FileChooserDemo.
 *
 * `JFileChooser` performs the traversal through the [JFileChooserFileSystem]
 * interface, exactly like a native `java.io.File` backend would.
 */
fun demoSampleFileSystem(): JFileChooserFileSystem = MemoryFileChooserFileSystem(
    homePath = "Documents",
    entries = listOf(
        JFileEntry("Projects", "Documents/Projects", isDirectory = true),
        JFileEntry("Images", "Documents/Images", isDirectory = true),
        JFileEntry("Notes", "Documents/Notes", isDirectory = true),
        JFileEntry("README.md", "Documents/README.md", size = 2_840),
        JFileEntry("LICENSE", "Documents/LICENSE", size = 1_068),
        JFileEntry("build.gradle.kts", "Documents/build.gradle.kts", size = 864),
        JFileEntry("SwingKMP", "Documents/Projects/SwingKMP", isDirectory = true),
        JFileEntry("Kotlin", "Documents/Projects/Kotlin", isDirectory = true),
        JFileEntry("README.md", "Documents/Projects/README.md", size = 4_102),
        JFileEntry("settings.gradle.kts", "Documents/Projects/SwingKMP/settings.gradle.kts", size = 612),
        JFileEntry("build.gradle.kts", "Documents/Projects/SwingKMP/build.gradle.kts", size = 348),
        JFileEntry("Main.kt", "Documents/Projects/Kotlin/Main.kt", size = 1_280),
        JFileEntry("Hello.kt", "Documents/Projects/Kotlin/Hello.kt", size = 96),
        JFileEntry("logo.png", "Documents/Images/logo.png", size = 24_780),
        JFileEntry("screenshot.png", "Documents/Images/screenshot.png", size = 148_320),
        JFileEntry("todo.txt", "Documents/Notes/todo.txt", size = 430),
        JFileEntry("release-notes.txt", "Documents/Notes/release-notes.txt", size = 3_290),
    ),
)
