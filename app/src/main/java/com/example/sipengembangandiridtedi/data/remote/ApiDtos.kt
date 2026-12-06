package com.example.sipengembangandiridtedi.data.remote

import com.google.gson.annotations.SerializedName

// -------------------- Auth --------------------

data class LoginRequest(
    val email: String,
    val password: String,
)

data class RegisterRequest(
    val nama: String,
    val email: String,
    val prodi: String,
    val password: String,
    @SerializedName("password_confirmation")
    val passwordConfirmation: String,
)

data class ForgotPasswordRequest(val email: String)

data class VerifyOtpRequest(val email: String, val otp: String)

data class ResetPasswordRequest(
    val email: String,
    @SerializedName("reset_token")
    val resetToken: String,
    val password: String,
    @SerializedName("password_confirmation")
    val passwordConfirmation: String,
)

data class UserDto(
    val id: Int = 0,
    val nama: String = "",
    val email: String = "",
    val role: String? = "dosen",
    val prodi: String? = null,
    @SerializedName("total_dana")
    val totalDana: Double = 0.0,
    @SerializedName("sisa_dana")
    val sisaDana: Double = 0.0,
)

data class AuthResponse(
    val status: String? = null,
    val message: String? = null,
    val token: String = "",
    val user: UserDto,
)

data class MeResponse(
    val status: String? = null,
    val user: UserDto,
)

data class BaseMessageResponse(
    val status: String? = null,
    val message: String? = null,
)

data class VerifyOtpResponse(
    val status: String? = null,
    val message: String? = null,
    @SerializedName("reset_token")
    val resetToken: String = "",
)

// -------------------- Dashboard --------------------

data class DashboardResponse(
    val status: String? = null,
    val role: String? = null,
    val data: DashboardDataDto,
)

data class DashboardDataDto(
    val sapaan: String = "",
    @SerializedName("ringkasan_dana")
    val ringkasanDana: RingkasanDanaDto,
    @SerializedName("pengajuan_aktif")
    val pengajuanAktif: PengajuanAktifDto,
    @SerializedName("ringkasan_riwayat")
    val ringkasanRiwayat: List<RiwayatRingkasDto> = emptyList(),
    val notifikasi: List<NotifRingkasDto> = emptyList(),
)

data class RingkasanDanaDto(
    @SerializedName("total_dana_tahunan")
    val totalDanaTahunan: Double = 0.0,
    @SerializedName("dana_terpakai")
    val danaTerpakai: Double = 0.0,
    @SerializedName("persen_terpakai")
    val persenTerpakai: Int = 0,
    @SerializedName("sisa_dana")
    val sisaDana: Double = 0.0,
    @SerializedName("persen_sisa")
    val persenSisa: Int = 0,
    @SerializedName("progress_text")
    val progressText: String = "",
)

data class PengajuanAktifDto(
    val jumlah: Int = 0,
    val keterangan: String = "",
)

data class RiwayatRingkasDto(
    val id: Int,
    @SerializedName("jenis_kegiatan")
    val jenisKegiatan: String = "",
    @SerializedName("tanggal_pengajuan")
    val tanggalPengajuan: String = "",
    @SerializedName("nominal_diajukan")
    val nominalDiajukan: Double = 0.0,
    @SerializedName("status_kode")
    val statusKode: String = "",
    @SerializedName("status_label")
    val statusLabel: String = "",
)

data class NotifRingkasDto(
    val id: Int,
    val judul: String = "",
    val pesan: String = "",
    @SerializedName("is_read")
    val isRead: Boolean = false,
    @SerializedName("waktu_lalu")
    val waktuLalu: String = "",
)

// -------------------- Categories & FAQs --------------------

data class CategoryDto(
    val id: Int,
    @SerializedName("nama_kategori")
    val namaKategori: String = "",
)

data class CategoriesResponse(
    val status: String? = null,
    val data: List<CategoryDto> = emptyList(),
)

data class FaqDto(
    val id: Int,
    val pertanyaan: String = "",
    val jawaban: String = "",
)

data class FaqsResponse(
    val status: String? = null,
    val data: List<FaqDto> = emptyList(),
)

// -------------------- Submissions --------------------

data class AttachmentDto(
    val id: Int,
    @SerializedName("nama_dokumen")
    val namaDokumen: String = "",
    @SerializedName("file_path")
    val filePath: String = "",
    @SerializedName("jenis_dokumen")
    val jenisDokumen: String = "",
    @SerializedName("created_at")
    val createdAt: String? = null,
)

data class SubmissionLogDto(
    val id: Int,
    @SerializedName("status_lama")
    val statusLama: String? = null,
    @SerializedName("status_baru")
    val statusBaru: String? = null,
    @SerializedName("catatan_penolakan")
    val catatanPenolakan: String? = null,
    @SerializedName("created_at")
    val createdAt: String? = null,
    val actor: UserDto? = null,
)

data class SubmissionDto(
    val id: Int,
    @SerializedName("user_id")
    val userId: Int = 0,
    @SerializedName("category_id")
    val categoryId: Int = 0,
    @SerializedName("jumlah_dana")
    val jumlahDana: Double = 0.0,
    @SerializedName("jumlah_disetujui")
    val jumlahDisetujui: Double? = null,
    @SerializedName("tujuan_penggunaan")
    val tujuanPenggunaan: String = "",
    val status: String = "",
    @SerializedName("created_at")
    val createdAt: String? = null,
    val user: UserDto? = null,
    val category: CategoryDto? = null,
    val attachments: List<AttachmentDto> = emptyList(),
    val logs: List<SubmissionLogDto> = emptyList(),
)

data class PaginatedSubmissionsDto(
    @SerializedName("current_page")
    val currentPage: Int = 1,
    @SerializedName("last_page")
    val lastPage: Int = 1,
    val total: Int = 0,
    val data: List<SubmissionDto> = emptyList(),
)

data class SubmissionsPageResponse(
    val status: String? = null,
    val data: PaginatedSubmissionsDto,
)

data class SubmissionDetailResponse(
    val status: String? = null,
    val message: String? = null,
    val data: SubmissionDto,
)

// -------------------- Notifications --------------------

data class NotificationDto(
    val id: Int,
    @SerializedName("submission_id")
    val submissionId: Int? = null,
    val judul: String = "",
    val pesan: String = "",
    @SerializedName("is_read")
    val isRead: Boolean = false,
    @SerializedName("waktu_lalu")
    val waktuLalu: String? = null,
    val tanggal: String? = null,
)

data class PaginatedNotificationsDto(
    @SerializedName("current_page")
    val currentPage: Int = 1,
    @SerializedName("last_page")
    val lastPage: Int = 1,
    val total: Int = 0,
    val data: List<NotificationDto> = emptyList(),
)

data class NotificationPageResponse(
    val status: String? = null,
    @SerializedName("unread_count")
    val unreadCount: Int = 0,
    val data: PaginatedNotificationsDto,
)
