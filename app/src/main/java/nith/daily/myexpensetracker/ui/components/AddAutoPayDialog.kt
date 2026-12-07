package nith.daily.myexpensetracker.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import nith.daily.myexpensetracker.data.model.AutoPay
import nith.daily.myexpensetracker.data.model.AutoPayFrequency
import nith.daily.myexpensetracker.data.model.ExpenseCategory
import nith.daily.myexpensetracker.ui.Utils.rupeeSymbol
import java.util.UUID

@Composable
fun AddAutoPayDialog(
    autoPayToEdit: AutoPay? = null,
    onSaveAutoPay: (AutoPay) -> Unit,
    onDeleteAutoPay: ((String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var title by remember(autoPayToEdit) { mutableStateOf(autoPayToEdit?.title ?: "") }
    var amountText by remember(autoPayToEdit) { mutableStateOf(autoPayToEdit?.amount?.toString() ?: "") }
    var provider by remember(autoPayToEdit) { mutableStateOf(autoPayToEdit?.provider ?: "") }
    var selectedCategory by remember(autoPayToEdit) { mutableStateOf(autoPayToEdit?.category ?: ExpenseCategory.UTILITIES) }
    var frequency by remember(autoPayToEdit) { mutableStateOf(autoPayToEdit?.frequency ?: AutoPayFrequency.MONTHLY) }
    var isError by remember { mutableStateOf(false) }

    val isEditing = autoPayToEdit != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEditing) "Edit Auto-Pay Bill" else "Add Auto-Pay Bill",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (isEditing && onDeleteAutoPay != null) {
                    IconButton(
                        onClick = {
                            onDeleteAutoPay(autoPayToEdit.id)
                            onDismiss()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Auto-Pay",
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
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Bill Title *") },
                    placeholder = { Text("e.g. Internet Bill, Netflix, Rent") },
                    singleLine = true,
                    isError = isError && title.isBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount ($rupeeSymbol) *") },
                    placeholder = { Text("65.00") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    isError = isError && (amountText.toDoubleOrNull() == null || amountText.toDoubleOrNull()!! <= 0),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = provider,
                    onValueChange = { provider = it },
                    label = { Text("Provider / Biller") },
                    placeholder = { Text("e.g. AeroNet Telecom, Netflix Inc") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Text(
                    text = "Billing Frequency",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AutoPayFrequency.entries.forEach { freq ->
                        val selected = frequency == freq
                        Surface(
                            onClick = { frequency = freq },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        ) {
                            Text(
                                text = freq.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 8.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ExpenseCategory.entries.forEach { cat ->
                        val selected = selectedCategory == cat
                        Surface(
                            onClick = { selectedCategory = cat },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) cat.color else cat.color.copy(alpha = 0.15f),
                            contentColor = if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface
                        ) {
                            Text(
                                text = cat.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                if (isError) {
                    Text(
                        text = "Please enter a title and valid positive amount",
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
                    if (title.isBlank() || amount == null || amount <= 0) {
                        isError = true
                    } else {
                        onSaveAutoPay(
                            AutoPay(
                                id = autoPayToEdit?.id ?: UUID.randomUUID().toString(),
                                title = title.trim(),
                                amount = amount,
                                category = selectedCategory,
                                frequency = frequency,
                                dueDate = autoPayToEdit?.dueDate ?: (System.currentTimeMillis() + (7 * 24 * 60 * 60 * 1000L)),
                                isPaid = autoPayToEdit?.isPaid ?: false,
                                provider = provider.ifBlank { "Auto-Biller" }
                            )
                        )
                        onDismiss()
                    }
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (isEditing) "Save Changes" else "Add Bill", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Cancel")
            }
        },
        shape = RoundedCornerShape(20.dp)
    )
}

@Composable
fun AddAutoPayDialog(
    onAddAutoPay: (AutoPay) -> Unit,
    onDismiss: () -> Unit
) {
    AddAutoPayDialog(
        autoPayToEdit = null,
        onSaveAutoPay = onAddAutoPay,
        onDeleteAutoPay = null,
        onDismiss = onDismiss
    )
}
