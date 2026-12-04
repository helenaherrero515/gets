package com.imposter.party.data.repository

import androidx.room.withTransaction
import com.imposter.party.data.database.GameHistoryEntity
import com.imposter.party.data.database.ImposterDatabase
import com.imposter.party.data.database.PlayerProfileEntity
import com.imposter.party.domain.game.GamePhase
import com.imposter.party.domain.game.GameSession
import com.imposter.party.domain.game.WordPairSelector
import com.imposter.party.domain.models.Role
import com.imposter.party.domain.models.Team
import kotlinx.coroutines.flow.Flow

class ScoreRepository(private val db: ImposterDatabase) {
    private val dao = db.scoreDao()

    fun observeLeaderboard(): Flow<List<PlayerProfileEntity>> = dao.observeLeaderboard()
    fun observeHistory(): Flow<List<GameHistoryEntity>> = dao.observeHistory()

    suspend fun recentPairIds(): List<String> = dao.recentPairIds(WordPairSelector.RECENT_WINDOW)

    /** Records a finished game in history and, if score tracking is on, updates the leaderboard. */
    suspend fun recordGame(session: GameSession, playedAt: Long) {
        val result = (session.phase as? GamePhase.Finished)?.result ?: error("game not finished")
        db.withTransaction {
            dao.insertHistory(
                GameHistoryEntity(
                    gameId = session.id,
                    playedAt = playedAt,
                    winner = result.winner.name,
                    wordPairId = session.wordPair.id,
                    mainWord = session.wordPair.mainWord,
                    clueWord = session.wordPair.clueWord,
                    playerCount = session.players.size,
                    imposterCount = session.settings.imposterCount,
                    sessionJson = SessionJson.encodeToString(GameSession.serializer(), session),
                ),
            )
            if (!session.settings.scoreTracking) return@withTransaction

            val keys = session.players.associate { it.id to it.name.trim().lowercase() }
            val existing = dao.profiles(keys.values.toList()).associateBy { it.nameKey }
            val updated = session.players.map { player ->
                val key = keys.getValue(player.id)
                val role = session.assignments.getValue(player.id).role
                val won = (result.winner == Team.CIVILIANS) == (role == Role.CIVILIAN)
                val base = existing[key] ?: PlayerProfileEntity(nameKey = key, displayName = player.name.trim())
                base.copy(
                    displayName = player.name.trim(),
                    totalPoints = base.totalPoints + (result.pointsEarned[player.id] ?: 0),
                    civilianWins = base.civilianWins + if (won && role == Role.CIVILIAN) 1 else 0,
                    imposterWins = base.imposterWins + if (won && role == Role.IMPOSTER) 1 else 0,
                    gamesPlayed = base.gamesPlayed + 1,
                )
            }
            dao.upsertProfiles(updated)
        }
    }

    /** The finished game stored with a history entry, or null if it can't be read. */
    fun decodeSession(entry: GameHistoryEntity): GameSession? =
        runCatching { SessionJson.decodeFromString(GameSession.serializer(), entry.sessionJson) }.getOrNull()

    suspend fun clearScoresAndHistory() = db.withTransaction {
        dao.clearProfiles()
        dao.clearHistory()
    }
}
