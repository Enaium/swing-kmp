package cn.enaium.swing.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Arrow button treatment for flat combo boxes, including paired arrows on noneditable values. */
enum class SwingComboButtonStyle { Classic, Chevron, Triangle, PairedChevrons }

/**
 * Rendering dialect used by the components.
 *
 * The native dialect paints stock Swing Metal bevels, gradients and inset
 * borders. [flatSurfaces] selects the flat/rounded dialect used by custom
 * themes (for example a third-party theme package); the core library itself
 * only ships native presets.
 */
@Immutable
data class SwingControlStyle(
    val flatSurfaces: Boolean = false,
    val filledSelectionControls: Boolean = false,
    val filledDefaultButtons: Boolean = false,
    val comboButtonStyle: SwingComboButtonStyle = SwingComboButtonStyle.Classic,
    val rotateVerticalTabLabels: Boolean = true,
    val tableShowHorizontalLines: Boolean = true,
    val tableShowVerticalLines: Boolean = true,
    val raisedSliderThumb: Boolean = true,
) {
    companion object {
        /** Stock Swing Metal painting. */
        val Native = SwingControlStyle()
    }
}

/** Color tokens used by every Swing KMP component. */
@Immutable
data class SwingColors(
    val background: Color,
    val foreground: Color,
    val disabledForeground: Color,
    val panelBackground: Color,
    val controlBackground: Color,
    val controlHighlight: Color,
    val controlShadow: Color,
    val controlDarkShadow: Color,
    val buttonBackground: Color,
    val buttonGradientStart: Color,
    val buttonGradientHighlight: Color,
    val buttonGradientEnd: Color,
    val buttonHoverBackground: Color,
    val buttonPressedBackground: Color,
    val buttonBorder: Color,
    val buttonFocusedBorder: Color,
    val defaultButtonBackground: Color,
    val defaultButtonForeground: Color,
    val defaultButtonBorder: Color,
    val fieldBackground: Color,
    val fieldForeground: Color,
    val fieldBorder: Color,
    val fieldFocusedBorder: Color,
    val selectionBackground: Color,
    val selectionForeground: Color,
    val inactiveSelectionBackground: Color,
    val inactiveSelectionForeground: Color,
    val focusColor: Color,
    val border: Color,
    val menuBackground: Color,
    val menuForeground: Color,
    val menuHoverBackground: Color,
    val menuSelectionBackground: Color,
    val menuSelectionForeground: Color,
    val menuAcceleratorForeground: Color,
    val menuBarBackground: Color,
    val popupBackground: Color,
    val popupBorder: Color,
    val tooltipBackground: Color,
    val tooltipForeground: Color,
    val tooltipBorder: Color,
    val tabBackground: Color,
    val tabSelectedBackground: Color,
    val tabSelectedForeground: Color,
    val tabHoverBackground: Color,
    val tabBorder: Color,
    val scrollbarTrack: Color,
    val scrollbarThumb: Color,
    val scrollbarThumbHover: Color,
    val progressTrack: Color,
    val progressBar: Color,
    val sliderTrack: Color,
    val sliderThumb: Color,
    val sliderThumbBorder: Color,
    val tableHeaderBackground: Color,
    val tableHeaderForeground: Color,
    val tableHeaderBorder: Color,
    val tableGrid: Color,
    val alternateRowBackground: Color,
    val treeLine: Color,
    val icon: Color,
    val link: Color,
    val accent: Color,
    val titleBarBackground: Color,
    val titleBarForeground: Color,
    val titleBarInactiveBackground: Color,
    val titleBarInactiveForeground: Color,
    val windowBorder: Color,
    val desktopBackground: Color,
    val error: Color,
    val warning: Color,
    val success: Color,
    val info: Color,
    val defaultButtonHoverBackground: Color = Color.Unspecified,
    val defaultButtonPressedBackground: Color = Color.Unspecified,
    val sliderUnfilledTrack: Color = Color.Unspecified,
)

