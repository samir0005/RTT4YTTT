package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.*
import com.example.service.PropertyShareService

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PropertiesScreen(
    properties: List<Property>,
    onAddProperty: (title: String, location: String, address: String, propertyType: String, price: Long, size: String, bedrooms: Int, bathrooms: Int, floor: Int, furniture: String, desc: String, amenities: String, imageUrls: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var activeTypeFilter by remember { mutableStateOf("All") }
    var showAddPropertyDialog by remember { mutableStateOf(false) }
    var selectedPropertyDetail by remember { mutableStateOf<Property?>(null) }

    val filteredProperties = properties.filter { prop ->
        val matchesSearch = prop.title.contains(searchQuery, ignoreCase = true) || prop.location.contains(searchQuery, ignoreCase = true)
        val matchesType = activeTypeFilter == "All" || prop.propertyType == activeTypeFilter
        matchesSearch && matchesType
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Search & Types Filters Panel
        Card(
            shape = RoundedCornerShape(0.dp, 0.dp, 16.dp, 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by title, location sector...", fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Scrollable filters
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("All", "Apartment", "Villa", "Plot", "Commercial", "Rental").forEach { type ->
                        FilterChip(
                            selected = activeTypeFilter == type,
                            onClick = { activeTypeFilter = type },
                            label = { Text(type, fontSize = 11.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { showAddPropertyDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add New Inventory Unit")
                }
            }
        }

        // Listings Grid
        if (filteredProperties.isEmpty()) {
            EmptyStateView(
                title = "No properties found",
                subtitle = "Insert a property manually to expand listings.",
                icon = Icons.Default.Home,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredProperties) { prop ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedPropertyDetail = prop },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column {
                            // Primary Image
                            AsyncImage(
                                model = prop.imageUrls.split("|").firstOrNull(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                            )
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = prop.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = prop.location,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                
                                val lakhs = prop.price.toDouble() / 100000.0
                                val priceTxt = if (lakhs >= 100.0) "%.2f Cr".format(lakhs / 100.0) else "%.1f L".format(lakhs)
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = priceTxt,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                if (prop.availabilityStatus == "Available") Color(0xFFECFDF5) else Color(0xFFFEF2F2)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = prop.availabilityStatus,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (prop.availabilityStatus == "Available") Color(0xFF059669) else Color(0xFFDC2626),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (prop.bedrooms > 0) {
                                        Text("${prop.bedrooms} BHK", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    }
                                    Text(prop.size, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Property popup details
    if (selectedPropertyDetail != null) {
        val prop = selectedPropertyDetail!!
        AlertDialog(
            onDismissRequest = { selectedPropertyDetail = null },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { selectedPropertyDetail = null }) {
                    Text("Close")
                }
            },
            text = {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(450.dp)
                ) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            AsyncImage(
                                model = prop.imageUrls.split("|").firstOrNull(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                    }

                    item {
                        Column {
                            Text(prop.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(prop.address, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Lakhs Price", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    val formatted = "INR %.1f L".format(prop.price.toDouble() / 100000.0)
                                    Text(formatted, fontWeight = FontWeight.Bold)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Dimension", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    Text(prop.size, fontWeight = FontWeight.Bold)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Space Type", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    Text(prop.propertyType, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    item {
                        Column {
                            Text("Description Notes", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(prop.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                        }
                    }

                    item {
                        Column {
                            Text("Listed Amenities", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(prop.amenities, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.Black),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Public Lead Share URL:", style = MaterialTheme.typography.labelSmall, color = Color.LightGray)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = PropertyShareService.getPublicShareLink(prop.id),
                                    color = Color(0xFF38BDF8),
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        )
    }

    // Property creation Manual Dialog
    if (showAddPropertyDialog) {
        var title by remember { mutableStateOf("") }
        var location by remember { mutableStateOf("") }
        var address by remember { mutableStateOf("") }
        var type by remember { mutableStateOf("Apartment") }
        var price by remember { mutableStateOf("") }
        var size by remember { mutableStateOf("") }
        var bedrooms by remember { mutableStateOf("3") }
        var bathrooms by remember { mutableStateOf("3") }
        var floor by remember { mutableStateOf("5") }
        var furniture by remember { mutableStateOf("Semi-Furnished") }
        var desc by remember { mutableStateOf("") }
        var amenities by remember { mutableStateOf("Gym, Pool, Security") }

        AlertDialog(
            onDismissRequest = { showAddPropertyDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotEmpty() && location.isNotEmpty()) {
                            onAddProperty(
                                title,
                                location,
                                address,
                                type,
                                price.toLongOrNull() ?: 12500000L,
                                size.ifEmpty { "1500 sqft" },
                                bedrooms.toIntOrNull() ?: 3,
                                bathrooms.toIntOrNull() ?: 3,
                                floor.toIntOrNull() ?: 1,
                                furniture,
                                desc.ifEmpty { "Modern space listed in prime locality. Highly spacious." },
                                amenities,
                                "https://images.unsplash.com/photo-1545324418-cc1a3fa10c00?w=600&auto=format&fit=crop"
                            )
                            showAddPropertyDialog = false
                        }
                    }
                ) {
                    Text("Add Unit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddPropertyDialog = false }) {
                    Text("Cancel")
                }
            },
            title = { Text("List New Property Unit") },
            text = {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item { OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title Name") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location Sector") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Full Address") }, modifier = Modifier.fillMaxWidth()) }
                    item {
                        var exp by remember { mutableStateOf(false) }
                        Box {
                            OutlinedButton(onClick = { exp = true }, modifier = Modifier.fillMaxWidth()) {
                                Text("Type: $type")
                            }
                            DropdownMenu(expanded = exp, onDismissRequest = { exp = false }) {
                                listOf("Apartment", "Villa", "Plot", "Commercial", "Rental").forEach { tp ->
                                    DropdownMenuItem(text = { Text(tp) }, onClick = { type = tp; exp = false })
                                }
                            }
                        }
                    }
                    item { OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price (INR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(value = size, onValueChange = { size = it }, label = { Text("Size (e.g. 1800 sqft)") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(value = bedrooms, onValueChange = { bedrooms = it }, label = { Text("Bedrooms BHK") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Detailed Specifications Description") }, modifier = Modifier.fillMaxWidth()) }
                }
            }
        )
    }
}
