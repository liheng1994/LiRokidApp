package com.liheng.lirokidapp.dataBeans.selfView

class RelativeLayoutProps {
    var id: String = ""
        set(value) {
            field = if (value.matches(Regex("[a-zA-Z0-9_]+"))) {
                value
            } else {
                throw IllegalArgumentException("id must be a valid identifier")
            }
        }
    var layout_width: String = "match_parent"
        set(value) {
            field = if (value == "match_parent" || value == "wrap_content" || value.endsWith("dp")) {
                value
            } else if (value.matches(Regex("\\d+"))) {
                "${value}dp"
            } else {
                throw IllegalArgumentException("layout_width must be 'match_parent', 'wrap_content', or a value ending with 'dp'")
            }
        }
    var layout_height: String = "match_parent"
        set(value) {
            field = if (value == "match_parent" || value == "wrap_content" || value.endsWith("dp")) {
                value
            } else if (value.matches(Regex("\\d+"))) {
                "${value}dp"
            } else {
                throw IllegalArgumentException("layout_height must be 'match_parent', 'wrap_content', or a value ending with 'dp'")
            }
        }
    var paddingStart: String? = null
        set(value) {
            field = if (value == null || value.endsWith("dp")) value else if (value.matches(Regex("\\d+"))) "${value}dp" else throw IllegalArgumentException("paddingStart must be null or a value ending with 'dp'")
        }
    var paddingEnd: String? = null
        set(value) {
            field = if (value == null || value.endsWith("dp")) value else if (value.matches(Regex("\\d+"))) "${value}dp" else throw IllegalArgumentException("paddingEnd must be null or a value ending with 'dp'")
        }
    var paddingTop: String? = null
        set(value) {
            field = if (value == null || value.endsWith("dp")) value else if (value.matches(Regex("\\d+"))) "${value}dp" else throw IllegalArgumentException("paddingTop must be null or a value ending with 'dp'")
        }
    var paddingBottom: String? = null
        set(value) {
            field = if (value == null || value.endsWith("dp")) value else if (value.matches(Regex("\\d+"))) "${value}dp" else throw IllegalArgumentException("paddingBottom must be null or a value ending with 'dp'")
        }
    var backgroundColor: String? = null
        set(value) {
            field = if (value == null) value else processColorValue(value)
        }

    var marginStart: String? = null
        set(value) {
            field = if (value == null || value.endsWith("dp")) value else if (value.matches(Regex("\\d+"))) "${value}dp" else throw IllegalArgumentException("marginStart must be null or a value ending with 'dp'")
        }
    var marginEnd: String? = null
        set(value) {
            field = if (value == null || value.endsWith("dp")) value else if (value.matches(Regex("\\d+"))) "${value}dp" else throw IllegalArgumentException("marginEnd must be null or a value ending with 'dp'")
        }
    var marginTop: String? = null
        set(value) {
            field = if (value == null || value.endsWith("dp")) value else if (value.matches(Regex("\\d+"))) "${value}dp" else throw IllegalArgumentException("marginTop must be null or a value ending with 'dp'")
        }
    var marginBottom: String? = null
        set(value) {
            field = if (value == null || value.endsWith("dp")) value else if (value.matches(Regex("\\d+"))) "${value}dp" else throw IllegalArgumentException("marginBottom must be null or a value ending with 'dp'")
        }
    var layout_toStartOf: String? = null
        set(value) {
            field = if (value == null || value.matches(Regex("[a-zA-Z0-9_]+"))) value else throw IllegalArgumentException("layout_toStartOf must be null or a valid identifier")
        }
    var layout_toEndOf: String? = null
        set(value) {
            field = if (value == null || value.matches(Regex("[a-zA-Z0-9_]+"))) value else throw IllegalArgumentException("layout_toEndOf must be null or a valid identifier")
        }
    var layout_above: String? = null
        set(value) {
            field = if (value == null || value.matches(Regex("[a-zA-Z0-9_]+"))) value else throw IllegalArgumentException("layout_above must be null or a valid identifier")
        }
    var layout_below: String? = null
        set(value) {
            field = if (value == null || value.matches(Regex("[a-zA-Z0-9_]+"))) value else throw IllegalArgumentException("layout_below must be null or a valid identifier")
        }
    var layout_alignBaseLine: String? = null
        set(value) {
            field = if (value == null || value.matches(Regex("[a-zA-Z0-9_]+"))) value else throw IllegalArgumentException("layout_alignBaseLine must be null or a valid identifier")
        }
    var layout_alignStart: String? = null
        set(value) {
            field = if (value == null || value.matches(Regex("[a-zA-Z0-9_]+"))) value else throw IllegalArgumentException("layout_alignStart must be null or a valid identifier")
        }
    var layout_alignEnd: String? = null
        set(value) {
            field = if (value == null || value.matches(Regex("[a-zA-Z0-9_]+"))) value else throw IllegalArgumentException("layout_alignEnd must be null or a valid identifier")
        }
    var layout_alignTop: String? = null
        set(value) {
            field = if (value == null || value.matches(Regex("[a-zA-Z0-9_]+"))) value else throw IllegalArgumentException("layout_alignTop must be null or a valid identifier")
        }
    var layout_alignBottom: String? = null
        set(value) {
            field = if (value == null || value.matches(Regex("[a-zA-Z0-9_]+"))) value else throw IllegalArgumentException("layout_alignBottom must be null or a valid identifier")
        }

