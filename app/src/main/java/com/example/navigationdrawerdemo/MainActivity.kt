package com.example.navigationdrawerdemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.navigationdrawerdemo.ui.theme.NavigationDrawerDemoTheme
import kotlinx.coroutines.launch

// ─────────────────────────────────────────────
// Modèles de données
// ─────────────────────────────────────────────

data class NavItem(val label: String, val icon: ImageVector, val route: String)

sealed class Screen(val route: String) {
    object Fragment1 : Screen("fragment1")
    object Fragment2 : Screen("fragment2")
    object ListFragment : Screen("list")
}

// ─────────────────────────────────────────────
// Activity principale
// ─────────────────────────────────────────────

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NavigationDrawerDemoTheme {
                NavigationDrawerApp()
            }
        }
    }
}

// ─────────────────────────────────────────────
// Application principale
// ─────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavigationDrawerApp() {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Fragment1) }

    val navItems = listOf(
        NavItem("Fragment 1", Icons.Default.Home, Screen.Fragment1.route),
        NavItem("Fragment 2", Icons.Default.Settings, Screen.Fragment2.route),
        NavItem("Liste", Icons.Default.List, Screen.ListFragment.route)
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawerContent(
                navItems = navItems,
                currentRoute = currentScreen.route,
                onItemClick = { route ->
                    currentScreen = when (route) {
                        Screen.Fragment1.route -> Screen.Fragment1
                        Screen.Fragment2.route -> Screen.Fragment2
                        else -> Screen.ListFragment
                    }
                    scope.launch { drawerState.close() }
                }
            )
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = when (currentScreen) {
                                is Screen.Fragment1 -> "Fragment 1"
                                is Screen.Fragment2 -> "Fragment 2"
                                is Screen.ListFragment -> "Liste des éléments"
                            },
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Ouvrir le menu")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        ) { innerPadding ->
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    (fadeIn() + slideInHorizontally { it / 4 }) togetherWith
                            (fadeOut() + slideOutHorizontally { -it / 4 })
                },
                modifier = Modifier.padding(innerPadding),
                label = "screen_transition"
            ) { screen ->
                when (screen) {
                    is Screen.Fragment1 -> Fragment1Screen()
                    is Screen.Fragment2 -> Fragment2Screen()
                    is Screen.ListFragment -> ListScreen()
                }
            }
        }
    }
}

// ─────────────────────────────────────────────
// Contenu du Drawer
// ─────────────────────────────────────────────

@Composable
fun AppDrawerContent(
    navItems: List<NavItem>,
    currentRoute: String,
    onItemClick: (String) -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.surface
    ) {
        Spacer(Modifier.height(24.dp))

        // En-tête du drawer
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Navigation Demo",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Sélectionnez un écran",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(16.dp))
        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(Modifier.height(8.dp))

        // Éléments de navigation
        navItems.forEach { item ->
            NavigationDrawerItem(
                label = { Text(item.label, fontWeight = FontWeight.Medium) },
                selected = currentRoute == item.route,
                onClick = { onItemClick(item.route) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    }
}

// ─────────────────────────────────────────────
// Écran Fragment 1 — Rose
// ─────────────────────────────────────────────

@Composable
fun Fragment1Screen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8BBD0)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Home,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = Color(0xFFAD1457)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Fragment 1",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF880E4F)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Écran d'accueil de l'application",
                fontSize = 15.sp,
                color = Color(0xFFAD1457)
            )
        }
    }
}

// ─────────────────────────────────────────────
// Écran Fragment 2 — Bleu
// ─────────────────────────────────────────────

@Composable
fun Fragment2Screen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF3F51B5)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = Color(0xFFE8EAF6)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Fragment 2",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Paramètres et configuration",
                fontSize = 15.sp,
                color = Color(0xFFC5CAE9)
            )
        }
    }
}

// ─────────────────────────────────────────────
// Écran Liste (remplace FragmentList + ItemFragment)
// ─────────────────────────────────────────────

@Composable
fun ListScreen() {
    val items = (1..10).map { "Élément $it" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(vertical = 8.dp, horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(items) { index, item ->
            ListItemCard(number = index + 1, content = item)
        }
    }
}

@Composable
fun ListItemCard(number: Int, content: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Badge numéro
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = number.toString(),
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
            Spacer(Modifier.width(16.dp))
            Text(
                text = content,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ─────────────────────────────────────────────
// Prévisualisation
// ─────────────────────────────────────────────

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AppPreview() {
    NavigationDrawerDemoTheme {
        NavigationDrawerApp()
    }
}