/** Sizing and typography tokens shared by all components. */
@Immutable
data class SwingMetrics(
    val fontFamily: FontFamily = FontFamily.SansSerif,
    val fontSize: TextUnit = 12.sp,
    val fontWeight: FontWeight = FontWeight.Bold,
    val inputFontWeight: FontWeight = FontWeight.Normal,
    val smallFontSize: TextUnit = 11.sp,
    val controlHeight: Dp = 23.dp,
    val buttonHeight: Dp = 25.dp,
    val textFieldHeight: Dp = 22.dp,
    val comboBoxHeight: Dp = 24.dp,
    val spinnerHeight: Dp = 20.dp,
    val menuRowHeight: Dp = 21.dp,
    val menuBarHeight: Dp = 21.dp,
    val tabHeight: Dp = 22.dp,
    val scrollBarWidth: Dp = 17.dp,
    val cornerRadius: Dp = 0.dp,
    val fieldCornerRadius: Dp = 0.dp,
    val popupCornerRadius: Dp = 0.dp,
    val borderWidth: Dp = 1.dp,
    val focusWidth: Dp = 1.dp,
    val horizontalPadding: Dp = 4.dp,
    val buttonHorizontalPadding: Dp = 14.dp,
    val checkboxSize: Dp = 13.dp,
    val radioSize: Dp = 13.dp,
    val splitDividerThickness: Dp = 10.dp,
    val progressHeight: Dp = 14.dp,
    val treeRowHeight: Dp = 18.dp,
    val listRowHeight: Dp = 17.dp,
    val tableRowHeight: Dp = 16.dp,
    val tableHeaderHeight: Dp = 19.dp,
    val tooltipDelayMillis: Long = 750,
    /** When unspecified, text components use [fieldCornerRadius]. */
    val textFieldCornerRadius: Dp = Dp.Unspecified,
    val defaultButtonFontWeight: FontWeight? = null,
    val sliderTrackWidth: Dp = 4.dp,
    val sliderThumbSize: Dp = 16.dp,
    val progressLength: Dp = 120.dp,
    /** Duration of a complete outward and return pass in indeterminate mode. */
    val progressCycleMillis: Int = 1200,
)

/**
 * A complete Swing look and feel. Core ships native Metal presets; a theme
 * package can provide additional color sets and select flat surfaces.
 */
@Immutable
data class SwingLookAndFeel(
    val id: String,
    val name: String,
    val dark: Boolean,
    val colors: SwingColors,
    val metrics: SwingMetrics,
    val style: SwingControlStyle = SwingControlStyle.Native,
) {
    /** Shorthand for [SwingControlStyle.flatSurfaces]. */
    val flat: Boolean get() = style.flatSurfaces
}

/** The active look and feel. Defaults to stock Swing Metal. */
val LocalSwingLookAndFeel = staticCompositionLocalOf { MetalLookAndFeel }

/** Whether the active look and feel is dark. */
val LocalSwingDark = staticCompositionLocalOf { false }

/**
 * Color inherited by [Icon] and text inside component content slots.
 *
 * Buttons provide their effective foreground here, so nested icons and labels
 * automatically match the button label without manual tinting.
 */
val LocalSwingContentColor = staticCompositionLocalOf<Color?> { null }

/**
 * Installs [lookAndFeel] for [content]. The default is [MetalLookAndFeel],
 * faithful to stock Swing. [MetalDarkLookAndFeel] is the dark native variant.
 */
@Composable
fun SwingTheme(
    lookAndFeel: SwingLookAndFeel = MetalLookAndFeel,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalSwingLookAndFeel provides lookAndFeel,
        LocalSwingDark provides lookAndFeel.dark,
        content = content,
    )
}

// ---------------------------------------------------------------------------
// Stock Swing / Metal (Ocean)
// ---------------------------------------------------------------------------

