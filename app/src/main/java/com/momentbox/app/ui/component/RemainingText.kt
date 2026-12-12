package com.momentbox.app.ui.component

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.momentbox.app.R
import com.momentbox.app.core.time.Remaining

/** 把 Remaining 语义对象翻译成界面文案，统一在 UI 层做。 */
@Composable
fun remainingLabel(remaining: Remaining): String =
    remainingLabel(LocalContext.current, remaining)

/** 非 Composable 场景（Snackbar、通知）用的重载。 */
fun remainingLabel(context: Context, remaining: Remaining): String = when (remaining) {
    Remaining.Permanent -> context.getString(R.string.remain_permanent)
    Remaining.Archived -> context.getString(R.string.remain_archived)
    Remaining.Soon -> context.getString(R.string.remain_soon)
    is Remaining.Days -> context.getString(R.string.remain_days, remaining.value)
    is Remaining.Hours -> context.getString(R.string.remain_hours, remaining.value)
    is Remaining.Minutes -> context.getString(R.string.remain_minutes, remaining.value)
}
