package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        User::class,
        Customer::class,
        Product::class,
        Order::class,
        OrderItem::class,
        Invoice::class,
        InvoiceItem::class,
        Difference::class,
        Shortage::class,
        LoadingOrder::class,
        DeliveryOrder::class,
        Message::class,
        Complaint::class,
        ProductionBatch::class,
        AuditLog::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "al_moheet_paints_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun prepopulateDatabase(dao: AppDao) {
            // Prepopulate Users (all passwords in logic will accept any input for ease of demo,
            // or we'll map them easily. Email is standard login)
            val demoUsers = listOf(
                User(id = 1, name = "المدير التنفيذي", email = "ceo@almoheet.com", mobile = "0501111111", role = "مدير تنفيذي", status = "مفعّل", biometricEnabled = true),
                User(id = 2, name = "أحمد المحاسب", email = "accountant@almoheet.com", mobile = "0502222222", role = "محاسب", status = "مفعّل"),
                User(id = 3, name = "سليم مندوب المبيعات", email = "sales@almoheet.com", mobile = "0503333333", role = "مندوب مبيعات", status = "مفعّل"),
                User(id = 4, name = "سعيد أمين المخزن", email = "warehouse@almoheet.com", mobile = "0504444444", role = "أمين مخزن", status = "مفعّل"),
                User(id = 5, name = "خالد السائق", email = "driver@almoheet.com", mobile = "0505555555", role = "سائق", status = "مفعّل"),
                User(id = 6, name = "مريم خدمة العملاء", email = "cs@almoheet.com", mobile = "0506666666", role = "خدمة عملاء", status = "مفعّل"),
                User(id = 7, name = "محمود مدير الإنتاج", email = "production@almoheet.com", mobile = "0507777777", role = "مدير إنتاج", status = "مفعّل"),
                User(id = 8, name = "جميل مدير المبيعات", email = "salesmgr@almoheet.com", mobile = "0508888888", role = "مدير مبيعات", status = "مفعّل"),
                User(id = 9, name = "شركة الوفاق للدهانات", email = "customer@almoheet.com", mobile = "0509999999", role = "عميل", status = "مفعّل")
            )
            for (user in demoUsers) {
                if (dao.getUserByEmail(user.email) == null) {
                    dao.insertUser(user)
                }
            }

            // Prepopulate Products
            val products = listOf(
                Product("PRD001", "معجون سوبر أبيض 25 كجم", "حبة", "معجون", 75.0, "نشط"),
                Product("PRD002", "معجون اقتصادي 25 كجم", "حبة", "معجون", 45.0, "نشط"),
                Product("PRD003", "دهان داخلي مطفي 18 لتر", "حبة", "دهان داخلي", 220.0, "نشط"),
                Product("PRD004", "أساس مائي 18 لتر", "حبة", "أساس مائي", 130.0, "نشط"),
                Product("PRD005", "دهان خارجي مقاوم للعوامل 18 لتر", "حبة", "دهان خارجي", 350.0, "نشط")
            )
            for (product in products) {
                if (dao.getProductByCode(product.code) == null) {
                    dao.insertProduct(product)
                }
            }

            // Prepopulate Customers
            val customers = listOf(
                Customer("CST001", "مؤسسة النجاح للمقاولات والدهانات", "777123456", "صنعاء", "الأمانة", "سليم مندوب المبيعات", "نشط"),
                Customer("CST002", "معرض الوفاق لمواد البناء", "771223344", "تعز", "الحوبان", "سليم مندوب المبيعات", "نشط"),
                Customer("CST003", "شركة تعمير للمقاولات العامة", "733998877", "عدن", "المنصورة", "سليم مندوب المبيعات", "نشط"),
                Customer("CST004", "محلات الأمل لتجارة الدهانات", "711556677", "الحديدة", "صنعاء الشارع العام", "سليم مندوب المبيعات", "نشط")
            )
            for (customer in customers) {
                if (dao.getCustomerByCode(customer.code) == null) {
                    dao.insertCustomer(customer)
                }
            }

            // Also seed a default Order and Shortage for immediate display in Executive / Role views
            val orders = listOf(
                // Order 1: Completed
                Order(id = 1, customerCode = "CST001", customerName = "مؤسسة النجاح للمقاولات والدهانات", repName = "سليم مندوب المبيعات", status = "تم التسليم", notes = "طلب مستعجل"),
                // Order 2: Shorted / Has differences
                Order(id = 2, customerCode = "CST002", customerName = "معرض الوفاق لمواد البناء", repName = "سليم مندوب المبيعات", status = "بانتظار الحسابات", notes = "تسليم خلال يومين")
            )
            for (order in orders) {
                if (dao.getOrderById(order.id) == null) {
                    dao.insertOrder(order)
                }
            }

            // Seed items for order 1 & 2
            val orderItems1 = listOf(
                OrderItem(id = 1, orderId = 1, productCode = "PRD001", productName = "معجون سوبر أبيض 25 كجم", unit = "حبة", requestedQty = 100),
                OrderItem(id = 2, orderId = 1, productCode = "PRD003", productName = "دهان داخلي مطفي 18 لتر", unit = "حبة", requestedQty = 50)
            )
            val orderItems2 = listOf(
                OrderItem(id = 3, orderId = 2, productCode = "PRD002", productName = "معجون اقتصادي 25 كجم", unit = "حبة", requestedQty = 200, notes = "يلزم مطابقة"),
                OrderItem(id = 4, orderId = 2, productCode = "PRD004", productName = "أساس مائي 18 لتر", unit = "حبة", requestedQty = 80)
            )
            if (dao.getOrderItemsList(1).isEmpty()) {
                dao.insertOrderItems(orderItems1)
            }
            if (dao.getOrderItemsList(2).isEmpty()) {
                dao.insertOrderItems(orderItems2)
            }

            // Seed an invoice for order 1
            if (dao.getInvoiceByOrderId(1) == null) {
                val invoiceId = dao.insertInvoice(
                    Invoice(id = 1, invoiceNumber = "INV-2026-0012", orderId = 1, customerName = "مؤسسة النجاح للمقاولات والدهانات", status = "مطابقة")
                ).toInt()
                dao.insertInvoiceItems(listOf(
                    InvoiceItem(id = 1, invoiceId = invoiceId, productCode = "PRD001", productName = "معجون سوبر أبيض 25 كجم", unit = "حبة", quantity = 100),
                    InvoiceItem(id = 2, invoiceId = invoiceId, productCode = "PRD003", productName = "دهان داخلي مطفي 18 لتر", unit = "حبة", quantity = 50)
                ))
            }

            // Seed a shortage for order 2 (e.g. quantity was shortened due to stock unavailability)
            val shortages = listOf(
                Shortage(id = 1, orderId = 2, customerName = "معرض الوفاق لمواد البناء", productCode = "PRD002", productName = "معجون اقتصادي 25 كجم", unit = "حبة", remainingQty = 50, remainingValue = 50 * 45.0, status = "مفتوح", reason = "عدم توفر مخزون")
            )
            if (dao.getShortagesForOrder(2).isEmpty()) {
                dao.insertShortages(shortages)
            }

            // Seed a default Delivery & Loading for order 1
            val dByOrder = dao.getDeliveryByOrderId(1)
            if (dByOrder == null) {
                dao.insertLoadingOrder(
                    LoadingOrder(id = 1, orderId = 1, customerName = "مؤسسة النجاح للمقاولات والدهانات", driverName = "خالد السائق", vehiclePlate = "صنعاء 4-70982", status = "تم التحميل", notes = "تم تسليم الدفعة كاملة لسائق النقل", loadingTime = System.currentTimeMillis())
                )
                dao.insertDeliveryOrder(
                    DeliveryOrder(id = 1, orderId = 1, customerName = "مؤسسة النجاح للمقاولات والدهانات", status = "تم التسليم", customerSignature = "موقع من المستودع الرئيسي", deliveryNotes = "تسليم متكامل - لا يوجد فروقات", deliveryTime = System.currentTimeMillis())
                )
            }

            // Seed default messages
            val messages = listOf(
                Message(id = 1, senderName = "سليم مندوب المبيعات", senderRole = "مندوب مبيعات", text = "مستندات طلب مؤسسة النجاح جاهزة للتدقيق المالي", linkedId = 1, linkedType = "طلب"),
                Message(id = 2, senderName = "جميل مدير المبيعات", senderRole = "مدير مبيعات", text = "يرجى تسريع دفعات الإنتاج لمعجون سوبر الأبيض نظراً لزيادة الطلب")
            )
            // Save messages if none exist
            // (We'll just insert if empty/or let it handle smoothly)
            for (msg in messages) {
                dao.insertMessage(msg)
            }

            // Seed default Complaints
            val complaints = listOf(
                Complaint(id = 1, complainantName = "معرض الوفاق لمواد البناء", complainantRole = "عميل", type = "نقص كمية", notes = "تم توريد 150 معجون اقتصادي بدلاً من 200 حبة المطلوبة. بانتظار توريد النواقص.", linkedOrderId = 2, status = "قيد المراجعة")
            )
            for (comp in complaints) {
                dao.insertComplaint(comp)
            }

            // Seed default production batches
            val batches = listOf(
                ProductionBatch(id = 1, batchNumber = "BATCH-PAINT-092", productCode = "PRD003", productName = "دهان داخلي مطفي 18 لتر", quantity = 1000),
                ProductionBatch(id = 2, batchNumber = "BATCH-PUTTY-442", productCode = "PRD001", productName = "معجون سوبر أبيض 25 كجم", quantity = 2500)
            )
            for (batch in batches) {
                dao.insertProductionBatch(batch)
            }
        }
    }
}
