package com.nexgo.wayapos.utils

import android.content.Context
import androidx.annotation.IntegerRes
import androidx.annotation.StringRes
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class ResourceManager @Inject constructor(
    @ApplicationContext private val context: Context
) {


    /**
     * Use this to get [String] resources from places context cannot be accessed.
     * */
    fun getString(@StringRes stringId: Int): String {
        return context.resources.getString(stringId)
    }

    /**
     * Use this to get [Integer] resources from places context cannot be accessed.
     * */
    fun getInt(@IntegerRes intId: Int): Int {
        return context.resources.getInteger(intId)
    }


}