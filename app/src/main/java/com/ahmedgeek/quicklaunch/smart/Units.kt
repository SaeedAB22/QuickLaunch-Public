package com.ahmedgeek.quicklaunch.smart

import java.math.BigDecimal
import com.ahmedgeek.quicklaunch.smart.Units.Dimension.*
import java.math.MathContext
import java.math.RoundingMode

internal object Units {
    enum class Dimension { LENGTH, AREA, VOLUME, MASS, TEMPERATURE, SPEED, PRESSURE, ENERGY, POWER, STORAGE, FLOW, GAS, DENSITY, FORCE, TORQUE, DURATION }
    data class UnitDef(
        val dimension: Dimension, val code: String, val scale: BigDecimal,
        val terms: List<String>, val offset: BigDecimal,
    ) {
        val arabic get() = terms.last()
        val english get() = terms.first()
    }

    private val mc = MathContext.DECIMAL128
    private fun n(value: String) = value.toBigDecimal()
    private fun ratio(a: String, b: String) = n(a).divide(n(b), mc).toPlainString()
    private fun unit(d: Dimension, code: String, scale: String, names: String, offset: String = "0") =
        UnitDef(d, code, n(scale), names.split('|'), n(offset))
    private fun table(d: Dimension, entries: String) = entries.trim().lines().map {
        val (code, scale, names) = it.trim().split(';', limit = 3)
        unit(d, code, scale, names)
    }

