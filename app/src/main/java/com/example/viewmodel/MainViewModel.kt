package com.example.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = AppRepository(database.dao())

    // ------------------- Authentication & Role States -------------------
    var activeUser by mutableStateOf<User?>(null)
        private set

    var currentScreen by mutableStateOf("login") // login, register, pending_approval, workspace
    var currentSubTab by mutableStateOf("home") // tab within the workspace

    // Biometrics & registration drafts
    var biometricEnabledByDevice by mutableStateOf(true)
    var isBiometricDialogShown by mutableStateOf(false)
    var showQuickDemoAccountsList by mutableStateOf(false) // Do not show quick demo accounts by default
    var onTriggerBiometricPrompt: (() -> Unit)? = null

    // Registration Form Inputs
    var regName by mutableStateOf("")
    var regEmail by mutableStateOf("")
    var regMobile by mutableStateOf("")
    var regPassword by mutableStateOf("")
    var regConfirmPassword by mutableStateOf("")
    var regRole by mutableStateOf("عميل") // default
    var regErrorMsg by mutableStateOf<String?>(null)

    // Login Form Inputs
    var loginEmail by mutableStateOf("")
    var loginPassword by mutableStateOf("")
    var loginErrorMsg by mutableStateOf<String?>(null)

    // ------------------- Live Database Flows -------------------
    val allUsers = repository.allUsers.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allCustomers = repository.allCustomers.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allProducts = repository.allProducts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allOrders = repository.allOrders.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allInvoices = repository.allInvoices.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allDifferences = repository.allDifferences.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allShortages = repository.allShortages.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allLoadingOrders = repository.allLoadingOrders.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allDeliveries = repository.allDeliveries.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allMessages = repository.allMessages.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allComplaints = repository.allComplaints.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allProductionBatches = repository.allProductionBatches.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allAuditLogs = repository.allAuditLogs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ------------------- Active Order Creation Drafts -------------------
    var selectedOrderCustomer by mutableStateOf<Customer?>(null)
    val draftOrderItems = mutableStateListOf<DraftOrderItem>()
    // Helper standard inputs
    var orderDraftNotes by mutableStateOf("")
    var orderCreationError by mutableStateOf<String?>(null)
    var successOrderMessage by mutableStateOf<String?>(null)

    data class DraftOrderItem(
        val product: Product,
        var quantity: Int,
        var notes: String = ""
    )

    // ------------------- Invoice OCR Processing State -------------------
    var selectedOrderForInvoiceMatch by mutableStateOf<Order?>(null)
    var uploadedInvoiceImageUri by mutableStateOf<String?>(null)
    var isOcrAnalyzing by mutableStateOf(false)
    var ocrAnalysisResult by mutableStateOf<OcrResult?>(null)

    data class OcrResult(
        val invoiceNumber: String,
        val customerName: String,
        val dateString: String,
        val items: List<OcrItem>
    )

    data class OcrItem(
        val productCode: String,
        val productName: String,
        val quantity: Int,
        val unit: String
    )

    // Preset Sample Invoice Files for OCR simulation
    val samplePresetInvoices = listOf(
        OcrResult(
            invoiceNumber = "INV-2026-0045",
            customerName = "معرض الوفاق لمواد البناء",
            dateString = "2026-05-29",
            items = listOf(
                OcrItem("PRD002", "معجون اقتصادي 25 كجم", 150, "حبة"), // Original ordered quantity was 200 (shortage of 50!)
                OcrItem("PRD004", "أساس مائي 18 لتر", 80, "حبة")
            )
        ),
        OcrResult(
            invoiceNumber = "INV-2026-0099",
            customerName = "شركة تعمير للمقاولات العامة",
            dateString = "2026-05-29",
            items = listOf(
                OcrItem("PRD001", "معجون سوبر أبيض 25 كجم", 50, "حبة"),
                OcrItem("PRD005", "دهان خارجي مقاوم للعوامل 18 لتر", 20, "حبة")
            )
        )
    )

    // ------------------- Message State -------------------
    var chatInputText by mutableStateOf("")
    var chatLinkedType by mutableStateOf<String?>(null)
    var chatLinkedId by mutableStateOf<Int?>(null)

    // ------------------- Complaints State -------------------
    var complaintType by mutableStateOf("جودة") // جودة، نقص كمية، تأخير تسليم، تلف، خطأ فاتورة، أخرى
    var complaintNotes by mutableStateOf("")
    var linkedOrderIdForComplaint by mutableStateOf<Int?>(null)
    var linkedBatchNoForComplaint by mutableStateOf<String?>(null)
    var complaintSuccessMsg by mutableStateOf<String?>(null)

    // ------------------- Master Data Screen States -------------------
    var editingCustomerCode by mutableStateOf("")
    var isEditingCustomer by mutableStateOf(false)
    var custNameInput by mutableStateOf("")
    var custMobileInput by mutableStateOf("")
    var custGovInput by mutableStateOf("")
    var custCityInput by mutableStateOf("")
    var custRepInput by mutableStateOf("")
    var custStatusInput by mutableStateOf("نشط")

    var editingProductCode by mutableStateOf("")
    var isEditingProduct by mutableStateOf(false)
    var prodNameInput by mutableStateOf("")
    var prodUnitInput by mutableStateOf("حبة")
    var prodCatInput by mutableStateOf("معجون")
    var prodPriceInput by mutableStateOf("50")
    var prodStatusInput by mutableStateOf("نشط")

    // ------------------- Production Batch Form States -------------------
    var batchNoInput by mutableStateOf("")
    var batchProductCode by mutableStateOf("")
    var batchQtyInput by mutableStateOf("")
    var batchSuccessMsg by mutableStateOf<String?>(null)

    // Batch trace results
    var traceBatchNoQuery by mutableStateOf("")
    var batchTraceReportResults = mutableStateListOf<BatchTrackResult>()

    data class BatchTrackResult(
        val orderId: Int,
        val customerName: String,
        val deliveredDate: String,
        val qty: Int
    )

    // Init Logic: Seed default databases
    init {
        viewModelScope.launch {
            AppDatabase.prepopulateDatabase(database.dao())
        }
    }

    // ------------------- AUTHENTICATION LOGIC -------------------

    fun login(emailInput: String = loginEmail, passInput: String = loginPassword) {
        viewModelScope.launch {
            if (emailInput.isEmpty() || passInput.isEmpty()) {
                loginErrorMsg = "عذراً، يرجى ملء حقول البريد الإلكتروني وكلمة المرور."
                return@launch
            }
            val user = repository.getUserByEmail(emailInput.trim())
            if (user == null) {
                loginErrorMsg = "البريد الإلكتروني المدخل غير مسجل لدينا."
            } else {
                // If status is pending activation
                if (user.status == "بانتظار التفعيل") {
                    activeUser = user
                    currentScreen = "pending_approval"
                    repository.logAction(user.name, user.role, "محاولة دخول مرفوضة - الحساب بانتظار التفعيل")
                } else if (user.status == "معلق") {
                    loginErrorMsg = "تم تعليق هذا الحساب من قبل الإدارة."
                    repository.logAction(user.name, user.role, "محاولة دخول مرفوضة - الحساب معلق")
                } else {
                    activeUser = user
                    loginErrorMsg = null
                    currentScreen = "workspace"
                    currentSubTab = "home"
                    repository.logAction(user.name, user.role, "تسجيل دخول ناجح")
                }
            }
        }
    }

    fun loginWithBiometric(roleEmail: String) {
        viewModelScope.launch {
            val user = repository.getUserByEmail(roleEmail)
            if (user != null) {
                activeUser = user
                currentSubTab = "home"
                if (user.status == "بانتظار التفعيل") {
                    currentScreen = "pending_approval"
                } else {
                    currentScreen = "workspace"
                }
                repository.logAction(user.name, user.role, "تسجيل دخول ناجح عبر البصمة")
            }
        }
    }

    fun resolveAndLoginBiometric() {
        viewModelScope.launch {
            // Priority 1: Email typed in login Email
            val typedEmail = loginEmail.trim()
            if (typedEmail.isNotEmpty()) {
                val user = repository.getUserByEmail(typedEmail)
                if (user != null) {
                    loginWithBiometric(user.email)
                    return@launch
                }
            }
            
            // Priority 2: Look for any user with biometricEnabled = true
            val users = allUsers.value
            val biometricUser = users.find { it.biometricEnabled }
            if (biometricUser != null) {
                loginWithBiometric(biometricUser.email)
                return@launch
            }
            
            // Priority 3: Fallback to first active CEO
            val defaultCeo = users.find { it.role == "مدير تنفيذي" || it.email == "ceo@almoheet.com" }
            if (defaultCeo != null) {
                loginWithBiometric(defaultCeo.email)
            } else {
                // Last resort fallback
                loginWithBiometric("ceo@almoheet.com")
            }
        }
    }

    fun register() {
        viewModelScope.launch {
            if (regName.isEmpty() || regEmail.isEmpty() || regMobile.isEmpty() || regPassword.isEmpty()) {
                regErrorMsg = "يرجى تعبئة كافة الحقول المطلوبة."
                return@launch
            }
            if (regPassword != regConfirmPassword) {
                regErrorMsg = "كلمتا المرور غير متطابقتين."
                return@launch
            }
            val existing = repository.getUserByEmail(regEmail.trim())
            if (existing != null) {
                regErrorMsg = "البريد الإلكتروني مسجل بالفعل."
                return@launch
            }

            val newUser = User(
                name = regName,
                email = regEmail.trim(),
                mobile = regMobile,
                role = regRole,
                status = "بانتظار التفعيل" // Default status as per project details
            )
            val id = repository.insertUser(newUser)
            repository.logAction(regName, regRole, "تسجيل حساب جديد - بانتظار التفعيل")

            // Go to waiting screen
            activeUser = newUser.copy(id = id.toInt())
            currentScreen = "pending_approval"
            regErrorMsg = null
        }
    }

    fun logout() {
        viewModelScope.launch {
            activeUser?.let {
                repository.logAction(it.name, it.role, "تسجيل خروج")
            }
            activeUser = null
            currentScreen = "login"
            loginEmail = ""
            loginPassword = ""
        }
    }

    // ------------------- USER ACTIVATION (ADMIN / CEO ROLE) -------------------

    fun updateUserStatus(user: User, newStatus: String) {
        viewModelScope.launch {
            val oldUser = user.copy()
            val updated = user.copy(status = newStatus)
            repository.updateUser(updated)
            activeUser?.let {
                repository.logAction(
                    it.name, it.role, "تحديث حالة مستخدم",
                    oldVal = "${oldUser.name}: ${oldUser.status}",
                    newVal = "${oldUser.name}: $newStatus"
                )
            }
        }
    }

    fun updateUserRole(user: User, newRole: String) {
        viewModelScope.launch {
            val oldUser = user.copy()
            val updated = user.copy(role = newRole)
            repository.updateUser(updated)
            activeUser?.let {
                repository.logAction(
                    it.name, it.role, "تغيير رول مستخدم",
                    oldVal = "${oldUser.name}: ${oldUser.role}",
                    newVal = "${oldUser.name}: $newRole"
                )
            }
        }
    }

    // ------------------- MASTER DATA CREATION -------------------

    fun saveCustomer() {
        viewModelScope.launch {
            if (custNameInput.isEmpty() || custMobileInput.isEmpty() || custGovInput.isEmpty() || custCityInput.isEmpty()) {
                return@launch
            }
            if (isEditingCustomer) {
                val updated = Customer(
                    code = editingCustomerCode,
                    name = custNameInput,
                    mobile = custMobileInput,
                    governorate = custGovInput,
                    city = custCityInput,
                    assignedRep = custRepInput,
                    status = custStatusInput
                )
                repository.insertCustomer(updated)
                activeUser?.let { repository.logAction(it.name, it.role, "تعديل بيانات عميل: ${updated.name}") }
            } else {
                val randCode = "CST${(100..999).random()}"
                val newCust = Customer(
                    code = randCode,
                    name = custNameInput,
                    mobile = custMobileInput,
                    governorate = custGovInput,
                    city = custCityInput,
                    assignedRep = custRepInput.ifEmpty { "المكتب الرئيسي" },
                    status = "نشط"
                )
                repository.insertCustomer(newCust)
                activeUser?.let { repository.logAction(it.name, it.role, "إضافة عميل جديد: ${newCust.name}") }
            }
            // Reset state
            custNameInput = ""
            custMobileInput = ""
            custGovInput = ""
            custCityInput = ""
            custRepInput = ""
            custStatusInput = "نشط"
            isEditingCustomer = false
        }
    }

    fun saveProduct() {
        viewModelScope.launch {
            if (prodNameInput.isEmpty() || prodPriceInput.isEmpty()) return@launch
            val price = prodPriceInput.toDoubleOrNull() ?: 0.0
            if (isEditingProduct) {
                val updated = Product(
                    code = editingProductCode,
                    name = prodNameInput,
                    unit = prodUnitInput,
                    category = prodCatInput,
                    price = price,
                    status = prodStatusInput
                )
                repository.insertProduct(updated)
                activeUser?.let { repository.logAction(it.name, it.role, "تعديل صنف: ${updated.name}") }
            } else {
                val randCode = "PRD${(100..999).random()}"
                val newProd = Product(
                    code = randCode,
                    name = prodNameInput,
                    unit = prodUnitInput,
                    category = prodCatInput,
                    price = price,
                    status = "نشط"
                )
                repository.insertProduct(newProd)
                activeUser?.let { repository.logAction(it.name, it.role, "إضافة صنف جديد: ${newProd.name}") }
            }
            // Reset State
            prodNameInput = ""
            prodUnitInput = "حبة"
            prodCatInput = "معجون"
            prodPriceInput = "50"
            prodStatusInput = "نشط"
            isEditingProduct = false
        }
    }

    // ------------------- SALES REPRESENTATIVE: ORDER ACTIONS -------------------

    fun addProductToDraft(product: Product, quantityQty: Int, notes: String = "") {
        if (quantityQty <= 0) return
        val existingIndex = draftOrderItems.indexOfFirst { it.product.code == product.code }
        if (existingIndex >= 0) {
            val item = draftOrderItems[existingIndex]
            draftOrderItems[existingIndex] = item.copy(quantity = item.quantity + quantityQty)
        } else {
            draftOrderItems.add(DraftOrderItem(product, quantityQty, notes))
        }
    }

    fun removeProductFromDraft(product: Product) {
        draftOrderItems.removeAll { it.product.code == product.code }
    }

    fun submitDraftOrder() {
        viewModelScope.launch {
            val customer = selectedOrderCustomer
            if (customer == null) {
                orderCreationError = "يرجى اختيار العميل أولاً"
                return@launch
            }
            if (draftOrderItems.isEmpty()) {
                orderCreationError = "سلتك فارغة، يرجى إضافة منتج واحد على الأقل"
                return@launch
            }

            val curUser = activeUser ?: return@launch
            val newOrder = Order(
                customerCode = customer.code,
                customerName = customer.name,
                repName = curUser.name,
                status = "بانتظار الحسابات", // Starts by going to Accountant for Invoice OCR/Matching
                notes = orderDraftNotes
            )

            val orderItems = draftOrderItems.map {
                OrderItem(
                    orderId = 0,
                    productCode = it.product.code,
                    productName = it.product.name,
                    unit = it.product.unit,
                    requestedQty = it.quantity,
                    notes = it.notes
                )
            }

            val orderId = repository.createOrder(newOrder, orderItems)
            repository.logAction(curUser.name, curUser.role, "إنشاء طلب جديد رقم: $orderId للعميل: ${customer.name}")

            // Seed sample shipment/loading automatically as "pending loading" to warehouse
            repository.insertLoadingOrder(
                LoadingOrder(
                    orderId = orderId,
                    customerName = customer.name,
                    driverName = "خالد السائق",
                    vehiclePlate = "صنعاء 4-70982",
                    status = "بانتظار التحميل",
                    notes = "بانتظار موافقة الحسابات على المستندات وتحميل الشحنة"
                )
            )

            // Success feedback
            successOrderMessage = "تم إرسال الطلب رقم $orderId بنجاح إلى الحسابات للمطابقة."
            // Clear drafts
            selectedOrderCustomer = null
            draftOrderItems.clear()
            orderDraftNotes = ""
            orderCreationError = null
        }
    }

    // ------------------- INVOICE PROCESSING & OCR LOGIC -------------------

    fun prepareInvoiceOcrSimulation(order: Order, presetIndex: Int) {
        selectedOrderForInvoiceMatch = order
        uploadedInvoiceImageUri = "local://invoice_sample_$presetIndex"
        ocrAnalysisResult = null
    }

    fun runInvoiceOcrScan() {
        val order = selectedOrderForInvoiceMatch ?: return
        val presetResult = if (order.customerName.contains("الوفاق")) {
            samplePresetInvoices[0] // preset with معجون اقتصادي remaining 50 shortage
        } else {
            samplePresetInvoices[1] // preset matched
        }

        isOcrAnalyzing = true
        viewModelScope.launch {
            kotlinx.coroutines.delay(2000) // Aesthetic delay simulating neural analysis
            ocrAnalysisResult = presetResult
            isOcrAnalyzing = false
        }
    }

    fun confirmInvoiceMatchingAndDifferences() {
        viewModelScope.launch {
            val order = selectedOrderForInvoiceMatch ?: return@launch
            val ocr = ocrAnalysisResult ?: return@launch
            val curUser = activeUser ?: return@launch

            // Save actual invoice
            val newInvoice = Invoice(
                invoiceNumber = ocr.invoiceNumber,
                orderId = order.id,
                customerName = order.customerName,
                status = "بانتظار المراجعة"
            )

            val invoiceItems = ocr.items.map {
                InvoiceItem(
                    invoiceId = 0,
                    productCode = it.productCode,
                    productName = it.productName,
                    unit = it.unit,
                    quantity = it.quantity
                )
            }

            val invoiceId = repository.createInvoice(newInvoice, invoiceItems)

            // Run comparison logic to spot differences
            val orderedItems = repository.getOrderItems(order.id)
            var hasDiffs = false

            for (ordered in orderedItems) {
                val invoicedItem = ocr.items.find { it.productCode == ordered.productCode }
                val invoicedQty = invoicedItem?.quantity ?: 0

                if (ordered.requestedQty != invoicedQty) {
                    hasDiffs = true
                    val shortageQty = ordered.requestedQty - invoicedQty

                    if (shortageQty > 0) {
                        // Create shortage linked to order
                        val prod = allProducts.value.find { it.code == ordered.productCode }
                        val unitPrice = prod?.price ?: 50.0
                        repository.insertShortages(listOf(
                            Shortage(
                                orderId = order.id,
                                customerName = order.customerName,
                                productCode = ordered.productCode,
                                productName = ordered.productName,
                                unit = ordered.unit,
                                remainingQty = shortageQty,
                                remainingValue = shortageQty * unitPrice,
                                status = "مفتوح",
                                reason = "عدم توفر مخزون"
                            )
                        ))

                        // Log standard difference
                        repository.insertDifference(
                            Difference(
                                orderId = order.id,
                                customerName = order.customerName,
                                productCode = ordered.productCode,
                                productName = ordered.productName,
                                requestedQty = ordered.requestedQty,
                                invoicedQty = invoicedQty,
                                differenceType = "عدم توفر مخزون",
                                notes = "عجز غير متوفر بالمستودعات حالياً"
                            )
                        )
                    } else if (invoicedQty == 0) {
                        repository.insertDifference(
                            Difference(
                                orderId = order.id,
                                customerName = order.customerName,
                                productCode = ordered.productCode,
                                productName = ordered.productName,
                                requestedQty = ordered.requestedQty,
                                invoicedQty = 0,
                                differenceType = "إلغاء صنف",
                                notes = "تم إلغاء توريد هذا الصنف بطلب العميل"
                            )
                        )
                    }
                }
            }

            // Update original order status to reflect review
            val updatedStatus = if (hasDiffs) "بانتظار التحميل" else "بانتظار التحميل" // always goes to warehouse next
            val updatedOrder = order.copy(status = updatedStatus)
            repository.updateOrder(updatedOrder)

            // Update matching status of invoice
            val finalInvoiceStatus = if (hasDiffs) "وجود فروقات" else "تمت المطابقة"
            repository.updateInvoice(newInvoice.copy(id = invoiceId, status = finalInvoiceStatus))

            repository.logAction(
                curUser.name, curUser.role, "مطابقة الفاتورة رقم ${ocr.invoiceNumber}",
                oldVal = "الطلب ${order.id} بانتظار الحسابات",
                newVal = "تمت المطابقة: $finalInvoiceStatus - تحول إلى المستودع للتحميل"
            )

            // Reset matching layouts
            selectedOrderForInvoiceMatch = null
            ocrAnalysisResult = null
            uploadedInvoiceImageUri = null
        }
    }

    // ------------------- SHORTAGES MANAGEMENT: RE-MATCH -------------------

    fun resolveShortageDelivery(shortage: Shortage, newlySuppliedQty: Int) {
        viewModelScope.launch {
            if (newlySuppliedQty <= 0) return@launch
            val curUser = activeUser ?: return@launch

            val finalRemaining = shortage.remainingQty - newlySuppliedQty
            val isClosed = finalRemaining <= 0
            val resolvedQty = if (isClosed) shortage.remainingQty else newlySuppliedQty

            val updatedShortage = shortage.copy(
                remainingQty = if (isClosed) 0 else finalRemaining,
                remainingValue = if (isClosed) 0.0 else finalRemaining * (shortage.remainingValue / shortage.remainingQty),
                status = if (isClosed) "مغلق" else "مفتوح"
            )
            repository.updateShortage(updatedShortage)

            repository.createInvoice(
                Invoice(
                    invoiceNumber = "INV-SHORT-${(1000..9999).random()}",
                    orderId = shortage.orderId,
                    customerName = shortage.customerName,
                    status = "مطابقة"
                ),
                emptyList()
            )

            repository.logAction(
                curUser.name, curUser.role, "تغطية نواقص الطلب ${shortage.orderId}",
                oldVal = "المتبقي: ${shortage.remainingQty}",
                newVal = "المتبقي: ${updatedShortage.remainingQty} (${updatedShortage.status})"
            )
        }
    }

    // ------------------- WAREHOUSE: LOADING CONFIRMATION -------------------

    fun confirmShipmentLoading(loadingOrder: LoadingOrder, notes: String) {
        viewModelScope.launch {
            val curUser = activeUser ?: return@launch
            val updated = loadingOrder.copy(
                status = "تم التحميل",
                loadingTime = System.currentTimeMillis(),
                notes = notes
            )
            repository.updateLoadingOrder(updated)

            // Set delivery state to pending
            repository.insertDeliveryOrder(
                DeliveryOrder(
                    orderId = loadingOrder.orderId,
                    customerName = loadingOrder.customerName,
                    status = "بانتظار التسليم",
                    deliveryNotes = "الشحنة محملة بالسيارة ومستعدة للنقل"
                )
            )

            // Update order status
            allOrders.value.find { it.id == loadingOrder.orderId }?.let { o ->
                repository.updateOrder(o.copy(status = "جاري التوصيل"))
            }

            repository.logAction(curUser.name, curUser.role, "تأكيد تحميل الشحنة للطلب رقم ${loadingOrder.orderId}")
        }
    }

    // ------------------- DRIVER: DELIVERY CONFIRMATION -------------------

    fun confirmDeliveryByDriver(deliveryOrder: DeliveryOrder, signature: String, customerNotes: String) {
        viewModelScope.launch {
            val curUser = activeUser ?: return@launch
            val updated = deliveryOrder.copy(
                status = "تم التسليم",
                customerSignature = signature.ifEmpty { "توقيع معتمد" },
                receiptImage = "local://receipt_signature_${deliveryOrder.orderId}.png",
                deliveryNotes = customerNotes,
                deliveryTime = System.currentTimeMillis()
            )
            repository.updateDeliveryOrder(updated)

            // Update order status as completely delivered
            allOrders.value.find { it.id == deliveryOrder.orderId }?.let { o ->
                repository.updateOrder(o.copy(status = "تم التسليم"))
            }

            repository.logAction(curUser.name, curUser.role, "تأكيد تسليم الطلب للعميل: ${deliveryOrder.customerName}")
        }
    }

    // ------------------- MESSAGING CENTER -------------------

    fun sendMessage() {
        if (chatInputText.isEmpty()) return
        val curUser = activeUser ?: return
        viewModelScope.launch {
            val newMsg = Message(
                senderName = curUser.name,
                senderRole = curUser.role,
                receiverRole = null, // open workspace chat
                text = chatInputText,
                linkedId = chatLinkedId,
                linkedType = chatLinkedType
            )
            repository.insertMessage(newMsg)
            chatInputText = ""
            chatLinkedId = null
            chatLinkedType = null
        }
    }

    fun quickLinkMessageToOrder(orderId: Int) {
        chatLinkedId = orderId
        chatLinkedType = "طلب"
    }

    // ------------------- COMPLAINTS LODGING -------------------

    fun submitComplaint() {
        viewModelScope.launch {
            if (complaintNotes.isEmpty()) return@launch
            val curUser = activeUser ?: return@launch

            val comp = Complaint(
                complainantName = curUser.name,
                complainantRole = curUser.role,
                type = complaintType,
                notes = complaintNotes,
                linkedOrderId = linkedOrderIdForComplaint,
                linkedBatchNumber = linkedBatchNoForComplaint,
                status = "جديد"
            )

            repository.insertComplaint(comp)
            complaintSuccessMsg = "تم تسجيل الشكوى بنجاح وسيتم متابعتها من خدمة العملاء."
            complaintNotes = ""
            linkedOrderIdForComplaint = null
            linkedBatchNoForComplaint = null
        }
    }

    fun resolveComplaint(complaint: Complaint, actionNotes: String) {
        viewModelScope.launch {
            val curUser = activeUser ?: return@launch
            val updated = complaint.copy(
                status = "تم الحل",
                notes = "${complaint.notes}\n[ملاحظات الحل من الإدارة: $actionNotes]"
            )
            repository.updateComplaint(updated)
            repository.logAction(curUser.name, curUser.role, "حل شكوى العميل: ${complaint.complainantName}")
        }
    }

    // ------------------- PRODUCTION BATCHES -------------------

    fun saveProductionBatch() {
        viewModelScope.launch {
            if (batchNoInput.isEmpty() || batchQtyInput.isEmpty() || batchProductCode.isEmpty()) return@launch
            val qty = batchQtyInput.toIntOrNull() ?: 0
            if (qty <= 0) return@launch

            val prod = allProducts.value.find { it.code == batchProductCode } ?: return@launch
            val newBatch = ProductionBatch(
                batchNumber = batchNoInput,
                productCode = batchProductCode,
                productName = prod.name,
                quantity = qty
            )

            repository.insertProductionBatch(newBatch)
            batchSuccessMsg = "تم حفظ الدفعة الإنتاجية رقم ${batchNoInput} بنجاح."
            batchNoInput = ""
            batchQtyInput = ""
        }
    }

    fun runProductionBatchTrace() {
        batchTraceReportResults.clear()
        if (traceBatchNoQuery.isEmpty()) return

        val batch = allProductionBatches.value.find { it.batchNumber.trim() == traceBatchNoQuery.trim() } ?: return
        val prodCode = batch.productCode

        // To identify all customers who received products from this specific batch:
        // We match completed orders ("تم التسليم") which contain orderItems matching the productCode
        val completedOrders = allOrders.value.filter { it.status == "تم التسليم" }

        viewModelScope.launch {
            for (ord in completedOrders) {
                val items = repository.getOrderItems(ord.id)
                val matchingItem = items.find { it.productCode == prodCode }
                if (matchingItem != null) {
                    batchTraceReportResults.add(
                        BatchTrackResult(
                            orderId = ord.id,
                            customerName = ord.customerName,
                            deliveredDate = "2026-05-29",
                            qty = matchingItem.requestedQty
                        )
                    )
                }
            }
        }
    }

    suspend fun getOrderItems(orderId: Int): List<OrderItem> {
        return repository.getOrderItems(orderId)
    }

    fun importCustomersFromFileContent(content: String): Int {
        var importCount = 0
        try {
            val lines = content.split("\n")
            viewModelScope.launch {
                for (line in lines) {
                    if (line.trim().isEmpty()) continue
                    val parts = line.split(",").map { it.trim() }
                    if (parts.size >= 2) {
                        val name = parts[0]
                        val mobile = parts[1]
                        val gov = parts.getOrNull(2) ?: "صنعاء"
                        val city = parts.getOrNull(3) ?: "صنعاء"
                        val rep = parts.getOrNull(4) ?: "المكتب الرئيسي"
                        
                        if (name.isNotEmpty() && name != "الاسم" && name != "name" && name != "الاسم المالي") {
                            val randCode = "CST${(100..999).random()}"
                            val cust = Customer(
                                code = randCode,
                                name = name,
                                mobile = mobile,
                                governorate = gov,
                                city = city,
                                assignedRep = rep,
                                status = "نشط"
                            )
                            repository.insertCustomer(cust)
                            importCount++
                        }
                    }
                }
                activeUser?.let {
                    repository.logAction(it.name, it.role, "استيراد ملف قاعدة العملاء بنجاح، وربط $importCount عميل تلقائياً")
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return importCount
    }

    fun importProductsFromFileContent(content: String): Int {
        var importCount = 0
        try {
            val lines = content.split("\n")
            viewModelScope.launch {
                for (line in lines) {
                    if (line.trim().isEmpty()) continue
                    val parts = line.split(",").map { it.trim() }
                    if (parts.size >= 2) {
                        val name = parts[0]
                        val priceStr = parts[1]
                        val unit = parts.getOrNull(2) ?: "حبة"
                        val category = parts.getOrNull(3) ?: "معجون"
                        
                        val price = priceStr.toDoubleOrNull() ?: 50.0
                        if (name.isNotEmpty() && name != "الاسم" && name != "name" && name != "اسم الصنف") {
                            val randCode = "PRD${(100..999).random()}"
                            val prod = Product(
                                code = randCode,
                                name = name,
                                price = price,
                                unit = unit,
                                category = category,
                                status = "نشط"
                            )
                            repository.insertProduct(prod)
                            importCount++
                        }
                    }
                }
                activeUser?.let {
                    repository.logAction(it.name, it.role, "استيراد ملف كشف الأصناف بنجاح، وإضافة $importCount صنف تلقائياً للكتالوج")
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return importCount
    }
}
