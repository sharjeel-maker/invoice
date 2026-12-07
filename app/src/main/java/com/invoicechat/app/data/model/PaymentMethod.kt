package com.invoicechat.app.data.model

enum class PaymentMethod(val label: String) {
    BANK_TRANSFER("Bank Transfer"),
    CASH("Cash"),
    CREDIT_CARD("Card Payment"),
    CHEQUE("Cheque"),
    ONLINE("Online Payment")
}
