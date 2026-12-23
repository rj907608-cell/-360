package com.example.data

import android.content.Context
import androidx.room.withTransaction
import com.example.util.ArabicTextNormalizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * Reads hama_security_directory.json from app/src/main/assets and populates
 * the Room database on first launch inside a single atomic transaction.
 */
object JsonDirectoryPrepopulator {
    private const val ASSET_FILE = "hama_security_directory.json"

    suspend fun populateIfNeeded(context: Context, database: AlDalilDatabase) {
        withContext(Dispatchers.IO) {
            val dao = database.directoryDao()
            if (dao.countDirectorates() > 0) return@withContext

            val jsonText = context.assets.open(ASSET_FILE).bufferedReader(Charsets.UTF_8).use {
                it.readText()
            }
            val root = JSONObject(jsonText)
            val directoratesArray = root.getJSONArray("directorates")

            database.withTransaction {
                if (dao.countDirectorates() > 0) return@withTransaction

                for (i in 0 until directoratesArray.length()) {
                    val dirObj = directoratesArray.getJSONObject(i)
                    val dirKey = dirObj.optString("id", "dir_$i").trim()
                    val dirName = dirObj.getString("name").trim()

                    val dirId = dao.insertDirectorate(
                        DirectorateEntity(
                            externalKey = dirKey,
                            name = dirName,
                            normalizedName = ArabicTextNormalizer.normalize(dirName),
                            isManual = false
                        )
                    )

                    val stationsArray = dirObj.optJSONArray("stations") ?: continue
                    for (j in 0 until stationsArray.length()) {
                        val stObj = stationsArray.getJSONObject(j)
                        val stKey = stObj.optString("id", "${dirKey}_st_$j").trim()
                        val stName = stObj.getString("name").trim()
                        val stType = stObj.optString("type", "قسم / مخفر").trim()

                        val stId = dao.insertStation(
                            StationEntity(
                                directorateId = dirId,
                                externalKey = stKey,
                                name = stName,
                                normalizedName = ArabicTextNormalizer.normalize(stName),
                                type = stType,
                                isManual = false
                            )
                        )

                        val areasArray = stObj.optJSONArray("areas") ?: continue
                        val seenNormalized = HashSet<String>()
                        val areaEntities = ArrayList<AreaEntity>(areasArray.length())
                        for (k in 0 until areasArray.length()) {
                            val areaName = areasArray.getString(k).trim()
                            if (areaName.isEmpty()) continue
                            val norm = ArabicTextNormalizer.normalize(areaName)
                            if (seenNormalized.add(norm)) {
                                areaEntities.add(
                                    AreaEntity(
                                        stationId = stId,
                                        name = areaName,
                                        normalizedName = norm,
                                        isManual = false
                                    )
                                )
                            }
                        }
                        if (areaEntities.isNotEmpty()) {
                            dao.insertAreas(areaEntities)
                        }
                    }
                }
            }
        }
    }
}
