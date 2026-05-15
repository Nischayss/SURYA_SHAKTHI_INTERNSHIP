package com.suryashakti.solar.data.repository

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.suryashakti.solar.data.model.Appliance
import com.suryashakti.solar.data.model.EnergyLog
import com.suryashakti.solar.data.model.SaleTransaction
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class EnergyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: EnergyRepository = EnergyRepository(application)
    val allLogs: LiveData<List<EnergyLog>> = repository.getAllLogs()
    val last30Days: LiveData<List<EnergyLog>> = repository.getLast30Days()
    val latestLog: LiveData<EnergyLog?> = repository.getLatestLog()
    val allAppliances: LiveData<List<Appliance>> = repository.getAllAppliances()
    val availableGridBalance: LiveData<Float?> = repository.getAvailableGridBalance()
    val allSales: LiveData<List<SaleTransaction>> = repository.getAllSales()
    val totalEarningsFromSales: LiveData<Float?> = repository.getTotalEarningsFromSales()

    fun insert(log: EnergyLog) = viewModelScope.launch {
        repository.insert(log)
    }

    fun deleteById(id: Int) = viewModelScope.launch {
        repository.deleteById(id)
    }

    fun deleteAll() = viewModelScope.launch {
        repository.deleteAll()
    }

    suspend fun getLogByDate(date: String): EnergyLog? {
        return repository.getLogByDate(date)
    }

    fun getTotalSavingsThisMonth(): LiveData<Float?> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val fromDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
        return repository.getTotalSavings(fromDate)
    }
    
    fun getTotalGeneratedLifetime(): LiveData<Float?> = repository.getTotalGeneratedLifetime()

    fun getTotalConsumedLifetime(): LiveData<Float?> = repository.getTotalConsumedLifetime()

    fun getTotalSavingsLifetime(): LiveData<Float?> = repository.getTotalSavingsLifetime()

    fun getTotalNetEnergy(): LiveData<Float?> = availableGridBalance

    fun getAvoidedCostLifetime(): LiveData<Float?> = repository.getAvoidedCostLifetime()

    fun getTotalKwhSold(): LiveData<Float?> = repository.getTotalKwhSold()

    fun getTodayDate(): String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    // Appliance Operations
    fun insertAppliance(appliance: Appliance) = viewModelScope.launch {
        repository.insertAppliance(appliance)
    }

    fun deleteAppliance(appliance: Appliance) = viewModelScope.launch {
        repository.deleteAppliance(appliance)
    }

    // Sale Transaction Operations
    fun insertSale(sale: SaleTransaction) = viewModelScope.launch {
        repository.insertSale(sale)
    }

    fun deleteSale(sale: SaleTransaction) = viewModelScope.launch {
        repository.deleteSale(sale)
    }

    fun deleteAllSales() = viewModelScope.launch {
        repository.deleteAllSales()
    }
}
