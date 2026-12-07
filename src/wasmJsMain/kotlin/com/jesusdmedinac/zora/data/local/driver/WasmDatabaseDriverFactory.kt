package com.jesusdmedinac.zora.data.local.driver

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.worker.createDefaultWebWorkerDriver
import com.jesusdmedinac.zora.data.local.MechanicalPrescriptionVaultDatabase
import kotlinx.coroutines.CancellationException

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
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Schema already exists
        }
    }
}
