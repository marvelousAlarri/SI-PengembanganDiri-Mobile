package com.example.sipengembangandiridtedi.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.sipengembangandiridtedi.data.Pengajuan
import com.example.sipengembangandiridtedi.data.StatusPengajuan
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DraftPengajuan(
    val id: Int,
    val categoryId: Int,
    val kategoriNama: String,
    val nominal: Long,
    val deskripsi: String,
    val suratUri: String?,
    val buktiUris: List<String>,
    val updatedAt: String,
) {
    fun toPengajuan(): Pengajuan = Pengajuan(
        id = id,
        judul = kategoriNama.ifBlank { "Draf Pengajuan" },
        kategori = kategoriNama,
        tanggal = updatedAt,
        nominalDiajukan = nominal,
        nominalDisetujui = null,
        deskripsi = deskripsi,
        status = StatusPengajuan.DIPERIKSA,
    )
}

/**
 * Penyimpanan data internal berbasis SQLite untuk draf pengajuan lokal (offline-ready).
 */
class DraftDbHelper(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_DRAFTS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_CATEGORY_ID INTEGER NOT NULL,
                $COL_KATEGORI_NAMA TEXT NOT NULL,
                $COL_NOMINAL INTEGER NOT NULL,
                $COL_DESKRIPSI TEXT NOT NULL,
                $COL_SURAT_URI TEXT,
                $COL_BUKTI_URIS TEXT NOT NULL,
                $COL_UPDATED_AT TEXT NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_DRAFTS")
        onCreate(db)
    }

    fun insertDraft(
        categoryId: Int,
        kategoriNama: String,
        nominal: Long,
        deskripsi: String,
        suratUri: String?,
        buktiUris: List<String>,
    ): Long {
        val values = ContentValues().apply {
            put(COL_CATEGORY_ID, categoryId)
            put(COL_KATEGORI_NAMA, kategoriNama)
            put(COL_NOMINAL, nominal)
            put(COL_DESKRIPSI, deskripsi)
            put(COL_SURAT_URI, suratUri)
            put(COL_BUKTI_URIS, buktiUris.joinToString(URI_SEPARATOR))
            put(COL_UPDATED_AT, nowFormatted())
        }
        return writableDatabase.insert(TABLE_DRAFTS, null, values)
    }

    fun updateDraft(
        id: Int,
        categoryId: Int,
        kategoriNama: String,
        nominal: Long,
        deskripsi: String,
        suratUri: String?,
        buktiUris: List<String>,
    ): Int {
        val values = ContentValues().apply {
            put(COL_CATEGORY_ID, categoryId)
            put(COL_KATEGORI_NAMA, kategoriNama)
            put(COL_NOMINAL, nominal)
            put(COL_DESKRIPSI, deskripsi)
            put(COL_SURAT_URI, suratUri)
            put(COL_BUKTI_URIS, buktiUris.joinToString(URI_SEPARATOR))
            put(COL_UPDATED_AT, nowFormatted())
        }
        return writableDatabase.update(TABLE_DRAFTS, values, "$COL_ID = ?", arrayOf(id.toString()))
    }

    fun getAllDrafts(): List<DraftPengajuan> {
        val list = mutableListOf<DraftPengajuan>()
        val cursor = readableDatabase.query(
            TABLE_DRAFTS,
            null,
            null,
            null,
            null,
            null,
            "$COL_ID DESC"
        )
        cursor.use {
            while (it.moveToNext()) {
                val rawBukti = it.getString(it.getColumnIndexOrThrow(COL_BUKTI_URIS)) ?: ""
                list.add(
                    DraftPengajuan(
                        id = it.getInt(it.getColumnIndexOrThrow(COL_ID)),
                        categoryId = it.getInt(it.getColumnIndexOrThrow(COL_CATEGORY_ID)),
                        kategoriNama = it.getString(it.getColumnIndexOrThrow(COL_KATEGORI_NAMA)),
                        nominal = it.getLong(it.getColumnIndexOrThrow(COL_NOMINAL)),
                        deskripsi = it.getString(it.getColumnIndexOrThrow(COL_DESKRIPSI)),
                        suratUri = it.getString(it.getColumnIndexOrThrow(COL_SURAT_URI)),
                        buktiUris = if (rawBukti.isBlank()) emptyList() else rawBukti.split(URI_SEPARATOR),
                        updatedAt = it.getString(it.getColumnIndexOrThrow(COL_UPDATED_AT)),
                    )
                )
            }
        }
        return list
    }

    fun getDraftById(id: Int): DraftPengajuan? {
        val cursor = readableDatabase.query(
            TABLE_DRAFTS,
            null,
            "$COL_ID = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        )
        cursor.use {
            if (it.moveToFirst()) {
                val rawBukti = it.getString(it.getColumnIndexOrThrow(COL_BUKTI_URIS)) ?: ""
                return DraftPengajuan(
                    id = it.getInt(it.getColumnIndexOrThrow(COL_ID)),
                    categoryId = it.getInt(it.getColumnIndexOrThrow(COL_CATEGORY_ID)),
                    kategoriNama = it.getString(it.getColumnIndexOrThrow(COL_KATEGORI_NAMA)),
                    nominal = it.getLong(it.getColumnIndexOrThrow(COL_NOMINAL)),
                    deskripsi = it.getString(it.getColumnIndexOrThrow(COL_DESKRIPSI)),
                    suratUri = it.getString(it.getColumnIndexOrThrow(COL_SURAT_URI)),
                    buktiUris = if (rawBukti.isBlank()) emptyList() else rawBukti.split(URI_SEPARATOR),
                    updatedAt = it.getString(it.getColumnIndexOrThrow(COL_UPDATED_AT)),
                )
            }
        }
        return null
    }

    fun deleteDraft(id: Int): Int {
        return writableDatabase.delete(TABLE_DRAFTS, "$COL_ID = ?", arrayOf(id.toString()))
    }

    private fun nowFormatted(): String =
        SimpleDateFormat("d MMMM yyyy", Locale.forLanguageTag("id-ID")).format(Date())

    companion object {
        private const val DB_NAME = "dtedi_local.db"
        private const val DB_VERSION = 1
        private const val TABLE_DRAFTS = "draft_pengajuan"

        private const val COL_ID = "id"
        private const val COL_CATEGORY_ID = "category_id"
        private const val COL_KATEGORI_NAMA = "kategori_nama"
        private const val COL_NOMINAL = "nominal"
        private const val COL_DESKRIPSI = "deskripsi"
        private const val COL_SURAT_URI = "surat_uri"
        private const val COL_BUKTI_URIS = "bukti_uris"
        private const val COL_UPDATED_AT = "updated_at"

        private const val URI_SEPARATOR = "|"
    }
}
