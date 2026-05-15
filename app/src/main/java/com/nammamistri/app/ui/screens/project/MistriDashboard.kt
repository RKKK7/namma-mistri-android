package com.nammamistri.app.ui.screens.project

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammamistri.app.ui.theme.EarthBrown
import com.nammamistri.app.ui.theme.Saffron

data class DashboardTile(
    val label: String,
    val icon: ImageVector,
    val color: Color,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MistriDashboard(
    projectId: String,
    projectName: String,
    onNavigateToMaterials: (String) -> Unit,
    onNavigateToCalculator: (String) -> Unit,
    onNavigateToLabor: (String) -> Unit,
    onNavigateToPhotos: (String) -> Unit,
    onBack: () -> Unit
) {
    val tiles = listOf(
        DashboardTile("Material Calculator", Icons.Default.Calculate,           Saffron,              { onNavigateToCalculator(projectId) }),
        DashboardTile("Labor Diary",         Icons.Default.People,              EarthBrown,           { onNavigateToLabor(projectId) }),
        DashboardTile("Site Photos",         Icons.Default.PhotoCamera,         Color(0xFF1565C0),    { onNavigateToPhotos(projectId) }),
        DashboardTile("Material Price List", Icons.Default.FormatListBulleted,  Color(0xFF2E7D32),    { onNavigateToMaterials(projectId) }),
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(projectName, fontWeight = FontWeight.Bold, color = Saffron)
                        Text("Mistri Dashboard", fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) }
                }
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(tiles) { tile -> DashboardTileCard(tile) }
        }
    }
}

@Composable
fun DashboardTileCard(tile: DashboardTile) {
    ElevatedCard(
        onClick = tile.onClick,
        modifier = Modifier.fillMaxWidth().aspectRatio(1f),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = tile.icon,
                contentDescription = null,
                tint = tile.color,
                modifier = Modifier.size(48.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = tile.label,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
    }
}