    var layout_aliginParentStart: String? = null
        set(value) {
            field = if (value == null || value.equals("true", ignoreCase = true) || value.equals("false", ignoreCase = true)) value?.lowercase() else throw IllegalArgumentException("layout_aliginParentStart must be null or a valid boolean")
        }
    var layout_aliginParentEnd: String? = null
        set(value) {
            field = if (value == null || value.equals("true", ignoreCase = true) || value.equals("false", ignoreCase = true)) value?.lowercase() else throw IllegalArgumentException("layout_aliginParentEnd must be null or a valid boolean")
        }
    var layout_aliginParentTop: String? = null
        set(value) {
            field = if (value == null || value.equals("true", ignoreCase = true) || value.equals("false", ignoreCase = true)) value?.lowercase() else throw IllegalArgumentException("layout_aliginParentTop must be null or a valid boolean")
        }
    var layout_aliginParentBottom: String? = null
        set(value) {
            field = if (value == null || value.equals("true", ignoreCase = true) || value.equals("false", ignoreCase = true)) value?.lowercase() else throw IllegalArgumentException("layout_aliginParentBottom must be null or a valid boolean")
        }
    var layout_centerInParent: String? = null
        set(value) {
            field = if (value == null || value.equals("true", ignoreCase = true) || value.equals("false", ignoreCase = true)) value?.lowercase() else throw IllegalArgumentException("layout_centerInParent must be null or a valid boolean")
        }
    var layout_centerHorizontal: String? = null
        set(value) {
            field = if (value == null || value.equals("true", ignoreCase = true) || value.equals("false", ignoreCase = true)) value?.lowercase() else throw IllegalArgumentException("layout_centerHorizontal must be null or a valid boolean")
        }
    var layout_centerVertical: String? = null
        set(value) {
            field = if (value == null || value.equals("true", ignoreCase = true) || value.equals("false", ignoreCase = true)) value?.lowercase() else throw IllegalArgumentException("layout_centerVertical must be null or a valid boolean")
        }

    fun toJson(): String {
        if (id.isEmpty()) throw IllegalArgumentException("id can not be empty")
        val sb = StringBuilder("{")
            .append("\"id\":\"$id\"")
            .append(",\"layout_width\":\"$layout_width\"")
            .append(",\"layout_height\":\"$layout_height\"")
        if (paddingStart != null) sb.append(",\"paddingStart\":\"$paddingStart\"")
        if (paddingEnd != null) sb.append(",\"paddingEnd\":\"$paddingEnd\"")
        if (paddingTop != null) sb.append(",\"paddingTop\":\"$paddingTop\"")
        if (paddingBottom != null) sb.append(",\"paddingBottom\":\"$paddingBottom\"")
        if (backgroundColor != null) sb.append(",\"backgroundColor\":\"$backgroundColor\"")
        if (marginStart != null) sb.append(",\"marginStart\":\"$marginStart\"")
        if (marginEnd != null) sb.append(",\"marginEnd\":\"$marginEnd\"")
        if (marginTop != null) sb.append(",\"marginTop\":\"$marginTop\"")
        if (marginBottom != null) sb.append(",\"marginBottom\":\"$marginBottom\"")
        if (layout_toStartOf != null) sb.append(",\"layout_toStartOf\":\"$layout_toStartOf\"")
        if (layout_toEndOf != null) sb.append(",\"layout_toEndOf\":\"$layout_toEndOf\"")
        if (layout_above != null) sb.append(",\"layout_above\":\"$layout_above\"")
        if (layout_below != null) sb.append(",\"layout_below\":\"$layout_below\"")
        if (layout_alignBaseLine != null) sb.append(",\"layout_alignBaseLine\":\"$layout_alignBaseLine\"")
        if (layout_alignStart != null) sb.append(",\"layout_alignStart\":\"$layout_alignStart\"")
        if (layout_alignEnd != null) sb.append(",\"layout_alignEnd\":\"$layout_alignEnd\"")
        if (layout_alignTop != null) sb.append(",\"layout_alignTop\":\"$layout_alignTop\"")
        if (layout_alignBottom != null) sb.append(",\"layout_alignBottom\":\"$layout_alignBottom\"")
        if (layout_aliginParentStart != null) sb.append(",\"layout_aliginParentStart\":\"$layout_aliginParentStart\"")
        if (layout_aliginParentEnd != null) sb.append(",\"layout_aliginParentEnd\":\"$layout_aliginParentEnd\"")
        if (layout_aliginParentTop != null) sb.append(",\"layout_aliginParentTop\":\"$layout_aliginParentTop\"")
        if (layout_aliginParentBottom != null) sb.append(",\"layout_aliginParentBottom\":\"$layout_aliginParentBottom\"")
        if (layout_centerInParent != null) sb.append(",\"layout_centerInParent\":\"$layout_centerInParent\"")
        if (layout_centerHorizontal != null) sb.append(",\"layout_centerHorizontal\":\"$layout_centerHorizontal\"")
        if (layout_centerVertical != null) sb.append(",\"layout_centerVertical\":\"$layout_centerVertical\"")
        sb.append("}")
        return sb.toString()
    }
}
