package com.invoicechat.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.invoicechat.app.data.model.DocStatus
import com.invoicechat.app.ui.theme.StatusAccepted
import com.invoicechat.app.ui.theme.StatusDraft
import com.invoicechat.app.ui.theme.StatusOverdue
import com.invoicechat.app.ui.theme.StatusPaid
import com.invoicechat.app.ui.theme.StatusPending

@Composable
fun StatusChip(status: DocStatus, modifier: Modifier = Modifier) {
    val (bgColor, textColor) = when (status) {
        DocStatus.PAID -> StatusPaid.copy(alpha = 0.15f) to StatusPaid
        DocStatus.PARTIAL -> StatusPending.copy(alpha = 0.15f) to StatusPending
        DocStatus.UNPAID -> StatusPending.copy(alpha = 0.15f) to StatusPending
        DocStatus.OVERDUE -> StatusOverdue.copy(alpha = 0.15f) to StatusOverdue
        DocStatus.DRAFT -> StatusDraft.copy(alpha = 0.15f) to StatusDraft
        DocStatus.SENT -> StatusAccepted.copy(alpha = 0.15f) to StatusAccepted
        DocStatus.ACCEPTED -> StatusAccepted.copy(alpha = 0.15f) to StatusAccepted
        DocStatus.EXPIRED -> StatusOverdue.copy(alpha = 0.15f) to StatusOverdue
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = status.label,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
