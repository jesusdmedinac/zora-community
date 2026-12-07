package com.jesusdmedinac.zora

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.jesusdmedinac.zora.data.local.driver.WasmDatabaseDriverFactory
import com.jesusdmedinac.zora.di.initKoin
import com.jesusdmedinac.zora.di.wasmPlatformModule
import com.jesusdmedinac.zora.ui.ZoraApp
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

/**
 * WebAssembly (WasmJs) Application Runner for Zora Community Edition.
 */
@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val driverFactory = WasmDatabaseDriverFactory()
    initKoin(listOf(wasmPlatformModule(driverFactory)))
    val body = document.body ?: return
    MainScope().launch {
        driverFactory.initializeSchema()
        ComposeViewport(body) {
            ZoraApp(
                onOpenManifesto = {
                    window.location.href = "/manifesto/index.html"
                },
            )
        }
    }
}
