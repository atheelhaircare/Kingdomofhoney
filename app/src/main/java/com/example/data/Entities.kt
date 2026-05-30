package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val mobile: String,
    val role: String, // عميل، مندوب مبيعات، محاسب، أمين مخزن، سائق، خدمة عملاء، مدير إنتاج، مدير مبيعات، مدير تنفيذي
    val status: String, // بانتظار التفعيل، مفعّل، معلق
    val biometricEnabled: Boolean = false
)

@Entity(tableName = "customers")
data class Customer(
    @PrimaryKey val code: String,
    val name: String,
    val mobile: String,
    val governorate: String, // المحافظة
    val city: String, // المدينة
    val assignedRep: String, // المندوب المعين
    val status: String // نشط، غير نشط
)

@Entity(tableName = "products")
data class Product(
    @PrimaryKey val code: String,
    val name: String,
    val unit: String, // كجم، لتر، حبة، إلخ
    val category: String, // معجون، دهان داخلي، أساس مائي، إلخ
    val price: Double, // سعر الوحدة
    val status: String // نشط، غير نشط
)

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerCode: String,
    val customerName: String,
    val repName: String,
    val date: Long = System.currentTimeMillis(),
    val status: String, // مسودة، بانتظار الحسابات، بانتظار التحميل، جاري التوصيل، تم التسليم، ملغي
    val notes: String = ""
)

@Entity(tableName = "order_items")
data class OrderItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderId: Int,
    val productCode: String,
    val productName: String,
    val unit: String,
    val requestedQty: Int,
    val notes: String = ""
)

@Entity(tableName = "invoices")
data class Invoice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val invoiceNumber: String,
    val orderId: Int,
    val customerName: String,
    val date: Long = System.currentTimeMillis(),
    val imageUrl: String? = null,
    val status: String // مطابقة، فروقات، بانتظار المراجعة
)

@Entity(tableName = "invoice_items")
data class InvoiceItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val invoiceId: Int,
    val productCode: String,
    val productName: String,
    val unit: String,
    val quantity: Int
)

@Entity(tableName = "differences")
data class Difference(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderId: Int,
    val customerName: String,
    val productCode: String,
    val productName: String,
    val requestedQty: Int,
    val invoicedQty: Int,
    val differenceType: String, // عدم توفر مخزون، تعديل كمية من العميل، إلغاء صنف، إلغاء طلب، تعثر سداد، إيقاف إداري، نقص تحميل، نقص استلام، شراء العميل من منافس، سبب آخر
    val notes: String = ""
)

@Entity(tableName = "shortages")
data class Shortage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderId: Int,
    val customerName: String,
    val productCode: String,
    val productName: String,
    val unit: String,
    val remainingQty: Int,
    val remainingValue: Double,
    val status: String, // مفتوح، مغلق
    val reason: String
)

@Entity(tableName = "loading_orders")
data class LoadingOrder(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderId: Int,
    val customerName: String,
    val driverName: String,
    val vehiclePlate: String,
    val loadingTime: Long? = null,
    val status: String, // بانتظار التحميل، تم التحميل
    val notes: String = ""
)

@Entity(tableName = "delivery_orders")
data class DeliveryOrder(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderId: Int,
    val customerName: String,
    val status: String, // بانتظار التسليم، تم التسليم
    val customerSignature: String? = null, // مسار أو رسمة توقيع
    val receiptImage: String? = null, // مسار صورة مستند استلام
    val deliveryNotes: String? = null,
    val deliveryTime: Long? = null
)

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderName: String,
    val senderRole: String,
    val receiverRole: String? = null, // دور المستلم الافتراضي أو الموجه له
    val text: String,
    val imageUrl: String? = null,
    val fileUrl: String? = null,
    val linkedId: Int? = null, // رقم الطلب أو الشكوى أو الفاتورة المرتبط بها
    val linkedType: String? = null, // طلب، شكوى، فاتورة
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "complaints")
data class Complaint(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val complainantName: String,
    val complainantRole: String,
    val type: String, // جودة، نقص كمية، تأخير تسليم، تلف، خطأ فاتورة، أخرى
    val notes: String,
    val linkedOrderId: Int? = null,
    val linkedInvoiceId: Int? = null,
    val linkedProductCode: String? = null,
    val linkedBatchNumber: String? = null,
    val status: String, // جديد، قيد المراجعة، تم الحل
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "production_batches")
data class ProductionBatch(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val batchNumber: String,
    val productCode: String,
    val productName: String,
    val productionDate: Long = System.currentTimeMillis(),
    val quantity: Int
)

@Entity(tableName = "audit_logs")
data class AuditLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val user: String,
    val role: String,
    val action: String,
    val oldValue: String = "",
    val newValue: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
