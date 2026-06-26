package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.Contact
import com.example.ui.viewmodel.ContactViewModel
import com.example.ui.viewmodel.NavTab
import com.example.ui.viewmodel.Screen

// Predefined professional avatar pool
val AVATAR_POOL = listOf(
    "https://lh3.googleusercontent.com/aida-public/AB6AXuDLheVwLrAEHCQeG86qcS-D1VlFySb3Qu7WMKHiK_LZ0DYXGRzfC4-wMo1A2ewwDT11BsZdNS-UXo384K3IAPfjk8cK06vqzVsVTWAPi6IeNJZGl0i1NYU89HPyaiTAzplFOWS3nEP2nwzMK4-4GrcD4idUH-NgQC-4nkl1dLTFhBTaw1-O2zLjrcfYKNgI9zEPzSeHuSQ4rfFbxjHZqnhwBBkiugbJeFxPKCIv7ycy_3mlSpxqAEaKARtI9QhvqRCrQD9hL7n52f9Y",
    "https://lh3.googleusercontent.com/aida-public/AB6AXuAkXw4MhRjdoU_eRxy_bgfNl0ta8bOGQyvdRWeZ7n5bICJ_QnJD1IUjPSvx7-i4GU6-JlCMgqHrU56sYheiEOsLSjywBYq_sbTeFoM5IULffON9S1fOw_dnRScriKqJK68VrQ7Xs5Bp8UweTR_vL0UyU-67ZZIF5SZfmuNqcrz4mgIm3eXbGFQHE_S_bbDU8ro5tRULWkQ_O1oSJURcRhlUyeg4oNq8bfn000rP46FWiyWaRh5FiY-FS-Yqq4rrh7FKguNwOdlPjgyI",
    "https://lh3.googleusercontent.com/aida-public/AB6AXuCA7ca-b8bkjiR3R2597uldFh-xklVYN2j-XczL1JmYq-DOOJkciSve2F40E3XYwg3Z9QEpevq5TfGQGk_6dmYnR5KmoyMuhVuB438iDz7U5fF7p1ZBpw-wr8t4a_cZCzfn6hax9l5D5qlG5oMwpgB-XCV_IzAYCypt0MJjijncK5-iJnLx-8yXM4RcfEqZJoqWlzw78ni5UbP_WCyyy1IvpiC6pjgmpwTkSZK6q0iPdPU44TEp2gBp8rXZHA23zm2zCBu3z-05H8un",
    "https://lh3.googleusercontent.com/aida-public/AB6AXuDUJXsiqr2_KODQhWHB51GR82ARGdl9n1gta9MZ4-J9KWpoJ51AkItRF0wVpXdtP05mgP5KtBQg8TawgV8C-udQb9p09lSAuupAzZG-HWfzpZjuSBjE3Jac4bqPxYY_J2s7AesY8BaXlI1V4JkVHpwMO1AcZRLErYUh8bynnjlwhWkcmP-YJpgO2KsR6HCydy0xP5aK6jvAWoMAojXw7ZFt7mfrfeLprZ1GNZd4wmcwdsbY0Yh2nDpw_3xOUj5_j2Vqr0_Jo8WTrmHe",
    "https://lh3.googleusercontent.com/aida-public/AB6AXuBJ3odTk0fCiDS9m5SW24Q9OTyu2RO5YaI_2DV0BX41Uyg5mgmNvMnyZC9eFAaVr1pSMG4nONqdmGHEpfYm0va2jEvU8FbYGTS779DzcwNu_laX80JMfP5vcz09hji6YYug7GNCr8fFKKZerbmkar1bKN8WLd5sfXyosFJvIrawqUgzPOSH_e-f-p6RPFMSgTgGySQr6g2WdEL84C2hPz5p3ReI_O4-hjD91Z22ny4QSbbsFOCfE8d0o8UEIFaKISbz85IUF4RsWeLw"
)

fun getAvatarColor(name: String): Color {
    val hash = name.hashCode()
    val colors = listOf(
        Color(0xFF2563EB), // Primary Blue
        Color(0xFF0D9488), // Teal
        Color(0xFFD97706), // Amber
        Color(0xFFDC2626), // Red
        Color(0xFF7C3AED), // Violet
        Color(0xFF059669), // Green
        Color(0xFFDB2777)  // Pink
    )
    return colors[Math.abs(hash) % colors.size]
}

