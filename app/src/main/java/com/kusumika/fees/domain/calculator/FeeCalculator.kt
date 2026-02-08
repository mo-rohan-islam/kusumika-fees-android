package com.kusumika.fees.domain.calculator

import com.kusumika.fees.data.model.CalculatedFees
import com.kusumika.fees.data.model.StudentFeeData
import java.time.LocalDate
import kotlin.math.max

/**
 * Fee Calculator - Replicates Excel formulas in Kotlin
 * 
 * All formulas verified against FEES-2025-new.xlsx
 */
class FeeCalculator {
    
    /**
     * Calculate all derived fee values
     */
    fun calculateFees(data: StudentFeeData): CalculatedFees {
        
        // G (T-PAY): Total Paid = Sum of all 14 payment columns
        val tPay = data.adP + data.orP + data.jan + data.feb + data.mar + 
                   data.apr + data.may + data.jun + data.jul + data.aug + 
                   data.sep + data.oct + data.nov + data.dec
        
        // AR (NO): Current month number (1-12)
        val currentMonthNumber = LocalDate.now().monthValue
        
        // AO (AY): Annual Yearly Amount = Admission Amount + (Monthly Fee × 12)
        val ay = data.adM + (data.oneM * 12)
        
        // AP (WM): Worked Months Amount = Monthly Fee × Current Month Number
        val wm = data.oneM * currentMonthNumber
        
        // AL (T-AM): Total Amount = Previous Due + Annual Yearly Amount
        val tAm = data.pDue + ay
        
        // AM (M-AM): Monthly Amount = Admission Amount + Worked Months + Previous Due
        val mAm = data.adM + wm + data.pDue
        
        // E (M-DUE): Monthly Due = (Monthly Amount - Total Paid - Concession), minimum 0
        val mDue = max(0.0, mAm - tPay - data.concession)
        
        // F (T-DUE): Total Due = Total Amount - Total Paid - Concession
        val tDue = tAm - tPay - data.concession
        
        return CalculatedFees(
            tPay = tPay,
            ay = ay,
            wm = wm,
            tAm = tAm,
            mAm = mAm,
            mDue = mDue,
            tDue = tDue
        )
    }
    
    /**
     * Find the next empty payment column
     * Returns column letter (H, J, L, N, P, R, T, V, X, Z, AB, AD, AF, AH)
     */
    fun findNextEmptyPaymentColumn(data: StudentFeeData): String? {
        return when {
            data.adP == 0.0 -> "H"   // AD-P
            data.orP == 0.0 -> "J"   // OR-P
            data.jan == 0.0 -> "L"   // JAN
            data.feb == 0.0 -> "N"   // FEB
            data.mar == 0.0 -> "P"   // MR
            data.apr == 0.0 -> "R"   // AP
            data.may == 0.0 -> "T"   // MY
            data.jun == 0.0 -> "V"   // JN
            data.jul == 0.0 -> "X"   // JL
            data.aug == 0.0 -> "Z"   // AG
            data.sep == 0.0 -> "AB"  // SP
            data.oct == 0.0 -> "AD"  // OC
            data.nov == 0.0 -> "AF"  // NV
            data.dec == 0.0 -> "AH"  // DC
            else -> null  // All columns filled
        }
    }
    
    /**
     * Get payment column display name
     */
    fun getPaymentColumnName(columnLetter: String): String {
        return when (columnLetter) {
            "H" -> "Admission Payment"
            "J" -> "Orientation Payment"
            "L" -> "January"
            "N" -> "February"
            "P" -> "March"
            "R" -> "April"
            "T" -> "May"
            "V" -> "June"
            "X" -> "July"
            "Z" -> "August"
            "AB" -> "September"
            "AD" -> "October"
            "AF" -> "November"
            "AH" -> "December"
            else -> "Unknown"
        }
    }
    
    /**
     * Apply payment to student data
     */
    fun applyPayment(
        data: StudentFeeData,
        paymentColumn: String,
        amount: Double
    ): StudentFeeData {
        return when (paymentColumn) {
            "H" -> data.copy(adP = amount)
            "J" -> data.copy(orP = amount)
            "L" -> data.copy(jan = amount)
            "N" -> data.copy(feb = amount)
            "P" -> data.copy(mar = amount)
            "R" -> data.copy(apr = amount)
            "T" -> data.copy(may = amount)
            "V" -> data.copy(jun = amount)
            "X" -> data.copy(jul = amount)
            "Z" -> data.copy(aug = amount)
            "AB" -> data.copy(sep = amount)
            "AD" -> data.copy(oct = amount)
            "AF" -> data.copy(nov = amount)
            "AH" -> data.copy(dec = amount)
            else -> data
        }
    }
}
