package com.kelaskita.app.data.repository

import android.content.Context
import android.net.Uri
import com.google.gson.Gson
import com.kelaskita.app.data.local.SessionManager
import com.kelaskita.app.data.model.ApiResponse
import com.kelaskita.app.data.model.AppConfig
import com.kelaskita.app.data.model.ChangePasswordRequest
import com.kelaskita.app.data.model.HasilUjian
import com.kelaskita.app.data.model.JadwalData
import com.kelaskita.app.data.model.LoginRequest
import com.kelaskita.app.data.model.Modul
import com.kelaskita.app.data.model.RekapNilai
import com.kelaskita.app.data.model.SubmitUjianRequest
import com.kelaskita.app.data.model.Tugas
import com.kelaskita.app.data.model.Ujian
import com.kelaskita.app.data.model.UjianDetail
import com.kelaskita.app.data.model.User
import com.kelaskita.app.data.remote.ApiService
import com.kelaskita.app.util.ImageUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.IOException

class ApiException(message: String) : Exception(message)

/** Satu-satunya sumber data aplikasi: REST API server + sesi lokal (DataStore). */
class KelasKitaRepository(
    private val context: Context,
    private val api: ApiService,
    private val session: SessionManager
) {
    private val gson = Gson()
    private val textType = "text/plain".toMediaType()

    val tokenFlow: Flow<String?> = session.tokenFlow
    val userFlow: Flow<User?> = session.userFlow

    // ---------------- Auth ----------------
    suspend fun login(username: String, password: String): Result<User> =
        call { api.login(LoginRequest(username.trim(), password)) }
            .mapCatching { data ->
                session.saveSession(data.token, data.user)
                data.user
            }

    suspend fun logout() {
        withContext(Dispatchers.IO) { runCatching { api.logout() } }
        session.clear()
    }

    // ---------------- Data ----------------
    suspend fun config(): Result<AppConfig> = call { api.config() }

    suspend fun jadwal(mode: String): Result<JadwalData> = call { api.jadwal(mode) }

    suspend fun modul(): Result<List<Modul>> = call { api.modul() }

    suspend fun tugas(): Result<List<Tugas>> = call { api.tugas() }

    suspend fun uploadTugas(tugasId: Int, imageUri: Uri, catatan: String): Result<String> = callMessage {
        val part = imagePart("foto", imageUri)
        api.uploadTugas(tugasId.toString().toRequestBody(textType), catatan.toRequestBody(textType), part)
    }

    suspend fun ujianList(tipe: String): Result<List<Ujian>> = call { api.ujian(tipe) }

    suspend fun ujianDetail(id: Int): Result<UjianDetail> = call { api.ujianSoal(id) }

    suspend fun submitUjian(id: Int, jawaban: Map<Int, String>): Result<HasilUjian> = call {
        api.submitUjian(SubmitUjianRequest(id, jawaban.mapKeys { it.key.toString() }))
    }

    suspend fun rekapNilai(): Result<RekapNilai> = call { api.nilai() }

    suspend fun profile(): Result<User> = call { api.profile() }.onSuccess { session.saveUser(it) }

    suspend fun updateProfile(tagline: String, photo: Uri?): Result<User> = call {
        api.updateProfile(tagline.toRequestBody(textType), photo?.let { imagePart("foto", it) })
    }.onSuccess { session.saveUser(it) }

    suspend fun changePassword(old: String, new: String): Result<String> =
        callMessage { api.changePassword(ChangePasswordRequest(old, new)) }

    // ---------------- Helper ----------------
    private fun imagePart(name: String, uri: Uri): MultipartBody.Part {
        val bytes = ImageUtils.compressToJpeg(context, uri)
        return MultipartBody.Part.createFormData(
            name,
            "upload_${System.currentTimeMillis()}.jpg",
            bytes.toRequestBody("image/jpeg".toMediaType())
        )
    }

    private suspend fun <T> call(block: suspend () -> ApiResponse<T>): Result<T> =
        execute(block) { res ->
            val data = res.data
            if (res.success && data != null) Result.success(data)
            else Result.failure(ApiException(res.message ?: "Terjadi kesalahan pada server"))
        }

    private suspend fun <T> callMessage(block: suspend () -> ApiResponse<T>): Result<String> =
        execute(block) { res ->
            if (res.success) Result.success(res.message ?: "Berhasil")
            else Result.failure(ApiException(res.message ?: "Terjadi kesalahan pada server"))
        }

    private suspend fun <T, R> execute(
        block: suspend () -> ApiResponse<T>,
        map: (ApiResponse<T>) -> Result<R>
    ): Result<R> = withContext(Dispatchers.IO) {
        try {
            map(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            if (e.code() == 401 && session.cachedToken != null) session.clear() // sesi habis -> kembali ke login
            val serverMessage = runCatching {
                gson.fromJson(e.response()?.errorBody()?.string(), ApiResponse::class.java)?.message
            }.getOrNull()
            Result.failure(ApiException(serverMessage ?: "Server bermasalah (kode ${e.code()})"))
        } catch (e: IOException) {
            Result.failure(ApiException("Tidak dapat terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(ApiException(e.message ?: "Terjadi kesalahan"))
        }
    }
}
