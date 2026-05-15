package com.suryashakti.solar.data.repository

import android.app.Application
import androidx.lifecycle.LiveData
import com.suryashakti.solar.data.db.AppDatabase
import com.suryashakti.solar.data.db.EnergyDao
import com.suryashakti.solar.data.model.Appliance
import com.suryashakti.solar.data.model.EnergyLog
import com.suryashakti.solar.data.model.SaleTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class EnergyRepository(application: Application) {

    private val dao: EnergyDao = AppDatabase.getInstance(application).energyDao()

    suspend fun insert(log: EnergyLog) = withContext(Dispatchers.IO) {
        dao.insert(log)
    }

    suspend fun deleteById(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteById(id)
    }

    suspend fun deleteAll() = withContext(Dispatchers.IO) {
        dao.deleteAll()
    }

    fun getAllLogs(): LiveData<List<EnergyLog>> = dao.getAllLogs()

    fun getLast30Days(): LiveData<List<EnergyLog>> = dao.getLast30Days()

    fun getTotalSavings(fromDate: String): LiveData<Float?> = dao.getTotalSavings(fromDate)

    fun getLatestLog(): LiveData<EnergyLog?> = dao.getLatestLog()

    fun getTotalGeneratedLifetime(): LiveData<Float?> = dao.getTotalGeneratedLifetime()

    fun getTotalConsumedLifetime(): LiveData<Float?> = dao.getTotalConsumedLifetime()

    fun getAvoidedCostLifetime(): LiveData<Float?> = dao.getAvoidedCostLifetime()

    fun getTotalSavingsLifetime(): LiveData<Float?> = dao.getTotalSavingsLifetime()

    fun getAvailableGridBalance(): LiveData<Float?> = dao.getAvailableGridBalance()

    suspend fun getLogByDate(date: String): EnergyLog? = withContext(Dispatchers.IO) {
        dao.getLogByDate(date)
    }

    // Appliance Operations
    suspend fun insertAppliance(appliance: Appliance) = withContext(Dispatchers.IO) {
        dao.insertAppliance(appliance)
    }

    fun getAllAppliances(): LiveData<List<Appliance>> = dao.getAllAppliances()

    suspend fun deleteAppliance(appliance: Appliance) = withContext(Dispatchers.IO) {
        dao.deleteAppliance(appliance)
    }

    // Sale Transactions
    suspend fun insertSale(sale: SaleTransaction) = withContext(Dispatchers.IO) {
        dao.insertSale(sale)
    }

    fun getAllSales(): LiveData<List<SaleTransaction>> = dao.getAllSales()

    fun getTotalEarningsFromSales(): LiveData<Float?> = dao.getTotalEarningsFromSales()

    fun getTotalKwhSold(): LiveData<Float?> = dao.getTotalKwhSold()

    suspend fun deleteSale(sale: SaleTransaction) = withContext(Dispatchers.IO) {
        dao.deleteSale(sale)
    }

    suspend fun deleteAllSales() = withContext(Dispatchers.IO) {
        dao.deleteAllSales()
    }
}
