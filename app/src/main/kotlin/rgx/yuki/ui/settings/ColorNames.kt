package rgx.yuki.ui.settings

import androidx.compose.ui.graphics.Color
import kotlin.math.pow

private data class NamedColor(
    val hex: String,
    val name: String,
)

private val namedColors: List<NamedColor> =
    listOf(
        NamedColor("000000", "Pitch Black"),
        NamedColor("080808", "Raven Black"),
        NamedColor("111111", "Obsidian Stone"),
        NamedColor("1E1E1E", "Charcoal Dust"),
        NamedColor("2B2B2B", "Graphite Grey"),
        NamedColor("3A3A3A", "Iron Grey"),
        NamedColor("4A4A4A", "Gunmetal Grey"),
        NamedColor("525252", "Flint Grey"),
        NamedColor("5A5A5A", "Storm Grey"),
        NamedColor("6B6B6B", "Pewter Grey"),
        NamedColor("7C7C7C", "Ash Grey"),
        NamedColor("8E8E8E", "Pebble Grey"),
        NamedColor("A0A0A0", "Smoke Grey"),
        NamedColor("B3B3B3", "Silver Mist"),
        NamedColor("C6C6C6", "Cloud Grey"),
        NamedColor("D9D9D9", "Mist Grey"),
        NamedColor("EBEBEB", "Chalk Dust"),
        NamedColor("F7F7F7", "Paper White"),
        NamedColor("FFFFFF", "Pure White"),
        NamedColor("452129", "Mulled Wine"),
        NamedColor("580423", "Black Cherry"),
        NamedColor("654148", "Faded Rosewood"),
        NamedColor("7B3043", "Claret Velvet"),
        NamedColor("8E0D3D", "Deep Raspberry"),
        NamedColor("905F68", "Antique Rose"),
        NamedColor("AD4860", "Raspberry Jam"),
        NamedColor("C71759", "Ruby Glow"),
        NamedColor("B9808A", "Dried Rose"),
        NamedColor("DB6782", "Wild Rose"),
        NamedColor("FB3C79", "Hot Raspberry"),
        NamedColor("CFADB3", "Rose Quartz"),
        NamedColor("E7A1AE", "Pink Carnation"),
        NamedColor("FC93A8", "Candy Floss"),
        NamedColor("E8D1D4", "Blush Veil"),
        NamedColor("FCC8D0", "Ballet Slipper"),
        NamedColor("FFE8EB", "Petal Blush"),
        NamedColor("FD1170", "Rose Flare"),
        NamedColor("300301", "Black Garnet"),
        NamedColor("45221D", "Old Mahogany"),
        NamedColor("5A0702", "Oxblood Leather"),
        NamedColor("66433D", "Cocoa Clay"),
        NamedColor("7C3329", "Brick Kiln"),
        NamedColor("911208", "Deep Scarlet"),
        NamedColor("916058", "Adobe Dust"),
        NamedColor("AF4B3D", "Paprika Spice"),
        NamedColor("CB1F10", "Scarlet Blaze"),
        NamedColor("B88379", "Desert Clay"),
        NamedColor("DB6D5C", "Coral Reef"),
        NamedColor("FB4936", "Red Poppy"),
        NamedColor("CFAFA9", "Pink Clay"),
        NamedColor("E6A499", "Salmon Mousse"),
        NamedColor("FC9888", "Coral Blush"),
        NamedColor("E8D2CD", "Shell Pink"),
        NamedColor("FCCAC1", "Conch Shell"),
        NamedColor("FC1E0A", "Candy Apple"),
        NamedColor("260F01", "Black Coffee"),
        NamedColor("3C291D", "Espresso Bean"),
        NamedColor("492103", "Charred Oak"),
        NamedColor("5C483D", "Tree Bark"),
        NamedColor("6A4229", "Chestnut Brown"),
        NamedColor("773A08", "Rusted Iron"),
        NamedColor("836859", "Worn Leather"),
        NamedColor("96603E", "Cinnamon Stick"),
        NamedColor("A85510", "Copper Kettle"),
        NamedColor("AC8A76", "Camel Hair"),
        NamedColor("C57F53", "Baked Clay"),
        NamedColor("DC7119", "Pumpkin Spice"),
        NamedColor("CFB09E", "Desert Sand"),
        NamedColor("E6A781", "Peach Nectar"),
        NamedColor("FC9C5E", "Mango Sorbet"),
        NamedColor("E8D3C6", "Oat Milk"),
        NamedColor("FCCCB0", "Peach Cream"),
        NamedColor("FFEADE", "Apricot Mist"),
        NamedColor("FD8010", "Tangerine Zest"),
        NamedColor("D9653B", "Burnt Ember"),
        NamedColor("362C1D", "Dark Roast"),
        NamedColor("3F2903", "Molasses Brown"),
        NamedColor("564B3D", "Walnut Shell"),
        NamedColor("5F4929", "Tobacco Leaf"),
        NamedColor("684508", "Antique Bronze"),
        NamedColor("7B6C59", "Taupe Stone"),
        NamedColor("87693E", "Brass Button"),
        NamedColor("936411", "Amber Resin"),
        NamedColor("A28F76", "Latte Foam"),
        NamedColor("B18B54", "Honey Oak"),
        NamedColor("C1851A", "Harvest Gold"),
        NamedColor("CAB395", "Biscuit Tan"),
        NamedColor("DEAE6A", "Honey Butter"),
        NamedColor("F1A723", "Marigold Bloom"),
        NamedColor("E8D4BA", "Parchment Paper"),
        NamedColor("FCCF92", "Apricot Glaze"),
        NamedColor("FFEBD2", "Soft Custard"),
        NamedColor("FDAD14", "Sunlit Amber"),
        NamedColor("1B1601", "Black Olive"),
        NamedColor("362E03", "Tarnished Brass"),
        NamedColor("514D3D", "Lichen Rock"),
        NamedColor("554D2A", "Olive Grove"),
        NamedColor("5A4D08", "Mustard Seed"),
        NamedColor("746F59", "Weathered Stone"),
        NamedColor("7A6F3E", "Olive Branch"),
        NamedColor("806E11", "Old Gold"),
        NamedColor("999376", "Dusty Khaki"),
        NamedColor("A09354", "Olive Oil"),
        NamedColor("A8921A", "Mustard Pot"),
        NamedColor("BFB895", "Pampas Grass"),
        NamedColor("C9B86B", "Straw Hat"),
        NamedColor("D2B723", "Honey Mustard"),
        NamedColor("E4D8A1", "Chamomile Tea"),
        NamedColor("F5D73F", "Sunflower Field"),
        NamedColor("FFF0AA", "Lemon Sorbet"),
        NamedColor("FEDC1A", "Egg Yolk"),
        NamedColor("FFF41F", "Lemon Drop"),
        NamedColor("2C301E", "Moss Shadow"),
        NamedColor("2A3203", "Swamp Moss"),
        NamedColor("4B503D", "Army Canvas"),
        NamedColor("49522A", "Mossy Log"),
        NamedColor("475408", "Dill Pickle"),
        NamedColor("6B7259", "Sage Brush"),
        NamedColor("69763F", "Olive Leaf"),
        NamedColor("667811", "Avocado Skin"),
        NamedColor("8E9777", "Thyme Sprig"),
        NamedColor("8A9B54", "Split Pea"),
        NamedColor("879F1A", "Pear Skin"),
        NamedColor("B2BD95", "Celery Stalk"),
        NamedColor("AEC26B", "Pistachio Nut"),
        NamedColor("AAC724", "Lime Zest"),
        NamedColor("D0E0A2", "Matcha Latte"),
        NamedColor("C8E940", "Spring Bud"),
        NamedColor("E0FF72", "Lime Sherbet"),
        NamedColor("DAFF1D", "Electric Lime"),
        NamedColor("021D02", "Midnight Pine"),
        NamedColor("20341E", "Spruce Shadow"),
        NamedColor("043903", "Jungle Canopy"),
        NamedColor("40533E", "Mossy Stone"),
        NamedColor("2D592A", "Fern Frond"),
        NamedColor("0B5E09", "Pine Needle"),
        NamedColor("5C775A", "Sage Leaf"),
        NamedColor("437F3F", "Basil Leaf"),
        NamedColor("148612", "Clover Field"),
        NamedColor("7A9D77", "Eucalyptus Leaf"),
        NamedColor("5BA755", "Garden Pea"),
        NamedColor("1EB01B", "Lush Meadow"),
        NamedColor("9AC596", "Pale Fern"),
        NamedColor("73D16C", "Spring Meadow"),
        NamedColor("29DC24", "Fresh Grass"),
        NamedColor("B0EAAA", "Mint Julep"),
        NamedColor("68FC61", "Neon Leaf"),
        NamedColor("CCFFC7", "Mint Frost"),
        NamedColor("1CFE19", "Laser Green"),
        NamedColor("20322A", "Pine Forest"),
        NamedColor("043726", "Emerald Depths"),
        NamedColor("405249", "Juniper Stone"),
        NamedColor("2E5746", "Bottle Glass"),
        NamedColor("0B5B41", "Deep Jade"),
        NamedColor("5D756A", "Smoky Sage"),
        NamedColor("447C64", "Jade Stone"),
        NamedColor("15825F", "Emerald Cut"),
        NamedColor("7B9B8C", "Celadon Glaze"),
        NamedColor("5BA385", "Jade Garden"),
        NamedColor("1FAB7E", "Malachite Gem"),
        NamedColor("9BC2B0", "Sea Glass"),
        NamedColor("74CCA7", "Mint Leaf"),
        NamedColor("29D69E", "Fresh Spearmint"),
        NamedColor("AAE8CB", "Seafoam Crest"),
        NamedColor("48F9BC", "Electric Mint"),
        NamedColor("C1FFE2", "Mint Whisper"),
        NamedColor("1EFEBB", "Bright Jade"),
        NamedColor("021B19", "Midnight Lagoon"),
        NamedColor("203230", "Teal Shadow"),
        NamedColor("043632", "Deep Lagoon"),
        NamedColor("40514F", "Storm Teal"),
        NamedColor("2E5551", "Harbor Teal"),
        NamedColor("0B5954", "Peacock Feather"),
        NamedColor("5C7471", "Tidepool Grey"),
        NamedColor("447A75", "Verdigris Patina"),
        NamedColor("157F78", "Teal Lagoon"),
        NamedColor("7B9996", "Misty Harbor"),
        NamedColor("5BA19A", "Ocean Wave"),
        NamedColor("1FA79E", "Turquoise Bay"),
        NamedColor("9BC0BC", "Sea Mist"),
        NamedColor("74C9C1", "Lagoon Water"),
        NamedColor("29D2C6", "Caribbean Sea"),
        NamedColor("A9E5DE", "Aqua Haze"),
        NamedColor("48F4E7", "Electric Aqua"),
        NamedColor("B7FFF7", "Glacier Ice"),
        NamedColor("1FFEF0", "Aqua Flash"),
        NamedColor("04343B", "Deep Sea"),
        NamedColor("2D545B", "Petrol Blue"),
        NamedColor("0B5762", "Ocean Depth"),
        NamedColor("5C7378", "Stormy Sea"),
        NamedColor("437881", "Blue Spruce"),
        NamedColor("147C8B", "Kingfisher Wing"),
        NamedColor("7B989E", "Harbor Fog"),
        NamedColor("5B9EAA", "Ocean Mist"),
        NamedColor("1EA4B7", "Tropical Lagoon"),
        NamedColor("9ABFC6", "Glacier Lake"),
        NamedColor("73C6D5", "Pool Water"),
        NamedColor("29CDE4", "Cyan Splash"),
        NamedColor("B7E0E8", "Frosted Glass"),
        NamedColor("83EAFC", "Ice Blue"),
        NamedColor("CEF7FF", "Arctic Mist"),
        NamedColor("1BE3FD", "Electric Cyan"),
        NamedColor("1F303A", "Harbor Night"),
        NamedColor("033246", "Deep Marine"),
        NamedColor("3F5059", "Rain Slate"),
        NamedColor("2D5266", "Storm Blue"),
        NamedColor("0A5472", "Deep Azure"),
        NamedColor("5C727F", "Blue Pewter"),
        NamedColor("437690", "Worn Denim"),
        NamedColor("1478A1", "Cerulean Sea"),
        NamedColor("7A97A7", "Blue Smoke"),
        NamedColor("5A9BBD", "Clear Sky"),
        NamedColor("1E9FD3", "Summer Sky"),
        NamedColor("9EBDCE", "Cloudy Sky"),
        NamedColor("7FC1E5", "Baby Blue"),
        NamedColor("51C5FC", "Bluebird Wing"),
        NamedColor("C6DBE8", "Winter Sky"),
        NamedColor("ADE0FC", "Morning Sky"),
        NamedColor("DDF2FF", "Ice Crystal"),
        NamedColor("15BDFD", "Vivid Azure"),
        NamedColor("021631", "Midnight Navy"),
        NamedColor("1E2F44", "Night Sky"),
        NamedColor("032D5C", "Deep Navy"),
        NamedColor("3E4E64", "Blue Dusk"),
        NamedColor("2A4E7B", "Admiral Coat"),
        NamedColor("094C92", "Deep Cobalt"),
        NamedColor("5A708E", "Twilight Blue"),
        NamedColor("3F70AD", "Cobalt Blue"),
        NamedColor("116DCE", "Sapphire Gem"),
        NamedColor("7C94B4", "Blue Heron"),
        NamedColor("6095D7", "Hydrangea Bloom"),
        NamedColor("3B92FA", "Brilliant Blue"),
        NamedColor("A9B9CE", "Blue Mist"),
        NamedColor("99BAE5", "Bluebell Field"),
        NamedColor("87BAFC", "Lupin Blue"),
        NamedColor("C0DAFC", "Powder Sky"),
        NamedColor("0B85FD", "Vivid Cobalt"),
        NamedColor("0000FF", "Electric Blue"),
        NamedColor("0A0AA8", "Royal Sapphire"),
        NamedColor("1848D4", "Lapis Lazuli"),
        NamedColor("100547", "Deep Indigo"),
        NamedColor("252857", "Indigo Night"),
        NamedColor("240882", "Deep Ultramarine"),
        NamedColor("434877", "Dusky Indigo"),
        NamedColor("3D3BA2", "Royal Indigo"),
        NamedColor("3E14CD", "Electric Indigo"),
        NamedColor("636A9C", "Dusk Iris"),
        NamedColor("5B60CA", "Blue Iris"),
        NamedColor("574AF8", "Vivid Indigo"),
        NamedColor("8990B4", "Periwinkle Haze"),
        NamedColor("818BD7", "Periwinkle Bloom"),
        NamedColor("7B83FA", "Hyacinth Blue"),
        NamedColor("B2B6CE", "Lavender Ash"),
        NamedColor("ACB4E5", "Periwinkle Mist"),
        NamedColor("A6B1FC", "Lilac Sky"),
        NamedColor("D3D6E8", "Moonlit Frost"),
        NamedColor("CED5FC", "Periwinkle Cloud"),
        NamedColor("4D12FC", "Ultramarine Glow"),
        NamedColor("1E033A", "Midnight Violet"),
        NamedColor("34244C", "Aubergine Skin"),
        NamedColor("3C066C", "Imperial Violet"),
        NamedColor("53446C", "Dusky Violet"),
        NamedColor("5A358C", "Deep Amethyst"),
        NamedColor("6310AC", "Violet Velvet"),
        NamedColor("76639A", "Lavender Dusk"),
        NamedColor("804EC5", "Amethyst Crystal"),
        NamedColor("8C1BF1", "Electric Violet"),
        NamedColor("988AB4", "Dusty Lilac"),
        NamedColor("9F7ED7", "Lilac Bloom"),
        NamedColor("A76CFA", "Ultraviolet Glow"),
        NamedColor("BBB2CE", "Lilac Ash"),
        NamedColor("BFACE5", "Soft Lavender"),
        NamedColor("C4A4FC", "Lavender Field"),
        NamedColor("DAD4E8", "Lilac Frost"),
        NamedColor("DDCFFC", "Lavender Cloud"),
        NamedColor("F1EBFF", "Lilac Whisper"),
        NamedColor("910FFB", "Vivid Violet"),
        NamedColor("27032C", "Black Plum"),
        NamedColor("3D2241", "Plum Shadow"),
        NamedColor("4B0554", "Deep Plum"),
        NamedColor("5D4260", "Dusky Plum"),
        NamedColor("6B3174", "Ripe Plum"),
        NamedColor("790D87", "Royal Purple"),
        NamedColor("845F89", "Mauve Smoke"),
        NamedColor("9849A4", "Grape Jelly"),
        NamedColor("AB18BE", "Magenta Velvet"),
        NamedColor("AE7FB4", "Mauve Blossom"),
        NamedColor("C861D6", "Wild Orchid"),
        NamedColor("E023F8", "Electric Orchid"),
        NamedColor("CAABCE", "Heather Mist"),
        NamedColor("DC9DE5", "Orchid Petal"),
        NamedColor("EE8AFC", "Candy Orchid"),
        NamedColor("E5CFE8", "Thistle Down"),
        NamedColor("F5C4FC", "Orchid Cream"),
        NamedColor("FCE6FF", "Orchid Whisper"),
        NamedColor("E417FD", "Neon Magenta"),
        NamedColor("2C021E", "Midnight Berry"),
        NamedColor("422134", "Blackberry Jam"),
        NamedColor("54043B", "Deep Berry"),
        NamedColor("624154", "Mulberry Dusk"),
        NamedColor("75305B", "Mulberry Wine"),
        NamedColor("870D62", "Beetroot Stain"),
        NamedColor("8C5E78", "Dusty Berry"),
        NamedColor("A64781", "Berry Smoothie"),
        NamedColor("BD178B", "Vivid Berry"),
        NamedColor("B87D9E", "Heather Rose"),
        NamedColor("D95FAA", "Pink Orchid"),
        NamedColor("F721B6", "Hot Magenta"),
        NamedColor("D0ABBF", "Pink Heather"),
        NamedColor("E79DC6", "Peony Petal"),
        NamedColor("FC8CCE", "Bubblegum Pink"),
        NamedColor("E8CFDC", "Cherry Blossom"),
        NamedColor("FCC5E3", "Cotton Candy"),
        NamedColor("FFE7F3", "Pink Whisper"),
        NamedColor("FD12B9", "Fuchsia Burst"),
        NamedColor("FF5FD8", "Pink Flamingo"),
    )

