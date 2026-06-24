package com.carbata.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carbata.app.ui.theme.*

@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val (bg, text) = when (status) {
        "Available"   -> StatusAvailableLight  to StatusAvailable
        "Booked"      -> StatusBookedLight     to StatusBooked
        "ActiveTrip",
        "Active",
        "OnTrip",
        "Assigned"    -> StatusActiveLight     to StatusActive
        "Maintenance" -> StatusMaintenanceLight to StatusMaintenance
        "Accident",
        "Suspended",
        "Cancelled"   -> StatusAccidentLight   to StatusAccident
        "Retired",
        "OnLeave"     -> StatusOnLeaveLight    to StatusOnLeave
        "Completed"   -> StatusCompletedLight  to StatusCompleted
        "Created"     -> StatusCreatedLight    to StatusCreated
        else          -> Color(0xFFF1F5F9)     to Color(0xFF64748B)
    }
    Text(
        text = status.replace("ActiveTrip", "Active Trip"),
        modifier = modifier
            .background(bg, RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        color = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.3.sp
    )
}