    val definitions = run {
        table(LENGTH, """
            mm;0.001;millimeter|millimetre|ملليمتر|مليمتر
            cm;0.01;centimeter|centimetre|سنتيمتر
            m;1;meter|metre|متر
            km;1000;kilometer|kilometre|كيلومتر
            in;0.0254;inch|inches|بوصة|إنش
            ft;0.3048;foot|feet|قدم
            yd;0.9144;yard|ياردة
            mi;1609.344;mile|ميل
            nmi;1852;nautical mile|ميل بحري
        """) + table(AREA, """
            mm²;0.000001;square millimeter|mm2|mm^2|مليمتر مربع
            cm²;0.0001;square centimeter|cm2|cm^2|سنتيمتر مربع
            m²;1;square meter|square metre|m2|m^2|متر مربع
            km²;1000000;square kilometer|km2|km^2|كيلومتر مربع
            in²;0.00064516;square inch|square inches|in2|in^2|بوصة مربعة
            ft²;0.09290304;square foot|square feet|ft2|ft^2|قدم مربع
            yd²;0.83612736;square yard|yd2|yd^2|ياردة مربعة
            ac;4046.8564224;acre|أكر
            ha;10000;hectare|هكتار
        """) + table(VOLUME, """
            mL;0.001;milliliter|millilitre|ملليلتر|مليلتر
            L;1;liter|litre|لتر
            m³;1000;cubic meter|cubic metre|m3|m^3|متر مكعب
            cm³;0.001;cubic centimeter|cm3|cm^3|سنتيمتر مكعب
            in³;0.016387064;cubic inch|cubic inches|in3|in^3|بوصة مكعبة
            ft³;28.316846592;cubic foot|cubic feet|ft3|ft^3|قدم مكعب
            US gal;3.785411784;us gallon|gallon us|جالون أمريكي|غالون أمريكي
            imp gal;4.54609;imperial gallon|uk gallon|جالون إمبراطوري
            US fl oz;0.0295735295625;us fluid ounce|أونصة سائلة أمريكية
            imp fl oz;0.0284130625;imperial fluid ounce|أونصة سائلة إمبراطورية
            US qt;0.946352946;us quart|كوارت أمريكي
            imp qt;1.1365225;imperial quart|كوارت إمبراطوري
            US pt;0.473176473;us pint|باينت أمريكي
            imp pt;0.56826125;imperial pint|باينت إمبراطوري
            bbl;158.987294928;oil barrel|barrel|برميل
        """) + table(MASS, """
            mg;0.000001;milligram|مليغرام
            g;0.001;gram|غرام|جرام
            kg;1;kilogram|كيلوغرام|كيلوجرام
            t;1000;metric tonne|tonne|metric ton|طن متري
            lb;0.45359237;pound|رطل
            oz;0.028349523125;ounce|أونصة
            US ton;907.18474;us short ton|short ton|طن أمريكي قصير
            imp ton;1016.0469088;imperial long ton|long ton|طن إمبراطوري طويل
        """) + listOf(
            unit(TEMPERATURE,"°C","1","degree celsius|celsius|c|℃|درجة مئوية|مئوية","273.15"),
            unit(TEMPERATURE,"°F",ratio("5","9"),"degree fahrenheit|fahrenheit|f|℉|درجة فهرنهايت|فهرنهايت",ratio("459.67","1")),
            unit(TEMPERATURE,"K","1","kelvin|كلفن"),
        ) + table(SPEED, """
            m/s;1;meter per second|metres per second|متر في الثانية
            km/h;${ratio("1000","3600")};kilometer per hour|kilometers per hour|kph|كيلومتر في الساعة
            mph;0.44704;mile per hour|miles per hour|mi/h|ميل في الساعة
            ft/s;0.3048;foot per second|feet per second|قدم في الثانية
            kn;${ratio("1852","3600")};knot|kt|عقدة
        """) + table(PRESSURE, """
            Pa;1;pascal|باسكال
            kPa;1000;kilopascal|كيلوباسكال
            MPa;1000000;megapascal|ميغاباسكال
            bar;100000;بار
            mbar;100;millibar|مليبار
            psi;${ratio("4.4482216152605","0.00064516")};pound per square inch|رطل لكل بوصة مربعة
            atm;101325;standard atmosphere|atmosphere|ضغط جوي معياري
            Torr;${ratio("101325","760")};تور
        """) + table(ENERGY, """
            J;1;joule|جول
            kJ;1000;kilojoule|كيلوجول
            MJ;1000000;megajoule|ميغاجول
            cal;4.184;calorie|سعرة
            kcal;4184;kilocalorie|كيلو سعرة
            Wh;3600;watt-hour|watt hour|واط ساعة
            kWh;3600000;kilowatt-hour|kilowatt hour|كيلوواط ساعة
            BTU;1055.05585262;btu it|british thermal unit|وحدة حرارية بريطانية
        """) + table(POWER, """
            W;1;watt|واط
            kW;1000;kilowatt|كيلوواط
            MW;1000000;megawatt|ميغاواط
            hp;745.69987158227022;mechanical horsepower|horsepower|حصان ميكانيكي
        """) + table(STORAGE, """
            B;1;byte|بايت
            KB;1000;kilobyte|كيلوبايت
            MB;1000000;megabyte|ميغابايت
            GB;1000000000;gigabyte|غيغابايت
            TB;1000000000000;terabyte|تيرابايت
            KiB;1024;kibibyte|كيبيبايت
            MiB;1048576;mebibyte|ميبيبايت
            GiB;1073741824;gibibyte|غيبيبايت
            TiB;1099511627776;tebibyte|تيبيبايت
        """) + table(FLOW, """
            gpm;3.785411784;us gallons per minute|us gal/min|جالون أمريكي في الدقيقة
            bpm;158.987294928;barrels per minute|bbl/min|برميل في الدقيقة
            bbl/day;${ratio("158.987294928","1440")};barrels per day|bbl/d|برميل في اليوم
            L/min;1;liters per minute|litres per minute|لتر في الدقيقة
            m³/h;${ratio("1000","60")};m3/h|m^3/h|cubic meters per hour|متر مكعب في الساعة
        """) + table(GAS, """
            SCF;1;standard cubic foot|standard cubic feet|قدم مكعب قياسي
            MCF;1000;thousand standard cubic feet|ألف قدم مكعب قياسي
            MMSCF;1000000;million standard cubic feet|مليون قدم مكعب قياسي
        """) + table(DENSITY, """
            ppg;${ratio("0.45359237","0.003785411784")};pounds per us gallon|رطل لكل جالون أمريكي
            kg/m³;1;kg/m3|kg/m^3|kilograms per cubic meter|كيلوغرام لكل متر مكعب
            g/cm³;1000;g/cm3|g/cm^3|grams per cubic centimeter|غرام لكل سنتيمتر مكعب
        """) + table(FORCE, """
            lbf;4.4482216152605;pound-force|pound force|رطل قوة
            N;1;newton|نيوتن
            kN;1000;kilonewton|كيلونيوتن
        """) + table(TORQUE, """
            N·m;1;Nm|N m|N*m|newton-meter|newton metre|newton meter|نيوتن متر
            lbf·ft;1.3558179483314004;lb-ft|lbf-ft|lbf ft|pound-force foot|رطل قوة قدم
        """) + table(DURATION, """
            ms;0.001;millisecond|مللي ثانية
            s;1;sec|second|ثانية|ثوان
            min;60;minute|دقيقة|دقائق
            h;3600;hr|hour|ساعة|ساعات
            d;86400;day|يوم|أيام
            wk;604800;week|أسبوع|أسابيع
        """)
    }

