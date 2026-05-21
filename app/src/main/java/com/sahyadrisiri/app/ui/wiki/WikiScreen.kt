package com.sahyadrisiri.app.ui.wiki

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sahyadrisiri.app.data.local.WikiArticleEntity
import com.sahyadrisiri.app.ui.theme.SahyadriBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WikiScreen(
    viewModel: WikiViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isKn = uiState.selectedLanguage == "kn"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isKn) "ಜಲ ಮಾಹಿತಿ ಕೋಶ" else "Water Wiki") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back")
                    }
                },
                actions = {
                    // Elegant Language Switcher
                    Row(
                        modifier = Modifier.padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(alpha = 0.15f),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (!isKn) Color.White else Color.Transparent,
                                    modifier = Modifier
                                        .clickable { viewModel.onLanguageSelected("en") }
                                ) {
                                    Text(
                                        "EN",
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (!isKn) SahyadriBlue else Color.White
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isKn) Color.White else Color.Transparent,
                                    modifier = Modifier
                                        .clickable { viewModel.onLanguageSelected("kn") }
                                ) {
                                    Text(
                                        "ಕನ್ನಡ",
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isKn) SahyadriBlue else Color.White
                                    )
                                }
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SahyadriBlue,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Search bar with localized placeholder
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text(if (isKn) "ಲೇಖನಗಳನ್ನು ಹುಡುಕಿ..." else "Search articles...") },
                leadingIcon = { Icon(Icons.Outlined.Search, "Search") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Category chips
            val categories = if (isKn) {
                listOf(
                    "water_quality" to "ನೀರಿನ ಗುಣಮಟ್ಟ",
                    "ecology" to "ಪರಿಸರ ವಿಜ್ಞಾನ",
                    "how_to" to "ಹೇಗೆ ಮಾಡುವುದು",
                    "safety" to "ಸುರಕ್ಷತೆ"
                )
            } else {
                listOf(
                    "water_quality" to "Water Quality",
                    "ecology" to "Ecology",
                    "how_to" to "How To",
                    "safety" to "Safety"
                )
            }

            LazyRow(
                modifier = Modifier.padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { (key, label) ->
                    FilterChip(
                        selected = uiState.selectedCategory == key,
                        onClick = { viewModel.onCategorySelected(key) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SahyadriBlue,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = SahyadriBlue)
                }
            } else if (uiState.filteredArticles.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (isKn) "ಯಾವುದೇ ಲೇಖನಗಳು ಕಂಡುಬಂದಿಲ್ಲ" else "No articles found",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.filteredArticles) { article ->
                        WikiArticleCard(
                            article = article,
                            language = uiState.selectedLanguage,
                            onClick = { viewModel.onArticleSelected(article) }
                        )
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }

    // Article detail bottom sheet
    uiState.selectedArticle?.let { article ->
        ModalBottomSheet(
            onDismissRequest = { viewModel.onArticleDismissed() },
            sheetState = sheetState
        ) {
            ArticleDetailSheet(article = article, language = uiState.selectedLanguage)
        }
    }
}

@Composable
private fun WikiArticleCard(
    article: WikiArticleEntity,
    language: String,
    onClick: () -> Unit
) {
    val (iconBg, iconTint) = categoryColors(article.category)
    val isKn = language == "kn"

    val title = if (isKn) article.titleKannada else article.title
    val subtitle = if (isKn) article.title else article.titleKannada

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(12.dp),
                color = iconBg
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        categoryIcon(article.iconName),
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = iconBg.copy(alpha = 0.5f)
                ) {
                    Text(
                        categoryLabel(article.category, language),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = iconTint
                    )
                }
            }

            Icon(
                Icons.Outlined.ChevronRight,
                contentDescription = if (isKn) "ಓದಿ" else "Read",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ArticleDetailSheet(
    article: WikiArticleEntity,
    language: String
) {
    val isKn = language == "kn"
    val title = if (isKn) article.titleKannada else article.title
    val subtitle = if (isKn) article.title else article.titleKannada
    val body = if (isKn) article.bodyKannada else article.body
    val altBody = if (isKn) article.body else article.bodyKannada
    val altHeading = if (isKn) "Read in English" else "ಕನ್ನಡದಲ್ಲಿ ಓದಿ"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(subtitle, style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)

        HorizontalDivider()

        Text(body, style = MaterialTheme.typography.bodyMedium)

        if (altBody.isNotBlank()) {
            HorizontalDivider()
            Text(
                altHeading,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = SahyadriBlue
            )
            Text(
                altBody,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(16.dp))
    }
}

private fun categoryColors(category: String): Pair<Color, Color> = when (category) {
    "water_quality" -> Color(0xFFE3F2FD) to Color(0xFF1565C0)
    "ecology"       -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
    "how_to"        -> Color(0xFFFFF3E0) to Color(0xFFE65100)
    "safety"        -> Color(0xFFFCE4EC) to Color(0xFFC62828)
    else            -> Color(0xFFF5F5F5) to Color(0xFF616161)
}

private fun categoryLabel(category: String, language: String): String = if (language == "kn") {
    when (category) {
        "water_quality" -> "ನೀರಿನ ಗುಣಮಟ್ಟ"
        "ecology"       -> "ಪರಿಸರ ವಿಜ್ಞಾನ"
        "how_to"        -> "ಹೇಗೆ ಮಾಡುವುದು"
        "safety"        -> "ಸುರಕ್ಷತೆ"
        else            -> category
    }
} else {
    when (category) {
        "water_quality" -> "Water Quality"
        "ecology"       -> "Ecology"
        "how_to"        -> "How To"
        "safety"        -> "Safety"
        else            -> category
    }
}

private fun categoryIcon(iconName: String): ImageVector = when (iconName) {
    "water_drop"        -> Icons.Outlined.WaterDrop
    "forest"            -> Icons.Outlined.Forest
    "assignment"        -> Icons.Outlined.Assignment
    "health_and_safety" -> Icons.Outlined.HealthAndSafety
    "warning"           -> Icons.Outlined.Warning
    "smart_toy"         -> Icons.Outlined.SmartToy
    "thunderstorm"      -> Icons.Outlined.Thunderstorm
    "groups"            -> Icons.Outlined.Groups
    else                -> Icons.Outlined.Info
}
