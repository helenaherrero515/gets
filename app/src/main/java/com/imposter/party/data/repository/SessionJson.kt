package com.imposter.party.data.repository

import kotlinx.serialization.json.Json

/** Shared JSON config for persisted sessions. Tolerates fields added in later versions. */
internal val SessionJson = Json { ignoreUnknownKeys = true }
