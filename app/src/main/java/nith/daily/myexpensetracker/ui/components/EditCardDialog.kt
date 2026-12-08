package nith.daily.myexpensetracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import nith.daily.myexpensetracker.R
import nith.daily.myexpensetracker.data.model.CardType
import nith.daily.myexpensetracker.data.model.UserCard
import nith.daily.myexpensetracker.ui.Utils.rupeeSymbol
import java.util.UUID

@Composable
fun AddEditCardDialog(
    cardToEdit: UserCard?,
    onSaveCard: (UserCard) -> Unit,
    onDeleteCard: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    var cardName by remember { mutableStateOf(cardToEdit?.cardName ?: "") }
    var cardHolder by remember { mutableStateOf(cardToEdit?.cardHolder ?: "Alex Morgan") }
    var cardNumberLast4 by remember { mutableStateOf(cardToEdit?.cardNumberLast4 ?: "") }
    var selectedCardType by remember { mutableStateOf(cardToEdit?.cardType ?: CardType.DEBIT) }
    var totalLimitText by remember { mutableStateOf(cardToEdit?.totalLimitOrBalance?.toString() ?: "5000.00") }
    var addAmountText by remember { mutableStateOf("") }
    var isTopUpMode by remember { mutableStateOf(cardToEdit != null) } // Default to Add/TopUp mode if editing
    var selectedCardColorIndex by remember { mutableIntStateOf(cardToEdit?.cardColorIndex ?: 0) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (cardToEdit != null) "Edit Card & Balance" else "Add New Payment Card",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Card / Account Type:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CardType.entries.forEach { type ->
                        FilterChip(
                            selected = selectedCardType == type,
                            onClick = { selectedCardType = type },
                            label = { Text(type.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = cardName,
                    onValueChange = { cardName = it },
                    label = { Text(stringResource(R.string.card_name_placeholder_text)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = cardHolder,
                    onValueChange = { cardHolder = it },
                    label = { Text(stringResource(R.string.card_holder_placeholder_text)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = cardNumberLast4,
                    onValueChange = { if (it.length <= 4) cardNumberLast4 = it },
                    label = { Text(stringResource(R.string.last_4_digits_placeholder_text)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Balance Update Mode Selector if editing
                if (cardToEdit != null) {
                    Text(
                        text = "Balance Update Mode:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = isTopUpMode,
                            onClick = { isTopUpMode = true },
                            label = { Text("+ Add / Top Up Money", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )

                        FilterChip(
                            selected = !isTopUpMode,
                            onClick = { isTopUpMode = false },
                            label = { Text("Set Total Limit", style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }

                    if (isTopUpMode) {
                        OutlinedTextField(
                            value = addAmountText,
                            onValueChange = { addAmountText = it },
                            label = { Text("Amount to Add / Top Up ($rupeeSymbol)") },
                            placeholder = { Text("e.g. 500.00") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        val addAmount = addAmountText.toDoubleOrNull() ?: 0.0
                        val newTotal = cardToEdit.totalLimitOrBalance + addAmount
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Current Limit: $rupeeSymbol${cardToEdit.totalLimitOrBalance}  →  New Total: $rupeeSymbol$newTotal",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    } else {
                        OutlinedTextField(
                            value = totalLimitText,
                            onValueChange = { totalLimitText = it },
                            label = {
                                Text(if (selectedCardType == CardType.CREDIT) "Set Total Limit ($rupeeSymbol)" else "Set Total Balance ($rupeeSymbol)")
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    OutlinedTextField(
                        value = totalLimitText,
                        onValueChange = { totalLimitText = it },
                        label = {
                            Text(if (selectedCardType == CardType.CREDIT) "Total Credit Limit ($rupeeSymbol)" else "Starting Balance ($rupeeSymbol)")
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text(
                    text = stringResource(R.string.select_theme_placeholder_text),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CardGradients.forEachIndexed { index, colors ->
                        val isSelected = index == selectedCardColorIndex
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(colors))
                                .border(
                                    width = if (isSelected) 3.dp else 0.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedCardColorIndex = index }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val finalLimit = if (cardToEdit != null && isTopUpMode) {
                        val added = addAmountText.toDoubleOrNull() ?: 0.0
                        cardToEdit.totalLimitOrBalance + added
                    } else {
                        totalLimitText.toDoubleOrNull() ?: cardToEdit?.totalLimitOrBalance ?: 5000.0
                    }

                    val updated = UserCard(
                        id = cardToEdit?.id ?: UUID.randomUUID().toString(),
                        cardName = cardName.ifBlank { if (selectedCardType == CardType.CREDIT) "Credit Card" else "Cash Account" },
                        cardHolder = cardHolder.ifBlank { "Alex Morgan" },
                        cardNumberLast4 = cardNumberLast4.ifBlank { "1234" },
                        cardType = selectedCardType,
                        totalLimitOrBalance = finalLimit,
                        cardColorIndex = selectedCardColorIndex,
                        isPrimary = cardToEdit?.isPrimary ?: false
                    )
                    onSaveCard(updated)
                }
            ) {
                Text(if (cardToEdit != null) "Update Card" else "Save Card", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (cardToEdit != null) {
                    TextButton(
                        onClick = { showDeleteConfirmDialog = true }
                    ) {
                        Text("Delete Card", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )

    // Delete Confirmation Prompt
    if (showDeleteConfirmDialog && cardToEdit != null) {
        DeleteConfirmationDialog(
            title = "Delete Payment Card?",
            message = "Are you sure you want to delete '${cardToEdit.cardName}'? This action cannot be undone.",
            onConfirmDelete = {
                onDeleteCard(cardToEdit.id)
                onDismiss()
            },
            onDismiss = { showDeleteConfirmDialog = false }
        )
    }
}
