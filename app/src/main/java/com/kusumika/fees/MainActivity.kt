package com.kusumika.fees

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kusumika.fees.ui.AppState
import com.kusumika.fees.ui.FeeViewModel
import com.kusumika.fees.ui.screens.*
import com.kusumika.fees.ui.theme.KusumikaMissionFeesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            KusumikaMissionFeesTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FeeManagementApp()
                }
            }
        }
    }
}

@Composable
fun FeeManagementApp() {
    val viewModel: FeeViewModel = viewModel(
        factory = FeeViewModelFactory(androidx.compose.ui.platform.LocalContext.current)
    )
    
    val appState by viewModel.appState.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val studentDetails by viewModel.studentDetails.collectAsState()
    val paymentReceipt by viewModel.paymentReceipt.collectAsState()
    
    // Handle different app states
    when (val state = appState) {
        is AppState.NeedExcelFile -> {
            FileLoaderScreen(
                onFileSelected = { uri ->
                    viewModel.loadExcelFile(uri)
                }
            )
        }
        
        is AppState.Loading -> {
            LoadingScreen(message = state.message)
        }
        
        is AppState.Ready -> {
            StudentSearchScreen(
                searchResults = searchResults,
                onSearchQueryChange = { query ->
                    viewModel.searchStudents(query)
                },
                onStudentSelected = { rowIndex ->
                    viewModel.selectStudent(rowIndex)
                }
            )
        }
        
        is AppState.FeeEntry -> {
            FeeEntryScreen(
                studentDetails = studentDetails,
                onBack = {
                    viewModel.backToSearch()
                },
                onRecordPayment = { amount ->
                    studentDetails?.let {
                        viewModel.recordPayment(it.rowIndex, amount)
                    }
                }
            )
        }
        
        is AppState.ReceiptGenerated -> {
            ReceiptScreen(
                receipt = paymentReceipt,
                onDone = {
                    viewModel.backToSearch()
                },
                onPrint = {
                    // Screenshot captured in ReceiptScreen
                    // This is placeholder for future print integration
                }
            )
        }
        
        is AppState.Error -> {
            ErrorScreen(
                message = state.message,
                onDismiss = {
                    viewModel.clearError()
                }
            )
        }
    }
}

@Composable
fun LoadingScreen(message: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
fun ErrorScreen(
    message: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Text("⚠️", style = MaterialTheme.typography.headlineLarge)
        },
        title = {
            Text("Error")
        },
        text = {
            Text(message)
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("OK")
            }
        }
    )
}

/**
 * ViewModel Factory to pass Context
 */
class FeeViewModelFactory(
    private val context: android.content.Context
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(com.kusumika.fees.ui.FeeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return com.kusumika.fees.ui.FeeViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
