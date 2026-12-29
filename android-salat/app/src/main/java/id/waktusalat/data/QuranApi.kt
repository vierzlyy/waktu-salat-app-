package id.waktusalat.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

data class QuranListResponse(val code: Int, val message: String, val data: List<SurahItem>)
data class SurahItem(
    val nomor: Int,
    val nama: String,
    val namaLatin: String,
    val jumlahAyat: Int,
    val tempatTurun: String,
    val arti: String
)

data class QuranDetailResponse(val code: Int, val message: String, val data: SurahDetailData)
data class SurahDetailData(
    val nomor: Int,
    val nama: String,
    val namaLatin: String,
    val jumlahAyat: Int,
    val tempatTurun: String,
    val arti: String,
    val ayat: List<AyatItem>
)
data class AyatItem(
    val nomorAyat: Int,
    val teksArab: String,
    val teksLatin: String,
    val teksIndonesia: String
)

interface QuranApi {
    @GET("surat")
    suspend fun getSurahList(): QuranListResponse

    @GET("surat/{nomor}")
    suspend fun getSurahDetail(@Path("nomor") nomor: Int): QuranDetailResponse

    companion object {
        fun create(): QuranApi {
            val client = okhttp3.OkHttpClient.Builder()
                .connectTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
                .build()
            return Retrofit.Builder()
                .baseUrl("https://equran.id/api/v2/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(QuranApi::class.java)
        }
    }
}
