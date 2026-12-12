package com.momentbox.app.data.repository

import com.momentbox.app.data.local.dao.CategoryDao
import com.momentbox.app.data.local.seed.CategorySeeder
import com.momentbox.app.data.mapper.toDomain
import com.momentbox.app.domain.model.Category
import com.momentbox.app.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CategoryRepositoryImpl(
    private val categoryDao: CategoryDao,
    private val clock: com.momentbox.app.core.time.Clock,
) : CategoryRepository {

    override fun observeAll(): Flow<List<Category>> =
        categoryDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: String): Category? = categoryDao.findById(id)?.toDomain()

    override suspend fun ensureSeeded() {
        if (categoryDao.count() > 0) return
        categoryDao.insertAll(CategorySeeder.defaults(clock.now()))
    }
}
