package com.jesusdmedinac.zora.di

import ai.koog.prompt.executor.clients.LLMClient
import com.jesusdmedinac.zora.ai.WasmGemmaProxyKoogClient
import com.jesusdmedinac.zora.data.local.driver.DatabaseDriverFactory
import com.jesusdmedinac.zora.data.local.driver.WasmDatabaseDriverFactory
import org.koin.dsl.module

fun wasmPlatformModule(
    driverFactory: WasmDatabaseDriverFactory = WasmDatabaseDriverFactory(),
    chatEndpointUrl: String = "/api/chat",
) = module {
    single<DatabaseDriverFactory> { driverFactory }
    single<LLMClient> { WasmGemmaProxyKoogClient(endpointUrl = chatEndpointUrl) }
}

val wasmPlatformModule = wasmPlatformModule()
