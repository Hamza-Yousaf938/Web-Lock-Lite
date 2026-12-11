package com.example.weblocklite.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.weblocklite.ui.theme.Accent
import com.example.weblocklite.ui.theme.ChipGrey
import com.example.weblocklite.ui.theme.Dimens
import com.example.weblocklite.ui.theme.TextDark
import com.example.weblocklite.ui.theme.White

// Small grey label that only shows the category (not clickable)
@Composable
fun CategoryTag(label: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = CircleShape, color = ChipGrey) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextDark,
            modifier = Modifier.padding(
                horizontal = Dimens.ChipHorizontal,
                vertical = Dimens.ChipVertical
            )
        )
    }
}

// Clickable filter chip. The touch area is at least 48 dp high.
@Composable
fun CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .heightIn(min = Dimens.MinTouch)
            .widthIn(min = Dimens.MinTouch)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = if (selected) Accent else ChipGrey
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) White else TextDark,
                modifier = Modifier.padding(
                    horizontal = Dimens.Medium,
                    vertical = Dimens.Small
                )
            )
        }
    }
}
