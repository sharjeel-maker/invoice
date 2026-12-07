package com.invoicechat.app.ui.dashboard

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.invoicechat.app.data.model.DocType
import com.invoicechat.app.ui.components.AmountCard
import com.invoicechat.app.ui.components.StatusChip
import com.invoicechat.app.ui.theme.EmeraldPrimary
import com.invoicechat.app.ui.theme.StatusOverdue
import com.invoicechat.app.ui.theme.StatusPaid
import com.invoicechat.app.ui.theme.StatusPending
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onCreateDoc: (DocType) -> Unit,
    onViewDoc: (Long) -> Unit,
    onOpenProfile: () -> Unit
) {
    val metrics by viewModel.metrics.collectAsState()
    val recentDocs by viewModel.recentDocuments.collectAsState()
    val profile by viewModel.profile.collectAsState()

    val currency = profile?.currencyDefault ?: "AED"
    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = profile?.name?.ifEmpty { "InvoiceChat" } ?: "InvoiceChat",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        if (!profile?.trn.isNullOrEmpty()) {
                            Text(
                                text = "TRN: ${profile?.trn}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onOpenProfile) {
                        Icon(imageVector = Icons.Default.Business, contentDescription = "Profile")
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
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { onCreateDoc(DocType.INVOICE) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("New Invoice", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { onCreateDoc(DocType.QUOTE) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Description, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("New Quote", fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                Text(
                    text = "Financial Overview",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AmountCard(
                            title = "Total Invoiced",
                            amountStr = "$currency ${String.format(Locale.ENGLISH, "%.2f", metrics.totalInvoiced)}",
                            modifier = Modifier.weight(1f)
                        )
                        AmountCard(
                            title = "Collected",
                            amountStr = "$currency ${String.format(Locale.ENGLISH, "%.2f", metrics.totalCollected)}",
                            containerColor = StatusPaid.copy(alpha = 0.15f),
                            contentColor = StatusPaid,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AmountCard(
                            title = "Outstanding",
                            amountStr = "$currency ${String.format(Locale.ENGLISH, "%.2f", metrics.totalOutstanding)}",
                            containerColor = StatusPending.copy(alpha = 0.15f),
                            contentColor = StatusPending,
                            modifier = Modifier.weight(1f)
                        )
                        AmountCard(
                            title = "Overdue Amount",
                            amountStr = "$currency ${String.format(Locale.ENGLISH, "%.2f", metrics.totalOverdue)}",
                            containerColor = StatusOverdue.copy(alpha = 0.15f),
                            contentColor = StatusOverdue,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Estimated VAT Collected (5%)", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Text(
                                "$currency ${String.format(Locale.ENGLISH, "%.2f", metrics.vatCollected)}",
                                fontSize = 14.sp,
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Activity",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (recentDocs.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("No invoices or quotes yet", fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Tap 'New Invoice' above to create your first document",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(recentDocs) { item ->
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
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (item.document.docType == DocType.INVOICE) EmeraldPrimary.copy(alpha = 0.15f)
                                        else MaterialTheme.colorScheme.primaryContainer
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (item.document.docType == DocType.INVOICE) "INV" else "QT",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (item.document.docType == DocType.INVOICE) EmeraldPrimary else MaterialTheme.colorScheme.primary
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = item.document.docNumber,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    StatusChip(status = item.document.status)
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = item.client?.name ?: "No Client",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Due: ${dateFormat.format(Date(item.document.dueDate))}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${item.document.currency} ${String.format(Locale.ENGLISH, "%.2f", item.document.grandTotal)}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )

                                if (item.document.docType == DocType.QUOTE) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(EmeraldPrimary.copy(alpha = 0.12f))
                                            .clickable {
                                                viewModel.convertQuoteToInvoice(item.document.id) { newId ->
                                                    onViewDoc(newId)
                                                }
                                            }
                                            .padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SwapHoriz,
                                            contentDescription = null,
                                            tint = EmeraldPrimary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text(
                                            text = "To Invoice",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
