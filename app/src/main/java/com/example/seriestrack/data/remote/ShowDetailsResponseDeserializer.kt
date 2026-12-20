package com.example.seriestrack.data.remote

import com.example.seriestrack.data.model.ShowDetails
import com.example.seriestrack.data.model.ShowDetailsResponse
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import java.lang.reflect.Type

// Pour une série inconnue, l'API renvoie {"tvShow": []} au lieu d'un objet
// On renvoie alors tvShow = null pour éviter une erreur de Gson
class ShowDetailsResponseDeserializer : JsonDeserializer<ShowDetailsResponse> {

    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext,
    ): ShowDetailsResponse {
        val tvShow = json.takeIf { it.isJsonObject }?.asJsonObject?.get("tvShow")
        val details: ShowDetails? = if (tvShow != null && tvShow.isJsonObject) {
            context.deserialize(tvShow, ShowDetails::class.java)
        } else {
            null
        }
        return ShowDetailsResponse(details)
    }
}
