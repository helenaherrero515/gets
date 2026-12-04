package com.imposter.party.data.repository

import com.imposter.party.data.database.ActiveGameDao
import com.imposter.party.data.database.ActiveGameEntity
import com.imposter.party.domain.game.GameEngine
import com.imposter.party.domain.game.GameSession
import kotlinx.serialization.SerializationException

/** Persists the in-progress game so an accidental close can resume. Never leaves the device. */
class ActiveGameRepository(private val dao: ActiveGameDao) {

    suspend fun save(session: GameSession, now: Long) {
        dao.put(ActiveGameEntity(sessionJson = SessionJson.encodeToString(GameSession.serializer(), session), updatedAt = now))
    }

    /** The saved game with any revealed card hidden again, or null if none / unreadable. */
    suspend fun load(): GameSession? {
        val json = dao.get()?.sessionJson ?: return null
        return try {
            GameEngine.hideCurrentCard(SessionJson.decodeFromString(GameSession.serializer(), json))
        } catch (e: SerializationException) {
            dao.clear()
            null
        } catch (e: IllegalArgumentException) {
            dao.clear()
            null
        }
    }

    suspend fun clear() = dao.clear()
}
