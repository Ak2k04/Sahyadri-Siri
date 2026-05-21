package com.sahyadrisiri.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WikiDao {

    @Query("SELECT * FROM wiki_articles ORDER BY category, title")
    fun getAllArticles(): Flow<List<WikiArticleEntity>>

    @Query("SELECT * FROM wiki_articles WHERE category = :category ORDER BY title")
    fun getByCategory(category: String): Flow<List<WikiArticleEntity>>

    @Query("""
        SELECT * FROM wiki_articles 
        WHERE title LIKE '%' || :query || '%' 
           OR titleKannada LIKE '%' || :query || '%'
           OR body LIKE '%' || :query || '%'
        ORDER BY title
    """)
    fun search(query: String): Flow<List<WikiArticleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(articles: List<WikiArticleEntity>)

    @Query("SELECT COUNT(*) FROM wiki_articles")
    suspend fun getCount(): Int
}