@Composable
fun ContactsScreen(
    viewModel: ContactViewModel,
    modifier: Modifier = Modifier
) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val contacts by viewModel.contactsList.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (currentScreen is Screen.ContactsList) {
                BottomNavBar(
                    currentTab = currentTab,
                    onTabSelected = { viewModel.selectTab(it) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val screen = currentScreen) {
                is Screen.ContactsList -> {
                    ContactsListContent(
                        contacts = contacts,
                        searchQuery = searchQuery,
                        selectedCategory = selectedCategory,
                        currentTab = currentTab,
                        onSearchQueryChanged = { viewModel.updateSearchQuery(it) },
                        onCategorySelected = { viewModel.updateCategoryFilter(it) },
                        onContactClick = { viewModel.navigateTo(Screen.ContactDetails(it.id)) },
                        onAddContactClick = { viewModel.navigateTo(Screen.AddContact) }
                    )
                }
                is Screen.ContactDetails -> {
                    val contactState = viewModel.getContactById(screen.contactId).collectAsStateWithLifecycle()
                    contactState.value?.let { contact ->
                        ContactDetailsContent(
                            contact = contact,
                            onBackClick = { viewModel.navigateTo(Screen.ContactsList) },
                            onEditClick = { viewModel.navigateTo(Screen.EditContact(contact.id)) },
                            onDeleteClick = { viewModel.deleteContact(contact.id) },
                            onToggleFavorite = { viewModel.toggleFavorite(contact) },
                            onActionClick = { viewModel.recordContactAction(contact) }
                        )
                    } ?: Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is Screen.AddContact -> {
                    AddEditContactContent(
                        contact = null,
                        onBackClick = { viewModel.navigateTo(Screen.ContactsList) },
                        onSaveClick = { name, phone, email, company, notes, photoUrl, category ->
                            viewModel.saveContact(
                                fullName = name,
                                phoneNumber = phone,
                                emailAddress = email,
                                company = company,
                                notes = notes,
                                photoUrl = photoUrl,
                                category = category,
                                isEdit = false
                            )
                        }
                    )
                }
                is Screen.EditContact -> {
                    val contactState = viewModel.getContactById(screen.contactId).collectAsStateWithLifecycle()
                    contactState.value?.let { contact ->
                        AddEditContactContent(
                            contact = contact,
                            onBackClick = { viewModel.navigateTo(Screen.ContactDetails(contact.id)) },
                            onSaveClick = { name, phone, email, company, notes, photoUrl, category ->
                                viewModel.saveContact(
                                    fullName = name,
                                    phoneNumber = phone,
                                    emailAddress = email,
                                    company = company,
                                    notes = notes,
                                    photoUrl = photoUrl,
                                    category = category,
                                    isEdit = true,
                                    editId = contact.id
                                )
                            }
                        )
                    } ?: Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsListContent(
    contacts: List<Contact>,
    searchQuery: String,
    selectedCategory: String,
    currentTab: NavTab,
    onSearchQueryChanged: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onContactClick: (Contact) -> Unit,
    onAddContactClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Main Top Bar
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = when (currentTab) {
                            NavTab.Contacts -> "Nexus Contacts"
                            NavTab.Favorites -> "Favorites"
                            NavTab.Recent -> "Recents"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        AsyncImage(
                            model = "https://lh3.googleusercontent.com/aida-public/AB6AXuDUJXsiqr2_KODQhWHB51GR82ARGdl9n1gta9MZ4-J9KWpoJ51AkItRF0wVpXdtP05mgP5KtBQg8TawgV8C-udQb9p09lSAuupAzZG-HWfzpZjuSBjE3Jac4bqPxYY_J2s7AesY8BaXlI1V4JkVHpwMO1AcZRLErYUh8bynnjlwhWkcmP-YJpgO2KsR6HCydy0xP5aK6jvAWoMAojXw7ZFt7mfrfeLprZ1GNZd4wmcwdsbY0Yh2nDpw_3xOUj5_j2Vqr0_Jo8WTrmHe",
                            contentDescription = "User profile",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )

            // Search Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChanged,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "Search contacts",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search icon",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = {}) {
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = "Filters",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true
                )
            }

            // Category Action Chips Row (Only visible in normal Contacts Tab)
            if (currentTab is NavTab.Contacts) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val categories = listOf("All", "Work", "Family", "Friends")
                    categories.forEach { category ->
                        val isSelected = selectedCategory == category
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9999.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceContainer
                                )
                                .clickable { onCategorySelected(category) }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = category,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Contact List Grouped by First Letter
            if (contacts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBox,
                            contentDescription = "No contacts",
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.outlineVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (searchQuery.isNotEmpty()) "No search results" else "No contacts yet",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (searchQuery.isNotEmpty()) "Try clearing search" else "Tap the '+' button to add a new contact.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                val groupedContacts = contacts.groupBy {
                    it.fullName.firstOrNull()?.uppercaseChar() ?: '#'
                }.toSortedMap()

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    groupedContacts.forEach { (letter, contactList) ->
                        // Header letter
                        item {
                            Text(
                                text = letter.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                            )
                        }

                        // Bento-style rounded list items
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                                ),
                                border = CardDefaults.outlinedCardBorder().copy(
                                    brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                                )
                            ) {
                                Column {
                                    contactList.forEachIndexed { index, contact ->
                                        ContactRow(
                                            contact = contact,
                                            onClick = { onContactClick(contact) }
                                        )
                                        if (index < contactList.size - 1) {
                                            HorizontalDivider(
                                                modifier = Modifier.padding(start = 72.dp),
                                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating Action Button for adding contact
        FloatingActionButton(
            onClick = onAddContactClick,
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .padding(bottom = 16.dp) // Offset above standard bottom-bar
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Contact",
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
fun ContactRow(
    contact: Contact,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar circle
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(
                    if (contact.photoUrl != null) Color.Transparent
                    else getAvatarColor(contact.fullName)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (contact.photoUrl != null) {
                AsyncImage(
                    model = contact.photoUrl,
                    contentDescription = contact.fullName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                val initials = contact.fullName.split(" ")
                    .filter { it.isNotEmpty() }
                    .take(2)
                    .map { it.first().uppercase() }
                    .joinToString("")
                Text(
                    text = initials,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Content
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = contact.fullName,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            val supportingText = buildString {
                append(contact.phoneNumber)
                if (contact.company.isNotEmpty()) {
                    append(" • ")
                    append(contact.company)
                }
            }
            Text(
                text = supportingText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ContactDetailsContent(
    contact: Contact,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Contact") },
            text = { Text("Are you sure you want to delete ${contact.fullName} from your contacts?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteClick()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Details top header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "Contact Details",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onEditClick) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Contact",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(128.dp)
                            .clip(CircleShape)
                            .background(
                                if (contact.photoUrl != null) Color.Transparent
                                else getAvatarColor(contact.fullName)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (contact.photoUrl != null) {
                            AsyncImage(
                                model = contact.photoUrl,
                                contentDescription = contact.fullName,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            val initials = contact.fullName.split(" ")
                                .filter { it.isNotEmpty() }
                                .take(2)
                                .map { it.first().uppercase() }
                                .joinToString("")
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.displayLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = contact.fullName,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    if (contact.company.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = contact.company,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Favorites/Delete Action Row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconButton(
                            onClick = onToggleFavorite,
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer
                            )
                        ) {
                            Icon(
                                imageVector = if (contact.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = "Toggle Favorite",
                                tint = if (contact.isFavorite) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Contact",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            // Primary actions (Call & Email Bento style grids)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Call Button
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                onActionClick()
                                Toast
                                    .makeText(
                                        context,
                                        "Calling ${contact.fullName}...",
                                        Toast.LENGTH_SHORT
                                    )
                                    .show()
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Call",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Call",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }

                    // Email Button
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                onActionClick()
                                Toast
                                    .makeText(
                                        context,
                                        "E-mailing ${contact.fullName}...",
                                        Toast.LENGTH_SHORT
                                    )
                                    .show()
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = "Email",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Email",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            // Contact details section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Contact Information",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        // Phone detail
                        ContactDetailRow(
                            icon = Icons.Default.Smartphone,
                            title = contact.phoneNumber,
                            subtitle = "Mobile",
                            onCopyClick = {
                                clipboardManager.setText(AnnotatedString(contact.phoneNumber))
                                Toast.makeText(context, "Phone number copied", Toast.LENGTH_SHORT).show()
                            }
                        )

                        if (contact.emailAddress.isNotEmpty()) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
                            // Email detail
                            ContactDetailRow(
                                icon = Icons.Default.Email,
                                title = contact.emailAddress,
                                subtitle = "Work",
                                onCopyClick = {
                                    clipboardManager.setText(AnnotatedString(contact.emailAddress))
                                    Toast.makeText(context, "Email copied", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
                        // Category detail
                        ContactDetailRow(
                            icon = Icons.Default.Group,
                            title = contact.category,
                            subtitle = "Category",
                            onCopyClick = null
                        )
                    }
                }
            }

            // Notes section
            if (contact.notes.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Text(
                                text = "Notes",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Text(
                                text = contact.notes,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.2f
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ContactDetailRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onCopyClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = subtitle,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (onCopyClick != null) {
            IconButton(onClick = onCopyClick) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copy info",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditContactContent(
    contact: Contact?,
    onBackClick: () -> Unit,
    onSaveClick: (name: String, phone: String, email: String, company: String, notes: String, photoUrl: String?, category: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isEdit = contact != null

    var fullName by remember { mutableStateOf(contact?.fullName ?: "") }
    var phoneNumber by remember { mutableStateOf(contact?.phoneNumber ?: "") }
    var emailAddress by remember { mutableStateOf(contact?.emailAddress ?: "") }
    var company by remember { mutableStateOf(contact?.company ?: "") }
    var notes by remember { mutableStateOf(contact?.notes ?: "") }
    var photoUrl by remember { mutableStateOf(contact?.photoUrl) }
    var category by remember { mutableStateOf(contact?.category ?: "Work") }

    var showPhotoSelector by remember { mutableStateOf(false) }

    if (showPhotoSelector) {
        ImagePickerDialog(
            onDismiss = { showPhotoSelector = false },
            onImageSelected = {
                photoUrl = it
                showPhotoSelector = false
            },
            onClearImage = {
                photoUrl = null
                showPhotoSelector = false
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
            .background(MaterialTheme.colorScheme.background)
    ) {
        // App bar top
        CenterAlignedTopAppBar(
            title = {
                Text(
                    text = if (isEdit) "Edit Contact" else "New Contact",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cancel",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Photo selector section
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .clickable { showPhotoSelector = true },
                            contentAlignment = Alignment.Center
                        ) {
                            if (photoUrl != null) {
                                AsyncImage(
                                    model = photoUrl,
                                    contentDescription = "Contact photo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.AddAPhoto,
                                    contentDescription = "Add Photo",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (photoUrl != null) "Change Photo" else "Add Photo",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable { showPhotoSelector = true }
                        )
                    }
                }

                // Name form field
                item {
                    ContactInputField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = "Full Name",
                        placeholder = "Jane Doe",
                        icon = Icons.Default.Person
                    )
                }

                // Phone number form field
                item {
                    ContactInputField(
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it },
                        label = "Phone Number",
                        placeholder = "+1 (555) 000-0000",
                        icon = Icons.Default.Call,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )
                }

                // Email field
                item {
                    ContactInputField(
                        value = emailAddress,
                        onValueChange = { emailAddress = it },
                        label = "Email Address",
                        placeholder = "jane.doe@example.com",
                        icon = Icons.Default.Email,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )
                }

                // Company field
                item {
                    ContactInputField(
                        value = company,
                        onValueChange = { company = it },
                        label = "Company",
                        placeholder = "Acme Corp",
                        icon = Icons.Default.Business
                    )
                }

                // Notes field
                item {
                    ContactInputField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = "Notes (Optional)",
                        placeholder = "Add custom information...",
                        icon = Icons.Default.Edit,
                        singleLine = false,
                        maxLines = 4
                    )
                }

                // Category selector chip row
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Category",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val categories = listOf("Work", "Family", "Friends")
                            categories.forEach { cat ->
                                val isSelected = category == cat
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9999.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceContainer
                                        )
                                        .clickable { category = cat }
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = cat,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Save button
                item {
                    val isFormValid = fullName.trim().isNotEmpty() && phoneNumber.trim().isNotEmpty()
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (isFormValid) {
                                onSaveClick(fullName, phoneNumber, emailAddress, company, notes, photoUrl, category)
                            }
                        },
                        enabled = isFormValid,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = "Check")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Save Contact",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ContactInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: ImageVector,
    singleLine: Boolean = true,
    maxLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = placeholder,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.outline
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            ),
            shape = RoundedCornerShape(8.dp),
            singleLine = singleLine,
            maxLines = maxLines,
            keyboardOptions = keyboardOptions
        )
    }
}

@Composable
fun ImagePickerDialog(
    onDismiss: () -> Unit,
    onImageSelected: (String) -> Unit,
    onClearImage: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Select Photo",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AVATAR_POOL.forEachIndexed { index, url ->
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .clickable { onImageSelected(url) }
                        ) {
                            AsyncImage(
                                model = url,
                                contentDescription = "Avatar Choice ${index + 1}",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(
                        onClick = onClearImage,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Remove Photo")
                    }
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                }
            }
        }
    }
}

@Composable
fun BottomNavBar(
    currentTab: NavTab,
    onTabSelected: (NavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier.height(80.dp),
        containerColor = MaterialTheme.colorScheme.background,
        tonalElevation = 8.dp
    ) {
        val tabs = listOf(
            Triple(NavTab.Contacts, Icons.Default.ContactPage, "Contacts"),
            Triple(NavTab.Favorites, Icons.Default.Star, "Favorites"),
            Triple(NavTab.Recent, Icons.Default.History, "Recent")
        )

        tabs.forEach { (tab, icon, label) ->
            val isSelected = currentTab == tab
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(tab) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            )
        }
    }
}
