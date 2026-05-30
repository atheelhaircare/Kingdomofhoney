package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.outlined.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.viewmodel.MainViewModel
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.ui.graphics.asImageBitmap
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkspaceScreen(viewModel: MainViewModel) {
    val user = viewModel.activeUser ?: return
    val primaryColor = MaterialTheme.colorScheme.primary

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = primaryColor.copy(alpha = 0.15f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.CorporateFare,
                                    contentDescription = "Logo",
                                    tint = primaryColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Text(
                            text = "دهانات المحيط - ${user.role}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.logout() },
                        modifier = Modifier.testTag("logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "الخروج",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
                )
            )
        },
        bottomBar = {
            RoleBottomNavigationBar(viewModel)
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (user.role) {
                "مدير تنفيذي" -> ExecutiveWorkspace(viewModel)
                "مندوب مبيعات" -> SalesRepWorkspace(viewModel)
                "محاسب" -> AccountantWorkspace(viewModel)
                "أمين مخزن" -> WarehouseWorkspace(viewModel)
                "سائق" -> DriverWorkspace(viewModel)
                "خدمة عملاء" -> CustomerServiceWorkspace(viewModel)
                "مدير إنتاج" -> ProductionManagerWorkspace(viewModel)
                "مدير مبيعات" -> SalesManagerWorkspace(viewModel)
                "عميل" -> CustomerWorkspace(viewModel)
                else -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("مساحة عمل غير معروفة!")
                    }
                }
            }
        }
    }
}

@Composable
fun RoleBottomNavigationBar(viewModel: MainViewModel) {
    val user = viewModel.activeUser ?: return

    val tabs = when (user.role) {
        "مدير تنفيذي" -> listOf(
            Triple("home", "لوحة القيادة", Icons.Default.Dashboard),
            Triple("activation", "تفعيل الحسابات", Icons.Default.ManageAccounts),
            Triple("audit", "سجل التدقيق", Icons.Default.Assignment),
            Triple("archive", "الأرشيف", Icons.Default.Archive)
        )
        "مندوب مبيعات" -> listOf(
            Triple("new_order", "طلب جديد", Icons.Default.AddShoppingCart),
            Triple("my_orders", "طلباتي", Icons.Default.ListAlt),
            Triple("shortages", "نواقص عملائي", Icons.Default.RemoveCircleOutline),
            Triple("chat", "المراسلات", Icons.AutoMirrored.Default.Message)
        )
        "محاسب" -> listOf(
            Triple("master_data", "البيانات الأساسية", Icons.Default.Storage),
            Triple("ocr", "رفع ومطابقة الفواتير", Icons.Default.CloudUpload),
            Triple("shortages", "الفروقات والنواقص", Icons.Default.PlaylistRemove),
            Triple("reports", "التقارير الحسابية", Icons.Default.Analytics)
        )
        "أمين مخزن" -> listOf(
            Triple("home", "أوامر التحميل", Icons.Default.Inventory),
            Triple("chat", "المراسلات", Icons.AutoMirrored.Default.Message)
        )
        "سائق" -> listOf(
            Triple("home", "شحناتي", Icons.Default.LocalShipping),
            Triple("chat", "المراسلات", Icons.AutoMirrored.Default.Message)
        )
        "خدمة عملاء" -> listOf(
            Triple("complaints", "الشكاوى والمتابعة", Icons.Default.ReportProblem),
            Triple("chat", "الرسائل والمراسلات", Icons.AutoMirrored.Default.Message)
        )
        "مدير إنتاج" -> listOf(
            Triple("home", "نواقص الإنتاج", Icons.Default.Warning),
            Triple("batches", "الدفعات الإنتاجية", Icons.Default.PrecisionManufacturing),
            Triple("trace", "تتبع الدفعات", Icons.Default.Search)
        )
        "مدير مبيعات" -> listOf(
            Triple("home", "أداء الفريق", Icons.Default.Stars),
            Triple("shortages", "نواقص العملاء", Icons.Default.HighlightOff),
            Triple("reports", "مبيعات وتقارير", Icons.Default.BarChart)
        )
        "عميل" -> listOf(
            Triple("my_orders", "طلباتي", Icons.Default.Widgets),
            Triple("shortages", "نواقصي", Icons.Default.TrendingDown),
            Triple("complaints", "الشكاوى", Icons.Default.Feedback),
            Triple("chat", "المراسلات", Icons.AutoMirrored.Default.Message)
        )
        else -> emptyList()
    }

    if (tabs.isNotEmpty()) {
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp),
            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            tabs.forEach { (route, label, icon) ->
                NavigationBarItem(
                    selected = viewModel.currentSubTab == route,
                    onClick = { viewModel.currentSubTab = route },
                    label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    icon = { Icon(imageVector = icon, contentDescription = label) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("tab_$route")
                )
            }
        }
    }
}

// -------------------------------------------------------------
// 1. EXECUTIVE MANAGER WORKSPACE
// -------------------------------------------------------------
@Composable
fun ExecutiveWorkspace(viewModel: MainViewModel) {
    when (viewModel.currentSubTab) {
        "home" -> ExecutiveDashboardScreen(viewModel)
        "activation" -> UserActivationScreen(viewModel)
        "audit" -> AuditLogScreen(viewModel)
        "archive" -> DocumentArchiveScreen(viewModel)
        else -> ExecutiveDashboardScreen(viewModel)
    }
}

