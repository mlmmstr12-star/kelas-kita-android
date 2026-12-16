package com.kelaskita.app.data.model

import com.google.gson.annotations.SerializedName

/** Format standar seluruh respons API server Kelas Kita: { success, message, data } */
data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null
)

// ---------- Auth & Profil ----------
data class LoginRequest(val username: String, val password: String)

data class LoginData(val token: String, val user: User)

data class User(
    val id: Int,
    val nis: String,
    val name: String,
    val kelas: String?,
    @SerializedName("photo_url") val photoUrl: String?,
    val tagline: String?
)

data class ChangePasswordRequest(
    @SerializedName("old_password") val oldPassword: String,
    @SerializedName("new_password") val newPassword: String
)

// ---------- Konfigurasi aplikasi ----------
data class SchoolProfile(
    val name: String?,
    val address: String?,
    val phone: String?,
    val email: String?,
    val website: String?,
    val about: String?,
    @SerializedName("logo_url") val logoUrl: String?
)

data class AppConfig(
    @SerializedName("app_name") val appName: String?,
    @SerializedName("login_background_url") val loginBackgroundUrl: String?,
    @SerializedName("admin_whatsapp") val adminWhatsapp: String?,
    val school: SchoolProfile?
)

// ---------- Jadwal ----------
data class JadwalPelajaran(
    val id: Int,
    val hari: String,
    @SerializedName("jam_mulai") val jamMulai: String,
    @SerializedName("jam_selesai") val jamSelesai: String,
    val mapel: String,
    val guru: String?,
    val ruang: String?
)

data class JadwalPiket(
    val id: Int,
    val hari: String,
    @SerializedName("nama_siswa") val namaSiswa: String
)

data class JadwalData(
    val hari: String?,
    val pelajaran: List<JadwalPelajaran>?,
    val piket: List<JadwalPiket>?
)

// ---------- Ebook / Modul ----------
data class Modul(
    val id: Int,
    val judul: String,
    val mapel: String?,
    val deskripsi: String?,
    @SerializedName("file_url") val fileUrl: String,
    @SerializedName("file_type") val fileType: String?,
    @SerializedName("created_at") val createdAt: String?
)

// ---------- PR / Tugas ----------
data class Tugas(
    val id: Int,
    val judul: String,
    val deskripsi: String?,
    val mapel: String?,
    val deadline: String?,
    /** belum | dikirim | dinilai */
    val status: String,
    val nilai: Double?,
    @SerializedName("submission_url") val submissionUrl: String?,
    @SerializedName("submitted_at") val submittedAt: String?,
    val komentar: String?,
    val terlambat: Boolean?
)

// ---------- Ujian Harian & CBT ----------
data class Ujian(
    val id: Int,
    val judul: String,
    val mapel: String?,
    /** harian | cbt */
    val tipe: String,
    @SerializedName("durasi_menit") val durasiMenit: Int,
    @SerializedName("jumlah_soal") val jumlahSoal: Int,
    @SerializedName("sudah_dikerjakan") val sudahDikerjakan: Boolean,
    val nilai: Double?,
    val mulai: String?,
    val selesai: String?
)

data class OpsiJawaban(val key: String, val text: String)

data class Soal(
    val id: Int,
    val pertanyaan: String,
    val opsi: List<OpsiJawaban>?
)

data class UjianDetail(val ujian: Ujian, val soal: List<Soal>?)

data class SubmitUjianRequest(
    @SerializedName("ujian_id") val ujianId: Int,
    /** key = id soal, value = huruf jawaban (A-E) */
    val jawaban: Map<String, String>
)

data class HasilUjian(val nilai: Double, val benar: Int, val total: Int)

// ---------- Rekap Nilai ----------
data class NilaiItem(
    val judul: String,
    val mapel: String?,
    val tipe: String?,
    val nilai: Double?,
    val tanggal: String?
)

data class RekapNilai(
    val tugas: List<NilaiItem>?,
    val ujian: List<NilaiItem>?,
    @SerializedName("rata_rata") val rataRata: Double?
)
