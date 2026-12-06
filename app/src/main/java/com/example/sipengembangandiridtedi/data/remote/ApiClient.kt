package com.example.sipengembangandiridtedi.data.remote

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.sipengembangandiridtedi.data.local.SessionManager
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONObject
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

object ApiClient {
    /**
     * 10.0.2.2 adalah alias localhost laptop untuk Android Emulator.
     * Jika mengetes di HP fisik (Wi-Fi sama), ganti dengan IPv4 laptop (mis. http://192.168.1.15:8000/api/).
     */
    const val BASE_URL = "http://10.0.2.2:8000/api/"

    @Volatile
    private var cachedService: ApiService? = null

    fun getService(context: Context): ApiService {
        return cachedService ?: synchronized(this) {
            cachedService ?: buildService(context.applicationContext).also { cachedService = it }
        }
    }

    private fun buildService(appContext: Context): ApiService {
        val session = SessionManager(appContext)

        val authInterceptor = Interceptor { chain ->
            val builder = chain.request().newBuilder()
                .header("Accept", "application/json")

            session.getToken()?.let { token ->
                builder.header("Authorization", "Bearer $token")
            }

            chain.proceed(builder.build())
        }

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    /** Mengambil pesan error yang rapi dari respons Laravel (422, 401, koneksi gagal, dll.). */
    fun parseError(throwable: Throwable): String {
        return when (throwable) {
            is HttpException -> {
                val raw = throwable.response()?.errorBody()?.string().orEmpty()
                try {
                    val json = JSONObject(raw)
                    val errors = json.optJSONObject("errors")
                    if (errors != null) {
                        val firstKey = errors.keys().asSequence().firstOrNull()
                        val firstMsg = firstKey?.let { errors.optJSONArray(it)?.optString(0) }
                        if (!firstMsg.isNullOrBlank()) return firstMsg
                    }
                    json.optString("message").ifBlank { "Kesalahan server (${throwable.code()})" }
                } catch (_: Exception) {
                    "Kesalahan server (${throwable.code()})"
                }
            }
            is IOException -> "Tidak dapat terhubung ke server. Pastikan server Laravel aktif dan koneksi tersedia."
            else -> throwable.message ?: "Terjadi kesalahan yang tidak diketahui."
        }
    }

    /** Mengubah Android Uri (PDF/gambar) menjadi MultipartBody.Part untuk diunggah ke Laravel. */
    fun uriToMultipart(context: Context, uri: Uri, partName: String = "lampiran[]"): MultipartBody.Part? {
        val resolver = context.contentResolver
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        val mime = resolver.getType(uri) ?: "application/pdf"
        val fileName = getFileName(context, uri)
        val body = bytes.toRequestBody(mime.toMediaTypeOrNull())
        return MultipartBody.Part.createFormData(partName, fileName, body)
    }

    fun getFileName(context: Context, uri: Uri): String {
        var name = "dokumen.pdf"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) {
                name = cursor.getString(idx) ?: name
            }
        }
        return name
    }
}
