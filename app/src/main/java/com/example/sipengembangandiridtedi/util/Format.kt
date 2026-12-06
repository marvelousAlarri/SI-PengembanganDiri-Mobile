package com.example.sipengembangandiridtedi.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/** 2500000 -> "Rp2.500.000" */
fun Long.toRupiah(): String =
    "Rp" + NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")).format(this)

/** "Ahmad Subakti" -> "AS" */
fun String.inisial(): String =
    trim().split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }

val PRODI_MAP = linkedMapOf(
    "TRPL" to "Teknologi Rekayasa Perangkat Lunak",
    "TRE" to "Teknologi Rekayasa Elektro",
    "TRIK" to "Teknologi Rekayasa Instrumentasi dan Kontrol",
    "TRI" to "Teknologi Rekayasa Internet",
)

fun prodiLabel(code: String?): String = PRODI_MAP[code?.uppercase()] ?: (code ?: "-")

fun prodiCode(label: String): String =
    PRODI_MAP.entries.firstOrNull { it.value.equals(label, ignoreCase = true) }?.key ?: label

/** "2026-12-02T11:30:31.000000Z" -> "2 Desember 2026" */
fun formatIsoTanggal(iso: String?): String {
    if (iso.isNullOrBlank()) return "-"
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd HH:mm:ss",
        "yyyy-MM-dd",
    )
    for (p in patterns) {
        try {
            val parser = SimpleDateFormat(p, Locale.US).apply {
                if (p.endsWith("'Z'")) timeZone = TimeZone.getTimeZone("UTC")
            }
            val date = parser.parse(iso) ?: continue
            return SimpleDateFormat("d MMMM yyyy", Locale.forLanguageTag("id-ID")).format(date)
        } catch (_: Exception) {
        }
    }
    return iso
}