private class Oklab(
    val l: Double,
    val a: Double,
    val b: Double,
)

private const val LINEAR_THRESHOLD = 0.04045
private const val LINEAR_SLOPE = 12.92
private const val GAMMA_OFFSET = 0.055
private const val GAMMA_SCALE = 1.055
private const val GAMMA_EXPONENT = 2.4
private const val HEX_RADIX = 16
private const val RED_SHIFT = 16
private const val GREEN_SHIFT = 8
private const val CHANNEL_MASK = 0xFF
private const val CHANNEL_MAX = 255.0

private const val LMS_R_R = 0.4122214708
private const val LMS_R_G = 0.5363325363
private const val LMS_R_B = 0.0514459929
private const val LMS_G_R = 0.2119034982
private const val LMS_G_G = 0.6806995451
private const val LMS_G_B = 0.1073969566
private const val LMS_B_R = 0.0883024619
private const val LMS_B_G = 0.2817188376
private const val LMS_B_B = 0.6299787005

private const val LAB_L_L = 0.2104542553
private const val LAB_L_M = 0.7936177850
private const val LAB_L_S = 0.0040720468
private const val LAB_A_L = 1.9779984951
private const val LAB_A_M = 2.4285922050
private const val LAB_A_S = 0.4505937099
private const val LAB_B_L = 0.0259040371
private const val LAB_B_M = 0.7827717662
private const val LAB_B_S = 0.8086757660

