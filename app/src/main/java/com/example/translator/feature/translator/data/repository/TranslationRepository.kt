package com.example.translator.feature.translator.data.repository

import TranslationDao
import TranslationEntity
import kotlinx.coroutines.flow.Flow

class TranslationRepository(private val dao: TranslationDao) {

    val history: Flow<List<TranslationEntity>> = dao.getAllTranslations()
    suspend fun saveTranslation(entity: TranslationEntity) {
        dao.insertTranslation(entity)
    }
}
