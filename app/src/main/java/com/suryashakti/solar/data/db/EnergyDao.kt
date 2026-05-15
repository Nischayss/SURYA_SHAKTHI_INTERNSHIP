package com.suryashakti.solar.data.db

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.suryashakti.solar.data.model.Appliance
import com.suryashakti.solar.data.model.EnergyLog
import com.suryashakti.solar.data.model.SaleTransaction

@Dao
interface EnergyDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: EnergyLog)

    @Query("SELECT * FROM energy_logs ORDER BY date DESC")
    fun getAllLogs(): LiveData<List<EnergyLog>>

    @Query("SELECT * FROM energy_logs ORDER BY date DESC LIMIT 30")
    fun getLast30Days(): LiveData<List<EnergyLog>>

    @Query("SELECT * FROM energy_logs WHERE date = :date LIMIT 1")
    suspend fun getLogByDate(date: String): EnergyLog?

    @Query("SELECT SUM((generatedKwh - consumedKwh) * unitPrice) FROM energy_logs WHERE date >= :fromDate")
    fun getTotalSavings(fromDate: String): LiveData<Float?>

    @Query("SELECT * FROM energy_logs ORDER BY date DESC LIMIT 1")
    fun getLatestLog(): LiveData<EnergyLog?>

    @Query("DELETE FROM energy_logs")
    suspend fun deleteAll()

    @Query("DELETE FROM energy_logs WHERE id = :id")
    suspend fun deleteById(id: Int)

    // Advanced: Lifetime Stats
    @Query("SELECT SUM(generatedKwh) FROM energy_logs")
    fun getTotalGeneratedLifetime(): LiveData<Float?>

    @Query("SELECT SUM(consumedKwh) FROM energy_logs")
    fun getTotalConsumedLifetime(): LiveData<Float?>

    @Query("SELECT SUM(CASE WHEN generatedKwh < consumedKwh THEN generatedKwh ELSE consumedKwh END * unitPrice) FROM energy_logs")
    fun getAvoidedCostLifetime(): LiveData<Float?>

    @Query("SELECT SUM((generatedKwh - consumedKwh) * unitPrice) FROM energy_logs")
    fun getTotalSavingsLifetime(): LiveData<Float?>

    @Query("SELECT (SELECT TOTAL(generatedKwh - consumedKwh) FROM energy_logs) - (SELECT TOTAL(kwhSold) FROM sale_transactions)")
    fun getAvailableGridBalance(): LiveData<Float?>

    // Appliance Operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppliance(appliance: Appliance)

    @Query("SELECT * FROM appliances ORDER BY name ASC")
    fun getAllAppliances(): LiveData<List<Appliance>>

    @Delete
    suspend fun deleteAppliance(appliance: Appliance)

    // Sale Transactions
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSale(sale: SaleTransaction)

    @Query("SELECT * FROM sale_transactions ORDER BY date DESC")
    fun getAllSales(): LiveData<List<SaleTransaction>>

    @Query("SELECT SUM(kwhSold * pricePerUnit) FROM sale_transactions")
    fun getTotalEarningsFromSales(): LiveData<Float?>
    
    @Query("SELECT SUM(kwhSold) FROM sale_transactions")
    fun getTotalKwhSold(): LiveData<Float?>

    @Delete
    suspend fun deleteSale(sale: SaleTransaction)

    @Query("DELETE FROM sale_transactions")
    suspend fun deleteAllSales()
}
