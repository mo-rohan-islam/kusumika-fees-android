package com.kusumika.fees.data.repository

import android.content.Context
import android.net.Uri
import com.kusumika.fees.data.excel.ExcelFeeManager
import com.kusumika.fees.data.model.*

/**
 * Repository for fee operations
 */
class FeeRepository(context: Context) {
    
    private val excelManager = ExcelFeeManager(context)
    
    suspend fun loadExcelFile(uri: Uri): Result<Boolean> {
        return excelManager.loadExcelFile(uri)
    }
    
    suspend fun searchStudents(query: String): List<StudentSearchResult> {
        return excelManager.searchStudents(query)
    }
    
    suspend fun getStudentDetails(rowIndex: Int): Result<StudentDetails> {
        return excelManager.getStudentDetails(rowIndex)
    }
    
    suspend fun recordPayment(rowIndex: Int, amount: Double): Result<PaymentReceipt> {
        return excelManager.recordPayment(rowIndex, amount)
    }
    
    suspend fun updateConcession(rowIndex: Int, concession: Double): Result<Boolean> {
        return excelManager.updateConcession(rowIndex, concession)
    }
    
    suspend fun syncToOneDrive(): Result<Boolean> {
        return excelManager.syncToOriginalLocation()
    }
    
    fun close() {
        excelManager.close()
    }
}
