package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.MainViewModel

@Composable
fun AuthNavigation(viewModel: MainViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when (viewModel.currentScreen) {
            "login" -> LoginScreen(viewModel)
            "register" -> RegisterScreen(viewModel)
            "pending_approval" -> PendingApprovalScreen(viewModel)
            "workspace" -> WorkspaceScreen(viewModel)
        }
    }
}

@Composable
fun LoginScreen(viewModel: MainViewModel) {
    val scrollState = rememberScrollState()
    val brandBrush = Brush.linearGradient(
        listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        // Professional Painted Icon Header
        Surface(
            modifier = Modifier.size(90.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Brush,
                    contentDescription = "دهانات المحيط",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "مصنع دهانات المحيط",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "نظام إدارة الأعمال والبيع المتكامل لأقسام المصنع",
            fontSize = 12.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Username and Password Fields
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "تسجيل الدخول للنظام الموحد",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )

                TextField(
                    value = viewModel.loginEmail,
                    onValueChange = { viewModel.loginEmail = it },
                    placeholder = { Text("البريد الإلكتروني التجاري...") },
                    modifier = Modifier.fillMaxWidth().testTag("email_input"),
                    leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = "الإيميل") }
                )

                TextField(
                    value = viewModel.loginPassword,
                    onValueChange = { viewModel.loginPassword = it },
                    placeholder = { Text("كلمة المرور...") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth().testTag("password_input"),
                    leadingIcon = { Icon(imageVector = Icons.Outlined.Lock, contentDescription = "قفل") }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable {
                            if (viewModel.onTriggerBiometricPrompt != null) {
                                viewModel.onTriggerBiometricPrompt?.invoke()
                            } else {
                                viewModel.isBiometricDialogShown = true
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = "الحيوية",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("الدخول بالبصمة", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    }

                    Text(
                        "نسيت كلمة المرور؟",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.clickable {
                            viewModel.loginErrorMsg = "عذراً، يرجى مراجعة إدارة تقنية المعلومات بالمصنع لإعادة تعيين كلمة المرور."
                        }
                    )
                }

                viewModel.loginErrorMsg?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = { viewModel.login() },
                    modifier = Modifier.fillMaxWidth().testTag("login_button"),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("الدخول الآمن للنظام", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { viewModel.currentScreen = "register" },
                    modifier = Modifier.fillMaxWidth().testTag("go_register_button"),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("طلب تسجيل حساب جديد", fontWeight = FontWeight.Bold)
                }
            }
        }

        // BIOMETRIC AUTH DIALOG FALLBACK SIMULATOR
        if (viewModel.isBiometricDialogShown) {
            AlertDialog(
                onDismissRequest = { viewModel.isBiometricDialogShown = false },
                title = { Text("التحقق ببصمة الإصبع / الوجه", textAlign = TextAlign.Center) },
                text = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = "بصمة",
                            modifier = Modifier.size(72.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "ضع يدك على مستشعر البصمة للمصادقة عبر بيانات Biometric المعتمدة بالجهاز",
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.isBiometricDialogShown = false
                            // Log in via verified biometric action
                            viewModel.resolveAndLoginBiometric()
                        }
                    ) {
                        Text("موافق (البصمة)")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.isBiometricDialogShown = false }) {
                        Text("إلغاء")
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RegisterScreen(viewModel: MainViewModel) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            "تسجيل حساب موظف / عميل جديد",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            "سيتم تحويل حسابك لغرض بانتظار التفعيل ولا ينشط حتى موافقة المدير التنفيذي",
            fontSize = 11.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TextField(
                    value = viewModel.regName,
                    onValueChange = { viewModel.regName = it },
                    placeholder = { Text("الاسم الكامل المعتمد ثلاثي...") },
                    modifier = Modifier.fillMaxWidth().testTag("reg_name"),
                    leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = "الاسم") }
                )

                TextField(
                    value = viewModel.regEmail,
                    onValueChange = { viewModel.regEmail = it },
                    placeholder = { Text("البريد الإلكتروني للعمل...") },
                    modifier = Modifier.fillMaxWidth().testTag("reg_email"),
                    leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = "الإيميل") }
                )

                TextField(
                    value = viewModel.regMobile,
                    onValueChange = { viewModel.regMobile = it },
                    placeholder = { Text("رقم هاتف الجوال النشط...") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(imageVector = Icons.Default.Phone, contentDescription = "الهاتف") }
                )

                TextField(
                    value = viewModel.regPassword,
                    onValueChange = { viewModel.regPassword = it },
                    placeholder = { Text("كلمة المرور الآمنة...") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth().testTag("reg_password"),
                    leadingIcon = { Icon(imageVector = Icons.Outlined.Lock, contentDescription = "القفل") }
                )

                TextField(
                    value = viewModel.regConfirmPassword,
                    onValueChange = { viewModel.regConfirmPassword = it },
                    placeholder = { Text("تأكيد كلمة المرور...") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth().testTag("reg_confirm_password"),
                    leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = "قفل تأكيد") }
                )

                Divider()

                // Job / Role dropdown layout
                Text("المسمى الوظيفي والدور المراد طلبه (الوظيفة):", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                
                val rolesAvailable = listOf("عميل", "مندوب مبيعات", "محاسب", "أمين مخزن", "سائق", "خدمة عملاء", "مدير إنتاج", "مدير مبيعات", "مدير تنفيذي")
                
                FlowRow(maxItemsInEachRow = 3, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    rolesAvailable.forEach { job ->
                        val isSelected = viewModel.regRole == job
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.regRole = job },
                            label = { Text(job, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("role_select_$job")
                        )
                    }
                }

                viewModel.regErrorMsg?.let { error ->
                    Text(error, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                Button(
                    onClick = { viewModel.register() },
                    modifier = Modifier.fillMaxWidth().testTag("submit_register_button"),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("إرسال طلب الانضمام", fontWeight = FontWeight.Bold)
                }

                TextButton(
                    onClick = { viewModel.currentScreen = "login" },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("العودة لتسجيل الدخول")
                }
            }
        }
    }
}

@Composable
fun PendingApprovalScreen(viewModel: MainViewModel) {
    val user = viewModel.activeUser ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.AccessTime,
            contentDescription = "ساعة انتظار",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(80.dp)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "بانتظار التفعيل والموافقة",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "أهلاً بك يا ${user.name}.\nلقد تم تسجيل حسابك بصفتك (${user.role}) بنجاح وهو الآن بانتظار التفعيل.",
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            color = Color.DarkGray
        )

        Spacer(modifier = Modifier.height(16.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Text(
                "رقم الموظف/العميل للمراجعة: ${user.id}\nحالة الحساب حالياً: بانتظار التفعيل والمصادقة من قبل الإدارة الفنية.",
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(14.dp),
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = { viewModel.logout() },
            modifier = Modifier.width(180.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
            Text("العودة ومسح الجلسة")
        }
    }
}
