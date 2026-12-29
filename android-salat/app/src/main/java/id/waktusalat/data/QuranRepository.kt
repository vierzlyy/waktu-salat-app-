package id.waktusalat.data

import android.content.Context
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class LastRead(val surahNomor: Int, val surahName: String, val ayatNomor: Int)

class QuranRepository(context: Context, private val api: QuranApi = QuranApi.create()) {
    private val prefs = context.getSharedPreferences("quran_cache", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getSurahListCache(): List<SurahItem>? = runCatching {
        prefs.getString("surah_list", null)?.let {
            gson.fromJson(it, Array<SurahItem>::class.java).toList()
        }
    }.getOrNull()

    suspend fun fetchSurahList(): List<SurahItem> = withContext(Dispatchers.IO) {
        val response = api.getSurahList()
        require(response.code == 200)
        response.data.also {
            prefs.edit().putString("surah_list", gson.toJson(it)).apply()
        }
    }

    fun getSurahDetailCache(nomor: Int): SurahDetailData? = runCatching {
        prefs.getString("surah_detail_$nomor", null)?.let {
            gson.fromJson(it, SurahDetailData::class.java)
        }
    }.getOrNull()

    suspend fun fetchSurahDetail(nomor: Int): SurahDetailData = withContext(Dispatchers.IO) {
        val response = api.getSurahDetail(nomor)
        require(response.code == 200)
        response.data.also {
            prefs.edit().putString("surah_detail_$nomor", gson.toJson(it)).apply()
        }
    }

    fun getLastRead(): LastRead? = runCatching {
        prefs.getString("last_read", null)?.let {
            gson.fromJson(it, LastRead::class.java)
        }
    }.getOrNull()

    fun setLastRead(lastRead: LastRead) {
        prefs.edit().putString("last_read", gson.toJson(lastRead)).apply()
    }
}
