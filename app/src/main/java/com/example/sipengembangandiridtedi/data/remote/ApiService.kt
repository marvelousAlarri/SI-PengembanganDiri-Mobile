package com.example.sipengembangandiridtedi.data.remote

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // -------------------- Auth --------------------

    @POST("login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    @POST("logout")
    suspend fun logout(): BaseMessageResponse

    @GET("me")
    suspend fun me(): MeResponse

    @POST("forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): BaseMessageResponse

    @POST("verify-otp")
    suspend fun verifyOtp(@Body request: VerifyOtpRequest): VerifyOtpResponse

    @POST("reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): BaseMessageResponse

    // -------------------- Dashboard & Master --------------------

    @GET("dashboard")
    suspend fun dashboard(): DashboardResponse

    @GET("categories")
    suspend fun categories(): CategoriesResponse

    @GET("faqs")
    suspend fun faqs(@Query("search") search: String? = null): FaqsResponse

    // -------------------- Submissions (Dosen) --------------------

    @GET("submissions")
    suspend fun submissions(@Query("page") page: Int = 1): SubmissionsPageResponse

    @GET("submissions/{id}")
    suspend fun submissionDetail(@Path("id") id: Int): SubmissionDetailResponse

    @Multipart
    @POST("submissions")
    suspend fun createSubmission(
        @Part("category_id") categoryId: RequestBody,
        @Part("jumlah_dana") jumlahDana: RequestBody,
        @Part("tujuan_penggunaan") tujuanPenggunaan: RequestBody,
        @Part namaDokumen: List<MultipartBody.Part>,
        @Part lampiran: List<MultipartBody.Part>,
    ): SubmissionDetailResponse

    // Revisi menggunakan POST + _method=PUT agar multipart/form-data terbaca oleh PHP/Laravel
    @Multipart
    @POST("submissions/{id}")
    suspend fun updateSubmission(
        @Path("id") id: Int,
        @Part("_method") method: RequestBody,
        @Part("category_id") categoryId: RequestBody,
        @Part("jumlah_dana") jumlahDana: RequestBody,
        @Part("tujuan_penggunaan") tujuanPenggunaan: RequestBody,
        @Part("hapus_surat") hapusSurat: RequestBody,
        @Part hapusBukti: List<MultipartBody.Part>,
        @Part namaDokumen: List<MultipartBody.Part>,
        @Part lampiran: List<MultipartBody.Part>,
    ): SubmissionDetailResponse

    // -------------------- Notifications --------------------

    @GET("notifications")
    suspend fun notifications(@Query("page") page: Int = 1): NotificationPageResponse

    @POST("notifications/{id}/read")
    suspend fun markNotificationRead(@Path("id") id: Int): BaseMessageResponse

    @POST("notifications/read-all")
    suspend fun markAllNotificationsRead(): BaseMessageResponse
}
