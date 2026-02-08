package com.kusumika.fees.data.model

import java.time.LocalDate

/**
 * Student fee data - matches Excel row structure
 */
data class StudentFeeData(
    // Student Info
    val rollNo: Int,
    val name: String,
    val className: String,
    
    // Payment Amounts (14 columns)
    val adP: Double = 0.0,      // H - Admission Payment
    val orP: Double = 0.0,      // J - Orientation Payment
    val jan: Double = 0.0,      // L - January
    val feb: Double = 0.0,      // N - February
    val mar: Double = 0.0,      // P - March
    val apr: Double = 0.0,      // R - April
    val may: Double = 0.0,      // T - May
    val jun: Double = 0.0,      // V - June
    val jul: Double = 0.0,      // X - July
    val aug: Double = 0.0,      // Z - August
    val sep: Double = 0.0,      // AB - September
    val oct: Double = 0.0,      // AD - October
    val nov: Double = 0.0,      // AF - November
    val dec: Double = 0.0,      // AH - December
    
    // Configuration Values
    val adM: Double,            // AN - Admission Amount
    val oneM: Double,           // AQ - Monthly Fee
    val pDue: Double = 0.0,     // AJ - Previous Due
    var concession: Double = 0.0 // AK - Concession (editable)
)

/**
 * Calculated fee values
 */
data class CalculatedFees(
    val tPay: Double,       // G - Total Paid
    val ay: Double,         // AO - Annual Yearly Amount
    val wm: Double,         // AP - Worked Months Amount
    val tAm: Double,        // AL - Total Amount
    val mAm: Double,        // AM - Monthly Amount
    val mDue: Double,       // E - Monthly Due
    val tDue: Double        // F - Total Due
)

/**
 * Student search result
 */
data class StudentSearchResult(
    val rowIndex: Int,
    val rollNo: Int,
    val name: String,
    val className: String,
    val totalDue: Double,
    val totalPaid: Double,
    val monthlyDue: Double
)

/**
 * Complete student details for fee entry
 */
data class StudentDetails(
    val rowIndex: Int,
    val studentData: StudentFeeData,
    val calculated: CalculatedFees,
    val nextPaymentColumn: String?,
    val nextPaymentColumnName: String?
)

/**
 * Payment receipt data
 */
data class PaymentReceipt(
    val studentName: String,
    val rollNo: Int,
    val className: String,
    val amountPaid: Double,
    val paymentType: String,
    val totalPaid: Double,
    val totalDue: Double,
    val monthlyDue: Double,
    val paymentDate: LocalDate,
    val receiptId: String
)

/**
 * Result wrapper for operations
 */
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
}
