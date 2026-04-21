package com.gymtracker.data.repo

import com.gymtracker.data.db.dao.TemplateDao
import com.gymtracker.data.entity.TemplateEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class TemplateRepository(private val dao: TemplateDao) {

    fun observeAll(): Flow<List<TemplateEntity>> = dao.observeAll()

    suspend fun all(): List<TemplateEntity> = dao.all()

    suspend fun getById(id: String): TemplateEntity? = dao.getById(id)

    suspend fun upsert(template: TemplateEntity) = dao.upsert(template)

    suspend fun create(name: String, exerciseIds: List<String>): TemplateEntity {
        val t = TemplateEntity(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            exerciseIds = exerciseIds
        )
        dao.upsert(t)
        return t
    }

    suspend fun delete(id: String) = dao.deleteById(id)

    suspend fun replaceAll(templates: List<TemplateEntity>) {
        templates.forEach { dao.upsert(it) }
    }
}
