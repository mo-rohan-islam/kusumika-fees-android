package com.kusumika.fees.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kusumika.fees.data.model.*
import com.kusumika.fees.data.repository.FeeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Main ViewModel for the fee management app
 */
class FeeViewModel(context: Context) : ViewModel() {
    
    private val repository = FeeRepository(context)
    
    // App state
    private val _appState = MutableStateFlow<AppState>(AppState.NeedExcelFile)
    val appState: StateFlow<AppState> = _appState.asStateFlow()
    
    // Search results
    private val _searchResults = MutableStateFlow<List<StudentSearchResult>>(emptyList())
    val searchResults: StateFlow<List<StudentSearchResult>> = _searchResults.asStateFlow()
    
    // Selected student details
    private val _studentDetails = MutableStateFlow<StudentDetails?>(null)
    val studentDetails: StateFlow<StudentDetails?> = _studentDetails.asStateFlow()
    
    // Payment receipt
    private val _paymentReceipt = MutableStateFlow<PaymentReceipt?>(null)
    val paymentReceipt: StateFlow<PaymentReceipt?> = _paymentReceipt.asStateFlow()
    
    /**
     * Load Excel file
     */
    fun loadExcelFile(uri: Uri) {
        viewModelScope.launch {
            _appState.value = AppState.Loading("Loading Excel file...")
            
            when (val result = repository.loadExcelFile(uri)) {
                is Result.Success -> {
                    _appState.value = AppState.Ready
                }
                is Result.Error -> {
                    _appState.value = AppState.Error(result.message)
                }
            }
        }
    }
    
    /**
     * Search students
     */
    fun searchStudents(query: String) {
        if (query.length < 2) {
            _searchResults.value = emptyList()
            return
        }
        
        viewModelScope.launch {
            val results = repository.searchStudents(query)
            _searchResults.value = results
        }
    }
    
    /**
     * Select a student for fee entry
     */
    fun selectStudent(rowIndex: Int) {
        viewModelScope.launch {
            _appState.value = AppState.Loading("Loading student details...")
            
            when (val result = repository.getStudentDetails(rowIndex)) {
                is Result.Success -> {
                    _studentDetails.value = result.data
                    _appState.value = AppState.FeeEntry
                }
                is Result.Error -> {
                    _appState.value = AppState.Error(result.message)
                }
            }
        }
    }
    
    /**
     * Record a fee payment
     */
    fun recordPayment(rowIndex: Int, amount: Double) {
        viewModelScope.launch {
            _appState.value = AppState.Loading("Recording payment...")
            
            when (val result = repository.recordPayment(rowIndex, amount)) {
                is Result.Success -> {
                    _paymentReceipt.value = result.data
                    
                    // Automatically sync back to original location
                    repository.syncToOneDrive()
                    
                    _appState.value = AppState.ReceiptGenerated
                }
                is Result.Error -> {
                    _appState.value = AppState.Error(result.message)
                }
            }
        }
    }
    
    /**
     * Update concession
     */
    fun updateConcession(rowIndex: Int, concession: Double) {
        viewModelScope.launch {
            _appState.value = AppState.Loading("Updating concession...")
            
            when (val result = repository.updateConcession(rowIndex, concession)) {
                is Result.Success -> {
                    // Automatically sync back to original location
                    repository.syncToOneDrive()

                    // Reload student details
                    selectStudent(rowIndex)
                }
                is Result.Error -> {
                    _appState.value = AppState.Error(result.message)
                }
            }
        }
    }
    
    /**
     * Sync to OneDrive
     */
    fun syncToOneDrive() {
        viewModelScope.launch {
            _appState.value = AppState.Loading("Syncing to OneDrive...")
            
            when (val result = repository.syncToOneDrive()) {
                is Result.Success -> {
                    _appState.value = AppState.Ready
                }
                is Result.Error -> {
                    _appState.value = AppState.Error(result.message)
                }
            }
        }
    }
    
    /**
     * Navigate back to search
     */
    fun backToSearch() {
        _appState.value = AppState.Ready
        _studentDetails.value = null
        _paymentReceipt.value = null
        _searchResults.value = emptyList()
    }
    
    /**
     * Navigate back to fee entry after receipt
     */
    fun backToFeeEntry() {
        _appState.value = AppState.FeeEntry
        _paymentReceipt.value = null
    }
    
    /**
     * Clear error state
     */
    fun clearError() {
        _appState.value = AppState.Ready
    }
    
    override fun onCleared() {
        super.onCleared()
        repository.close()
    }
}

/**
 * App state sealed class
 */
sealed class AppState {
    object NeedExcelFile : AppState()
    data class Loading(val message: String) : AppState()
    object Ready : AppState()
    object FeeEntry : AppState()
    object ReceiptGenerated : AppState()
    data class Error(val message: String) : AppState()
}
