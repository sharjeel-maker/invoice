package com.invoicechat.app.data.model

enum class DocType(val displayName: String, val taxTitle: String, val prefixDefault: String) {
    INVOICE("Invoice", "Tax Invoice", "INV"),
    QUOTE("Quote", "Price Quote", "QT")
}
