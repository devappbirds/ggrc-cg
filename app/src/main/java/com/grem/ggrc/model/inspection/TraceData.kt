package com.grem.ggrc.model.inspection

data class TraceData(
    val RegNo: String,
    val TotalFileCount: Int?,
    val ValidFileCount: Int?,
    val InvalidFileCount: Int?,
    val appVersion: String,
    val User: String,
    val processLog: String
)
