package com.example.stockplatform.data.local.dao

import androidx.room.*
import com.example.stockplatform.data.local.entity.CompanyOverviewEntity
import com.example.stockplatform.data.local.entity.StockEntity
import kotlinx.coroutines.flow.Flow
@Dao
interface CompanyOverviewDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompanyOverview(companyOverview: CompanyOverviewEntity)

    @Query("SELECT * FROM company_overview WHERE symbol = :symbol")
    suspend fun getCompanyOverview(symbol: String): CompanyOverviewEntity?

    @Query("DELETE FROM company_overview WHERE symbol = :symbol")
    suspend fun deleteCompanyOverview(symbol: String)
}