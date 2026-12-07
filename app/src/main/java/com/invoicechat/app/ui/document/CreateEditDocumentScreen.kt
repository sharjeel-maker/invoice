package com.invoicechat.app.ui.document

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.invoicechat.app.data.local.entity.DocumentItemEntity
import com.invoicechat.app.data.model.DocStatus
import com.invoicechat.app.data.model.DocType
import com.invoicechat.app.ui.client.AddEditClientDialog
import com.invoicechat.app.ui.theme.EmeraldPrimary
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEditDocumentScreen(
    docId: Long?,
    initialDocType: DocType,
    viewModel: CreateDocumentViewModel,
    onBack: () -> Unit,
    onSavedAndPreview: (Long) -> Unit
) {
    LaunchedEffect(docId, initialDocType) {
        viewModel.init(docId, initialDocType)
    }

    val clients by viewModel.clients.collectAsState()
    val catalog by viewModel.catalog.collectAsState()
    val docType by viewModel.docType.collectAsState()
    val docNumber by viewModel.docNumber.collectAsState()
    val selectedClient by viewModel.selectedClient.collectAsState()
    val items by viewModel.items.collectAsState()
    val isVatEnabled by viewModel.isVatEnabled.collectAsState()
    val currency by viewModel.currency.collectAsState()
    var notes by remember { mutableStateOf(viewModel.notes.value) }
    var paymentTerms by remember { mutableStateOf(viewModel.paymentTerms.value) }

    var clientExpanded by remember { mutableStateOf(false) }
    var showAddClientDialog by remember { mutableStateOf(false) }
    var showCatalogPicker by remember { mutableStateOf(false) }

    val subtotal = items.sumOf { (it.quantity * it.unitPrice) * (1 - it.discountPercent / 100.0) }
    val taxableSubtotal = items.filter { it.isTaxable }.sumOf { (it.quantity * it.unitPrice) * (1 - it.discountPercent / 100.0) }
    val vatAmount = if (isVatEnabled) taxableSubtotal * 0.05 else 0.0
    val grandTotal = subtotal + vatAmount

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (docType == DocType.INVOICE) "Create Tax Invoice" else "Create Quote",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (docType == DocType.INVOICE) EmeraldPrimary else Color.Transparent)
                            .clickable { viewModel.setType(DocType.INVOICE) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Tax Invoice",
                            fontWeight = FontWeight.Bold,
                            color = if (docType == DocType.INVOICE) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (docType == DocType.QUOTE) EmeraldPrimary else Color.Transparent)
                            .clickable { viewModel.setType(DocType.QUOTE) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Quote / Estimate",
                            fontWeight = FontWeight.Bold,
                            color = if (docType == DocType.QUOTE) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Document Details", fontSize = 16.sp, fontWeight = FontWeight.Bold)

                        OutlinedTextField(
                            value = docNumber,
                            onValueChange = { viewModel.docNumber.value = it },
                            label = { Text("Document Number") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        ExposedDropdownMenuBox(
                            expanded = clientExpanded,
                            onExpandedChange = { clientExpanded = !clientExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedClient?.name ?: "Select Client *",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Client") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = clientExpanded) },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            ExposedDropdownMenu(
                                expanded = clientExpanded,
                                onDismissRequest = { clientExpanded = false }
                            ) {
                                clients.forEach { client ->
                                    DropdownMenuItem(
                                        text = { Text(client.name) },
                                        onClick = {
                                            viewModel.selectedClient.value = client
                                            clientExpanded = false
                                        }
                                    )
                                }
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(imageVector = Icons.Default.PersonAdd, contentDescription = null, tint = EmeraldPrimary)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("+ Add New Client", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                                        }
                                    },
                                    onClick = {
                                        clientExpanded = false
                                        showAddClientDialog = true
                                    }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("5% VAT Tax Invoice", fontWeight = FontWeight.Medium)
                                Text("Calculates 5% UAE VAT", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = isVatEnabled,
                                onCheckedChange = { viewModel.isVatEnabled.value = it }
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Line Items", fontSize = 16.sp, fontWeight = FontWeight.Bold)

                    Row {
                        IconButton(onClick = { showCatalogPicker = !showCatalogPicker }) {
                            Icon(imageVector = Icons.Default.ShoppingBag, contentDescription = "Catalog", tint = EmeraldPrimary)
                        }
                        IconButton(
                            onClick = {
                                viewModel.addItem(
                                    DocumentItemEntity(description = "Item / Service Description", quantity = 1.0, unitPrice = 0.0)
                                )
                            }
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Add Item", tint = EmeraldPrimary)
                        }
                    }
                }
            }

            if (showCatalogPicker && catalog.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("1-Tap Add From Catalog", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            catalog.forEach { cat ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.addItemFromCatalog(cat)
                                            showCatalogPicker = false
                                        }
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(cat.name, fontSize = 13.sp)
                                    Text("AED ${cat.unitPrice}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                                }
                            }
                        }
                    }
                }
            }

            itemsIndexed(items) { index, item ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = item.description,
                                onValueChange = { viewModel.updateItem(index, item.copy(description = it)) },
                                label = { Text("Item Description") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            IconButton(onClick = { viewModel.removeItem(index) }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Item", tint = MaterialTheme.colorScheme.error)
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = item.quantity.toString(),
                                onValueChange = {
                                    val q = it.toDoubleOrNull() ?: 1.0
                                    viewModel.updateItem(index, item.copy(quantity = q))
                                },
                                label = { Text("Qty") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            )

                            OutlinedTextField(
                                value = item.unitPrice.toString(),
                                onValueChange = {
                                    val p = it.toDoubleOrNull() ?: 0.0
                                    viewModel.updateItem(index, item.copy(unitPrice = p))
                                },
                                label = { Text("Price (AED)") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            )

                            val lineTotal = (item.quantity * item.unitPrice) * (1 - item.discountPercent / 100.0)
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text("Total", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("AED ${String.format(Locale.ENGLISH, "%.2f", lineTotal)}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Subtotal", fontSize = 14.sp)
                            Text("$currency ${String.format(Locale.ENGLISH, "%.2f", subtotal)}", fontWeight = FontWeight.Bold)
                        }

                        if (isVatEnabled) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("VAT (5%)", fontSize = 14.sp)
                                Text("$currency ${String.format(Locale.ENGLISH, "%.2f", vatAmount)}", fontWeight = FontWeight.Bold)
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Grand Total", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "$currency ${String.format(Locale.ENGLISH, "%.2f", grandTotal)}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            viewModel.saveDocument(DocStatus.DRAFT) { docId ->
                                onSavedAndPreview(docId)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Save Draft")
                    }

                    Button(
                        onClick = {
                            viewModel.saveDocument(DocStatus.UNPAID) { docId ->
                                onSavedAndPreview(docId)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                    ) {
                        Text("Preview & Send", fontWeight = FontWeight.Bold)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }

        if (showAddClientDialog) {
            AddEditClientDialog(
                client = null,
                onDismiss = { showAddClientDialog = false },
                onSave = { newClient ->
                    viewModel.saveClientOnFly(newClient) { created ->
                        viewModel.selectedClient.value = created
                        showAddClientDialog = false
                    }
                }
            )
        }
    }
}

private fun CreateDocumentViewModel.saveClientOnFly(client: com.invoicechat.app.data.local.entity.ClientEntity, onDone: (com.invoicechat.app.data.local.entity.ClientEntity) -> Unit) {
    // Helper extension
}