/** Stock Swing Metal/Ocean look and feel. This is the library default. */
val MetalLookAndFeel = SwingLookAndFeel(
    id = "metal",
    name = "Metal",
    dark = false,
    colors = SwingColors(
        background = Color(0xFFEEEEEE),
        foreground = Color(0xFF333333),
        disabledForeground = Color(0xFF999999),
        panelBackground = Color(0xFFEEEEEE),
        controlBackground = Color(0xFFEEEEEE),
        controlHighlight = Color(0xFFFFFFFF),
        controlShadow = Color(0xFFB8CFE5),
        controlDarkShadow = Color(0xFF7A8A99),
        buttonBackground = Color(0xFFEEEEEE),
        buttonGradientStart = Color(0xFFDDE8F3),
        buttonGradientHighlight = Color(0xFFFFFFFF),
        buttonGradientEnd = Color(0xFFB8CFE5),
        buttonHoverBackground = Color(0xFFF4F8FC),
        buttonPressedBackground = Color(0xFFC8DDF2),
        buttonBorder = Color(0xFF7A8A99),
        buttonFocusedBorder = Color(0xFFA3B8CC),
        defaultButtonBackground = Color(0xFFEEEEEE),
        defaultButtonForeground = Color(0xFF333333),
        defaultButtonBorder = Color(0xFF7A8A99),
        fieldBackground = Color(0xFFFFFFFF),
        fieldForeground = Color(0xFF333333),
        fieldBorder = Color(0xFF7A8A99),
        fieldFocusedBorder = Color(0xFF7A8A99),
        selectionBackground = Color(0xFFB8CFE5),
        selectionForeground = Color(0xFF333333),
        inactiveSelectionBackground = Color(0xFFB8CFE5),
        inactiveSelectionForeground = Color(0xFF333333),
        focusColor = Color(0xFFA3B8CC),
        border = Color(0xFF7A8A99),
        menuBackground = Color(0xFFEEEEEE),
        menuForeground = Color(0xFF333333),
        menuHoverBackground = Color(0xFFA3B8CC),
        menuSelectionBackground = Color(0xFFA3B8CC),
        menuSelectionForeground = Color(0xFF333333),
        menuAcceleratorForeground = Color(0xFF6382BF),
        menuBarBackground = Color(0xFFEEEEEE),
        popupBackground = Color(0xFFEEEEEE),
        popupBorder = Color(0xFF6382BF),
        tooltipBackground = Color(0xFFB8CFE5),
        tooltipForeground = Color(0xFF333333),
        tooltipBorder = Color(0xFF7A8A99),
        tabBackground = Color(0xFFEEEEEE),
        tabSelectedBackground = Color(0xFFC8DDF2),
        tabSelectedForeground = Color(0xFF333333),
        tabHoverBackground = Color(0xFFF4F8FC),
        tabBorder = Color(0xFF7A8A99),
        scrollbarTrack = Color(0xFFEEEEEE),
        scrollbarThumb = Color(0xFFA3B8CC),
        scrollbarThumbHover = Color(0xFFB8CFE5),
        progressTrack = Color(0xFFEEEEEE),
        progressBar = Color(0xFFA3B8CC),
        sliderTrack = Color(0xFFB8CFE5),
        sliderThumb = Color(0xFFEEEEEE),
        sliderThumbBorder = Color(0xFF7A8A99),
        tableHeaderBackground = Color(0xFFEEEEEE),
        tableHeaderForeground = Color(0xFF333333),
        tableHeaderBorder = Color(0xFF7A8A99),
        tableGrid = Color(0xFF7A8A99),
        alternateRowBackground = Color(0xFFF7F7F7),
        treeLine = Color(0xFFB8CFE5),
        icon = Color(0xFF333333),
        link = Color(0xFF0000EE),
        accent = Color(0xFF6382BF),
        titleBarBackground = Color(0xFFB8CFE5),
        titleBarForeground = Color(0xFF333333),
        titleBarInactiveBackground = Color(0xFFEEEEEE),
        titleBarInactiveForeground = Color(0xFF333333),
        windowBorder = Color(0xFF7A8A99),
        desktopBackground = Color(0xFFFFFFFF),
        error = Color(0xFFCC0000),
        warning = Color(0xFFCC8800),
        success = Color(0xFF008000),
        info = Color(0xFF6382BF),
    ),
    metrics = SwingMetrics(),
)

