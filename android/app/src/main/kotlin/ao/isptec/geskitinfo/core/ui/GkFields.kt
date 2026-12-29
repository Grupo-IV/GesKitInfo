package ao.isptec.geskitinfo.core.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ao.isptec.geskitinfo.core.theme.AppColors
import ao.isptec.geskitinfo.core.theme.AppRadius
import ao.isptec.geskitinfo.core.theme.AppType

@Composable
private fun gkFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = AppColors.surfaceAlt,
    unfocusedContainerColor = AppColors.surfaceAlt,
    disabledContainerColor = AppColors.surfaceAlt,
    errorContainerColor = AppColors.surfaceAlt,
    focusedBorderColor = AppColors.primary,
    unfocusedBorderColor = AppColors.border,
    errorBorderColor = AppColors.danger,
    focusedTextColor = AppColors.ink,
    unfocusedTextColor = AppColors.ink,
    cursorColor = AppColors.primary,
    focusedPlaceholderColor = AppColors.inkMuted,
    unfocusedPlaceholderColor = AppColors.inkMuted,
    focusedLeadingIconColor = AppColors.inkMuted,
    unfocusedLeadingIconColor = AppColors.inkMuted,
)

/** Campo de texto com rótulo forte por cima e ícone opcional à esquerda. */
@Composable
fun GkTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    hint: String? = null,
    icon: ImageVector? = null,
    obscure: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    maxLines: Int = 1,
    errorText: String? = null,
    enabled: Boolean = true,
) {
    var revealed by rememberSaveable { mutableStateOf(false) }
    Column(modifier.fillMaxWidth()) {
        Text(label, style = AppType.label)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            textStyle = AppType.body14,
            placeholder = hint?.let { { Text(it, style = AppType.body14.copy(color = AppColors.inkMuted)) } },
            leadingIcon = icon?.let { { Icon(it, contentDescription = null, modifier = Modifier.size(18.dp)) } },
            trailingIcon = if (obscure) {
                {
                    IconButton(onClick = { revealed = !revealed }) {
                        Icon(
                            if (revealed) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (revealed) "Ocultar palavra-passe" else "Mostrar palavra-passe",
                            tint = AppColors.inkMuted,
                        )
                    }
                }
            } else {
                null
            },
            visualTransformation = if (obscure && !revealed) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (obscure) KeyboardType.Password else keyboardType,
                imeAction = if (maxLines > 1) ImeAction.Default else ImeAction.Next,
            ),
            singleLine = maxLines == 1 || obscure,
            minLines = if (obscure) 1 else maxLines.coerceAtMost(4),
            maxLines = if (obscure) 1 else maxLines,
            isError = errorText != null,
            supportingText = errorText?.let { { Text(it, style = AppType.caption.copy(color = AppColors.danger)) } },
            shape = AppRadius.field,
            colors = gkFieldColors(),
        )
    }
}

/** Campo de selecção (dropdown) com rótulo forte por cima. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> GkDropdown(
    label: String,
    items: List<T>,
    value: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    hint: String? = null,
    icon: ImageVector? = null,
    itemLabel: (T) -> String = { it.toString() },
    enabled: Boolean = true,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Column(modifier.fillMaxWidth()) {
        Text(label, style = AppType.label)
        Spacer(Modifier.height(6.dp))
        ExposedDropdownMenuBox(expanded = expanded && enabled, onExpandedChange = { if (enabled) expanded = it }) {
            OutlinedTextField(
                value = value?.let(itemLabel) ?: "",
                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                singleLine = true,
                textStyle = AppType.body14,
                placeholder = hint?.let { { Text(it, style = AppType.body14.copy(color = AppColors.inkMuted), maxLines = 1, overflow = TextOverflow.Ellipsis) } },
                leadingIcon = icon?.let { { Icon(it, contentDescription = null, modifier = Modifier.size(18.dp)) } },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                shape = AppRadius.field,
                colors = gkFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled),
            )
            ExposedDropdownMenu(
                expanded = expanded && enabled,
                onDismissRequest = { expanded = false },
                containerColor = AppColors.surface,
            ) {
                items.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(itemLabel(item), style = AppType.body14, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                        onClick = {
                            onSelect(item)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}
