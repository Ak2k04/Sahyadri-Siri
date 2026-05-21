package com.sahyadrisiri.app.ui.wiki

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahyadrisiri.app.data.local.WikiArticleEntity
import com.sahyadrisiri.app.data.local.WikiDao
import com.sahyadrisiri.app.data.local.WikiSeeder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WikiUiState(
    val articles: List<WikiArticleEntity> = emptyList(),
    val filteredArticles: List<WikiArticleEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val selectedArticle: WikiArticleEntity? = null,
    val isLoading: Boolean = true,
    val selectedLanguage: String = "en" // "en" or "kn"
)

@HiltViewModel
class WikiViewModel @Inject constructor(
    private val wikiDao: WikiDao,
    private val wikiSeeder: WikiSeeder
) : ViewModel() {

    private val _uiState = MutableStateFlow(WikiUiState())
    val uiState: StateFlow<WikiUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            // Seed articles on first launch
            wikiSeeder.seedIfEmpty()

            // Observe all articles
            wikiDao.getAllArticles().collect { articles ->
                _uiState.update {
                    it.copy(
                        articles = articles,
                        filteredArticles = filterArticles(articles, it.searchQuery, it.selectedCategory),
                        isLoading = false
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                filteredArticles = filterArticles(state.articles, query, state.selectedCategory)
            )
        }
    }

    fun onCategorySelected(category: String?) {
        _uiState.update { state ->
            val newCategory = if (state.selectedCategory == category) null else category
            state.copy(
                selectedCategory = newCategory,
                filteredArticles = filterArticles(state.articles, state.searchQuery, newCategory)
            )
        }
    }

    fun onArticleSelected(article: WikiArticleEntity) {
        _uiState.update { it.copy(selectedArticle = article) }
    }

    fun onArticleDismissed() {
        _uiState.update { it.copy(selectedArticle = null) }
    }

    fun onLanguageSelected(language: String) {
        _uiState.update { it.copy(selectedLanguage = language) }
    }

    private fun filterArticles(
        articles: List<WikiArticleEntity>,
        query: String,
        category: String?
    ): List<WikiArticleEntity> {
        return articles.filter { article ->
            val matchesCategory = category == null || article.category == category
            val matchesQuery = query.isBlank() ||
                    article.title.contains(query, ignoreCase = true) ||
                    article.titleKannada.contains(query, ignoreCase = true) ||
                    article.body.contains(query, ignoreCase = true) ||
                    article.bodyKannada.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }
}
