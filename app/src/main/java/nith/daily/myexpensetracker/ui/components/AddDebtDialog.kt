package nith.daily.myexpensetracker.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import nith.daily.myexpensetracker.R
import nith.daily.myexpensetracker.data.model.DebtItem
import nith.daily.myexpensetracker.data.model.DebtType
import nith.daily.myexpensetracker.ui.Utils.rupeeSymbol
import java.util.UUID

@Composable
fun AddDebtDialog(
    debtToEdit: DebtItem? = null,
    onSaveDebt: (DebtItem) -> Unit,
    onDeleteDebt: ((String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var personName by remember(debtToEdit) { mutableStateOf(debtToEdit?.personName ?: "") }
    var amountText by remember(debtToEdit) { mutableStateOf(debtToEdit?.amount?.toString() ?: "") }
    var debtType by remember(debtToEdit) { mutableStateOf(debtToEdit?.type ?: DebtType.LENT) }
    var note by remember(debtToEdit) { mutableStateOf(debtToEdit?.note ?: "") }
    var isSettled by remember(debtToEdit) { mutableStateOf(debtToEdit?.isSettled ?: false) }
    var isError by remember { mutableStateOf(false) }

    val isEditing = debtToEdit != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEditing) stringResource(R.string.edit_debt_record_text) else stringResource(
                        R.string.add_debt_loan_record_text
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (isEditing && onDeleteDebt != null) {
                    IconButton(
                        onClick = {
                            onDeleteDebt(debtToEdit.id)
                            onDismiss()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.delete_debt_record_text),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Type Switcher: Lent vs Borrowed
                Text(
                    text = stringResource(R.string.record_type_text),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DebtType.entries.forEach { type ->
                        val selected = debtType == type
                        Surface(
                            onClick = { debtType = type },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) {
                                if (type == DebtType.LENT) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            },
                            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        ) {
                            Text(
                                text = if (type == DebtType.LENT) stringResource(R.string.lent_owed_to_me_text) else stringResource(
                                    R.string.borrowed_i_owe_text
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 10.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = personName,
                    onValueChange = { personName = it },
                    label = { Text(stringResource(R.string.person_name_text)) },
                    placeholder = { Text(stringResource(R.string.person_name_ex__text)) },
                    singleLine = true,
                    isError = isError && personName.isBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text(stringResource(R.string.amount_text, rupeeSymbol)) },
                    placeholder = { Text("50.00") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    isError = isError && (amountText.toDoubleOrNull() == null || amountText.toDoubleOrNull()!! <= 0),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(stringResource(R.string.note_description_text)) },
                    placeholder = { Text(stringResource(R.string.note_desc_ex_text)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                if (isEditing) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(
                                R.string.status_text,
                                if (isSettled) stringResource(R.string.settled_text) else stringResource(
                                    R.string.pending_text
                                )
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Button(
                            onClick = { isSettled = !isSettled },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(if (isSettled) stringResource(R.string.mark_pending_text) else stringResource(
                                R.string.mark_settled_text
                            ))
                        }
                    }
                }

                if (isError) {
                    Text(
                        text = stringResource(R.string.add_debt_error_text),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull()
                    if (personName.isBlank() || amount == null || amount <= 0) {
                        isError = true
                    } else {
                        onSaveDebt(
                            DebtItem(
                                id = debtToEdit?.id ?: UUID.randomUUID().toString(),
                                personName = personName.trim(),
                                amount = amount,
                                type = debtType,
                                dueDate = debtToEdit?.dueDate ?: (System.currentTimeMillis() + (7 * 24 * 60 * 60 * 1000L)),
                                note = note.trim(),
                                isSettled = isSettled
                            )
                        )
                        onDismiss()
                    }
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (isEditing) stringResource(R.string.save_changes_text) else stringResource(R.string.save_debt_record_text), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(stringResource(R.string.cancel_text))
            }
        },
        shape = RoundedCornerShape(20.dp)
    )
}

@Composable
fun AddDebtDialog(
    onAddDebt: (DebtItem) -> Unit,
    onDismiss: () -> Unit
) {
    AddDebtDialog(
        debtToEdit = null,
        onSaveDebt = onAddDebt,
        onDeleteDebt = null,
        onDismiss = onDismiss
    )
}
