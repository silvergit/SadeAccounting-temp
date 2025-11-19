package com.morface.sadeaccounting.data.dao

import androidx.room.*
import com.morface.sadeaccounting.data.entities.InventoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InventoryDao {

    /**
     * دریافت تمام رکوردهای موجودی انبار
     */
    @Query("SELECT * FROM inventory ORDER BY productName")
    fun getAllInventory(): Flow<List<InventoryEntity>>

    /**
     * دریافت موجودی یک محصول خاص
     */
    @Query("SELECT * FROM inventory WHERE productId = :productId")
    suspend fun getInventoryByProductId(productId: String): InventoryEntity?

    /**
     * دریافت کالاهای با موجودی کم
     */
    @Query("SELECT * FROM inventory WHERE quantity < minStock ORDER BY quantity ASC")
    fun getLowStockInventory(): Flow<List<InventoryEntity>>

    /**
     * دریافت کالاهای ناموجود
     */
    @Query("SELECT * FROM inventory WHERE quantity = 0 ORDER BY productName")
    fun getOutOfStockInventory(): Flow<List<InventoryEntity>>

    /**
     * جستجو در موجودی انبار
     */
    @Query("SELECT * FROM inventory WHERE productName LIKE '%' || :query || '%' ORDER BY productName")
    fun searchInventory(query: String): Flow<List<InventoryEntity>>

    /**
     * دریافت موجودی بر اساس دسته‌بندی
     */
    @Query("""
        SELECT i.* FROM inventory i 
        JOIN products p ON i.productId = p.id 
        WHERE p.category = :category 
        ORDER BY i.productName
    """)
    fun getInventoryByCategory(category: String): Flow<List<InventoryEntity>>

    /**
     * درج رکورد جدید موجودی
     */
    @Insert
    suspend fun insertInventory(inventory: InventoryEntity)

    /**
     * درج چندین رکورد موجودی
     */
    @Insert
    suspend fun insertAllInventory(inventoryList: List<InventoryEntity>)

    /**
     * به‌روزرسانی رکورد موجودی
     */
    @Update
    suspend fun updateInventory(inventory: InventoryEntity)

    /**
     * به‌روزرسانی موجودی یک محصول
     */
    @Query("UPDATE inventory SET quantity = :newQuantity WHERE productId = :productId")
    suspend fun updateInventoryQuantity(productId: String, newQuantity: Int)

    /**
     * افزایش موجودی یک محصول
     */
    @Query("UPDATE inventory SET quantity = quantity + :amount WHERE productId = :productId")
    suspend fun increaseInventory(productId: String, amount: Int)

    /**
     * کاهش موجودی یک محصول
     */
    @Query("UPDATE inventory SET quantity = quantity - :amount WHERE productId = :productId")
    suspend fun decreaseInventory(productId: String, amount: Int)

    /**
     * تنظیم حداقل موجودی
     */
    @Query("UPDATE inventory SET minStock = :minStock WHERE productId = :productId")
    suspend fun updateMinStock(productId: String, minStock: Int)

    /**
     * حذف رکورد موجودی
     */
    @Delete
    suspend fun deleteInventory(inventory: InventoryEntity)

    /**
     * حذف موجودی یک محصول
     */
    @Query("DELETE FROM inventory WHERE productId = :productId")
    suspend fun deleteInventoryByProductId(productId: String)

    /**
     * حذف تمام رکوردهای موجودی
     */
    @Query("DELETE FROM inventory")
    suspend fun deleteAllInventory()

    /**
     * محاسبه تعداد کل کالاها در انبار
     */
    @Query("SELECT COUNT(*) FROM inventory")
    fun getTotalProductCount(): Flow<Int>

    /**
     * محاسبه تعداد کالاهای با موجودی کم
     */
    @Query("SELECT COUNT(*) FROM inventory WHERE quantity < minStock")
    fun getLowStockCount(): Flow<Int>

    /**
     * محاسبه تعداد کالاهای ناموجود
     */
    @Query("SELECT COUNT(*) FROM inventory WHERE quantity = 0")
    fun getOutOfStockCount(): Flow<Int>

    /**
     * محاسبه مجموع موجودی کل
     */
    @Query("SELECT COALESCE(SUM(quantity), 0) FROM inventory")
    fun getTotalInventoryQuantity(): Flow<Int>

    /**
     * محاسبه ارزش کل موجودی
     */
    @Query("""
        SELECT COALESCE(SUM(i.quantity * p.price), 0) 
        FROM inventory i 
        JOIN products p ON i.productId = p.id
    """)
    fun getTotalInventoryValue(): Flow<Double>

    /**
     * دریافت آمار موجودی بر اساس دسته‌بندی
     */
    @Query("""
        SELECT 
            p.category,
            COUNT(*) as productCount,
            SUM(i.quantity) as totalQuantity,
            SUM(i.quantity * p.price) as totalValue,
            SUM(CASE WHEN i.quantity < i.minStock THEN 1 ELSE 0 END) as lowStockCount
        FROM inventory i 
        JOIN products p ON i.productId = p.id 
        GROUP BY p.category 
        ORDER BY p.category
    """)
    fun getInventoryStatsByCategory(): Flow<List<InventoryStats>>

    /**
     * دریافت تاریخچه تغییرات موجودی (ساده)
     */
    @Query("""
        SELECT 
            productId,
            productName,
            quantity,
            minStock,
            (SELECT COUNT(*) FROM transactions t WHERE t.productId = i.productId) as transactionCount
        FROM inventory i
        ORDER BY productName
    """)
    fun getInventoryWithTransactionCount(): Flow<List<InventoryWithStats>>
}

/**
 * مدل آمار موجودی بر اساس دسته‌بندی
 */
data class InventoryStats(
    val category: String,
    val productCount: Int,
    val totalQuantity: Int,
    val totalValue: Double,
    val lowStockCount: Int
)

/**
 * مدل موجودی با آمار
 */
data class InventoryWithStats(
    val productId: String,
    val productName: String,
    val quantity: Int,
    val minStock: Int,
    val transactionCount: Int
) {
    val isLowStock: Boolean get() = quantity < minStock
    val isOutOfStock: Boolean get() = quantity == 0
}