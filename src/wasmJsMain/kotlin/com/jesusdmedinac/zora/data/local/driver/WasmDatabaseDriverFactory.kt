package com.jesusdmedinac.zora.data.local.driver

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.worker.createDefaultWebWorkerDriver
import com.jesusdmedinac.zora.data.local.MechanicalPrescriptionVaultDatabase

/**
 * WebAssembly (WasmJs) SQLite database driver factory using [createDefaultWebWorkerDriver].
 */
class WasmDatabaseDriverFactory(
    private val driver: SqlDriver = createDefaultWebWorkerDriver(),
) : DatabaseDriverFactory {

    override fun createDriver(): SqlDriver = driver

    suspend fun initializeSchema() {
        try {
            MechanicalPrescriptionVaultDatabase.Schema.create(driver).await()
        } catch (_: Throwable) {
            // Schema already exists
        }
    }
}
