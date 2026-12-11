# Swing KMP — contributor notes

Kotlin Multiplatform / Compose Multiplatform recreation of the Java Swing
component set. The library module is `:ui`, package root
`cn.enaium.swing`. The sample in `:sample` recreates the examples from
Oracle's *Using Swing Components* trail.

FlatLaf themes are **not** part of this repository. They live in the separate
`swing-kmp-FlatLaf` project and depend on this library via Maven Local.

## Architecture rules

- Every public component is a composable named exactly like the Swing class
  (`JButton`, `JTable`, ...), in `cn.enaium.swing.components`.
- State is hoisted: `value` + `onValueChange`, `selected` + `onSelectedChange`,
  `visible` + `onDismissRequest`. No hidden mutable component models unless
  Swing exposes the model as part of the component.
- Core presets: `MetalLookAndFeel` (default), `MetalDarkLookAndFeel`, and
  macOS/Windows/GTK light/dark system themes. Do not add third-party theme
  presets here; FlatLaf lives in a separate project.
- All colors, fonts, sizes, borders come from `LocalSwingLookAndFeel.current`
  (`theme/SwingTheme.kt`). Never hard-code palette values in components.
- Metal painting follows the Metal/Ocean UIManager defaults: bold Dialog 12
  control fonts, regular input/table/tree fonts, sharp square controls,
  #EEEEEE surfaces, #333333 text, #B8CFE5 selection/control shadow,
  #7A8A99 dark bevel, Ocean button gradients. System presets use normal-weight
  fonts and the flat painter. Buttons, toggles, tabs, combo/spinner buttons,
  scrollbar thumbs and data rows have hover states.
- The generic `SwingControlStyle` supports flat surfaces for external theme
  packages. Core itself must never reference a specific third-party theme.
- Common code only: no `java.*`, no JVM-only APIs, no Material dependency.
- Use shared internals:
  - `SwingText` / `SwingHtmlText` / `parseSwingHtml` (HTML subset)
  - `SwingGlyph` / `SwingGlyphKind`
  - `SwingPopup` (popup position + themed surface)
  - `SwingTooltipArea` / `SwingTooltipBubble`
  - `SwingButtonBase` / `swingButtonColors`
  - `SwingBorder` + `Modifier.swingBorder` (in root package)
  - `SwingOrientation`, `SwingScrollBarPolicy`, `SwingSelectionMode`
- Use `Modifier.focusable`, `onKeyEvent` (Enter/Space activation) and
  `MutableInteractionSource` for hover/pressed/focus where applicable.
- No placeholder implementations, no TODO stubs, no fake callbacks. Each
  component must perform its documented interaction.
- Compose imports must be multiplatform (`androidx.compose.*`), not Android
  or desktop specific.
- The sample must reference Oracle example names and never import a third-party
  theme module.

## API conventions

- Components accept `modifier: Modifier = Modifier` as the first optional
  parameter and `enabled: Boolean = true`, `toolTipText: String? = null`
  where a tooltip makes sense.
- Icons are `androidx.compose.ui.graphics.painter.Painter`; internal glyphs
  are `SwingGlyphKind`.
- Dialogs use the `visible` flag; they never block. Results arrive through
  callbacks (`onResult`, `onDismissRequest`).
- Text editing components are controlled and support `editable`/`enabled`.
