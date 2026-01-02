package com.nexgo.wayapos.utils

class Event<T>(val content: T) {

    val peek: T = content

    var isHandled: Boolean = false
        private set

    val getContentIfNotHandled: T?
        get() {
            return if (isHandled) {
                null
            } else {
                isHandled = true
                content
            }
        }
}