    private val spaces = Regex("\\s+")
    private fun key(s: String) = CurrencyQueries.searchKey(s).replace(spaces, " ")
        .replace(Regex("\\s*([/²³^·])\\s*"), "$1")
    private val strict = setOf("B", "KB", "MB", "GB", "TB", "KiB", "MiB", "GiB", "TiB", "MW", "MPa", "MJ", "Nm", "N·m", "kN")
    private val exact = definitions.associateBy { it.code } + mapOf("Nm" to definitions.first { it.code == "N·m" })
    private val aliases = buildMap<String, UnitDef> {
        for (u in definitions) {
            for (term in u.terms) if (term !in strict) {
                put(key(term), u)
                if (term.all { it.isLetter() || it in " -" } && term.first().isLowerCase() && term.first() in 'a'..'z') {
                    put(key(term + "s"), u)
                }
            }
            if (u.code !in strict) put(key(u.code), u)
        }
    }
    fun find(raw: String): UnitDef? {
        val text = raw.trim()
        if (text == "kB") return exact["KB"]
        exact[text]?.let { return it }
        if (text in setOf("nm", "mW", "mPa", "mJ", "ML", "mWh", "mW·h") || text.matches(Regex("[kKMGT]?b"))) return null
        return aliases[key(text)]
    }
    fun compatible(dimension: Dimension) = definitions.filter { it.dimension == dimension }
    fun id(code: String) = exact[code]
    fun default(source: UnitDef): UnitDef {
        val preferred = when (source.dimension) {
            Dimension.LENGTH -> listOf("m","ft"); Dimension.AREA -> listOf("m²","ft²")
            Dimension.VOLUME -> listOf("L","US gal"); Dimension.MASS -> listOf("kg","lb")
            Dimension.TEMPERATURE -> listOf("°C","°F"); Dimension.SPEED -> listOf("km/h","mph")
            Dimension.PRESSURE -> listOf("bar","psi"); Dimension.ENERGY -> listOf("kJ","BTU")
            Dimension.POWER -> listOf("kW","hp"); Dimension.STORAGE -> listOf("MB","GB")
            Dimension.FLOW -> listOf("L/min","gpm"); Dimension.GAS -> listOf("SCF","MCF")
            Dimension.DENSITY -> listOf("kg/m³","ppg"); Dimension.FORCE -> listOf("N","lbf")
            Dimension.TORQUE -> listOf("N·m","lbf·ft"); Dimension.DURATION -> listOf("min","h")
        }
        return exact.getValue(preferred.first { it != source.code })
    }
    fun convert(value: BigDecimal, source: UnitDef, target: UnitDef): BigDecimal? {
        if (source.dimension != target.dimension || value.precision() > 34 || value.scale() !in -31..75 || value.precision() - value.scale() > 31) return null
        if (source.dimension == Dimension.TEMPERATURE && value < source.offset.negate()) return null
        if (source == target) return value
        val shifted = value.add(source.offset)
        val base = if (source.code == "°F") shifted.multiply(n("5")).divide(n("9"), mc)
            else shifted.multiply(source.scale, mc)
        val result = if (target.code == "°F") base.multiply(n("9")).divide(n("5"), mc)
            else base.divide(target.scale, mc)
        return result.subtract(target.offset, mc)
    }
    fun format(value: BigDecimal): String {
        // Round only at presentation. Keep very large and very small values readable.
        val rounded = value.round(MathContext(12, RoundingMode.HALF_EVEN)).stripTrailingZeros()
        return if (rounded.signum() != 0 && rounded.precision() - rounded.scale() !in -5..16) {
            rounded.toEngineeringString()
        } else rounded.toPlainString()
    }
}
