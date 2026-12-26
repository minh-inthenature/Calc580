package com.calc580.calculator.keyboard

import com.calc580.core.memory.MemorySlot

/**
 * Authoritative 50-key layout table for the Calc580 ClassWiz-inspired simulator.
 * Legends that could not be cross-checked directly from the physical PDF/image are marked UNVERIFIED.
 */
object Fx580KeyboardLayout {

    val topControlRow1: List<KeySpec> = listOf(
        KeySpec(KeyId.SHIFT, "SHIFT", category = KeyCategory.MODIFIER_SHIFT, accessibilityLabelEn = "Shift modifier", accessibilityLabelVi = "Phím Shift", rowIndex = 0, colIndex = 0),
        KeySpec(KeyId.ALPHA, "ALPHA", category = KeyCategory.MODIFIER_ALPHA, accessibilityLabelEn = "Alpha modifier", accessibilityLabelVi = "Phím Alpha", rowIndex = 0, colIndex = 1),
        KeySpec(KeyId.MENU, "MENU", shiftLabel = "SETUP", category = KeyCategory.CONTROL, accessibilityLabelEn = "Menu, shift Setup", accessibilityLabelVi = "Menu, Shift Cài đặt", rowIndex = 0, colIndex = 4),
        KeySpec(KeyId.ON, "ON", category = KeyCategory.CONTROL, accessibilityLabelEn = "Power On", accessibilityLabelVi = "Bật nguồn ON", rowIndex = 0, colIndex = 5),
    )

    val topControlRow2: List<KeySpec> = listOf(
        KeySpec(KeyId.OPTN, "OPTN", category = KeyCategory.CONTROL, accessibilityLabelEn = "Option menu", accessibilityLabelVi = "Tùy chọn OPTN", rowIndex = 1, colIndex = 0),
        KeySpec(KeyId.CALC, "CALC", shiftLabel = "SOLVE", alphaLabel = "=", category = KeyCategory.CONTROL, alphaToken = "=", accessibilityLabelEn = "Calculate, shift Solve", accessibilityLabelVi = "CALC, Shift Giải PT", rowIndex = 1, colIndex = 1),
        KeySpec(KeyId.INTEGRAL, "∫dx", shiftLabel = "d/dx", alphaLabel = ":", category = KeyCategory.SCIENTIFIC, primaryToken = "∫(", shiftToken = "d/dx(", alphaToken = ":", accessibilityLabelEn = "Integral, shift Derivative", accessibilityLabelVi = "Tích phân, Shift Đạo hàm", rowIndex = 1, colIndex = 4),
        KeySpec(KeyId.VAR_X, "x", shiftLabel = "QR", category = KeyCategory.SCIENTIFIC, verificationStatus = VerificationStatus.UNVERIFIED, primaryToken = "x", accessibilityLabelEn = "Variable x", accessibilityLabelVi = "Biến x", rowIndex = 1, colIndex = 5),
    )

    val dpadKeys: List<KeySpec> = listOf(
        KeySpec(KeyId.UP, "▲", category = KeyCategory.DPAD, accessibilityLabelEn = "Navigate Up", accessibilityLabelVi = "Lên", rowIndex = 0, colIndex = 2),
        KeySpec(KeyId.DOWN, "▼", category = KeyCategory.DPAD, accessibilityLabelEn = "Navigate Down", accessibilityLabelVi = "Xuống", rowIndex = 1, colIndex = 2),
        KeySpec(KeyId.LEFT, "◀", category = KeyCategory.DPAD, accessibilityLabelEn = "Navigate Left", accessibilityLabelVi = "Trái", rowIndex = 0, colIndex = 3),
        KeySpec(KeyId.RIGHT, "▶", category = KeyCategory.DPAD, accessibilityLabelEn = "Navigate Right", accessibilityLabelVi = "Phải", rowIndex = 1, colIndex = 3),
    )

