package com.invoicechat.app.data.model

enum class Currency(val code: String, val symbol: String, val nameEn: String) {
    AED("AED", "AED", "UAE Dirham"),
    USD("USD", "$", "US Dollar"),
    EUR("EUR", "€", "Euro"),
    GBP("GBP", "£", "British Pound"),
    SAR("SAR", "SAR", "Saudi Riyal"),
    QAR("QAR", "QAR", "Qatari Riyal"),
    OMR("OMR", "OMR", "Omani Rial"),
    BHD("BHD", "BHD", "Bahraini Dinar"),
    KWD("KWD", "KWD", "Kuwaiti Dinar"),
    INR("INR", "₹", "Indian Rupee")
}
