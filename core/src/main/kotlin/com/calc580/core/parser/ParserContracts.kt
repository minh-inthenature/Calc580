package com.calc580.core.parser

/**
 * Phase 2 boundary: structured token lexer & AST parser contracts.
 * No JavaScript eval or string substitution will ever be used.
 */
interface ExpressionNode

interface ExpressionParser {
    val isImplementedInCurrentPhase: Boolean get() = false
}
