package com.example.weblocklite.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.weblocklite.ui.theme.BorderGrey
import com.example.weblocklite.ui.theme.Dimens
import com.example.weblocklite.ui.theme.Primary
import com.example.weblocklite.ui.theme.White

// Text input used on the Add/Edit and Search screens.
// If errorText is given, the field turns red and shows the message.
@Composable
fun AppTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    hint: String? = null,
    errorText: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    leadingIcon: ImageVector? = null,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    val message = errorText ?: hint
    val leading: (@Composable () -> Unit)? =
        if (leadingIcon != null) ({ Icon(leadingIcon, contentDescription = null) }) else null
    val supporting: (@Composable () -> Unit)? =
        if (message != null) ({ Text(message) }) else null
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth().heightIn(min = Dimens.FieldHeight),
        label = { Text(label) },
        singleLine = singleLine,
        minLines = minLines,
        isError = errorText != null,
        shape = RoundedCornerShape(Dimens.CornerRadius),
        leadingIcon = leading,
        trailingIcon = trailingIcon,
        supportingText = supporting,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Primary,
            unfocusedBorderColor = BorderGrey,
            focusedContainerColor = White,
            unfocusedContainerColor = White
        )
    )
}
