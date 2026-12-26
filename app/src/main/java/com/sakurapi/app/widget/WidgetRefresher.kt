package com.sakurapi.app.widget

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

interface WidgetRefresher {
    fun refresh()

    object NoOp : WidgetRefresher {
        override fun refresh() = Unit
    }
}

@Singleton
class AndroidWidgetRefresher @Inject constructor(
    @ApplicationContext private val context: Context,
) : WidgetRefresher {
    override fun refresh() {
        SakuRapiWidgetTrigger.requestRefresh(context)
    }
}