    val scientificGrid: List<List<KeySpec>> = listOf(
        listOf(
            KeySpec(KeyId.FRAC, "a/b", shiftLabel = "d/c", category = KeyCategory.SCIENTIFIC, primaryToken = "⁄", accessibilityLabelEn = "Fraction", accessibilityLabelVi = "Phân số", rowIndex = 2, colIndex = 0),
            KeySpec(KeyId.SQRT, "√□", shiftLabel = "∛□", category = KeyCategory.SCIENTIFIC, primaryToken = "√(", shiftToken = "∛(", accessibilityLabelEn = "Square root, shift Cube root", accessibilityLabelVi = "Căn bậc hai, Shift Căn bậc ba", rowIndex = 2, colIndex = 1),
            KeySpec(KeyId.X_SQ, "x²", shiftLabel = "x³", baseNLabel = "DEC", category = KeyCategory.SCIENTIFIC, primaryToken = "²", shiftToken = "³", accessibilityLabelEn = "Square, shift Cube", accessibilityLabelVi = "Bình phương, Shift Lập phương", rowIndex = 2, colIndex = 2),
            KeySpec(KeyId.X_POW, "x^□", shiftLabel = "ⁿ√□", baseNLabel = "HEX", category = KeyCategory.SCIENTIFIC, primaryToken = "^(", shiftToken = "ⁿ√(", accessibilityLabelEn = "Power, shift nth root", accessibilityLabelVi = "Lũy thừa, Shift Căn bậc n", rowIndex = 2, colIndex = 3),
            KeySpec(KeyId.LOG_BASE, "log□", shiftLabel = "10^□", baseNLabel = "BIN", category = KeyCategory.SCIENTIFIC, primaryToken = "log□(", shiftToken = "10^(", accessibilityLabelEn = "Logarithm, shift 10 to the power", accessibilityLabelVi = "Logarit, Shift 10 mũ", rowIndex = 2, colIndex = 4),
            KeySpec(KeyId.LN, "ln", shiftLabel = "e^□", baseNLabel = "OCT", category = KeyCategory.SCIENTIFIC, primaryToken = "ln(", shiftToken = "e^(", accessibilityLabelEn = "Natural log, shift e to the power", accessibilityLabelVi = "Log tự nhiên, Shift e mũ", rowIndex = 2, colIndex = 5),
        ),
        listOf(
            KeySpec(KeyId.NEG, "(-)", shiftLabel = "FACT", alphaLabel = "A", baseNLabel = "A", category = KeyCategory.SCIENTIFIC, verificationStatus = VerificationStatus.UNVERIFIED, menuShortcut = "A", memorySlot = MemorySlot.A, primaryToken = "(-)", alphaToken = "A", accessibilityLabelEn = "Negative sign, alpha A", accessibilityLabelVi = "Dấu âm, Alpha A", rowIndex = 3, colIndex = 0),
            KeySpec(KeyId.DMS, "°'″", shiftLabel = "←", alphaLabel = "B", baseNLabel = "B", category = KeyCategory.SCIENTIFIC, verificationStatus = VerificationStatus.UNVERIFIED, menuShortcut = "B", memorySlot = MemorySlot.B, primaryToken = "°", alphaToken = "B", accessibilityLabelEn = "Degrees minutes seconds, alpha B", accessibilityLabelVi = "Độ phút giây, Alpha B", rowIndex = 3, colIndex = 1),
            KeySpec(KeyId.RECIP, "x⁻¹", shiftLabel = "x!", alphaLabel = "C", baseNLabel = "C", category = KeyCategory.SCIENTIFIC, menuShortcut = "C", memorySlot = MemorySlot.C, primaryToken = "⁻¹", shiftToken = "!", alphaToken = "C", accessibilityLabelEn = "Reciprocal, shift Factorial, alpha C", accessibilityLabelVi = "Nghịch đảo, Shift Giai thừa, Alpha C", rowIndex = 3, colIndex = 2),
            KeySpec(KeyId.SIN, "sin", shiftLabel = "sin⁻¹", alphaLabel = "D", baseNLabel = "D", category = KeyCategory.SCIENTIFIC, memorySlot = MemorySlot.D, primaryToken = "sin(", shiftToken = "sin⁻¹(", alphaToken = "D", accessibilityLabelEn = "Sine, shift Arcsine, alpha D", accessibilityLabelVi = "Sin, Shift Arcsin, Alpha D", rowIndex = 3, colIndex = 3),
            KeySpec(KeyId.COS, "cos", shiftLabel = "cos⁻¹", alphaLabel = "E", baseNLabel = "E", category = KeyCategory.SCIENTIFIC, memorySlot = MemorySlot.E, primaryToken = "cos(", shiftToken = "cos⁻¹(", alphaToken = "E", accessibilityLabelEn = "Cosine, shift Arccosine, alpha E", accessibilityLabelVi = "Cos, Shift Arccos, Alpha E", rowIndex = 3, colIndex = 4),
            KeySpec(KeyId.TAN, "tan", shiftLabel = "tan⁻¹", alphaLabel = "F", baseNLabel = "F", category = KeyCategory.SCIENTIFIC, memorySlot = MemorySlot.F, primaryToken = "tan(", shiftToken = "tan⁻¹(", alphaToken = "F", accessibilityLabelEn = "Tangent, shift Arctangent, alpha F", accessibilityLabelVi = "Tan, Shift Arctan, Alpha F", rowIndex = 3, colIndex = 5),
        ),
        listOf(
            KeySpec(KeyId.STO, "STO", shiftLabel = "RCL", alphaLabel = "i", category = KeyCategory.SCIENTIFIC, verificationStatus = VerificationStatus.UNVERIFIED, alphaToken = "i", accessibilityLabelEn = "Store, shift Recall", accessibilityLabelVi = "Lưu STO, Shift Gọi RCL", rowIndex = 4, colIndex = 0),
            KeySpec(KeyId.ENG, "ENG", shiftLabel = "←", alphaLabel = "∠", category = KeyCategory.SCIENTIFIC, verificationStatus = VerificationStatus.UNVERIFIED, alphaToken = "∠", accessibilityLabelEn = "Engineering notation", accessibilityLabelVi = "Ký hiệu kỹ thuật ENG", rowIndex = 4, colIndex = 1),
            KeySpec(KeyId.LPAREN, "(", shiftLabel = "%", category = KeyCategory.SCIENTIFIC, primaryToken = "(", shiftToken = "%", accessibilityLabelEn = "Left parenthesis, shift Percent", accessibilityLabelVi = "Mở ngoặc, Shift Phần trăm", rowIndex = 4, colIndex = 2),
            KeySpec(KeyId.RPAREN, ")", shiftLabel = ",", alphaLabel = "x", category = KeyCategory.SCIENTIFIC, memorySlot = MemorySlot.X, primaryToken = ")", shiftToken = ",", alphaToken = "x", accessibilityLabelEn = "Right parenthesis, shift Comma, alpha x", accessibilityLabelVi = "Đóng ngoặc, Shift Dấu phẩy, Alpha x", rowIndex = 4, colIndex = 3),
            KeySpec(KeyId.S_TO_D, "S⇔D", shiftLabel = "f⇔d", alphaLabel = "y", category = KeyCategory.SCIENTIFIC, verificationStatus = VerificationStatus.UNVERIFIED, memorySlot = MemorySlot.Y, alphaToken = "y", accessibilityLabelEn = "Standard to Decimal, alpha y", accessibilityLabelVi = "Chuyển S⇔D, Alpha y", rowIndex = 4, colIndex = 4),
            KeySpec(KeyId.M_PLUS, "M+", shiftLabel = "M-", alphaLabel = "M", category = KeyCategory.SCIENTIFIC, memorySlot = MemorySlot.M, alphaToken = "M", accessibilityLabelEn = "Memory plus, shift Memory minus, alpha M", accessibilityLabelVi = "Cộng bộ nhớ M+, Shift M-, Alpha M", rowIndex = 4, colIndex = 5),
        ),
    )

