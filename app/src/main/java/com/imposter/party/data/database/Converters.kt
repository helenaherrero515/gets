package com.imposter.party.data.database

import androidx.room.TypeConverter
import com.imposter.party.domain.models.Difficulty
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class Converters {
    @TypeConverter fun difficultyToString(value: Difficulty): String = value.name
    @TypeConverter fun stringToDifficulty(value: String): Difficulty = Difficulty.valueOf(value)

    @TypeConverter fun tagsToString(value: List<String>): String = Json.encodeToString(value)
    @TypeConverter fun stringToTags(value: String): List<String> = Json.decodeFromString(value)
}
