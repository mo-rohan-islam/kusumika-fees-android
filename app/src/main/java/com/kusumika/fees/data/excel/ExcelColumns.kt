package com.kusumika.fees.data.excel

/**
 * Excel Column Index Mapping
 * Zero-indexed column numbers for Apache POI operations
 */
object ExcelColumns {
    // Student Info
    const val SL_NO = 0         // A
    const val ROLL = 1          // B
    const val NAME = 2          // C
    const val CLASS = 3         // D
    
    // Calculated Columns (Formulas)
    const val M_DUE = 4         // E
    const val T_DUE = 5         // F
    const val T_PAY = 6         // G
    
    // Payment Amount Columns
    const val AD_P = 7          // H
    const val AD_P_DATE = 8     // I
    const val OR_P = 9          // J
    const val OR_P_DATE = 10    // K
    const val JAN = 11          // L
    const val JAN_DATE = 12     // M
    const val FEB = 13          // N
    const val FEB_DATE = 14     // O
    const val MAR = 15          // P
    const val MAR_DATE = 16     // Q
    const val APR = 17          // R
    const val APR_DATE = 18     // S
    const val MAY = 19          // T
    const val MAY_DATE = 20     // U
    const val JUN = 21          // V
    const val JUN_DATE = 22     // W
    const val JUL = 23          // X
    const val JUL_DATE = 24     // Y
    const val AUG = 25          // Z
    const val AUG_DATE = 26     // AA
    const val SEP = 27          // AB
    const val SEP_DATE = 28     // AC
    const val OCT = 29          // AD
    const val OCT_DATE = 30     // AE
    const val NOV = 31          // AF
    const val NOV_DATE = 32     // AG
    const val DEC = 33          // AH
    const val DEC_DATE = 34     // AI
    
    // Configuration/Calculated
    const val P_DUE = 35        // AJ
    const val CON = 36          // AK
    const val T_AM = 37         // AL
    const val M_AM = 38         // AM
    const val AD_M = 39         // AN
    const val AY = 40           // AO
    const val WM = 41           // AP
    const val ONE_M = 42        // AQ
    const val NO = 43           // AR
    
    /**
     * Get column index from letter
     */
    fun getColumnIndex(letter: String): Int {
        return when (letter) {
            "H" -> AD_P
            "J" -> OR_P
            "L" -> JAN
            "N" -> FEB
            "P" -> MAR
            "R" -> APR
            "T" -> MAY
            "V" -> JUN
            "X" -> JUL
            "Z" -> AUG
            "AB" -> SEP
            "AD" -> OCT
            "AF" -> NOV
            "AH" -> DEC
            else -> -1
        }
    }
    
    /**
     * Get date column index from payment column letter
     */
    fun getDateColumnIndex(paymentColumn: String): Int {
        return when (paymentColumn) {
            "H" -> AD_P_DATE
            "J" -> OR_P_DATE
            "L" -> JAN_DATE
            "N" -> FEB_DATE
            "P" -> MAR_DATE
            "R" -> APR_DATE
            "T" -> MAY_DATE
            "V" -> JUN_DATE
            "X" -> JUL_DATE
            "Z" -> AUG_DATE
            "AB" -> SEP_DATE
            "AD" -> OCT_DATE
            "AF" -> NOV_DATE
            "AH" -> DEC_DATE
            else -> -1
        }
    }
}