    val numericGrid: List<List<KeySpec>> = listOf(
        listOf(
            KeySpec(KeyId.DIGIT_7, "7", shiftLabel = "CONST", category = KeyCategory.NUMERIC, menuShortcut = "7", primaryToken = "7", accessibilityLabelEn = "7, shift Constants", accessibilityLabelVi = "7, Shift Hằng số", rowIndex = 5, colIndex = 0),
            KeySpec(KeyId.DIGIT_8, "8", shiftLabel = "CONV", category = KeyCategory.NUMERIC, menuShortcut = "8", primaryToken = "8", accessibilityLabelEn = "8, shift Conversions", accessibilityLabelVi = "8, Shift Chuyển đổi đơn vị", rowIndex = 5, colIndex = 1),
            KeySpec(KeyId.DIGIT_9, "9", shiftLabel = "RESET", category = KeyCategory.NUMERIC, menuShortcut = "9", primaryToken = "9", accessibilityLabelEn = "9, shift Reset", accessibilityLabelVi = "9, Shift Đặt lại", rowIndex = 5, colIndex = 2),
            KeySpec(KeyId.DEL, "DEL", shiftLabel = "INS", category = KeyCategory.DELETE_CLEAR, accessibilityLabelEn = "Delete, shift Insert", accessibilityLabelVi = "Xóa DEL, Shift Chèn INS", rowIndex = 5, colIndex = 3),
            KeySpec(KeyId.AC, "AC", shiftLabel = "OFF", category = KeyCategory.DELETE_CLEAR, accessibilityLabelEn = "All Clear, shift Power Off", accessibilityLabelVi = "Xóa hết AC, Shift Tắt máy", rowIndex = 5, colIndex = 4),
        ),
        listOf(
            KeySpec(KeyId.DIGIT_4, "4", menuShortcut = "4", category = KeyCategory.NUMERIC, primaryToken = "4", accessibilityLabelEn = "4", accessibilityLabelVi = "4", rowIndex = 6, colIndex = 0),
            KeySpec(KeyId.DIGIT_5, "5", menuShortcut = "5", category = KeyCategory.NUMERIC, primaryToken = "5", accessibilityLabelEn = "5", accessibilityLabelVi = "5", rowIndex = 6, colIndex = 1),
            KeySpec(KeyId.DIGIT_6, "6", menuShortcut = "6", category = KeyCategory.NUMERIC, primaryToken = "6", accessibilityLabelEn = "6", accessibilityLabelVi = "6", rowIndex = 6, colIndex = 2),
            KeySpec(KeyId.MUL, "×", shiftLabel = "nPr", category = KeyCategory.OPERATOR, primaryToken = "×", shiftToken = " nPr ", accessibilityLabelEn = "Multiply, shift Permutation nPr", accessibilityLabelVi = "Nhân, Shift Chỉnh hợp nPr", rowIndex = 6, colIndex = 3),
            KeySpec(KeyId.DIV, "÷", shiftLabel = "nCr", category = KeyCategory.OPERATOR, primaryToken = "÷", shiftToken = " nCr ", accessibilityLabelEn = "Divide, shift Combination nCr", accessibilityLabelVi = "Chia, Shift Tổ hợp nCr", rowIndex = 6, colIndex = 4),
        ),
        listOf(
            KeySpec(KeyId.DIGIT_1, "1", menuShortcut = "1", category = KeyCategory.NUMERIC, primaryToken = "1", accessibilityLabelEn = "1", accessibilityLabelVi = "1", rowIndex = 7, colIndex = 0),
            KeySpec(KeyId.DIGIT_2, "2", menuShortcut = "2", category = KeyCategory.NUMERIC, primaryToken = "2", accessibilityLabelEn = "2", accessibilityLabelVi = "2", rowIndex = 7, colIndex = 1),
            KeySpec(KeyId.DIGIT_3, "3", menuShortcut = "3", category = KeyCategory.NUMERIC, primaryToken = "3", accessibilityLabelEn = "3", accessibilityLabelVi = "3", rowIndex = 7, colIndex = 2),
            KeySpec(KeyId.PLUS, "+", shiftLabel = "Pol", category = KeyCategory.OPERATOR, primaryToken = "+", shiftToken = "Pol(", accessibilityLabelEn = "Plus, shift Polar", accessibilityLabelVi = "Cộng, Shift Tọa độ cực", rowIndex = 7, colIndex = 3),
            KeySpec(KeyId.MINUS, "−", shiftLabel = "Rec", category = KeyCategory.OPERATOR, primaryToken = "−", shiftToken = "Rec(", accessibilityLabelEn = "Minus, shift Rectangular", accessibilityLabelVi = "Trừ, Shift Tọa độ Đề-các", rowIndex = 7, colIndex = 4),
        ),
        listOf(
            KeySpec(KeyId.DIGIT_0, "0", shiftLabel = "Rnd", category = KeyCategory.NUMERIC, primaryToken = "0", shiftToken = "Rnd(", accessibilityLabelEn = "0, shift Round", accessibilityLabelVi = "0, Shift Làm tròn", rowIndex = 8, colIndex = 0),
            KeySpec(KeyId.DOT, ".", shiftLabel = "Ran#", alphaLabel = "RanInt", category = KeyCategory.NUMERIC, verificationStatus = VerificationStatus.UNVERIFIED, primaryToken = ".", shiftToken = "Ran#", alphaToken = "RanInt(", accessibilityLabelEn = "Decimal point, shift Random", accessibilityLabelVi = "Dấu thập phân, Shift Ngẫu nhiên", rowIndex = 8, colIndex = 1),
            KeySpec(KeyId.EXP10, "×10ˣ", shiftLabel = "π", alphaLabel = "e", category = KeyCategory.NUMERIC, primaryToken = "×10^", shiftToken = "π", alphaToken = "e", accessibilityLabelEn = "Times 10 to power x, shift Pi, alpha e", accessibilityLabelVi = "Nhân 10 mũ x, Shift Pi, Alpha e", rowIndex = 8, colIndex = 2),
            KeySpec(KeyId.ANS, "Ans", shiftLabel = "PreAns", category = KeyCategory.NUMERIC, memorySlot = MemorySlot.ANS, primaryToken = "Ans", shiftToken = "PreAns", accessibilityLabelEn = "Previous answer", accessibilityLabelVi = "Kết quả trước Ans", rowIndex = 8, colIndex = 3),
            KeySpec(KeyId.EQUALS, "=", shiftLabel = "≈", category = KeyCategory.EQUALS, accessibilityLabelEn = "Equals", accessibilityLabelVi = "Bằng", rowIndex = 8, colIndex = 4),
        ),
    )

    val allKeys: List<KeySpec> =
        topControlRow1 +
            topControlRow2 +
            dpadKeys +
            scientificGrid.flatten() +
            numericGrid.flatten()

    private val keyMap: Map<KeyId, KeySpec> = allKeys.associateBy { it.id }

    fun specOf(id: KeyId): KeySpec = keyMap.getValue(id)
}