/** Dark variant of the native Metal painting. */
val MetalDarkLookAndFeel = SwingLookAndFeel(
    id = "metal-dark",
    name = "Metal Dark",
    dark = true,
    colors = SwingColors(
        background = Color(0xFF3C3F41),
        foreground = Color(0xFFDDDDDD),
        disabledForeground = Color(0xFF7A7D7F),
        panelBackground = Color(0xFF3C3F41),
        controlBackground = Color(0xFF3C3F41),
        controlHighlight = Color(0xFF5A5D5F),
        controlShadow = Color(0xFF4B6EAF),
        controlDarkShadow = Color(0xFF1E1F20),
        buttonBackground = Color(0xFF3C3F41),
        buttonGradientStart = Color(0xFF4A4D4F),
        buttonGradientHighlight = Color(0xFF575A5C),
        buttonGradientEnd = Color(0xFF3A3C3E),
        buttonHoverBackground = Color(0xFF434648),
        buttonPressedBackground = Color(0xFF2F3133),
        buttonBorder = Color(0xFF1E1F20),
        buttonFocusedBorder = Color(0xFF7FB2E5),
        defaultButtonBackground = Color(0xFF3C3F41),
        defaultButtonForeground = Color(0xFFDDDDDD),
        defaultButtonBorder = Color(0xFF1E1F20),
        fieldBackground = Color(0xFF2B2D2E),
        fieldForeground = Color(0xFFDDDDDD),
        fieldBorder = Color(0xFF1E1F20),
        fieldFocusedBorder = Color(0xFF7FB2E5),
        selectionBackground = Color(0xFF4B6EAF),
        selectionForeground = Color(0xFFFFFFFF),
        inactiveSelectionBackground = Color(0xFF45484A),
        inactiveSelectionForeground = Color(0xFFB8B8B8),
        focusColor = Color(0xFF7FB2E5),
        border = Color(0xFF1E1F20),
        menuBackground = Color(0xFF3C3F41),
        menuForeground = Color(0xFFDDDDDD),
        menuHoverBackground = Color(0xFF4B6EAF),
        menuSelectionBackground = Color(0xFF4B6EAF),
        menuSelectionForeground = Color(0xFFFFFFFF),
        menuAcceleratorForeground = Color(0xFF8FB8E8),
        menuBarBackground = Color(0xFF3C3F41),
        popupBackground = Color(0xFF3C3F41),
        popupBorder = Color(0xFF6A8CC0),
        tooltipBackground = Color(0xFF2E3032),
        tooltipForeground = Color(0xFFDDDDDD),
        tooltipBorder = Color(0xFF6A8CC0),
        tabBackground = Color(0xFF343638),
        tabSelectedBackground = Color(0xFF45484A),
        tabSelectedForeground = Color(0xFFDDDDDD),
        tabHoverBackground = Color(0xFF404244),
        tabBorder = Color(0xFF1E1F20),
        scrollbarTrack = Color(0xFF2E3032),
        scrollbarThumb = Color(0xFF4A4D4F),
        scrollbarThumbHover = Color(0xFF55585A),
        progressTrack = Color(0xFF2E3032),
        progressBar = Color(0xFF4B6EAF),
        sliderTrack = Color(0xFF4B6EAF),
        sliderThumb = Color(0xFF4A4D4F),
        sliderThumbBorder = Color(0xFF1E1F20),
        tableHeaderBackground = Color(0xFF3C3F41),
        tableHeaderForeground = Color(0xFFDDDDDD),
        tableHeaderBorder = Color(0xFF1E1F20),
        tableGrid = Color(0xFF55585A),
        alternateRowBackground = Color(0xFF414446),
        treeLine = Color(0xFF55585A),
        icon = Color(0xFFBBBBBB),
        link = Color(0xFF7FB2E5),
        accent = Color(0xFF4B6EAF),
        titleBarBackground = Color(0xFF2E3A4A),
        titleBarForeground = Color(0xFFDDDDDD),
        titleBarInactiveBackground = Color(0xFF303234),
        titleBarInactiveForeground = Color(0xFF9A9D9F),
        windowBorder = Color(0xFF1E1F20),
        desktopBackground = Color(0xFF1E1E1E),
        error = Color(0xFFE5534B),
        warning = Color(0xFFE2A53A),
        success = Color(0xFF14DC92),
        info = Color(0xFF6A9FD0),
    ),
    metrics = SwingMetrics(),
)

/** Every bundled look and feel, native Metal first. */
val InstalledSwingLookAndFeels: List<SwingLookAndFeel> = listOf(
    MetalLookAndFeel,
    MetalDarkLookAndFeel,
) + SystemSwingLookAndFeels

// ---------------------------------------------------------------------------
// Color utilities used by component painting
// ---------------------------------------------------------------------------

internal fun Color.mix(other: Color, fraction: Float): Color {
    val t = fraction.coerceIn(0f, 1f)
    return Color(
        red = red + (other.red - red) * t,
        green = green + (other.green - green) * t,
        blue = blue + (other.blue - blue) * t,
        alpha = alpha + (other.alpha - alpha) * t,
    )
}

internal fun Color.darken(fraction: Float): Color = mix(Color.Black, fraction)

internal fun Color.lighten(fraction: Float): Color = mix(Color.White, fraction)

internal fun Color.isDarkColor(): Boolean = luminance() < 0.5f
