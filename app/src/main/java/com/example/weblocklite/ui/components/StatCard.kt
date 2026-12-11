package com.example.weblocklite.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.weblocklite.ui.theme.BorderGrey
import com.example.weblocklite.ui.theme.Dimens
import com.example.weblocklite.ui.theme.Primary
import com.example.weblocklite.ui.theme.TextGrey
import com.example.weblocklite.ui.theme.White

// Big number with a small label (Statistics screen)
@Composable
fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(Dimens.CornerRadius),
        color = White,
        border = BorderStroke(Dimens.BorderWidth, BorderGrey)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.Medium),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.displaySmall, color = Primary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextGrey)
        }
    }
}