private val namedLabs: List<Oklab> by lazy {
    namedColors.map { hexToOklab(it.hex) }
}

internal fun nearestColorName(color: Color): String {
    val target = rgbToOklab(color.red.toDouble(), color.green.toDouble(), color.blue.toDouble())
    var bestIndex = 0
    var bestDistance = Double.MAX_VALUE
    namedLabs.forEachIndexed { index, lab ->
        val dl = lab.l - target.l
        val da = lab.a - target.a
        val db = lab.b - target.b
        val distance = dl * dl + da * da + db * db
        if (distance < bestDistance) {
            bestDistance = distance
            bestIndex = index
        }
    }
    return namedColors[bestIndex].name
}

private fun hexToOklab(hex: String): Oklab {
    val rgb = hex.toInt(HEX_RADIX)
    return rgbToOklab(
        r = ((rgb shr RED_SHIFT) and CHANNEL_MASK) / CHANNEL_MAX,
        g = ((rgb shr GREEN_SHIFT) and CHANNEL_MASK) / CHANNEL_MAX,
        b = (rgb and CHANNEL_MASK) / CHANNEL_MAX,
    )
}

private fun rgbToOklab(
    r: Double,
    g: Double,
    b: Double,
): Oklab {
    val linearR = srgbToLinear(r)
    val linearG = srgbToLinear(g)
    val linearB = srgbToLinear(b)
    val long = Math.cbrt(LMS_R_R * linearR + LMS_R_G * linearG + LMS_R_B * linearB)
    val medium = Math.cbrt(LMS_G_R * linearR + LMS_G_G * linearG + LMS_G_B * linearB)
    val short = Math.cbrt(LMS_B_R * linearR + LMS_B_G * linearG + LMS_B_B * linearB)
    return Oklab(
        l = LAB_L_L * long + LAB_L_M * medium - LAB_L_S * short,
        a = LAB_A_L * long - LAB_A_M * medium + LAB_A_S * short,
        b = LAB_B_L * long + LAB_B_M * medium - LAB_B_S * short,
    )
}

private fun srgbToLinear(channel: Double): Double =
    if (channel <= LINEAR_THRESHOLD) {
        channel / LINEAR_SLOPE
    } else {
        ((channel + GAMMA_OFFSET) / GAMMA_SCALE).pow(GAMMA_EXPONENT)
    }
