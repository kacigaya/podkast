package app.podkast.ui.helper

import android.content.Context
import android.content.ContextWrapper
import androidx.activity.ComponentActivity

/*
This file contains misc UI util functions
 */

fun Context.findActivity(): ComponentActivity? = when(this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
