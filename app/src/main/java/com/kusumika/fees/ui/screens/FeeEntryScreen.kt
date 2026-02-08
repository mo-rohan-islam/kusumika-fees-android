package com.kusumika.fees.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.kusumika.fees.data.model.StudentDetails
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeeEntryScreen(
    studentDetails: StudentDetails?,
    onBack: () -> Unit,
    onRecordPayment: (Double) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    
    if (studentDetails == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }
    
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Top App Bar
        TopAppBar(
            title = { Text("Fee Payment") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary,
                navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
            )
        )
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Student Info Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = studentDetails.studentData.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row {
                        Text(
                            text = "Roll No: ${studentDetails.studentData.rollNo}",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.width(24.dp))
                        Text(
                            text = "Class: ${studentDetails.studentData.className}",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
            
            // Fee Details Card
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Fee Summary",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    FeeDetailRow(
                        label = "Total Amount",
                        value = currencyFormat.format(studentDetails.calculated.tAm)
                    )
                    
                    FeeDetailRow(
                        label = "Total Paid",
                        value = currencyFormat.format(studentDetails.calculated.tPay),
                        valueColor = MaterialTheme.colorScheme.primary
                    )
                    
                    if (studentDetails.studentData.concession > 0) {
                        FeeDetailRow(
                            label = "Concession",
                            value = currencyFormat.format(studentDetails.studentData.concession),
                            valueColor = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    
                    Divider(modifier = Modifier.padding(vertical = 12.dp))
                    
                    FeeDetailRow(
                        label = "Total Due",
                        value = currencyFormat.format(studentDetails.calculated.tDue),
                        valueColor = if (studentDetails.calculated.tDue > 0) 
                            MaterialTheme.colorScheme.error 
                        else 
                            MaterialTheme.colorScheme.primary,
                        labelStyle = MaterialTheme.typography.titleMedium,
                        valueStyle = MaterialTheme.typography.titleMedium
                    )
                    
                    FeeDetailRow(
                        label = "Monthly Due",
                        value = currencyFormat.format(studentDetails.calculated.mDue),
                        valueColor = MaterialTheme.colorScheme.secondary,
                        labelStyle = MaterialTheme.typography.titleMedium,
                        valueStyle = MaterialTheme.typography.titleMedium
                    )
                }
            }
            
            // Payment Entry Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Record Payment",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    studentDetails.nextPaymentColumnName?.let {
                        Text(
                            text = "Payment Type: $it",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    
                    if (studentDetails.nextPaymentColumn == null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "⚠️ All payment columns are filled. Cannot accept more payments.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { amountText = it },
                            label = { Text("Amount (₹)") },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            prefix = { Text("₹ ") }
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Button(
                            onClick = {
                                val amount = amountText.toDoubleOrNull()
                                if (amount != null && amount > 0) {
                                    onRecordPayment(amount)
                                    amountText = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = amountText.toDoubleOrNull()?.let { it > 0 } == true
                        ) {
                            Icon(
                                imageVector = Icons.Default.Payment,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Record Payment")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FeeDetailRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    labelStyle: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.bodyLarge,
    valueStyle: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.bodyLarge
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = labelStyle
        )
        Text(
            text = value,
            style = valueStyle,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}
