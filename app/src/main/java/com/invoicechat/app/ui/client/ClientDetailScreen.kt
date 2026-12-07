package com.invoicechat.app.ui.client

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.invoicechat.app.ui.components.AmountCard
import com.invoicechat.app.ui.components.StatusChip
import com.invoicechat.app.ui.theme.EmeraldPrimary
import com.invoicechat.app.ui.theme.StatusPaid
import com.invoicechat.app.ui.theme.StatusPending
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientDetailScreen(
    clientId: Long,
    viewModel: ClientViewModel,
    onBack: () -> Unit,
    onViewDoc: (Long) -> Unit
) {
    LaunchedEffect(clientId) {
        viewModel.setSelectedClient(clientId)
    }

    val client by viewModel.selectedClient.collectAsState()
    val documents by viewModel.clientDocuments.collectAsState()

    var showEditDialog by remember { mutableStateOf(false) }
    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)

    val totalInvoiced = documents.sumOf { it.document.grandTotal }
    val totalPaid = documents.sumOf { it.document.paidAmount }
    val totalOutstanding = totalInvoiced - totalPaid

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(client?.name ?: "Client Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showEditDialog = true }) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit")
                    }
                    IconButton(
                        onClick = {
                            client?.let { c ->
                                viewModel.deleteClient(c) { onBack() }
                            }
                        }
                    ) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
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
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = client?.name.orEmpty(), fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        if (!client?.trn.isNullOrEmpty()) {
                            Text(text = "TRN: ${client?.trn}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (!client?.whatsappNumber.isNullOrEmpty()) {
                            Text(text = "WhatsApp: ${client?.whatsappNumber}", fontSize = 13.sp, color = EmeraldPrimary, fontWeight = FontWeight.Medium)
                        }
                        if (!client?.address.isNullOrEmpty()) {
                            Text(text = "Address: ${client?.address}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AmountCard(
                        title = "Invoiced",
                        amountStr = "AED ${String.format(Locale.ENGLISH, "%.2f", totalInvoiced)}",
                        modifier = Modifier.weight(1f)
                    )
                    AmountCard(
                        title = "Outstanding",
                        amountStr = "AED ${String.format(Locale.ENGLISH, "%.2f", totalOutstanding)}",
                        containerColor = StatusPending.copy(alpha = 0.15f),
                        contentColor = StatusPending,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Text(
                    text = "Document History (${documents.size})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (documents.isEmpty()) {
                item {
                    Text(
                        text = "No documents generated for this client yet.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(documents) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onViewDoc(item.document.id) },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = item.document.docNumber, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    StatusChip(status = item.document.status)
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Date: ${dateFormat.format(Date(item.document.issueDate))}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "${item.document.currency} ${String.format(Locale.ENGLISH, "%.2f", item.document.grandTotal)}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }

        if (showEditDialog && client != null) {
            AddEditClientDialog(
                client = client,
                onDismiss = { showEditDialog = false },
                onSave = { updatedClient ->
                    viewModel.saveClient(updatedClient) {
                        showEditDialog = false
                    }
                }
            )
        }
    }
}
