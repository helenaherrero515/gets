package com.imposter.party.data.database

import com.imposter.party.domain.models.Category
import com.imposter.party.domain.models.WordPair

fun CategoryEntity.toDomain() = Category(id, name, isCustom)

fun WordPairEntity.toDomain() = WordPair(id, mainWord, imposterWord, categoryId, difficulty, tags, isCustom)

fun WordPair.toEntity() = WordPairEntity(id, mainWord, imposterWord, categoryId, difficulty, tags, isCustom)