@Composable
fun ExecutiveDashboardScreen(viewModel: MainViewModel) {
    val orders by viewModel.allOrders.collectAsState()
    val shortages by viewModel.allShortages.collectAsState()
    val complaints by viewModel.allComplaints.collectAsState()

    val totalShortagesVal = shortages.sumOf { it.remainingValue }
    val openComplaints = complaints.filter { it.status == "جديد" || it.status == "قيد المراجعة" }.size
    val openOrders = orders.filter { it.status != "تم التسليم" && it.status != "ملغي" }.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "اللوحة التنفيذية الاستراتيجية",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text("مؤشرات الأداء المالي والإنتاجي لمصنع دهانات المحيط", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        }

        // STATS CARDS GRID
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DashboardKpiCard(
                    title = "النواقص المفتوحة",
                    value = "${shortages.filter { it.status == "مفتوح" }.size} صنف",
                    subtext = "قيمة: $totalShortagesVal ر.ي",
                    icon = Icons.Default.TrendingDown,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                DashboardKpiCard(
                    title = "الطلبات الجارية",
                    value = "$openOrders طلبات",
                    subtext = "تحت الإجراء",
                    icon = Icons.Default.HourglassEmpty,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DashboardKpiCard(
                    title = "شكاوى جودة وعملاء",
                    value = "$openComplaints شكوى",
                    subtext = "نشطة حالياً",
                    icon = Icons.Default.ReportProblem,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
                DashboardKpiCard(
                    title = "فرص بيع ضائعة",
                    value = "${shortages.size * 2 + 1} حالة",
                    subtext = "بسبب عجز مخزون معجون",
                    icon = Icons.Default.HighlightOff,
                    color = Color(0xFFD32F2F),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // CUSTOM BAR CHART (Canvas Drawing)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("أعلى المنتجات طلباً ونقصاً بالمخازن", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Simple programmatic custom chart representing product demands
                    val chartData = listOf(
                        Pair("معجون سوبر", 90),
                        Pair("معجون اقتصادي", 75),
                        Pair("دهان مطفي", 45),
                        Pair("أساس مائي", 60)
                    )

                    chartData.forEach { (prodName, density) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        ) {
                            Text(prodName, modifier = Modifier.width(100.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.LightGray.copy(alpha = 0.3f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(density / 100f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(
                                                    MaterialTheme.colorScheme.primary,
                                                    MaterialTheme.colorScheme.secondary
                                                )
                                            )
                                        )
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("$density%", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // LATEST RECENT BUSINESS STATUS LOGS
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("ملخص أداء القطاعات والمصنع", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(12.dp))

                    DepartmentPerformanceRow("المبيعات والمندوبين", "ممتاز - تم تأكيد 12 طلب جديد اليوم", Color(0xFF4CAF50))
                    DepartmentPerformanceRow("الإنتاج والمعامل", "متوسط - عجز طفيف في خط تركيب المعجون", Color(0xFFFFC107))
                    DepartmentPerformanceRow("قسم الحسابات والمطابقة", "ممتاز - تم مطابقة كليّة للفواتير بنمط OCR", Color(0xFF4CAF50))
                    DepartmentPerformanceRow("المخازن والتعبئة", "نشط - تم تسليم شحنات سائقي صنعاء كاملة", Color(0xFF2196F3))
                }
            }
        }
    }
}

@Composable
fun DashboardKpiCard(title: String, value: String, subtext: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(title, style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontWeight = FontWeight.Bold)
                Icon(imageVector = icon, contentDescription = title, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = color))
            Spacer(modifier = Modifier.height(4.dp))
            Text(subtext, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
    }
}

@Composable
fun DepartmentPerformanceRow(dept: String, status: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(dept, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(status, fontSize = 11.sp, color = Color.Gray)
        }
    }
}

@Composable
fun UserActivationScreen(viewModel: MainViewModel) {
    val users by viewModel.allUsers.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "تفعيل حسابات الموظفين والعملاء",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        )
        Text("تراخيص الدخول والصلاحيات الممنوحة لفرق عمل دهانات المحيط", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(users) { usr ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(usr.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(usr.email, fontSize = 12.sp, color = Color.Gray)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SuggestionChip(
                                        onClick = {},
                                        label = { Text(usr.role, fontSize = 11.sp) }
                                    )
                                    val statusColor = when (usr.status) {
                                        "مفعّل" -> Color(0xFF4CAF50)
                                        "بانتظار التفعيل" -> Color(0xFFFFA000)
                                        else -> Color(0xFFD32F2F)
                                    }
                                    Text(
                                        usr.status,
                                        fontSize = 11.sp,
                                        color = statusColor,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(top = 8.dp)
                                    )
                                }
                            }

                            // Quick Controls
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (usr.status != "مفعّل") {
                                    IconButton(
                                        onClick = { viewModel.updateUserStatus(usr, "مفعّل") },
                                        modifier = Modifier.background(Color(0xFFE8F5E9), CircleShape)
                                    ) {
                                        Icon(imageVector = Icons.Default.Check, contentDescription = "تفعيل", tint = Color(0xFF2E7D32))
                                    }
                                }
                                if (usr.status != "معلق") {
                                    IconButton(
                                        onClick = { viewModel.updateUserStatus(usr, "معلق") },
                                        modifier = Modifier.background(Color(0xFFFFEBEE), CircleShape)
                                    ) {
                                        Icon(imageVector = Icons.Default.Block, contentDescription = "تعليق الدخول", tint = Color(0xFFC62828))
                                    }
                                }
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 8.dp))

                        // Role Modifier
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("تعديل الصلاحية: ", fontSize = 12.sp, color = Color.Gray)
                            val roles = listOf("مندوب مبيعات", "محاسب", "أمين مخزن", "سائق", "خدمة عملاء", "مدير إنتاج")
                            roles.take(3).forEach { r ->
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 4.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (usr.role == r) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color.LightGray.copy(alpha = 0.3f))
                                        .clickable { viewModel.updateUserRole(usr, r) }
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(r, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AuditLogScreen(viewModel: MainViewModel) {
    val logs by viewModel.allAuditLogs.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("سجل التدقيق والمراقبة", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
        Text("مراقبة كافة عمليات التحديث والمطابقة والصلاحيات", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Spacer(modifier = Modifier.height(12.dp))

        if (logs.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("لا توجد تحركات مسجلة حالياً.", color = Color.Gray)
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(logs) { log ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(log.user, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                val dateStr = SimpleDateFormat("HH:mm - yyyy/MM/dd", Locale.getDefault()).format(Date(log.timestamp))
                                Text(dateStr, fontSize = 11.sp, color = Color.Gray)
                            }
                            Text(log.action, style = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.primary), modifier = Modifier.padding(vertical = 4.dp))
                            if (log.oldValue.isNotEmpty()) {
                                Text("القيمة السابقة: ${log.oldValue}", fontSize = 11.sp, color = Color.Gray)
                            }
                            if (log.newValue.isNotEmpty()) {
                                Text("القيمة الجديدة: ${log.newValue}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DocumentArchiveScreen(viewModel: MainViewModel) {
    val orders by viewModel.allOrders.collectAsState()
    val invoices by viewModel.allInvoices.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("أرشيف المستندات والوثائق", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
        Text("تخزين مستندات الفواتير، التحميل، الاستلام وتوقيعات السائقين المعتمدة", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Text("الأرشيف المالي (الفواتير)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary)
            }
            items(invoices) { inv ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(imageVector = Icons.Default.Receipt, contentDescription = "فاتورة", tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text("رقم الفاتورة: ${inv.invoiceNumber}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("العميل: ${inv.customerName}", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                        Text(inv.status, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(10.dp))
                Text("أرشيف طلبات التوريد المعتمدة", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary)
            }
            items(orders) { ord ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("طلب توريد رقم: ${ord.id}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("العميل: ${ord.customerName}", fontSize = 11.sp, color = Color.Gray)
                        }
                        Text(ord.status, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Blue)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 2. SALES REPRESENTATIVE WORKSPACE
// -------------------------------------------------------------
@Composable
fun SalesRepWorkspace(viewModel: MainViewModel) {
    when (viewModel.currentSubTab) {
        "new_order" -> SalesRepNewOrderScreen(viewModel)
        "my_orders" -> SalesRepMyOrdersScreen(viewModel)
        "shortages" -> SalesRepShortagesScreen(viewModel)
        "chat" -> SalesRepChatScreen(viewModel)
        else -> SalesRepNewOrderScreen(viewModel)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SalesRepNewOrderScreen(viewModel: MainViewModel) {
    val customers by viewModel.allCustomers.collectAsState()
    val products by viewModel.allProducts.collectAsState()
    
    var customerSearchQuery by remember { mutableStateOf("") }
    var productSearchQuery by remember { mutableStateOf("") }
    var selectedQty by remember { mutableStateOf("10") }
    var itemNotes by remember { mutableStateOf("") }

    val filteredCustomers = customers.filter { it.name.contains(customerSearchQuery) && it.status == "نشط" }
    val filteredProducts = products.filter { it.name.contains(productSearchQuery) && it.status == "نشط" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("إنشاء طلب توريد دهانات جديد", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
        Text("استبدال مراسلات الواتساب بنظام الطلبات المتكامل", style = MaterialTheme.typography.bodySmall, color = Color.Gray)

        // 1. CHOOSE CUSTOMER
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("1. تحديد العميل المستلم", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(6.dp))
                TextField(
                    value = customerSearchQuery,
                    onValueChange = { customerSearchQuery = it },
                    placeholder = { Text("بحث عن اسم العميل المعتمد...") },
                    modifier = Modifier.fillMaxWidth().testTag("customer_search"),
                    leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "بحث") }
                )

                Spacer(modifier = Modifier.height(10.dp))
                // Search result flow chips
                FlowRow(maxItemsInEachRow = 3, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    filteredCustomers.take(4).forEach { cust ->
                        val isSel = viewModel.selectedOrderCustomer?.code == cust.code
                        FilterChip(
                            selected = isSel,
                            onClick = { viewModel.selectedOrderCustomer = cust },
                            label = { Text(cust.name, fontSize = 11.sp) },
                            modifier = Modifier.testTag("customer_${cust.code}")
                        )
                    }
                }

                viewModel.selectedOrderCustomer?.let {
                    Text("المستلم المحدد: ${it.name} (${it.governorate} - ${it.city})", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }

        // 2. CHOOSE PRODUCTS & CONFIGURE QTY
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("2. تحديد الأصناف والكمية المطلوبة", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(6.dp))
                TextField(
                    value = productSearchQuery,
                    onValueChange = { productSearchQuery = it },
                    placeholder = { Text("بحث عن صنف (معجون، دهان)...") },
                    modifier = Modifier.fillMaxWidth().testTag("product_search"),
                    leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "البحث") }
                )

                Spacer(modifier = Modifier.height(10.dp))
                // Selected product placeholder/selection flow
                var activeSelectProduct by remember { mutableStateOf<Product?>(null) }
                FlowRow(maxItemsInEachRow = 2, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    filteredProducts.forEach { prod ->
                        val isSelected = activeSelectProduct?.code == prod.code
                        FilterChip(
                            selected = isSelected,
                            onClick = { activeSelectProduct = prod },
                            label = { Text("${prod.name} - ${prod.unit}", fontSize = 11.sp) },
                            modifier = Modifier.testTag("product_${prod.code}")
                        )
                    }
                }

                activeSelectProduct?.let { prod ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                            .background(Color.Gray.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Text("إضافة: ${prod.name}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                            TextField(
                                value = selectedQty,
                                onValueChange = { selectedQty = it },
                                label = { Text("الكمية المطلوبة") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.width(120.dp).testTag("quantity_input")
                            )
                            TextField(
                                value = itemNotes,
                                onValueChange = { itemNotes = it },
                                label = { Text("ملاحظات خاصة") },
                                modifier = Modifier.weight(1f).testTag("item_notes_input")
                            )
                        }
                        Button(
                            onClick = {
                                val qtyInt = selectedQty.toIntOrNull() ?: 10
                                viewModel.addProductToDraft(prod, qtyInt, itemNotes)
                                itemNotes = ""
                            },
                            modifier = Modifier.align(Alignment.End).testTag("add_item_button")
                        ) {
                            Text("إضافة للسلة")
                        }
                    }
                }
            }
        }

        // 3. BASKET REVIEW & CONFIRM
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("3. محتويات السلة ومراجعة الطلب", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(6.dp))

                if (viewModel.draftOrderItems.isEmpty()) {
                    Text("السلة فارغة حالياً.", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
                } else {
                    viewModel.draftOrderItems.forEach { item ->
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Column {
                                Text(item.product.name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("الكمية: ${item.quantity} ${item.product.unit} | السعر التقديري: ${item.quantity * item.product.price} ر.ي", fontSize = 11.sp, color = Color.Gray)
                                if (item.notes.isNotEmpty()) {
                                    Text("ملاحظة: ${item.notes}", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                                }
                            }
                            IconButton(onClick = { viewModel.removeProductFromDraft(item.product) }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "حذف صنف", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                        Divider()
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    TextField(
                        value = viewModel.orderDraftNotes,
                        onValueChange = { viewModel.orderDraftNotes = it },
                        placeholder = { Text("أكتب أي مواصفات تسليم، شروط سداد، أو ملاحظات النقل الإضافية...") },
                        modifier = Modifier.fillMaxWidth().testTag("order_notes_input"),
                        label = { Text("ملاحظات الطلب العامة") }
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { viewModel.submitDraftOrder() },
                        modifier = Modifier.fillMaxWidth().testTag("submit_order_button")
                    ) {
                        Text("إرسال الطلب للمطابقة الحسابية والمخزنية")
                    }
                }
            }
        }

        viewModel.orderCreationError?.let {
            Text(it, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }

        viewModel.successOrderMessage?.let {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)), modifier = Modifier.fillMaxWidth()) {
                Text(it, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(12.dp))
            }
        }
    }
}

@Composable
fun SalesRepMyOrdersScreen(viewModel: MainViewModel) {
    val orders by viewModel.allOrders.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("قائمة الطلبات المرفوعة ومراحل تقدمها", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
        Spacer(modifier = Modifier.height(12.dp))

        if (orders.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("لا توجد طلبات توريد سابقة مضافة للسيستم.", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                items(orders) { ord ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("طلب رقم: ${ord.id}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                val dateStr = SimpleDateFormat("HH:mm - yyyy/MM/dd", Locale.getDefault()).format(Date(ord.date))
                                Text(dateStr, fontSize = 11.sp, color = Color.Gray)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("العميل: ${ord.customerName}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                            Text("المندوب المرفع: ${ord.repName}", fontSize = 11.sp, color = Color.Gray)
                            if (ord.notes.isNotEmpty()) {
                                Text("تفاصيل تسليم: ${ord.notes}", fontSize = 11.sp, color = Color.DarkGray)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    val icon = when (ord.status) {
                                        "بانتظار الحسابات" -> Icons.Default.CloudUpload
                                        "بانتظار التحميل" -> Icons.Default.HourglassEmpty
                                        "جاري التوصيل" -> Icons.Default.LocalShipping
                                        "تم التسليم" -> Icons.Default.CheckCircle
                                        else -> Icons.Default.Info
                                    }
                                    Icon(imageVector = icon, contentDescription = ord.status, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                                    Text(ord.status, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                }
                                
                                Button(
                                    onClick = { viewModel.quickLinkMessageToOrder(ord.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = Color.Black),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Text("ربط مراسلة", fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SalesRepShortagesScreen(viewModel: MainViewModel) {
    val shortages by viewModel.allShortages.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("سجل عجز ونواقص المستودعات لعملائي", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
        Text("لمتابعة النواقص المرتبطة بطلبات التوريد الأساسية للعملاء وتصعيدها للإدارة للإنتاج", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Spacer(modifier = Modifier.height(12.dp))

        if (shortages.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("لا توجد عوارض عجز أو فوارق بالمستودعات مسجلة لعملائك حالياً.", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                items(shortages) { s ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("الطلب الأساسي رقم: ${s.orderId}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                val statusColor = if (s.status == "مفتوح") Color(0xFFD32F2F) else Color(0xFF2E7D32)
                                Text(s.status, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = statusColor)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("العميل: ${s.customerName}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                            Text("المنتج الناقص بالمستودع: ${s.productName}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("الكمية المتبقية للتسليم: ${s.remainingQty} ${s.unit} (قيمة: ${s.remainingValue} ر.ي)", fontSize = 12.sp, color = Color.Gray)
                            Text("سبب العجز: ${s.reason}", fontSize = 11.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SalesRepChatScreen(viewModel: MainViewModel) {
    ChatPanel(viewModel)
}

@Composable
fun ChatPanel(viewModel: MainViewModel) {
    val messages by viewModel.allMessages.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("مركز المراسلات والتواصل الفوري بين الأقسام", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
        Text("استبدال مجموعات ورسائل الواتساب بين الفروع بنظام اتصال رسمي ومؤرشف ومربوط بالطلبيات", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Spacer(modifier = Modifier.height(12.dp))

        // Chats Thread
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { msg ->
                val isMyMessage = viewModel.activeUser?.name == msg.senderName
                val align = if (isMyMessage) Alignment.End else Alignment.Start
                val bColor = if (isMyMessage) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.4f)
                val tColor = if (isMyMessage) Color.White else Color.Black

                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = align) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = bColor),
                        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = if (isMyMessage) 12.dp else 0.dp, bottomEnd = if (isMyMessage) 0.dp else 12.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("${msg.senderName} (${msg.senderRole})", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = tColor.copy(alpha = 0.8f))
                            Text(msg.text, fontSize = 13.sp, color = tColor)
                            if (msg.linkedId != null) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color.Black.copy(alpha = 0.2f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("مرتبط بـ ${msg.linkedType} رقم: ${msg.linkedId}", fontSize = 9.sp, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick Input bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextField(
                value = viewModel.chatInputText,
                onValueChange = { viewModel.chatInputText = it },
                placeholder = { Text("أكتب نص رسالة التنسيق هنا...") },
                modifier = Modifier.weight(1f).testTag("chat_input_text")
            )
            IconButton(
                onClick = { viewModel.sendMessage() },
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                    .testTag("send_chat_button")
            ) {
                Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = "أرسل", tint = Color.White)
            }
        }
    }
}

// -------------------------------------------------------------
// 3. ACCOUNTANT WORKSPACE
// -------------------------------------------------------------
@Composable
fun AccountantWorkspace(viewModel: MainViewModel) {
    when (viewModel.currentSubTab) {
        "master_data" -> AccountantMasterDataScreen(viewModel)
        "ocr" -> AccountantOcrScreen(viewModel)
        "shortages" -> AccountantShortagesResolveScreen(viewModel)
        "reports" -> AccountantReportsScreen(viewModel)
        else -> AccountantMasterDataScreen(viewModel)
    }
}

@Composable
fun AccountantMasterDataScreen(viewModel: MainViewModel) {
    val customers by viewModel.allCustomers.collectAsState()
    val products by viewModel.allProducts.collectAsState()

    var activeMasterDataType by remember { mutableStateOf("customers") } // customers or products
    val context = LocalContext.current
    var fileImportFeedback by remember { mutableStateOf<String?>(null) }

    val fileImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            try {
                val inputStream = context.contentResolver.openInputStream(it)
                val text = inputStream?.bufferedReader()?.use { r -> r.readText() } ?: ""
                if (text.isNotEmpty()) {
                    if (activeMasterDataType == "customers") {
                        val count = viewModel.importCustomersFromFileContent(text)
                        fileImportFeedback = "تم بنجاح قراءة الملف التلقائي واستخراج ($count) من العملاء وإضافتهم إلى قاعدة البيانات العسكرية للنظام!"
                    } else {
                        val count = viewModel.importProductsFromFileContent(text)
                        fileImportFeedback = "تم بنجاح قراءة الملف التلقائي واستخراج ($count) من الأصناف والدهانات وتعديل الكتالوج المعتمد!"
                    }
                } else {
                    fileImportFeedback = "صيغة الملف غير مدعومة أو محتوى الملف المختار فارغ."
                }
            } catch (e: Exception) {
                fileImportFeedback = "تحذير: حدث خطأ أثناء تشفير أو قراءة الملف: ${e.localizedMessage}"
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("إدارة البيانات الأساسية (Master Data)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
        Text("الربط والتحكم بقواعد العملاء والأصناف لتجنب الكتابة الحرة العشوائية", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Spacer(modifier = Modifier.height(12.dp))

        // FEEDBACK DIALOG FOR IMPORT CONFIRMATION
        fileImportFeedback?.let { msg ->
            AlertDialog(
                onDismissRequest = { fileImportFeedback = null },
                title = { Text("إشعار معالجة البيانات وبناء الكتل", fontWeight = FontWeight.Bold, fontSize = 14.sp) },
                text = { Text(msg, fontSize = 12.sp) },
                confirmButton = {
                    Button(onClick = { fileImportFeedback = null }) {
                        Text("موافق")
                    }
                }
            )
        }

        // DATA SWITCHER ROW
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { activeMasterDataType = "customers" },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = if (activeMasterDataType == "customers") MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.5f))
            ) {
                Text("إدارة قاعدة العملاء (${customers.size})")
            }
            Button(
                onClick = { activeMasterDataType = "products" },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = if (activeMasterDataType == "products") MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.5f))
            ) {
                Text("إدارة قاعدة الأصناف (${products.size})")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (activeMasterDataType == "customers") {
            // CUSTOMERS FORM + LIST
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                // Creation panel Left
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(if (viewModel.isEditingCustomer) "تعديل عميل معتمد" else "إضافة عميل معتمد جديد", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        TextField(value = viewModel.custNameInput, onValueChange = { viewModel.custNameInput = it }, placeholder = { Text("الاسم المالي للعميل...") }, modifier = Modifier.fillMaxWidth().testTag("add_cust_name"))
                        TextField(value = viewModel.custMobileInput, onValueChange = { viewModel.custMobileInput = it }, placeholder = { Text("رقم جوال العميل للتواصل...") }, modifier = Modifier.fillMaxWidth())
                        TextField(value = viewModel.custGovInput, onValueChange = { viewModel.custGovInput = it }, placeholder = { Text("المحافظة المعتمدة...") }, modifier = Modifier.fillMaxWidth())
                        TextField(value = viewModel.custCityInput, onValueChange = { viewModel.custCityInput = it }, placeholder = { Text("المدينة...") }, modifier = Modifier.fillMaxWidth())
                        TextField(value = viewModel.custRepInput, onValueChange = { viewModel.custRepInput = it }, placeholder = { Text("المندوب المعين...") }, modifier = Modifier.fillMaxWidth())

                        Button(onClick = { viewModel.saveCustomer() }, modifier = Modifier.fillMaxWidth().testTag("save_customer_button")) {
                            Text("حفظ بقاعدة البيانات المستندة")
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp), color = Color.LightGray.copy(alpha = 0.5f))
                        
                        Text("خيارات الاستيراد التلقائي للعملاء:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                        OutlinedButton(
                            onClick = { fileImportLauncher.launch("*/*") },
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.CloudUpload, contentDescription = "رفع", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("رفع ملف كشف العملاء (CSV/TXT)", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }

                // list panel Right
                LazyColumn(modifier = Modifier.weight(1.2f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(customers) { c ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(c.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(c.code, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                }
                                Text("الهاتف: ${c.mobile} | المنطقة: ${c.governorate} - ${c.city}", fontSize = 11.sp, color = Color.Gray)
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("المندوب: ${c.assignedRep}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                    TextButton(onClick = {
                                        viewModel.isEditingCustomer = true
                                        viewModel.editingCustomerCode = c.code
                                        viewModel.custNameInput = c.name
                                        viewModel.custMobileInput = c.mobile
                                        viewModel.custGovInput = c.governorate
                                        viewModel.custCityInput = c.city
                                        viewModel.custRepInput = c.assignedRep
                                        viewModel.custStatusInput = c.status
                                    }) {
                                        Text("تعديل", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // PRODUCTS FORM + LIST
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                // Creation panel Left
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(if (viewModel.isEditingProduct) "تعديل صنف معتمد" else "إضافة صنف جديد للكتالوج", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        TextField(value = viewModel.prodNameInput, onValueChange = { viewModel.prodNameInput = it }, placeholder = { Text("اسم المنتج المائي/المعجون...") }, modifier = Modifier.fillMaxWidth().testTag("add_prod_name"))
                        
                        TextField(value = viewModel.prodPriceInput, onValueChange = { viewModel.prodPriceInput = it }, placeholder = { Text("السعر الافتراضي للتوريد ر.ي...") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())

                        // Dropdowns/Chips for type mapping
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("حبة", "كجم", "لتر").forEach { u ->
                                FilterChip(
                                    selected = viewModel.prodUnitInput == u,
                                    onClick = { viewModel.prodUnitInput = u },
                                    label = { Text(u, fontSize = 11.sp) }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("معجون", "دهان داخلي", "أساس مائي").forEach { cat ->
                                FilterChip(
                                    selected = viewModel.prodCatInput == cat,
                                    onClick = { viewModel.prodCatInput = cat },
                                    label = { Text(cat, fontSize = 11.sp) }
                                )
                            }
                        }

                        Button(onClick = { viewModel.saveProduct() }, modifier = Modifier.fillMaxWidth().testTag("save_product_button")) {
                            Text("أدخل كمنتج صالح للبيع")
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp), color = Color.LightGray.copy(alpha = 0.5f))

                        Text("خيارات الاستيراد التلقائي للأصناف:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                        OutlinedButton(
                            onClick = { fileImportLauncher.launch("*/*") },
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.CloudUpload, contentDescription = "رفع", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("رفع ملف كشف الأصناف (CSV/TXT)", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }

                // list panel Right
                LazyColumn(modifier = Modifier.weight(1.2f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(products) { p ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(p.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(p.code, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                }
                                Text("الفئة: ${p.category} | الوحدة المعتمدة: ${p.unit} | السعر: ${p.price} ر.ي", fontSize = 11.sp, color = Color.Gray)
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(p.status, fontSize = 11.sp, color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
                                    TextButton(onClick = {
                                        viewModel.isEditingProduct = true
                                        viewModel.editingProductCode = p.code
                                        viewModel.prodNameInput = p.name
                                        viewModel.prodUnitInput = p.unit
                                        viewModel.prodCatInput = p.category
                                        viewModel.prodPriceInput = p.price.toString()
                                        viewModel.prodStatusInput = p.status
                                    }) {
                                        Text("تعديل", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AccountantOcrScreen(viewModel: MainViewModel) {
    val orders by viewModel.allOrders.collectAsState()
    val pendingMatchingOrders = orders.filter { it.status == "بانتظار الحسابات" }

    var capturedInvoiceBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            capturedInvoiceBitmap = bitmap
            viewModel.runInvoiceOcrScan()
        }
    }

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            viewModel.runInvoiceOcrScan()
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("رفع الفواتير بالذكاء الاصطناعي (OCR)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
        Text("مطابقة مستندات الفواتير المرفوعة للعملاء مع الطلبيات المسجلة ورصد الفوارق آلياً", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Spacer(modifier = Modifier.height(12.dp))

        if (pendingMatchingOrders.isEmpty() && viewModel.selectedOrderForInvoiceMatch == null) {
            Box(modifier = Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) {
                Text("لا توجد حالياً طلبات جارية بانتظار المطابقة الحسابية بالمستودعات.", color = Color.Gray)
            }
        } else {
            if (viewModel.selectedOrderForInvoiceMatch == null) {
                Text("الخطوة 1: حدد الطلب المعني للتحقق المالي ومطابقة الفاتورة:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                pendingMatchingOrders.forEach { ord ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { viewModel.prepareInvoiceOcrSimulation(ord, 0) }
                    ) {
                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("طلب رقم: ${ord.id} - العميل: ${ord.customerName}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("المندوب: ${ord.repName}", fontSize = 11.sp, color = Color.Gray)
                            }
                            Icon(imageVector = Icons.AutoMirrored.Default.ArrowForward, contentDescription = "تحديد لمعالجه")
                        }
                    }
                }
            } else {
                val ord = viewModel.selectedOrderForInvoiceMatch!!
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("إكساء الطلب الحالي رقم: ${ord.id}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary)
                            TextButton(onClick = { viewModel.selectedOrderForInvoiceMatch = null }) {
                                Text("تغيير الطلب", color = Color.Red)
                            }
                        }
                        Text("اسم العميل: ${ord.customerName}", fontSize = 12.sp, color = Color.Gray)

                        // SIMULATE OCR FILE SELECTION
                        Text("الخطوة 2: ارفع ملف وثيقة الفاتورة الصادرة من Onyx ERP:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(100.dp)
                                    .background(Color.Gray.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                    .clickable { cameraLauncher.launch() }
                                    .border(1.dp, Color.Gray, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(imageVector = Icons.Default.AddAPhoto, contentDescription = "أخذ صورة الفاتورة")
                                    Text("التقاط صورة للتحليل المباشر", fontSize = 10.sp, color = Color.Gray)
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(100.dp)
                                    .background(Color.Gray.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                    .clickable { pdfLauncher.launch("*/*") }
                                    .border(1.dp, Color.Gray, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = "رفع ملف PDF")
                                    Text("رفع كشف مبيعات PDF", fontSize = 10.sp, color = Color.Gray)
                                }
                            }
                        }

                        // RENDER CAPTURED BITMAP PREVIEW
                        capturedInvoiceBitmap?.let { bmp ->
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("معاينة المستند الملتقط بالكاميرا:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "الفاتورة الملتقطة",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)),
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                            )
                        }

                        // ANIMATION VISIBILITY WHILE OCR RUNS
                        if (viewModel.isOcrAnalyzing) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("جاري تحليل الكشف بالأعصاب والذكاء الاصطناعي (AI OCR)...", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }

                        // DETECTED RESULTS SHOWING
                        viewModel.ocrAnalysisResult?.let { ocr ->
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("الخطوة 3: نتائج التحليل وربط فروقات الكمبيالات:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("الرقم المرصود بالفاتورة: ${ocr.invoiceNumber}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("العميل المدرج بالفاتورة: ${ocr.customerName}", fontSize = 12.sp)
                                    Text("تاريخ التوريد: ${ocr.dateString}", fontSize = 12.sp, color = Color.Gray)

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("مقارنة الكميات المرفوعة بالمستند:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)

                                    ocr.items.forEach { oItem ->
                                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                            Text(oItem.productName, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                            Text("الكمية بالفاتورة: ${oItem.quantity} ${oItem.unit}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))
                                    Button(
                                        onClick = { viewModel.confirmInvoiceMatchingAndDifferences() },
                                        modifier = Modifier.fillMaxWidth().testTag("confirm_ocr_match_button")
                                    ) {
                                        Text("تأكيد المطابقة وإنشاء عجز بالمستودعات")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AccountantShortagesResolveScreen(viewModel: MainViewModel) {
    val shortages by viewModel.allShortages.collectAsState()
    val activeShortages = shortages.filter { it.status == "مفتوح" }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("تحديث وفض عجز كميات العملاء", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
        Text("عند توفر عجز المعجون أو الدهانات بالإنتاج، يقوم المحاسب برفع فاتورة إلحاقية لتعويض العجز للعميل مباشرة", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Spacer(modifier = Modifier.height(12.dp))

        if (activeShortages.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("ممتاز! لا يوجد أي عملاء لديهم عجز مفتوح حالياً.", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                items(activeShortages) { s ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("عجز الطلب رقم: ${s.orderId} - العميل: ${s.customerName}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("الصنف: ${s.productName}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            Text("الكمية المستحقة للعميل: ${s.remainingQty} ${s.unit} (قيمة العجز المطلوبة: ${s.remainingValue} ر.ي)", fontSize = 12.sp, color = Color.Gray)

                            var resolveQtyInput by remember { mutableStateOf(s.remainingQty.toString()) }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TextField(
                                    value = resolveQtyInput,
                                    onValueChange = { resolveQtyInput = it },
                                    label = { Text("الكمية المتوفرة حالياً") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.width(130.dp)
                                )

                                Button(
                                    onClick = {
                                        val qty = resolveQtyInput.toIntOrNull() ?: s.remainingQty
                                        viewModel.resolveShortageDelivery(s, qty)
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("تأكيد التوفير وسد النواقص")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AccountantReportsScreen(viewModel: MainViewModel) {
    val shortages by viewModel.allShortages.collectAsState()
    val invoices by viewModel.allInvoices.collectAsState()

    val totalLoss = shortages.sumOf { it.remainingValue }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("تقارير التعثرات والتحليل المالي", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
        Text("التقارير والمطالبات المالية لمصنع دهانات المحيط ومراجعة التوريد المتأخر", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Spacer(modifier = Modifier.height(12.dp))

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("المطالبات والتحصيلات", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("إجمالي قيمة الفواتير المكتملة:", fontSize = 13.sp)
                    Text("33,260 ر.ي", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("إجمالي قيمة العجوزات المفتوحة:", fontSize = 13.sp)
                    Text("$totalLoss ر.ي", fontWeight = FontWeight.Bold, color = Color.Red)
                }

                Divider()

                Text("كشف العملاء المتعثرين عن السداد:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                DefaultDebtorRow("معرض الوفاق لمواد البناء", "سداد متأخر 5 أيام", "قيمة الشيك: 10,000 ر.ي")
                DefaultDebtorRow("شركة تعمير للمقاولات العامة", "حد ائتماني متجاوز", "قيمة الذمة: 4,500 ر.ي")
            }
        }
    }
}

@Composable
fun DefaultDebtorRow(cName: String, reason: String, amt: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(cName, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(reason, fontSize = 11.sp, color = Color.Red)
        }
        Text(amt, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

// -------------------------------------------------------------
// 4. WAREHOUSE WORKSPACE
// -------------------------------------------------------------
@Composable
fun WarehouseWorkspace(viewModel: MainViewModel) {
    val loadingOrders by viewModel.allLoadingOrders.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("أوامر وشحنات التحميل من المستودع", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
        Text("تسكين الشحنات بمركبات السائقين وتأكيد تحميل الكمبيالات المادية", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Spacer(modifier = Modifier.height(12.dp))

        if (loadingOrders.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("لا توجد أوامر تحميل جارية حالياً بانتظار التأكيد.", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                items(loadingOrders) { lo ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("أمر شحن للطلب رقم: ${lo.orderId}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                val statusColor = if (lo.status == "تم التحميل") Color(0xFF2E7D32) else Color(0xFFFFA000)
                                Text(lo.status, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = statusColor)
                            }
                            Text("العميل المستلم للشحنة: ${lo.customerName}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                            Text("السائق المسلم له: ${lo.driverName} (لوحة المركبة: ${lo.vehiclePlate})", fontSize = 12.sp)
                            if (lo.notes.isNotEmpty()) {
                                Text("ملاحظة التجميع: ${lo.notes}", fontSize = 11.sp, color = Color.Gray)
                            }

                            if (lo.status == "بانتظار التحميل") {
                                var orderItemsList by remember { mutableStateOf<List<OrderItem>>(emptyList()) }
                                LaunchedEffect(lo.orderId) {
                                    orderItemsList = viewModel.getOrderItems(lo.orderId)
                                }

                                val checkedItems = remember { mutableStateMapOf<String, Boolean>() }

                                if (orderItemsList.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("يرجى مطابقة وتعبئة كل صنف بالشاحنة وتحديده لتنشيط الترحيل:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        orderItemsList.forEach { item ->
                                            val isChecked = checkedItems[item.productCode] ?: false
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(if (isChecked) Color(0xFFE8F5E9) else Color(0xFFF5F5F5))
                                                    .clickable { checkedItems[item.productCode] = !isChecked }
                                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                            ) {
                                                Checkbox(
                                                    checked = isChecked,
                                                    onCheckedChange = { checkedItems[item.productCode] = it }
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "${item.productName} ── الكمية: ${item.requestedQty} ${item.unit}",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (isChecked) Color(0xFF2E7D32) else Color.Black
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                }

                                var loadingNotes by remember { mutableStateOf("") }
                                TextField(
                                    value = loadingNotes,
                                    onValueChange = { loadingNotes = it },
                                    placeholder = { Text("أكتب أي تحفظات على التحميل، أو نواقص كرتونية...") },
                                    modifier = Modifier.fillMaxWidth()
                                )

                                val allChecked = orderItemsList.isNotEmpty() && orderItemsList.all { checkedItems[it.productCode] == true }

                                if (!allChecked) {
                                    Text("⚠️ تنبيه: يرجى وضع علامة صح على جميع أصناف كشف التحميل أعلاه لتفعيل الزر المعتمد.", color = Color.Red, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { viewModel.confirmShipmentLoading(lo, loadingNotes) },
                                    enabled = allChecked,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("تأكيد جاهزية المركبة وتحميل الشحنة آلياً")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 5. DRIVER WORKSPACE
// -------------------------------------------------------------
@Composable
fun DriverWorkspace(viewModel: MainViewModel) {
    val deliveries by viewModel.allDeliveries.collectAsState()
    val myPendingDeliveries = deliveries.filter { it.status == "بانتظار التسليم" }

    var selectedDeliveryForSignature by remember { mutableStateOf<DeliveryOrder?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("شحناتي وخطوط النقل المسندة", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
        Text("خط سير النقل والتسليم المباشر للعميل مع أخذ التوقيع الإلكتروني لمطابقة الاستلام", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Spacer(modifier = Modifier.height(12.dp))

        if (selectedDeliveryForSignature != null) {
            val d = selectedDeliveryForSignature!!
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("إمضاء الاستلام للطلب: ${d.orderId}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                    Text("اسم العميل: ${d.customerName}", fontSize = 12.sp, fontWeight = FontWeight.Bold)

                    // DUAL DRAWING CANVAS SIGNATURE PADS WITH EXPLICIT CHECKING
                    val driverPathList = remember { mutableStateListOf<Path>() }
                    var driverCurrentPath by remember { mutableStateOf<Path?>(null) }

                    val customerPathList = remember { mutableStateListOf<Path>() }
                    var customerCurrentPath by remember { mutableStateOf<Path?>(null) }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // PAD 1: Driver Signature
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("✍️ توقيع السائق الرسمي:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                TextButton(
                                    onClick = { driverPathList.clear() },
                                    modifier = Modifier.height(28.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("مسح", fontSize = 11.sp, color = Color.Red)
                                }
                            }
                            
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                                    .background(Color.Gray.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                                    .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
                                    .pointerInput(Unit) {
                                        detectDragGestures(
                                            onDragStart = { offset ->
                                                val path = Path().apply { moveTo(offset.x, offset.y) }
                                                driverCurrentPath = path
                                                driverPathList.add(path)
                                            },
                                            onDrag = { change, _ ->
                                                driverCurrentPath?.lineTo(change.position.x, change.position.y)
                                                val temp = driverCurrentPath
                                                driverCurrentPath = null
                                                driverCurrentPath = temp
                                            },
                                            onDragEnd = {
                                                driverCurrentPath = null
                                            }
                                        )
                                    }
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    driverPathList.forEach { path ->
                                        drawPath(
                                            path = path,
                                            color = Color.Black,
                                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }
                                }
                            }
                        }

                        // PAD 2: Customer Signature
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("✍️ توقيع العميل المفوض:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                TextButton(
                                    onClick = { customerPathList.clear() },
                                    modifier = Modifier.height(28.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("مسح", fontSize = 11.sp, color = Color.Red)
                                }
                            }
                            
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                                    .background(Color.Gray.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                                    .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
                                    .pointerInput(Unit) {
                                        detectDragGestures(
                                            onDragStart = { offset ->
                                                val path = Path().apply { moveTo(offset.x, offset.y) }
                                                customerCurrentPath = path
                                                customerPathList.add(path)
                                            },
                                            onDrag = { change, _ ->
                                                customerCurrentPath?.lineTo(change.position.x, change.position.y)
                                                val temp = customerCurrentPath
                                                customerCurrentPath = null
                                                customerCurrentPath = temp
                                            },
                                            onDragEnd = {
                                                customerCurrentPath = null
                                            }
                                        )
                                    }
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    customerPathList.forEach { path ->
                                        drawPath(
                                            path = path,
                                            color = Color(0xFF039BE5), // receipt blue ink
                                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    var deliveryNotesInput by remember { mutableStateOf("") }
                    TextField(
                        value = deliveryNotesInput,
                        onValueChange = { deliveryNotesInput = it },
                        placeholder = { Text("ملاحظات تسليم خاصة بالسائق أو العميل (محمل بالكامل، كسر، إلخ)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    val bothSigned = driverPathList.isNotEmpty() && customerPathList.isNotEmpty()

                    if (!bothSigned) {
                        Text("⚠️ تنبيه: يتطلب توقيع السائق والعميل يدوياً معاً لتفعيل تسليم الفاتورة رسمياً.", color = Color.Red, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                viewModel.confirmDeliveryByDriver(d, "تم التوقيع الإلكتروني الثنائي للرحلة المعنية", deliveryNotesInput)
                                selectedDeliveryForSignature = null
                            },
                            enabled = bothSigned,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("تأكيد إنهاء الرحلة وتسليم الشحنة")
                        }
                        OutlinedButton(
                            onClick = { selectedDeliveryForSignature = null },
                            modifier = Modifier.width(90.dp)
                        ) {
                            Text("إلغاء", color = Color.Red)
                        }
                    }
                }
            }
        } else {
            if (myPendingDeliveries.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("ممتاز! لقد قمت بتسليم كل الشحنات لخط اليوم.", color = Color.Gray)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                    items(myPendingDeliveries) { lo ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text("شحنة توريد للطلب: ${lo.orderId}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(lo.status, fontWeight = FontWeight.Bold, color = Color(0xFFFFA000), fontSize = 11.sp)
                                }
                                Text("اسم العميل: ${lo.customerName}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                                if (lo.deliveryNotes != null) {
                                    Text("الحالة: ${lo.deliveryNotes}", fontSize = 11.sp, color = Color.Gray)
                                }

                                Button(
                                    onClick = { selectedDeliveryForSignature = lo },
                                    modifier = Modifier.fillMaxWidth().testTag("confirm_delivery_button")
                                ) {
                                    Text("انتقل لتسليم الشحنة وتوقيع العميل")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 6. CUSTOMER SERVICE WORKSPACE
// -------------------------------------------------------------
@Composable
fun CustomerServiceWorkspace(viewModel: MainViewModel) {
    when (viewModel.currentSubTab) {
        "complaints" -> CustomerServiceComplaintsScreen(viewModel)
        "chat" -> ChatPanel(viewModel)
        else -> CustomerServiceComplaintsScreen(viewModel)
    }
}

@Composable
fun CustomerServiceComplaintsScreen(viewModel: MainViewModel) {
    val complaints by viewModel.allComplaints.collectAsState()

    var complaintActionInput by remember { mutableStateOf("") }
    var selectedComplaintForResolve by remember { mutableStateOf<Complaint?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("سجل شكاوى ومقترحات العملاء المعتمدة", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
        Text("مراجعة والرد على شكاوى جودة المعجون وتأخر التسليم والفواتير لقطع دابر خلافات الجبهات", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Spacer(modifier = Modifier.height(12.dp))

        if (selectedComplaintForResolve != null) {
            val c = selectedComplaintForResolve!!
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("حل شكوى: ${c.complainantName}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                    Text("تفاصيل الشكوى العينية: ${c.notes}", fontSize = 12.sp, color = Color.DarkGray)

                    TextField(
                        value = complaintActionInput,
                        onValueChange = { complaintActionInput = it },
                        placeholder = { Text("أكتب الإجراء المتخذ لحل الشكوى إدارياً أو تسويرياً...") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                viewModel.resolveComplaint(c, complaintActionInput)
                                selectedComplaintForResolve = null
                                complaintActionInput = ""
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("تأكيد قفل الشكوى محلول")
                        }
                        OutlinedButton(
                            onClick = { selectedComplaintForResolve = null }
                        ) {
                            Text("إلغاء", color = Color.Red)
                        }
                    }
                }
            }
        } else {
            if (complaints.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("رائع! لا توجد شكاوى للعملاء بالسيستم حالياً.", color = Color.Gray)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                    items(complaints) { c ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text("مقدم الشكوى: ${c.complainantName} (${c.complainantRole})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    val statusColor = if (c.status == "تم الحل") Color(0xFF2E7D32) else Color(0xFFFFA000)
                                    Text(c.status, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = statusColor)
                                }
                                SuggestionChip(onClick = {}, label = { Text("تصنيف: ${c.type}") })
                                Text("تفاصيل المشكلة: ${c.notes}", fontSize = 12.sp, color = Color.DarkGray)

                                if (c.status != "تم الحل") {
                                    Button(
                                        onClick = { selectedComplaintForResolve = c },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("معالجة الشكوى واتخاذ قرار")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 7. PRODUCTION MANAGER WORKSPACE
// -------------------------------------------------------------
@Composable
fun ProductionManagerWorkspace(viewModel: MainViewModel) {
    when (viewModel.currentSubTab) {
        "home" -> ProductionDeficitScreen(viewModel)
        "batches" -> ProductionBatchesScreen(viewModel)
        "trace" -> ProductionBatchTraceScreen(viewModel)
        else -> ProductionDeficitScreen(viewModel)
    }
}

@Composable
fun ProductionDeficitScreen(viewModel: MainViewModel) {
    val shortages by viewModel.allShortages.collectAsState()
    val activeDeficits = shortages.filter { it.status == "مفتوح" }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("عجوزات عدم توفر الأصناف بالمخازن", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
        Text("هذه النواقص تم رصدها مالياً بالحسابات ويجب على مدير الإنتاج تضمينها بجدولة الدفعات فوراً", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Spacer(modifier = Modifier.height(12.dp))

        if (activeDeficits.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("المخزون متوفر بالكامل لجميع الطلبات لليوم.", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                items(activeDeficits) { d ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("الطلب رقم: ${d.orderId} - العميل: ${d.customerName}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("الصنف الناقص: ${d.productName}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            Text("الكمية العاجزة: ${d.remainingQty} ${d.unit} | السبب: ${d.reason}", fontSize = 12.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProductionBatchesScreen(viewModel: MainViewModel) {
    val batches by viewModel.allProductionBatches.collectAsState()
    val products by viewModel.allProducts.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("الدفعات الإنتاجية للمصنع", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
        Text("رصد وتحريز الدفعة المنتجة لتتبعها مستقبلاً عند شكاوى الجودة", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Spacer(modifier = Modifier.height(12.dp))

        // ADD NEW BATCH FORM
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("تسجيل سريان دفعة إنتاج جديدة", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                
                TextField(value = viewModel.batchNoInput, onValueChange = { viewModel.batchNoInput = it }, placeholder = { Text("رقم الدفعة الفريد (مثال: BATCH-PUTTY-12)...") }, modifier = Modifier.fillMaxWidth().testTag("batch_num_input"))
                TextField(value = viewModel.batchQtyInput, onValueChange = { viewModel.batchQtyInput = it }, placeholder = { Text("الكمية المغلفة حبة/لتر...") }, modifier = Modifier.fillMaxWidth())

                // Select Product
                Text("حدد صنف التغليف المرفق:", fontSize = 11.sp, color = Color.Gray)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    products.forEach { p ->
                        val isSelected = viewModel.batchProductCode == p.code
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.batchProductCode = p.code },
                            label = { Text(p.name, fontSize = 10.sp) }
                        )
                    }
                }

                Button(
                    onClick = { viewModel.saveProductionBatch() },
                    modifier = Modifier.fillMaxWidth().testTag("add_batch_submit_button")
                ) {
                    Text("رصد وحفظ الدفعة الإنتاجية")
                }

                viewModel.batchSuccessMsg?.let {
                    Text(it, color = Color(0xFF2E7D32), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text("خطوط الإنتاج التاريخية والتحريز:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.secondary)

        batches.forEach { b ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.padding(vertical = 4.dp)) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("رقم الدفعة: ${b.batchNumber}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("المادة المنتجة: ${b.productName} | الكمية: ${b.quantity} حبة", fontSize = 11.sp, color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun ProductionBatchTraceScreen(viewModel: MainViewModel) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("محرك تتبع وسحب الدفعات الإنتاجية (Recall)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
        Text("عند حدوث عيب جودة في صنف معين، أكتب رقم الدفعة الإنتاجية لتحديد جميع العملاء الذين استلموا منها فوراً لتواصل خدمة العملاء معهم وسحب المنتجات", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextField(
                value = viewModel.traceBatchNoQuery,
                onValueChange = { viewModel.traceBatchNoQuery = it },
                placeholder = { Text("أدخل رقم الدفعة للبحث (مثال: BATCH-PUTTY-442)") },
                modifier = Modifier.weight(1f).testTag("trace_batch_query_input")
            )
            Button(
                onClick = { viewModel.runProductionBatchTrace() },
                modifier = Modifier.testTag("run_trace_button")
            ) {
                Text("تتبع وسحب")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("كشف العملاء المتأثرين بالدفعة لاسترجاعها:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.error)

        if (viewModel.batchTraceReportResults.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("لم يباع أي منتجات للعملاء من هذه الدفعة المحددة حتى الآن.", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                items(viewModel.batchTraceReportResults) { r ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f))) {
                        Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("المستلم: ${r.customerName}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Red)
                                Text("طلب مبيعات رقم: ${r.orderId} | للتوصيل بتاريخ: ${r.deliveredDate}", fontSize = 11.sp)
                            }
                            Text("الكمية: ${r.qty} حبة", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Red)
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 8. SALES MANAGER WORKSPACE
// -------------------------------------------------------------
@Composable
fun SalesManagerWorkspace(viewModel: MainViewModel) {
    val orders by viewModel.allOrders.collectAsState()
    val shortages by viewModel.allShortages.collectAsState()

    when (viewModel.currentSubTab) {
        "home" -> {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Text("أداء مندوبي المبيعات وطلبات العينات", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
                Text("مراقبة نشاط المندوبين بالأسواق وتأكيد خطوط السير", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("لوحة تقييم مبيعات المندوبين", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Spacer(modifier = Modifier.height(10.dp))
                                SalesRepMetricRow("سليم مندوب المبيعات", "8 طلبات", "نشط - تعميد 100% للوفاق")
                                SalesRepMetricRow("أيمن مندوب المقاولات", "4 طلبات", "عجز طفيف في التغطية")
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("الطلبات المدرجة للتحقق منها:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    items(orders) { ord ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))) {
                            Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text(ord.customerName, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text("بواسطة: ${ord.repName}", fontSize = 11.sp, color = Color.Gray)
                                }
                                Text(ord.status, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
        "shortages" -> {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Text("نواقص العملاء والفرص المفقودة للإنتاج", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(shortages) { s ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(s.customerName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("الصنف المطلوب: ${s.productName} | الكمية: ${s.remainingQty}", fontSize = 11.sp)
                                Text("الرصيد المالي المتبقي للنواقص: ${s.remainingValue} ر.ي", fontSize = 11.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
        "reports" -> {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(imageVector = Icons.Default.Equalizer, contentDescription = "مبيعات", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(72.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text("تقرير مبيعات المندوبين الشهري جاهز للتحميل المباشر.")
                Button(onClick = {}, modifier = Modifier.padding(top = 10.dp)) {
                    Text("عرض وتصدير PDF")
                }
            }
        }
        else -> Box(modifier = Modifier.fillMaxSize())
    }
}

@Composable
fun SalesRepMetricRow(name: String, count: String, rating: String) {
    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(name, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Text(count, fontSize = 12.sp)
        Text(rating, fontSize = 11.sp, color = Color.Gray)
    }
}

// -------------------------------------------------------------
// 9. CUSTOMER WORKSPACE
// -------------------------------------------------------------
@Composable
fun CustomerWorkspace(viewModel: MainViewModel) {
    val orders by viewModel.allOrders.collectAsState()
    val user = viewModel.activeUser ?: return
    // Filter customer orders
    val myOrders = orders.filter { it.customerName == user.name || it.customerCode == "CST001" }

    when (viewModel.currentSubTab) {
        "my_orders" -> {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Text("قائمة طلبياتي ومستوى تسليمها", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
                Text("تتبع حالة الطلب، التجميع بالمستودع، والوصول عن طريق سائق المنظومة", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Spacer(modifier = Modifier.height(12.dp))

                if (myOrders.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("لم تقم برفع أي طلبات بالسيستم حتى الآن.", color = Color.Gray)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                        items(myOrders) { ord ->
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Text("طلب رقم: ${ord.id}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(ord.status, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp)
                                    }
                                    Text("تاريخ الطلب: ${SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()).format(Date(ord.date))}", fontSize = 11.sp, color = Color.Gray)
                                    if (ord.notes.isNotEmpty()) {
                                        Text("ملاحظاتي للتوصيل: ${ord.notes}", fontSize = 11.sp, color = Color.DarkGray)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        "shortages" -> {
            val shortages by viewModel.allShortages.collectAsState()
            val myShortages = shortages.filter { it.customerName == user.name || it.customerName.contains("النجاح") }

            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Text("نواقصي وعجوزات مستودع المصنع الخاصة بي", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
                Spacer(modifier = Modifier.height(12.dp))

                if (myShortages.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("لا يوجد لديك أي عجز مفتوح بالطلبيات حالياً، شحناتك متكاملة!", color = Color.Gray)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                        items(myShortages) { s ->
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("عن الطلب الأساسي: ${s.orderId}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("المنتج المتأخر: ${s.productName}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                    Text("الكمية المتبقية للتسليم: ${s.remainingQty} ${s.unit}", fontSize = 12.sp, color = Color.Gray)
                                    Text("سبب عذر المستودع: ${s.reason}", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.Red)
                                }
                            }
                        }
                    }
                }
            }
        }
        "complaints" -> {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("تقديم شكوى جودة أو توصيل", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
                Text("يمكنك رفع شكوى فنية على الجودة مباشرة للإنتاج وسيقوم الدعم الفني بالرد المباشر", style = MaterialTheme.typography.bodySmall, color = Color.Gray)

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("جودة", "نقص كمية", "تأخير تسليم", "تلف", "أخرى").forEach { type ->
                        FilterChip(
                            selected = viewModel.complaintType == type,
                            onClick = { viewModel.complaintType = type },
                            label = { Text(type, fontSize = 11.sp) }
                        )
                    }
                }

                TextField(
                    value = viewModel.complaintNotes,
                    onValueChange = { viewModel.complaintNotes = it },
                    placeholder = { Text("أكتب تفاصيل المشكلة الفنية، أرقام الدفعات المتأثرة، أو ملاحظات التسليم التالفة بالتفصيل...") },
                    modifier = Modifier.fillMaxWidth().height(120.dp).testTag("customer_complaint_notes"),
                    label = { Text("ملاحظات الشكوى الفنية") }
                )

                Button(
                    onClick = { viewModel.submitComplaint() },
                    modifier = Modifier.fillMaxWidth().testTag("add_complaint_button")
                ) {
                    Text("إرسال الشكوى لفرقة الدعم والجودة")
                }

                viewModel.complaintSuccessMsg?.let {
                    Text(it, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
        "chat" -> ChatPanel(viewModel)
        else -> Box(modifier = Modifier.fillMaxSize())
    }
}
