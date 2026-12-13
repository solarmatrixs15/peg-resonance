package com.lilqupa2.duxtih.presentation.app

import androidx.lifecycle.ViewModel
import com.lilqupa2.duxtih.core.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val _canGoBack = MutableStateFlow(false)
    val canGoBack: StateFlow<Boolean> = _canGoBack.asStateFlow()

    private val backStack = ArrayDeque<Screen>()

    fun navigate(target: Screen) {
        val current = _screen.value
        if (current == target) return
        if (current !is Screen.Splash) backStack.addLast(current)
        _screen.value = target
        _canGoBack.value = backStack.isNotEmpty()
    }

    fun replace(target: Screen) {
        backStack.clear()
        _screen.value = target
        _canGoBack.value = false
    }

    fun swap(target: Screen) {
        _screen.value = target
        _canGoBack.value = backStack.isNotEmpty()
    }

    fun popTo(target: Screen) {
        backStack.clear()
        _screen.value = target
        _canGoBack.value = false
    }

    fun back(): Boolean {
        val previous = backStack.removeLastOrNull() ?: return false
        _screen.value = previous
        _canGoBack.value = backStack.isNotEmpty()
        return true
    }
}
