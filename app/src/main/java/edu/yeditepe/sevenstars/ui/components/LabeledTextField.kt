package edu.yeditepe.sevenstars.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import edu.yeditepe.sevenstars.ui.theme.SevenStarsTheme

// Figma "Metin Alanı": kutu 52 dp, 16 dp köşe, 1,5 dp kenar, yatay 16 dp iç boşluk; öğeler arası 6 dp.
private val FieldHeight = 52.dp
private val FieldBorder = 1.5.dp
private val FieldPadding = PaddingValues(horizontal = 16.dp)

/**
 * Üstte başlık, altta yardım/hata yazısı olan metin alanı ("Okul e-postası", "Şifre").
 * [errorText] verilirse alan kırmızı çerçevelenir ve yardım yazısının yerine hata gösterilir.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabeledTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    supportingText: String? = null,
    errorText: String? = null,
    isPassword: Boolean = false,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val isError = errorText != null
    val helper = errorText ?: supportingText
    val interactionSource = remember { MutableInteractionSource() }
    val visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None
    val colorScheme = MaterialTheme.colorScheme
    val colors = OutlinedTextFieldDefaults.colors(
        unfocusedBorderColor = colorScheme.outline,
        focusedBorderColor = colorScheme.primary,
        unfocusedContainerColor = colorScheme.surface,
        focusedContainerColor = colorScheme.surface,
        disabledContainerColor = colorScheme.surface,
        errorContainerColor = colorScheme.surface,
        unfocusedPlaceholderColor = colorScheme.onSurfaceVariant,
        focusedPlaceholderColor = colorScheme.onSurfaceVariant,
    )

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colorScheme.onSurface,
        )
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(FieldHeight),
            enabled = enabled,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = colorScheme.onSurface),
            cursorBrush = SolidColor(if (isError) colorScheme.error else colorScheme.primary),
            visualTransformation = visualTransformation,
            keyboardOptions = if (isPassword) keyboardOptions.copy(keyboardType = KeyboardType.Password) else keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = interactionSource,
            decorationBox = { innerTextField ->
                OutlinedTextFieldDefaults.DecorationBox(
                    value = value,
                    innerTextField = innerTextField,
                    enabled = enabled,
                    singleLine = true,
                    visualTransformation = visualTransformation,
                    interactionSource = interactionSource,
                    isError = isError,
                    placeholder = placeholder?.let { { Text(it, style = MaterialTheme.typography.bodyLarge) } },
                    colors = colors,
                    contentPadding = FieldPadding,
                    container = {
                        OutlinedTextFieldDefaults.Container(
                            enabled = enabled,
                            isError = isError,
                            interactionSource = interactionSource,
                            colors = colors,
                            shape = MaterialTheme.shapes.medium,
                            focusedBorderThickness = FieldBorder,
                            unfocusedBorderThickness = FieldBorder,
                        )
                    },
                )
            },
        )
        if (helper != null) {
            Text(
                text = helper,
                style = MaterialTheme.typography.bodySmall,
                color = if (isError) colorScheme.error else colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LabeledTextFieldPreview() {
    SevenStarsTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            LabeledTextField(
                value = "",
                onValueChange = {},
                label = "Okul e-postası",
                placeholder = "ad.soyad@std.yeditepe.edu.tr",
                supportingText = "Yeditepe öğrenci e-postanı kullan.",
            )
            LabeledTextField(
                value = "12345",
                onValueChange = {},
                label = "Şifre",
                isPassword = true,
                errorText = "En az 8 karakter.",
            )
        }
    }
}
