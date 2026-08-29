package com.antiphone.app.domain.model

data class TriggerDevice(
    val address: String,
    val name: String,
    val cdmAssociated: Boolean = false,
    val enabled: Boolean = true,
)
