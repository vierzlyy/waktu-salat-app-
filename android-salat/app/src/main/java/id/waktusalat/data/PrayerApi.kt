package id.waktusalat.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

data class CalendarResponse(val code: Int, val data: List<ApiDay>)
data class ApiDay(val timings: Map<String, String>, val date: ApiDate, val meta: ApiMeta)
data class ApiDate(val gregorian: Gregorian, val hijri: Hijri)
data class Gregorian(val date: String)
data class Hijri(val day: String, val month: HijriMonth, val year: String)
data class HijriMonth(val number: Int)
data class ApiMeta(val latitude: Double, val longitude: Double, val timezone: String)

interface PrayerApi {
    @GET("calendarByCity/{year}/{month}")
    suspend fun byCity(
        @Path("year") year: Int,
        @Path("month") month: Int,
        @Query("city") city: String,
        @Query("country") country: String = "Indonesia",
        @Query("method") method: Int = 20,
    ): CalendarResponse

    @GET("calendar/{year}/{month}")
    suspend fun byCoordinates(
        @Path("year") year: Int,
        @Path("month") month: Int,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int = 20,
    ): CalendarResponse

    companion object {
        fun create(): PrayerApi {
            val client = okhttp3.OkHttpClient.Builder()
                .connectTimeout(8, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(8, java.util.concurrent.TimeUnit.SECONDS)
                .build()
            return Retrofit.Builder()
                .baseUrl("https://api.aladhan.com/v1/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(PrayerApi::class.java)
        }
    }
}
