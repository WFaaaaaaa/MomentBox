package com.momentbox.app.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/**
 * 极简 ViewModel 工厂。
 *
 * 有了它就不需要给每个页面写一个 Factory 类：
 *   viewModel(factory = viewModelFactoryFor { HomeViewModel(...) })
 */
inline fun <reified VM : ViewModel> viewModelFactoryFor(
    crossinline creator: () -> VM,
): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = creator() as T
}
