package com.kelaskita.app.data.remote

import com.kelaskita.app.data.model.ApiResponse
import com.kelaskita.app.data.model.AppConfig
import com.kelaskita.app.data.model.ChangePasswordRequest
import com.kelaskita.app.data.model.HasilUjian
import com.kelaskita.app.data.model.JadwalData
import com.kelaskita.app.data.model.LoginData
import com.kelaskita.app.data.model.LoginRequest
import com.kelaskita.app.data.model.Modul
import com.kelaskita.app.data.model.RekapNilai
import com.kelaskita.app.data.model.SubmitUjianRequest
import com.kelaskita.app.data.model.Tugas
import com.kelaskita.app.data.model.Ujian
import com.kelaskita.app.data.model.UjianDetail
import com.kelaskita.app.data.model.User
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

/** Endpoint REST di https://elearning.smkwijaya.sch.id/api/ */
interface ApiService {

    @POST("login.php")
    suspend fun login(@Body body: LoginRequest): ApiResponse<LoginData>

    @POST("logout.php")
    suspend fun logout(): ApiResponse<Any>

    @GET("config.php")
    suspend fun config(): ApiResponse<AppConfig>

    /** mode = today | week */
    @GET("jadwal.php")
    suspend fun jadwal(@Query("mode") mode: String): ApiResponse<JadwalData>

    @GET("modul.php")
    suspend fun modul(): ApiResponse<List<Modul>>

    @GET("tugas.php")
    suspend fun tugas(): ApiResponse<List<Tugas>>

    @Multipart
    @POST("tugas_upload.php")
    suspend fun uploadTugas(
        @Part("tugas_id") tugasId: RequestBody,
        @Part("catatan") catatan: RequestBody,
        @Part foto: MultipartBody.Part
    ): ApiResponse<Any>

    /** tipe = harian | cbt */
    @GET("ujian.php")
    suspend fun ujian(@Query("tipe") tipe: String): ApiResponse<List<Ujian>>

    @GET("ujian_soal.php")
    suspend fun ujianSoal(@Query("id") id: Int): ApiResponse<UjianDetail>

    @POST("ujian_submit.php")
    suspend fun submitUjian(@Body body: SubmitUjianRequest): ApiResponse<HasilUjian>

    @GET("nilai.php")
    suspend fun nilai(): ApiResponse<RekapNilai>

    @GET("profile.php")
    suspend fun profile(): ApiResponse<User>

    @Multipart
    @POST("profile_update.php")
    suspend fun updateProfile(
        @Part("tagline") tagline: RequestBody,
        @Part foto: MultipartBody.Part?
    ): ApiResponse<User>

    @POST("password.php")
    suspend fun changePassword(@Body body: ChangePasswordRequest): ApiResponse<Any>
}
