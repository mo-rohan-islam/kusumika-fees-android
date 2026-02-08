package com.kusumika.fees.data.excel

import android.content.Context
import android.net.Uri
import com.kusumika.fees.data.model.*
import com.kusumika.fees.domain.calculator.FeeCalculator
import org.apache.poi.ss.usermodel.*
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Excel Fee Manager - Handles all Excel file operations
 */
class ExcelFeeManager(private val context: Context) {
    
    private var workbook: XSSFWorkbook? = null
    private var sheet: Sheet? = null
    private var excelFile: File? = null
    private var originalUri: Uri? = null
    private val feeCalculator = FeeCalculator()
    
    companion object {
        const val SHEET_NAME = "Fees Data"
        const val HEADER_ROW = 0
        const val DATA_START_ROW = 1
    }
    
    /**
     * Load Excel file from URI
     */
    fun loadExcelFile(uri: Uri): Result<Boolean> {
        return try {
            originalUri = uri
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return Result.Error("Cannot open file")
            
            workbook = XSSFWorkbook(inputStream)
            sheet = workbook?.getSheet(SHEET_NAME)
            
            if (sheet == null) {
                return Result.Error("Sheet '$SHEET_NAME' not found in Excel file")
            }
            
            // Copy to app's internal storage
            excelFile = File(context.filesDir, "school_fees.xlsx")
            FileOutputStream(excelFile).use { output ->
                workbook?.write(output)
            }
            
            inputStream.close()
            
            Result.Success(true)
        } catch (e: Exception) {
            Result.Error("Failed to load Excel: ${e.message}")
        }
    }
    
