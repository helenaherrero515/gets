package com.imposter.party.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.imposter.party.data.database.ImposterDatabase
import com.imposter.party.data.repository.ActiveGameRepository
import com.imposter.party.data.repository.ScoreRepository
import com.imposter.party.data.repository.WordPairError
import com.imposter.party.data.repository.WordRepository
import com.imposter.party.data.settings.SettingsRepository
import com.imposter.party.data.words.WordSeeder
import com.imposter.party.domain.game.GameEngine
import com.imposter.party.domain.game.GamePhase
import com.imposter.party.domain.game.GameSession
import com.imposter.party.domain.models.Difficulty
import com.imposter.party.domain.models.GameSettings
import com.imposter.party.domain.models.Player
import com.imposter.party.domain.models.Role
import com.imposter.party.domain.models.WordPair
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.random.Random

/** Room, DataStore-backed seeding and repositories (issue #15, docs/testing.md#database). */
@RunWith(AndroidJUnit4::class)
class DataLayerTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private lateinit var db: ImposterDatabase
    private lateinit var settings: SettingsRepository
    private lateinit var words: WordRepository

    @Before fun setUp() = runBlocking<Unit> {
        db = Room.inMemoryDatabaseBuilder(context, ImposterDatabase::class.java).build()
        settings = SettingsRepository(context)
        settings.reset()
        words = WordRepository(db.wordDao())
    }

    @After fun tearDown() = db.close()

    private fun seeder() = WordSeeder(context.assets, db, settings)

    private fun bundledCount(): Int {
        val json = context.assets.open(WordSeeder.ASSET).bufferedReader().use { it.readText() }
        return Json.parseToJsonElement(json).jsonObject["pairs"]!!.let { (it as kotlinx.serialization.json.JsonArray).size }
    }

    private fun bundledVersion(): Int {
        val json = context.assets.open(WordSeeder.ASSET).bufferedReader().use { it.readText() }
        return Json.parseToJsonElement(json).jsonObject["version"]!!.jsonPrimitive.int
    }

    @Test fun seedsOnceAndKeepsCustomWordsOnReseed() = runBlocking<Unit> {
        seeder().ensureSeeded()
        val bundled = bundledCount()
        assertEquals(bundled, words.allPairs().size)
        assertEquals(bundledVersion(), settings.seededWordsVersion())

        val categoryId = words.createCategory("Barkada")
        assertNull(words.saveCustomPair(null, "Tita", "Chismis", categoryId, Difficulty.EASY))

        seeder().ensureSeeded() // same version: no-op
        assertEquals(bundled + 1, words.allPairs().size)

        settings.setSeededWordsVersion(0) // pretend the asset version went up
        seeder().ensureSeeded()
        assertEquals(bundled + 1, words.allPairs().size)
        assertTrue(words.allPairs().any { it.mainWord == "Tita" && it.isCustom })
    }

    @Test fun customPairCrudAndValidation() = runBlocking<Unit> {
        seeder().ensureSeeded()
        val cat = words.createCategory("Office")
        assertEquals(WordPairError.MissingWord, words.saveCustomPair(null, " ", "Desk", cat, Difficulty.NORMAL))
        assertEquals(WordPairError.SameWords, words.saveCustomPair(null, "Desk", " desk ", cat, Difficulty.NORMAL))
        assertNull(words.saveCustomPair(null, "Stapler", "Paper", cat, Difficulty.NORMAL))
        assertEquals(WordPairError.Duplicate, words.saveCustomPair(null, "stapler", "PAPER", cat, Difficulty.NORMAL))

        val pair = words.allPairs().single { it.mainWord == "Stapler" }
        assertNull(words.saveCustomPair(pair.id, "Stapler", "Clip", cat, Difficulty.HARD))
        assertEquals("Clip", words.allPairs().single { it.id == pair.id }.clueWord)

        words.deleteCustomPair(pair.id)
        assertFalse(words.allPairs().any { it.id == pair.id })

        // Built-in pairs can't be deleted through the custom path.
        val builtIn = words.allPairs().first { !it.isCustom }
        words.deleteCustomPair(builtIn.id)
        assertTrue(words.allPairs().any { it.id == builtIn.id })
    }

    @Test fun categoryRenameAndDeleteCascades() = runBlocking<Unit> {
        seeder().ensureSeeded()
        val cat = words.createCategory("Pets")
        assertTrue(words.categoryNameTaken("pets"))
        assertTrue(words.categoryNameTaken("Food")) // built-in names are taken too
        words.saveCustomPair(null, "Hamster", "Wheel", cat, Difficulty.EASY)
        words.renameCategory(cat, "Alaga")
        assertEquals("Alaga", words.observeCategories().first().single { it.id == cat }.name)

        words.deleteCategory(cat)
        assertFalse(words.observeCategories().first().any { it.id == cat })
        assertFalse(words.allPairs().any { it.mainWord == "Hamster" })

        words.deleteCategory("food") // built-in: ignored
        assertTrue(words.observeCategories().first().any { it.id == "food" })
    }

    private fun finishedGame(scoreTracking: Boolean): GameSession {
        val pair = WordPair("food-001", "Apple", "Orchard", "food", Difficulty.EASY)
        val players = listOf("Ana", "Ben", "Cy", "Dee", "Eli").mapIndexed { i, n -> Player("p$i", n) }
        var s = GameEngine.createGameSession("g-${Random.nextInt()}", players, GameSettings(scoreTracking = scoreTracking, finalGuessEnabled = false), pair, Random(4))
        while (s.phase is GamePhase.CardDistribution) s = GameEngine.hideCard(GameEngine.revealCard(s))
        val imposter = s.assignments.values.single { it.role == Role.IMPOSTER }.playerId
        val civilian = s.assignments.values.first { it.role == Role.CIVILIAN }.playerId
        s = GameEngine.startVoting(s)
        while (s.phase is GamePhase.Voting) {
            val voter = GameEngine.currentVoter(s)!!
            s = GameEngine.submitVote(s, if (voter.id == imposter) civilian else imposter)
        }
        return GameEngine.continueAfterReveal(s).also { check(it.phase is GamePhase.Finished) }
    }

    @Test fun recordGameUpdatesScoresOnlyWhenTracking() = runBlocking<Unit> {
        val scores = ScoreRepository(db)
        scores.recordGame(finishedGame(scoreTracking = true), playedAt = 1L)
        val board = scores.observeLeaderboard().first()
        assertEquals(5, board.size)
        assertEquals(4, board.count { it.civilianWins == 1 })
        assertEquals(5, board.first().totalPoints) // civilian: +2 correct vote, +3 team win

        scores.recordGame(finishedGame(scoreTracking = false), playedAt = 2L)
        assertEquals(2, scores.observeHistory().first().size)
        assertEquals(1, scores.observeLeaderboard().first().first().gamesPlayed)

        val entry = scores.observeHistory().first().first()
        assertNotNull(scores.decodeSession(entry))
        assertEquals(listOf("food-001", "food-001"), scores.recentPairIds())

        scores.clearScoresAndHistory()
        assertTrue(scores.observeLeaderboard().first().isEmpty())
        assertTrue(scores.observeHistory().first().isEmpty())
    }

    @Test fun scoresPersistAcrossReopen() = runBlocking<Unit> {
        val name = "persist-test.db"
        context.deleteDatabase(name)
        var fileDb = Room.databaseBuilder(context, ImposterDatabase::class.java, name).build()
        ScoreRepository(fileDb).recordGame(finishedGame(scoreTracking = true), playedAt = 3L)
        fileDb.close()
        fileDb = Room.databaseBuilder(context, ImposterDatabase::class.java, name).build()
        assertEquals(1, ScoreRepository(fileDb).observeHistory().first().size)
        assertEquals(5, ScoreRepository(fileDb).observeLeaderboard().first().size)
        fileDb.close()
        context.deleteDatabase(name)
    }

    @Test fun activeGameRoundTripsWithCardHiddenAndClears() = runBlocking<Unit> {
        val repo = ActiveGameRepository(db.activeGameDao())
        val pair = WordPair("x", "Apple", "Orchard", "food", Difficulty.EASY)
        val players = listOf("Ana", "Ben", "Cy").mapIndexed { i, n -> Player("p$i", n) }
        val revealed = GameEngine.revealCard(GameEngine.createGameSession("g", players, GameSettings(), pair, Random(1)))
        repo.save(revealed, now = 1L)
        val loaded = repo.load()!!
        assertEquals(GamePhase.CardDistribution(0, isRevealed = false), loaded.phase)
        assertEquals(revealed.assignments, loaded.assignments)
        repo.clear()
        assertNull(repo.load())
    }
}
