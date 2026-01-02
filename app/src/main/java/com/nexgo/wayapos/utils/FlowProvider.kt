package com.nexgo.wayapos.utils

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

abstract class FlowProvider<T> {
    private val _flow: MutableStateFlow<T?> = MutableStateFlow(null)
    val flow: StateFlow<T?> = _flow

    fun send(data: T?) {
        _flow.value = data
    }

    fun reset() {
        _flow.value = null
    }
}