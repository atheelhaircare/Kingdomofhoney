package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class AppRepository(private val dao: AppDao) {

    // ------------------- Flows -------------------
    val allUsers: Flow<List<User>> = dao.getAllUsersFlow()
    val allCustomers: Flow<List<Customer>> = dao.getAllCustomersFlow()
    val allProducts: Flow<List<Product>> = dao.getAllProductsFlow()
    val allOrders: Flow<List<Order>> = dao.getAllOrdersFlow()
    val allInvoices: Flow<List<Invoice>> = dao.getAllInvoicesFlow()
    val allDifferences: Flow<List<Difference>> = dao.getAllDifferencesFlow()
    val allShortages: Flow<List<Shortage>> = dao.getAllShortagesFlow()
    val allLoadingOrders: Flow<List<LoadingOrder>> = dao.getAllLoadingOrdersFlow()
    val allDeliveries: Flow<List<DeliveryOrder>> = dao.getAllDeliveriesFlow()
    val allMessages: Flow<List<Message>> = dao.getAllMessagesFlow()
    val allComplaints: Flow<List<Complaint>> = dao.getAllComplaintsFlow()
    val allProductionBatches: Flow<List<ProductionBatch>> = dao.getAllProductionBatchesFlow()
    val allAuditLogs: Flow<List<AuditLog>> = dao.getAllAuditLogsFlow()

    // ------------------- Authentication -------------------
    suspend fun getUserByEmail(email: String): User? = withContext(Dispatchers.IO) {
        dao.getUserByEmail(email)
    }

    suspend fun insertUser(user: User): Long = withContext(Dispatchers.IO) {
        dao.insertUser(user)
    }

    suspend fun updateUser(user: User) = withContext(Dispatchers.IO) {
        dao.updateUser(user)
    }

    // ------------------- Audit Logs -------------------
    suspend fun logAction(username: String, role: String, action: String, oldVal: String = "", newVal: String = "") = withContext(Dispatchers.IO) {
        dao.insertAuditLog(
            AuditLog(
                user = username,
                role = role,
                action = action,
                oldValue = oldVal,
                newValue = newVal
            )
        )
    }

    // ------------------- Master Data -------------------
    suspend fun insertCustomer(customer: Customer) = withContext(Dispatchers.IO) {
        dao.insertCustomer(customer)
    }

    suspend fun updateCustomer(customer: Customer) = withContext(Dispatchers.IO) {
        dao.updateCustomer(customer)
    }

    suspend fun insertProduct(product: Product) = withContext(Dispatchers.IO) {
        dao.insertProduct(product)
    }

    suspend fun updateProduct(product: Product) = withContext(Dispatchers.IO) {
        dao.updateProduct(product)
    }

    // ------------------- Order / Item Operations -------------------
    suspend fun createOrder(order: Order, items: List<OrderItem>): Int = withContext(Dispatchers.IO) {
        val orderId = dao.insertOrder(order).toInt()
        val itemsWithId = items.map { it.copy(orderId = orderId) }
        dao.insertOrderItems(itemsWithId)
        orderId
    }

    suspend fun getOrderItems(orderId: Int): List<OrderItem> = withContext(Dispatchers.IO) {
        dao.getOrderItemsList(orderId)
    }

    suspend fun updateOrder(order: Order) = withContext(Dispatchers.IO) {
        dao.updateOrder(order)
    }

    suspend fun deleteOrder(orderId: Int) = withContext(Dispatchers.IO) {
        dao.deleteOrder(orderId)
        dao.deleteOrderItems(orderId)
    }

    // ------------------- Invoice Operations -------------------
    suspend fun createInvoice(invoice: Invoice, items: List<InvoiceItem>): Int = withContext(Dispatchers.IO) {
        val invoiceId = dao.insertInvoice(invoice).toInt()
        val itemsWithId = items.map { it.copy(invoiceId = invoiceId) }
        dao.insertInvoiceItems(itemsWithId)
        invoiceId
    }

    suspend fun getInvoiceItems(invoiceId: Int): List<InvoiceItem> = withContext(Dispatchers.IO) {
        dao.getInvoiceItemsList(invoiceId)
    }

    suspend fun getInvoiceByOrderId(orderId: Int): Invoice? = withContext(Dispatchers.IO) {
        dao.getInvoiceByOrderId(orderId)
    }

    suspend fun updateInvoice(invoice: Invoice) = withContext(Dispatchers.IO) {
        dao.updateInvoice(invoice)
    }

    // ------------------- Differences and Shortages -------------------
    suspend fun insertDifference(difference: Difference) = withContext(Dispatchers.IO) {
        dao.insertDifference(difference)
    }

    suspend fun insertShortages(shortages: List<Shortage>) = withContext(Dispatchers.IO) {
        dao.insertShortages(shortages)
    }

    suspend fun updateShortage(shortage: Shortage) = withContext(Dispatchers.IO) {
        dao.updateShortage(shortage)
    }

    suspend fun getShortagesForOrder(orderId: Int): List<Shortage> = withContext(Dispatchers.IO) {
        dao.getShortagesForOrder(orderId)
    }

    // ------------------- Loading & Deliveries -------------------
    suspend fun insertLoadingOrder(loadingOrder: LoadingOrder) = withContext(Dispatchers.IO) {
        dao.insertLoadingOrder(loadingOrder)
    }

    suspend fun updateLoadingOrder(loadingOrder: LoadingOrder) = withContext(Dispatchers.IO) {
        dao.updateLoadingOrder(loadingOrder)
    }

    suspend fun insertDeliveryOrder(deliveryOrder: DeliveryOrder) = withContext(Dispatchers.IO) {
        dao.insertDeliveryOrder(deliveryOrder)
    }

    suspend fun updateDeliveryOrder(delivery: DeliveryOrder) = withContext(Dispatchers.IO) {
        dao.updateDeliveryOrder(delivery)
    }

    // ------------------- Production Batches -------------------
    suspend fun insertProductionBatch(batch: ProductionBatch) = withContext(Dispatchers.IO) {
        dao.insertProductionBatch(batch)
    }

    // ------------------- Complaints -------------------
    suspend fun insertComplaint(complaint: Complaint) = withContext(Dispatchers.IO) {
        dao.insertComplaint(complaint)
    }

    suspend fun updateComplaint(complaint: Complaint) = withContext(Dispatchers.IO) {
        dao.updateComplaint(complaint)
    }

    // ------------------- Messages -------------------
    suspend fun insertMessage(message: Message) = withContext(Dispatchers.IO) {
        dao.insertMessage(message)
    }
}