    /**
     * Read student data from row
     */
    private fun readStudentFromRow(rowIndex: Int): StudentFeeData? {
        val row = sheet?.getRow(rowIndex) ?: return null
        
        return try {
            StudentFeeData(
                rollNo = getNumericCellValue(row, ExcelColumns.ROLL).toInt(),
                name = getStringCellValue(row, ExcelColumns.NAME),
                className = getStringCellValue(row, ExcelColumns.CLASS),
                
                // Payment amounts
                adP = getNumericCellValue(row, ExcelColumns.AD_P),
                orP = getNumericCellValue(row, ExcelColumns.OR_P),
                jan = getNumericCellValue(row, ExcelColumns.JAN),
                feb = getNumericCellValue(row, ExcelColumns.FEB),
                mar = getNumericCellValue(row, ExcelColumns.MAR),
                apr = getNumericCellValue(row, ExcelColumns.APR),
                may = getNumericCellValue(row, ExcelColumns.MAY),
                jun = getNumericCellValue(row, ExcelColumns.JUN),
                jul = getNumericCellValue(row, ExcelColumns.JUL),
                aug = getNumericCellValue(row, ExcelColumns.AUG),
                sep = getNumericCellValue(row, ExcelColumns.SEP),
                oct = getNumericCellValue(row, ExcelColumns.OCT),
                nov = getNumericCellValue(row, ExcelColumns.NOV),
                dec = getNumericCellValue(row, ExcelColumns.DEC),
                
                // Configuration values
                adM = getNumericCellValue(row, ExcelColumns.AD_M),
                oneM = getNumericCellValue(row, ExcelColumns.ONE_M),
                pDue = getNumericCellValue(row, ExcelColumns.P_DUE),
                concession = getNumericCellValue(row, ExcelColumns.CON)
            )
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Search students by name or roll number
     */
    fun searchStudents(query: String): List<StudentSearchResult> {
        val results = mutableListOf<StudentSearchResult>()
        val lowerQuery = query.lowercase().trim()
        
        if (lowerQuery.isEmpty()) return results
        
        sheet?.let { sheet ->
            for (rowIndex in DATA_START_ROW..sheet.lastRowNum) {
                val row = sheet.getRow(rowIndex) ?: continue
                
                val rollNo = getNumericCellValue(row, ExcelColumns.ROLL).toInt()
                val name = getStringCellValue(row, ExcelColumns.NAME)
                val className = getStringCellValue(row, ExcelColumns.CLASS)
                
                // Search by name or roll number
                if (name.lowercase().contains(lowerQuery) || 
                    rollNo.toString().contains(query)) {
                    
                    val studentData = readStudentFromRow(rowIndex) ?: continue
                    val calculated = feeCalculator.calculateFees(studentData)
                    
                    results.add(
                        StudentSearchResult(
                            rowIndex = rowIndex,
                            rollNo = rollNo,
                            name = name,
                            className = className,
                            totalDue = calculated.tDue,
                            totalPaid = calculated.tPay,
                            monthlyDue = calculated.mDue
                        )
                    )
                }
                
                // Limit results to prevent performance issues
                if (results.size >= 50) break
            }
        }
        
        return results
    }
    
    /**
     * Get complete student details
     */
    fun getStudentDetails(rowIndex: Int): Result<StudentDetails> {
        val studentData = readStudentFromRow(rowIndex)
            ?: return Result.Error("Student not found")
        
        val calculated = feeCalculator.calculateFees(studentData)
        val nextColumn = feeCalculator.findNextEmptyPaymentColumn(studentData)
        
        return Result.Success(
            StudentDetails(
                rowIndex = rowIndex,
                studentData = studentData,
                calculated = calculated,
                nextPaymentColumn = nextColumn,
                nextPaymentColumnName = nextColumn?.let { 
                    feeCalculator.getPaymentColumnName(it) 
                }
            )
        )
    }
    
    /**
     * Record a fee payment
     */
    fun recordPayment(
        rowIndex: Int,
        amount: Double
    ): Result<PaymentReceipt> {
        return try {
            // Read current student data
            val studentData = readStudentFromRow(rowIndex)
                ?: return Result.Error("Student not found")
            
            // Find next empty payment column
            val paymentColumn = feeCalculator.findNextEmptyPaymentColumn(studentData)
                ?: return Result.Error("All payment columns are filled. Cannot accept more payments.")
            
            // Get the row
            val row = sheet?.getRow(rowIndex)
                ?: return Result.Error("Cannot access row")
            
            // Get column indices
            val amountColIndex = ExcelColumns.getColumnIndex(paymentColumn)
            val dateColIndex = ExcelColumns.getDateColumnIndex(paymentColumn)
            
            if (amountColIndex == -1 || dateColIndex == -1) {
                return Result.Error("Invalid payment column")
            }
            
            // 1. Write payment amount
            val amountCell = row.getCell(amountColIndex) ?: row.createCell(amountColIndex)
            amountCell.setCellValue(amount)
            
            // 2. Write payment date (STICKY - only if empty)
            val dateCell = row.getCell(dateColIndex) ?: row.createCell(dateColIndex)
            if (dateCell.cellType == CellType.BLANK || 
                (dateCell.cellType == CellType.STRING && dateCell.stringCellValue.isEmpty())) {
                val today = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"))
                dateCell.setCellValue(today)
            }
            
            // 3. Update student data with new payment
            val updatedStudentData = feeCalculator.applyPayment(
                studentData, 
                paymentColumn, 
                amount
            )
            
            // 4. Calculate all derived values
            val calculated = feeCalculator.calculateFees(updatedStudentData)
            
            // 5. Write ALL calculated values
            writeCellValue(row, ExcelColumns.T_PAY, calculated.tPay)
            writeCellValue(row, ExcelColumns.M_DUE, calculated.mDue)
            writeCellValue(row, ExcelColumns.T_DUE, calculated.tDue)
            writeCellValue(row, ExcelColumns.T_AM, calculated.tAm)
            writeCellValue(row, ExcelColumns.M_AM, calculated.mAm)
            writeCellValue(row, ExcelColumns.AY, calculated.ay)
            writeCellValue(row, ExcelColumns.WM, calculated.wm)
            
            // Current month number
            val currentMonth = LocalDate.now().monthValue
            writeCellValue(row, ExcelColumns.NO, currentMonth.toDouble())
            
            // 6. Save Excel file
            FileOutputStream(excelFile).use { output ->
                workbook?.write(output)
            }
            
            // 7. Create receipt
            val receipt = PaymentReceipt(
                studentName = updatedStudentData.name,
                rollNo = updatedStudentData.rollNo,
                className = updatedStudentData.className,
                amountPaid = amount,
                paymentType = feeCalculator.getPaymentColumnName(paymentColumn),
                totalPaid = calculated.tPay,
                totalDue = calculated.tDue,
                monthlyDue = calculated.mDue,
                paymentDate = LocalDate.now(),
                receiptId = generateReceiptId(rowIndex)
            )
            
            Result.Success(receipt)
            
        } catch (e: Exception) {
            Result.Error("Failed to record payment: ${e.message}")
        }
    }
    
    /**
     * Update concession for a student
     */
    fun updateConcession(rowIndex: Int, concession: Double): Result<Boolean> {
        return try {
            val row = sheet?.getRow(rowIndex)
                ?: return Result.Error("Row not found")
            
            // Update concession value
            writeCellValue(row, ExcelColumns.CON, concession)
            
            // Read student data
            val studentData = readStudentFromRow(rowIndex)
                ?: return Result.Error("Cannot read student data")
            
            // Recalculate with new concession
            val updatedData = studentData.copy(concession = concession)
            val calculated = feeCalculator.calculateFees(updatedData)
            
            // Update calculated fields
            writeCellValue(row, ExcelColumns.M_DUE, calculated.mDue)
            writeCellValue(row, ExcelColumns.T_DUE, calculated.tDue)
            
            // Save
            FileOutputStream(excelFile).use { output ->
                workbook?.write(output)
            }
            
            Result.Success(true)
        } catch (e: Exception) {
            Result.Error("Failed to update concession: ${e.message}")
        }
    }
    
    /**
     * Sync back to original location (OneDrive)
     */
    fun syncToOriginalLocation(): Result<Boolean> {
        return try {
            val uri = originalUri ?: return Result.Error("Original file location unknown")
            
            val outputStream = context.contentResolver.openOutputStream(uri, "w")
                ?: return Result.Error("Cannot write to original location")
            
            outputStream.use { output ->
                FileInputStream(excelFile).use { input ->
                    input.copyTo(output)
                }
            }
            
            Result.Success(true)
        } catch (e: Exception) {
            Result.Error("Sync failed: ${e.message}")
        }
    }
    
    // Helper functions
    
    private fun getStringCellValue(row: Row, colIndex: Int): String {
        val cell = row.getCell(colIndex) ?: return ""
        return when (cell.cellType) {
            CellType.STRING -> cell.stringCellValue.trim()
            CellType.NUMERIC -> cell.numericCellValue.toInt().toString()
            else -> ""
        }
    }
    
    private fun getNumericCellValue(row: Row, colIndex: Int): Double {
        val cell = row.getCell(colIndex) ?: return 0.0
        return when (cell.cellType) {
            CellType.NUMERIC -> cell.numericCellValue
            CellType.FORMULA -> {
                try {
                    cell.numericCellValue
                } catch (e: Exception) {
                    0.0
                }
            }
            CellType.BLANK -> 0.0
            else -> 0.0
        }
    }
    
    private fun writeCellValue(row: Row, colIndex: Int, value: Double) {
        val cell = row.getCell(colIndex) ?: row.createCell(colIndex)
        cell.setCellValue(value)
    }
    
    private fun generateReceiptId(rowIndex: Int): String {
        val date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
        val time = System.currentTimeMillis() % 10000
        return "REC-$date-$rowIndex-$time"
    }
    
    fun close() {
        try {
            workbook?.close()
        } catch (e: Exception) {
            // Ignore
        }
    }
}
