package com.cinemamanager.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import com.cinemamanager.ui.theme.ScreenColor
import com.cinemamanager.ui.theme.SeatAvailable
import com.cinemamanager.ui.theme.SeatBooked
import com.cinemamanager.ui.theme.SeatSelected

data class SeatState(
    val row: Int,
    val col: Int,
    val isBooked: Boolean,
    val isSelected: Boolean = false,
    val customerName: String? = null
)

@Composable
fun SeatMap(
    rowCount: Int,
    colCount: Int,
    seats: List<SeatState>,
    onSeatClick: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(ScreenColor)
        )
        Text(
            text = "SCREEN",
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        val seatMap = seats.associateBy { Pair(it.row, it.col) }

        for (r in 0 until rowCount) {
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = ('A' + r).toString(),
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier
                        .width(16.dp)
                        .align(Alignment.CenterVertically)
                )
                Spacer(modifier = Modifier.width(4.dp))
                for (c in 0 until colCount) {
                    val seat = seatMap[Pair(r, c)]
                    val isBooked = seat?.isBooked ?: false
                    val isSelected = seat?.isSelected ?: false
                    val color = when {
                        isBooked -> SeatBooked
                        isSelected -> SeatSelected
                        else -> SeatAvailable
                    }
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .padding(2.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(color)
                            .then(
                                if (isBooked) Modifier
                                else Modifier.clickable { onSeatClick(r, c) }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (c + 1).toString(),
                            fontSize = 8.sp,
                            textAlign = TextAlign.Center,
                            color = if (isBooked) Color.DarkGray else Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(2.dp))
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
        }
    }
}
