package com.example.shoppinglist

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.mutableStateListOf

// Data class remains the same, but we'll manage it better
data class ShoppingItem(
    val id: Int,
    var name: String,
    var quantity: Int,
    var isEditing: Boolean = false
)

@Composable
fun ShoppingListApp() {
    // ✨ Improvement: Use mutableStateListOf for better performance and simpler mutations.
    val sItems = remember { mutableStateListOf<ShoppingItem>() }
    var showDialog by remember { mutableStateOf(false) }
    var itemName by remember { mutableStateOf("") }
    var itemQuantity by remember { mutableStateOf("") }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Top // Changed to Top for better layout
        ) {
            Button(
                onClick = { showDialog = true },
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(16.dp)
            ) {
                Text(text = "Add Item")
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                items(sItems, key = { it.id }) { item -> // ✨ Improvement: Add a key for performance
                    // If the item is being edited, show the editor. Otherwise, show the item view.
                    if (item.isEditing) {
                        ShoppingItemEditor(item = item, onEditComplete = { editedName, editedQuantity ->
                            // Find the item in the list and update it
                            val index = sItems.indexOf(item)
                            if (index != -1) {
                                sItems[index] = item.copy(
                                    name = editedName,
                                    quantity = editedQuantity,
                                    isEditing = false
                                )
                            }
                        })
                    } else {
                        ShoppingListItem(
                            item = item,
                            // 🐛 Bug Fix: Implemented Edit logic
                            onEditClick = {
                                // Find the item and set its isEditing flag to true
                                val index = sItems.indexOf(item)
                                if (index != -1) {
                                    sItems[index] = item.copy(isEditing = true)
                                }
                            },
                            // 🐛 Bug Fix: Implemented Delete logic
                            onDeleteClick = {
                                sItems.remove(item)
                            }
                        )
                    }
                }
            }
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                confirmButton = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Button(onClick = {
                            if (itemName.isNotBlank()) {
                                // 🐛 Bug Fix: Prevent crash with toIntOrNull
                                val newQuantity = itemQuantity.toIntOrNull() ?: 1 // Default to 1 if invalid

                                val newItem = ShoppingItem(
                                    // 🐛 Bug Fix: Use a more reliable ID generation
                                    id = (sItems.maxOfOrNull { it.id } ?: 0) + 1,
                                    name = itemName,
                                    quantity = newQuantity,
                                )
                                // ✨ Improvement: Cleaner list modification
                                sItems.add(newItem)
                                showDialog = false
                                itemName = ""
                                itemQuantity = ""
                            }
                        }) { Text("Add") }
                        Button(onClick = { showDialog = false }) { Text("Cancel") }
                    }
                },
                title = { Text("Add Shopping Item") },
                text = {
                    Column {
                        OutlinedTextField(
                            value = itemName,
                            onValueChange = { itemName = it },
                            label = { Text("Item Name") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                        )
                        OutlinedTextField(
                            value = itemQuantity,
                            onValueChange = { itemQuantity = it },
                            label = { Text("Quantity") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                        )
                    }
                }
            )
        }
    }
}


@Composable
fun ShoppingListItem(
    item: ShoppingItem,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .padding(vertical = 8.dp)
            .fillMaxWidth()
            .border(
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = item.name, style = MaterialTheme.typography.bodyLarge)
            Text(text = "Qty: ${item.quantity}", style = MaterialTheme.typography.bodySmall)
        }
        Row {
            IconButton(onClick = onEditClick) {
                Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Item")
            }
            IconButton(onClick = onDeleteClick) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Item")
            }
        }
    }
}

// ✨ Improvement: A new composable for the editing state to keep code clean.
@Composable
fun ShoppingItemEditor(item: ShoppingItem, onEditComplete: (String, Int) -> Unit) {
    var editedName by remember { mutableStateOf(item.name) }
    var editedQuantity by remember { mutableStateOf(item.quantity.toString()) }
    var isError by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .padding(vertical = 8.dp)
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(12.dp))
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            OutlinedTextField(
                value = editedName,
                onValueChange = { editedName = it },
                label = { Text("Item Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(0.5f)
            )
            OutlinedTextField(
                value = editedQuantity,
                onValueChange = {
                    editedQuantity = it
                    // Check for valid number input
                    isError = it.toIntOrNull() == null
                },
                label = { Text("Quantity") },
                isError = isError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(0.5f)
            )
        }
        Button(
            onClick = {
                val newQuantity = editedQuantity.toIntOrNull()
                if (editedName.isNotBlank() && newQuantity != null) {
                    onEditComplete(editedName, newQuantity)
                }
            },
            enabled = editedName.isNotBlank() && !isError
        ) {
            Text("Save")
        }
    }
}

