package com.antiphone.app.trigger

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Singleton
class TriggerPresenceHub @Inject constructor() {
    private val _cdmAddresses = MutableStateFlow<Set<String>>(emptySet())
    val cdmAddresses: StateFlow<Set<String>> = _cdmAddresses.asStateFlow()

    fun appeared(address: String) {
        val mac = address.uppercase()
        _cdmAddresses.update { it + mac }
    }

    fun disappeared(address: String) {
        val mac = address.uppercase()
        _cdmAddresses.update { it - mac }
    }
}
