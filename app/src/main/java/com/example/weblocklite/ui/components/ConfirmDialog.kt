package com.example.weblocklite.ui.components

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.weblocklite.ui.theme.Danger
import com.example.weblocklite.ui.theme.Dimens
import com.example.weblocklite.ui.theme.White

// Confirmation message before a delete (used on Site Detail and Settings)
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = White,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                modifier = Modifier.heightIn(min = Dimens.MinTouch)
            ) {
                Text(confirmText, color = Danger)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = Dimens.MinTouch)
            ) {
                Text("Cancel")
            }
        }
    )
}
