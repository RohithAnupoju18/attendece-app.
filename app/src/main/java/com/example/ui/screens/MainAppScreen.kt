package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.viewmodel.ErpViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(viewModel: ErpViewModel) {
    val currentRole by viewModel.currentRole.collectAsState()
    val profile by viewModel.profile.collectAsState()
    val context = LocalContext.current

    var selectedTab by remember { mutableStateOf("Home") }
    var showProfileSheet by remember { mutableStateOf(false) }

    // Navigation items
    val navigationItems = listOf(
        NavigationItem("Home", Icons.Rounded.Home, "Dashboard"),
        NavigationItem("Attendance", Icons.Rounded.CalendarMonth, "Check-In"),
        NavigationItem("Academics", Icons.Rounded.School, "Lectures"),
        NavigationItem("Services", Icons.Rounded.AutoAwesomeMosaic, "Facilities"),
        NavigationItem("CampusAI", Icons.Rounded.Psychology, "Chatbot")
    )

    Scaffold(
        topBar = {
            if (selectedTab != "Home" || currentRole != "Student") {
                CenterAlignedTopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = "Logo",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (currentRole == "Student") "CampusERP" else "Admin Portal",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                letterSpacing = 0.5.sp
                            )
                        }
                    },
                    navigationIcon = {
                        // Role Indicator Pill
                        Box(
                            modifier = Modifier
                                .padding(start = 12.dp)
                                .background(
                                    color = if (currentRole == "Student") {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = currentRole,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (currentRole == "Student") {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                }
                            )
                        }
                    },
                    actions = {
                        // Profile button
                        Box(
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .clickable { showProfileSheet = true }
                        ) {
                            AsyncImage(
                                model = profile?.photoUrl ?: "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&q=80&w=200",
                                contentDescription = "Avatar",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFFF3F3F7),
                tonalElevation = 8.dp
            ) {
                navigationItems.forEach { item ->
                    val selected = selectedTab == item.id && currentRole == "Student"
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            viewModel.switchRole("Student") // Auto revert to student view when navigating standard items
                            selectedTab = item.id
                        },
                        icon = { Icon(imageVector = item.icon, contentDescription = item.label) },
                        label = { Text(item.label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF001D36),
                            selectedTextColor = Color(0xFF001D36),
                            indicatorColor = Color(0xFFD8E2FF),
                            unselectedIconColor = Color(0xFF1B1B1F).copy(alpha = 0.6f),
                            unselectedTextColor = Color(0xFF1B1B1F).copy(alpha = 0.6f)
                        )
                    )
                }

                // If role is Admin, add an Admin Navigation Item in bottom bar dynamically!
                if (currentRole != "Student") {
                    NavigationBarItem(
                        selected = selectedTab == "Admin",
                        onClick = { selectedTab = "Admin" },
                        icon = { Icon(imageVector = Icons.Rounded.AdminPanelSettings, contentDescription = "Admin") },
                        label = { Text("Admin Console", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF001D36),
                            selectedTextColor = Color(0xFF001D36),
                            indicatorColor = Color(0xFFD8E2FF),
                            unselectedIconColor = Color(0xFF1B1B1F).copy(alpha = 0.6f),
                            unselectedTextColor = Color(0xFF1B1B1F).copy(alpha = 0.6f)
                        )
                    )
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Screen router
            AnimatedContent(
                targetState = if (currentRole != "Student" && selectedTab == "Admin") "Admin" else selectedTab,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "ScreenTransition"
            ) { target ->
                when (target) {
                    "Home" -> DashboardScreen(
                        viewModel = viewModel,
                        onNavigateToTab = { selectedTab = it },
                        onOpenProfile = { showProfileSheet = true }
                    )
                    "Attendance" -> AttendanceScreen(viewModel = viewModel)
                    "Academics" -> AcademicsScreen(viewModel = viewModel)
                    "Services" -> ServicesScreen(viewModel = viewModel)
                    "CampusAI" -> ChatScreen(viewModel = viewModel)
                    "Admin" -> AdminScreen(viewModel = viewModel)
                    "Clubs" -> ClubsTabScreen(viewModel = viewModel)
                    else -> DashboardScreen(
                        viewModel = viewModel,
                        onNavigateToTab = { selectedTab = it },
                        onOpenProfile = { showProfileSheet = true }
                    )
                }
            }
        }
    }

    // Modal Profile Drawer Sheet
    if (showProfileSheet && profile != null) {
        val student = profile!!
        ModalBottomSheet(
            onDismissRequest = { showProfileSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                // Header details inside sheet
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            AsyncImage(
                                model = student.photoUrl,
                                contentDescription = "Student Photo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = student.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${student.branch} • ${student.semester}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Text(
                            text = student.email,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Switch Role Panel
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Switch User Role Access:",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        viewModel.switchRole("Student")
                                        selectedTab = "Home"
                                        Toast.makeText(context, "Switched to Student view", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (currentRole == "Student") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Student", color = if (currentRole == "Student") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                                }

                                Button(
                                    onClick = {
                                        viewModel.switchRole("HOD/Admin")
                                        selectedTab = "Admin"
                                        Toast.makeText(context, "Switched to High-Fidelity Administrative view", Toast.LENGTH_SHORT).show()
                                        showProfileSheet = false
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (currentRole != "Student") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("HOD / Admin", color = if (currentRole != "Student") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }

                // Shortcut Actions
                item {
                    Text(
                        text = "Campus Directories",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    selectedTab = "Clubs"
                                    showProfileSheet = false
                                },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Rounded.Festival, contentDescription = "Clubs", tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Student Clubs", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    // Open placement tab inside academics screen/shortcut
                                    viewModel.switchRole("Student")
                                    selectedTab = "Clubs" // Placed in the combined screen!
                                    showProfileSheet = false
                                },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Rounded.Work, contentDescription = "Placements", tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Placements Board", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Personal Details Drawer Locker
                item {
                    Text(
                        text = "Personal Information & Credentials",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            InfoRow(label = "Parents Name", value = student.parentsName)
                            InfoRow(label = "Home Address", value = student.address)
                            InfoRow(label = "Emergency Contact", value = student.emergencyContact)
                        }
                    }
                }

                item {
                    Text(
                        text = "Academic Credentials Locker",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            InfoRow(label = "Aadhaar Card ID", value = student.aadhaar)
                            InfoRow(label = "PAN Card ID", value = student.pan)
                            InfoRow(label = "Curriculum Vitae (CV)", value = student.resumeUrl)
                            InfoRow(label = "Verified Skills", value = student.skills)
                            InfoRow(label = "Key Achievements", value = student.achievements)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ClubsTabScreen(viewModel: ErpViewModel) {
    // Uses the pre-made ClubsPlacementScreen inside a dedicated tab router to avoid compile duplication
    ClubsPlacementScreen(viewModel = viewModel)
}

@Composable
fun InfoRow(label: String, value: String) {
    Column {
        Text(
            text = label.uppercase(),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
    }
}

data class NavigationItem(val id: String, val icon: ImageVector, val label: String)
