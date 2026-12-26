package com.calc580.core.errors

import com.calc580.core.settings.Language

/**
 * Taxonomy of Casio fx-580VN X ClassWiz error states.
 * Phase 1 defines the error hierarchy and recovery UX; Phase 2/3 engines emit them.
 */
sealed class CalculatorError(
    val titleEn: String,
    val titleVi: String,
    val detailEn: String,
    val detailVi: String,
    val supportsGoto: Boolean = true,
) {
    fun title(language: Language): String = if (language == Language.VI) titleVi else titleEn
    fun detail(language: Language): String = if (language == Language.VI) detailVi else detailEn

    data object SyntaxError : CalculatorError(
        "Syntax ERROR", "Lỗi cú pháp",
        "Check expression structure.", "Kiểm tra lại cấu trúc biểu thức.",
    )

    data object MathError : CalculatorError(
        "Math ERROR", "Lỗi phép tính",
        "Result exceeds range or invalid domain.", "Kết quả vượt miền hoặc ngoài tập xác định.",
    )

    data object StackError : CalculatorError(
        "Stack ERROR", "Lỗi tràn ngăn xếp",
        "Expression nesting limit exceeded.", "Vượt quá giới hạn lồng biểu thức.",
    )

    data object DimensionError : CalculatorError(
        "Dimension ERROR", "Lỗi kích thước",
        "Matrix or vector dimensions mismatch.", "Kích thước ma trận/véc-tơ không phù hợp.",
    )

    data object VariableError : CalculatorError(
        "Variable ERROR", "Lỗi biến số",
        "Undefined or missing variable.", "Biến số chưa xác định hoặc thiếu.",
    )

    data object CircularError : CalculatorError(
        "Circular ERROR", "Lỗi tham chiếu vòng",
        "Circular reference detected.", "Phát hiện tham chiếu vòng.",
    )

    data object MemoryFullError : CalculatorError(
        "Memory FULL", "Bộ nhớ đầy",
        "Insufficient memory for operation.", "Không đủ bộ nhớ cho thao tác.",
        supportsGoto = false,
    )

    data object TimeOutError : CalculatorError(
        "Time Out", "Quá thời gian",
        "Numerical computation timed out.", "Phép tính số học vượt thời gian.",
        supportsGoto = false,
    )

    data object ArgumentError : CalculatorError(
        "Argument ERROR", "Lỗi đối số",
        "Invalid function argument.", "Đối số hàm không hợp lệ.",
    )

    data object InsufficientDataError : CalculatorError(
        "No Data", "Không có dữ liệu",
        "Insufficient statistical data.", "Chưa đủ dữ liệu thống kê.",
        supportsGoto = false,
    )

    data object RangeError : CalculatorError(
        "Range ERROR", "Lỗi phạm vi",
        "Table step or range is invalid.", "Khoảng hoặc bước bảng giá trị không hợp lệ.",
        supportsGoto = false,
    )

    data object CanNotSolveError : CalculatorError(
        "Can't Solve", "Không giải được",
        "No numerical solution found.", "Không tìm được nghiệm số.",
        supportsGoto = false,
    )
}
