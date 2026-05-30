package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // ------------------- Users -------------------
    @Query("SELECT * FROM users ORDER BY id DESC")
    fun getAllUsersFlow(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Int): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Update
    suspend fun updateUser(user: User)

    // ------------------- Customers -------------------
    @Query("SELECT * FROM customers ORDER BY name ASC")
    fun getAllCustomersFlow(): Flow<List<Customer>>

    @Query("SELECT * FROM customers WHERE code = :code LIMIT 1")
    suspend fun getCustomerByCode(code: String): Customer?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: Customer)

    @Update
    suspend fun updateCustomer(customer: Customer)

    // ------------------- Products -------------------
    @Query("SELECT * FROM products ORDER BY name ASC")
    fun getAllProductsFlow(): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE code = :code LIMIT 1")
    suspend fun getProductByCode(code: String): Product?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product)

    @Update
    suspend fun updateProduct(product: Product)

    // ------------------- Orders -------------------
    @Query("SELECT * FROM orders ORDER BY date DESC")
    fun getAllOrdersFlow(): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE id = :id LIMIT 1")
    suspend fun getOrderById(id: Int): Order?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: Order): Long

    @Update
    suspend fun updateOrder(order: Order)

    @Query("DELETE FROM orders WHERE id = :orderId")
    suspend fun deleteOrder(orderId: Int)

    // ------------------- Order Items -------------------
    @Query("SELECT * FROM order_items WHERE orderId = :orderId")
    fun getOrderItemsFlow(orderId: Int): Flow<List<OrderItem>>

    @Query("SELECT * FROM order_items WHERE orderId = :orderId")
    suspend fun getOrderItemsList(orderId: Int): List<OrderItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItems(items: List<OrderItem>)

    @Query("DELETE FROM order_items WHERE orderId = :orderId")
    suspend fun deleteOrderItems(orderId: Int)

    // ------------------- Invoices -------------------
    @Query("SELECT * FROM invoices ORDER BY date DESC")
    fun getAllInvoicesFlow(): Flow<List<Invoice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: Invoice): Long

    @Update
    suspend fun updateInvoice(invoice: Invoice)

    @Query("SELECT * FROM invoices WHERE orderId = :orderId LIMIT 1")
    suspend fun getInvoiceByOrderId(orderId: Int): Invoice?

    // ------------------- Invoice Items -------------------
    @Query("SELECT * FROM invoice_items WHERE invoiceId = :invoiceId")
    fun getInvoiceItemsFlow(invoiceId: Int): Flow<List<InvoiceItem>>

    @Query("SELECT * FROM invoice_items WHERE invoiceId = :invoiceId")
    suspend fun getInvoiceItemsList(invoiceId: Int): List<InvoiceItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoiceItems(items: List<InvoiceItem>)

    // ------------------- Differences -------------------
    @Query("SELECT * FROM differences ORDER BY id DESC")
    fun getAllDifferencesFlow(): Flow<List<Difference>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDifference(difference: Difference)

    // ------------------- Shortages -------------------
    @Query("SELECT * FROM shortages ORDER BY id DESC")
    fun getAllShortagesFlow(): Flow<List<Shortage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShortages(shortages: List<Shortage>)

    @Update
    suspend fun updateShortage(shortage: Shortage)

    @Query("SELECT * FROM shortages WHERE orderId = :orderId")
    suspend fun getShortagesForOrder(orderId: Int): List<Shortage>

    // ------------------- Loading Orders -------------------
    @Query("SELECT * FROM loading_orders ORDER BY id DESC")
    fun getAllLoadingOrdersFlow(): Flow<List<LoadingOrder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLoadingOrder(loadingOrder: LoadingOrder)

    @Update
    suspend fun updateLoadingOrder(loadingOrder: LoadingOrder)

    // ------------------- Delivery Orders -------------------
    @Query("SELECT * FROM delivery_orders ORDER BY id DESC")
    fun getAllDeliveriesFlow(): Flow<List<DeliveryOrder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeliveryOrder(delivery: DeliveryOrder)

    @Update
    suspend fun updateDeliveryOrder(delivery: DeliveryOrder)

    @Query("SELECT * FROM delivery_orders WHERE orderId = :orderId LIMIT 1")
    suspend fun getDeliveryByOrderId(orderId: Int): DeliveryOrder?

    // ------------------- Messages -------------------
    @Query("SELECT * FROM messages ORDER BY timestamp ASC")
    fun getAllMessagesFlow(): Flow<List<Message>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: Message)

    // ------------------- Complaints -------------------
    @Query("SELECT * FROM complaints ORDER BY timestamp DESC")
    fun getAllComplaintsFlow(): Flow<List<Complaint>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComplaint(complaint: Complaint)

    @Update
    suspend fun updateComplaint(complaint: Complaint)

    // ------------------- Production Batches -------------------
    @Query("SELECT * FROM production_batches ORDER BY productionDate DESC")
    fun getAllProductionBatchesFlow(): Flow<List<ProductionBatch>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProductionBatch(batch: ProductionBatch)

    // ------------------- Audit Logs -------------------
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    fun getAllAuditLogsFlow(): Flow<List<AuditLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLog)
}
