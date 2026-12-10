package com.example.weblocklite.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.weblocklite.data.Site
import com.example.weblocklite.ui.theme.BorderGrey
import com.example.weblocklite.ui.theme.Dimens
import com.example.weblocklite.ui.theme.TextGrey
import com.example.weblocklite.ui.theme.White

// Card for one blocked site. Used on the Home and Search screens.
@Composable
fun SiteCard(
    site: Site,
    onClick: () -> Unit,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.CornerRadius),
        color = White,
        border = BorderStroke(Dimens.BorderWidth, BorderGrey)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(Dimens.Medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(site.domain, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(Dimens.Small))
                CategoryTag(site.category)
            }
            Column(horizontalAlignment = Alignment.End) {
                Switch(
                    checked = site.active,
                    onCheckedChange = onToggle,
                    colors = appSwitchColors()
                )
                Text(
                    text = "${site.attempts} blocked",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextGrey
                )
            }
        }
    }
}
