package suft.android.hafiz.ui.credits

/** Licence texts bundled in assets/licenses/, in the order the Credits page lists them. */
enum class BundledLicence(val title: String, val file: String, val kind: Kind) {
    Amiri("Amiri", "Amiri-OFL.txt", Kind.Ofl),
    IbmPlexSansArabic("IBM Plex Sans Arabic", "IBMPlexSansArabic-OFL.txt", Kind.Ofl),
    Inter("Inter", "Inter-OFL.txt", Kind.Ofl),
    Marhey("Marhey", "Marhey-OFL.txt", Kind.Ofl),
    Rakkas("Rakkas", "Rakkas-OFL.txt", Kind.Ofl),
    Phosphor("Phosphor Icons", "Phosphor-MIT.txt", Kind.Mit),
    Hugeicons("Hugeicons", "Hugeicons-MIT.txt", Kind.Mit);

    enum class Kind { Ofl, Mit }

    val asset: String get() = "licenses/$file"
}

/** Joins the hard-wrapped lines of each paragraph so the text wraps to the screen; blank lines separate paragraphs. */
fun reflowLicence(text: String): String =
    text.trim().split(Regex("\\n\\s*\\n")).joinToString("\n\n") { p -> p.lines().joinToString(" ") { it.trim() } }
