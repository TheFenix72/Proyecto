package com.example.rutasdeviaje.data

import android.content.Context
import com.example.rutasdeviaje.model.RouteEntry
import org.json.JSONArray
import org.json.JSONObject

/**
 * Repositori de persistència interna (filesDir). Desa i llegeix el diari
 * de rutes en un fitxer JSON privat de l'aplicació.
 */
class DiaryRepository(private val context: Context) {

    private val file = java.io.File(context.filesDir, "diari_viatges.json")

    fun loadRoutes(): List<RouteEntry> {
        if (!file.exists()) return emptyList()
        return try {
            val text = file.readText()
            val array = JSONArray(text)
            (0 until array.length()).map { i ->
                val o = array.getJSONObject(i)
                RouteEntry(
                    id = o.optString("id"),
                    routeName = o.optString("routeName"),
                    destination = o.optString("destination"),
                    difficulty = o.optString("difficulty"),
                    estimatedBudget = o.optDouble("estimatedBudget"),
                    date = o.optString("date"),
                    isSolo = o.optBoolean("isSolo"),
                    notes = o.optString("notes")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveRoutes(routes: List<RouteEntry>) {
        val array = JSONArray()
        routes.forEach { r ->
            val o = JSONObject()
            o.put("id", r.id)
            o.put("routeName", r.routeName)
            o.put("destination", r.destination)
            o.put("difficulty", r.difficulty)
            o.put("estimatedBudget", r.estimatedBudget)
            o.put("date", r.date)
            o.put("isSolo", r.isSolo)
            o.put("notes", r.notes)
            array.put(o)
        }
        file.writeText(array.toString(2))
    }
}
