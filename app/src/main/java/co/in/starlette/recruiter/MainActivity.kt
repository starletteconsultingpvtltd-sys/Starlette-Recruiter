package co.starlette.recruiter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private const val SUPABASE_URL = "https://dbcmpdkureaohbcnctvb.supabase.co"
private const val SUPABASE_PUBLISHABLE_KEY = "sb_publishable_K5L8NEdTwuTC05t407dBvA_VVIuQAV8"

private val Purple = Color(0xFF7946D7)
private val DeepPurple = Color(0xFF5125A8)
private val Ink = Color(0xFF201A2B)
private val Muted = Color(0xFF777181)
private val Canvas = Color(0xFFF8F6FC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { StarletteRecruiterApp() }
    }
}

private enum class AuthPage { WELCOME, EMAIL, DASHBOARD }

@Composable
fun StarletteRecruiterApp() {
    var role by remember { mutableStateOf("Job Seeker") }
    var page by remember { mutableStateOf(AuthPage.WELCOME) }
    var email by remember { mutableStateOf("") }
    var accessToken by remember { mutableStateOf<String?>(null) }
    var userId by remember { mutableStateOf<String?>(null) }

    MaterialTheme(colorScheme = lightColorScheme(primary = Purple, secondary = DeepPurple, background = Canvas, surface = Color.White)) {
        Surface(Modifier.fillMaxSize(), color = Canvas) {
            when (page) {
                AuthPage.WELCOME -> WelcomeScreen(
                    onRole = { role = it; page = AuthPage.EMAIL }
                )
                AuthPage.EMAIL -> EmailLoginScreen(role = role, onBack = { page = AuthPage.WELCOME }, onAuthenticated = { userEmail, token, id -> email = userEmail; accessToken = token; userId = id; page = AuthPage.DASHBOARD })
                AuthPage.DASHBOARD -> StarterDashboard(
                    role = role,
                    hasSession = accessToken != null,
                    accessToken = accessToken.orEmpty(),
                    userId = userId.orEmpty(),
                    onLogout = { accessToken = null; userId = null; email = ""; page = AuthPage.WELCOME }
                )
            }
        }
    }
}

@Composable
private fun BrandLockup() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("S", fontSize = 48.sp, fontWeight = FontWeight.Black,
                style = androidx.compose.ui.text.TextStyle(brush = Brush.linearGradient(listOf(Color(0xFFB18AFF), Purple, DeepPurple))))
            Text("tarlette", fontSize = 31.sp, color = Ink, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp)
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Purple, modifier = Modifier.size(19.dp))
        }
        Text("RECRUITER", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
        Text("Find Talent. Build Careers. Shine Together.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun WelcomeScreen(onRole: (String) -> Unit) {
    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF0E7FF), Color(0xFFFCFBFF), Color(0xFFF8F6FC))))
            .verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(16.dp))
        BrandLockup()
        Spacer(Modifier.height(28.dp))
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = DeepPurple),
            elevation = CardDefaults.cardElevation(defaultElevation = 7.dp)) {
            Box(Modifier.fillMaxWidth().background(
                Brush.linearGradient(listOf(Color(0xFF7544D2), Color(0xFF35146F)))
            ).padding(24.dp)) {
                Column {
                    Surface(color = Color.White.copy(alpha = 0.16f), shape = RoundedCornerShape(30.dp)) {
                        Text("CAREERS  •  TALENT  •  OPPORTUNITY", color = Color.White,
                            fontSize = 9.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp))
                    }
                    Spacer(Modifier.height(19.dp))
                    Text("Find your next\nbig opportunity.", color = Color.White,
                        fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(9.dp))
                    Text("Discover talent, grow teams and move careers forward.",
                        color = Color(0xFFE9DFFF), fontSize = 13.sp, lineHeight = 19.sp)
                    Spacer(Modifier.height(20.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null,
                            tint = Color(0xFFFFD98A), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("Shine like a star", color = Color.White,
                            fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(27.dp))
        Column(Modifier.fillMaxWidth()) {
            Text("Get started", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            Text("Choose how you want to use Starlette Recruiter", color = Muted, fontSize = 13.sp)
        }
        Spacer(Modifier.height(14.dp))
        RoleCard("Job Seeker", "Explore jobs and build your career profile", Icons.Rounded.PersonSearch) { onRole("Job Seeker") }
        RoleCard("HR / Employer", "Publish vacancies and discover great talent", Icons.Rounded.BusinessCenter) { onRole("HR / Employer") }
        Spacer(Modifier.height(12.dp))
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null,
                    tint = Purple, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Platform administrator", color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Secure access for Starlette team", color = Muted, fontSize = 11.sp)
                }
                TextButton(onClick = { onRole("Super Admin") }) {
                    Text("Login", color = Purple, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Secure email login  •  Simple hiring  •  Better careers", color = Muted, fontSize = 10.sp)
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun RoleCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).background(Color(0xFFF0E9FF), RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = Purple, modifier = Modifier.size(25.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(subtitle, color = Muted, fontSize = 12.sp)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Purple)
        }
    }
}

@Composable
private fun EmailLoginScreen(role: String, onBack: () -> Unit, onAuthenticated: (String, String, String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isSignUp by remember { mutableStateOf(false) }
    val adminLogin = role == "Super Admin"
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    LaunchedEffect(adminLogin) { if (adminLogin) isSignUp = false }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.Center) {
        TextButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, null); Text(" Back") }
        Spacer(Modifier.height(20.dp)); BrandLockup(); Spacer(Modifier.height(35.dp))
        Text(if (isSignUp) "Create your account" else "Login with email", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("Continue as $role", color = Muted); Spacer(Modifier.height(24.dp))
        OutlinedTextField(value = email, onValueChange = { email = it.trim(); message = "" }, modifier = Modifier.fillMaxWidth(),
            label = { Text("Email address") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), shape = RoundedCornerShape(14.dp))
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(value = password, onValueChange = { password = it; message = "" }, modifier = Modifier.fillMaxWidth(),
            label = { Text("Password") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(), shape = RoundedCornerShape(14.dp))
        Spacer(Modifier.height(18.dp))
        Button(onClick = {
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) message = "Please enter a valid email address."
            else if (password.length < 6) message = "Password must be at least 6 characters."
            else {
                busy = true; message = ""
                scope.launch {
                    try {
                        val result = withContext(Dispatchers.IO) { if (isSignUp) createEmailAccount(email, password, role) else loginWithEmail(email, password) }
                        if (result.first.isBlank()) { message = "Account created. Verify your email, then log in."; isSignUp = false }
                        else onAuthenticated(email, result.first, result.second)
                    } catch (e: Exception) { message = e.message ?: "Authentication failed. Please try again." }
                    finally { busy = false }
                }
            }
        }, enabled = !busy, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(15.dp)) {
            if (busy) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp) else Text(if (isSignUp) "Create Account" else "Login")
        }
        if (!isSignUp) TextButton(onClick = {
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) message = "Enter your registered email first."
            else { busy = true; message = ""; scope.launch { try { withContext(Dispatchers.IO) { supabaseAuthRequest("/auth/v1/recover", JSONObject().put("email", email)) }; message = "Password reset email sent. Check your inbox and spam folder." } catch (e: Exception) { message = e.message ?: "Could not send password reset email." } finally { busy = false } } }
        }, modifier = Modifier.fillMaxWidth(), enabled = !busy) { Text("Forgot password?") }
        if (!adminLogin) TextButton(onClick = { isSignUp = !isSignUp; message = "" }, modifier = Modifier.fillMaxWidth()) {
            Text(if (isSignUp) "Already have an account? Login" else "New here? Create an account")
        } else Text("Super Admin sign-up is disabled. Use the owner-created admin account.", color = Muted, fontSize = 12.sp)
        if (message.isNotBlank()) Text(message, color = if (message.startsWith("Account created") || message.startsWith("Password reset email sent")) Purple else MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(12.dp))
        Text("Use your email address and password. New accounts may need email verification before login.", color = Muted, fontSize = 12.sp)
    }
}
private fun createEmailAccount(email: String, password: String, selectedRole: String): Pair<String, String> {
    val databaseRole = if (selectedRole == "HR / Employer") "employer" else "job_seeker"
    val metadata = JSONObject().put("role", databaseRole)
    val body = JSONObject().put("email", email).put("password", password).put("data", metadata)
    val response = supabaseAuthRequest("/auth/v1/signup", body)
    return Pair(response.optString("access_token"), response.optJSONObject("user")?.optString("id").orEmpty())
}
private fun loginWithEmail(email: String, password: String): Pair<String, String> {
    val response = supabaseAuthRequest("/auth/v1/token?grant_type=password", JSONObject().put("email", email).put("password", password))
    val token = response.optString("access_token")
    if (token.isBlank()) throw IllegalStateException("Login did not return a session. Verify your email and try again.")
    return Pair(token, response.optJSONObject("user")?.optString("id").orEmpty())
}
private fun supabaseAuthRequest(path: String, body: JSONObject): JSONObject {
    val connection = (URL("$SUPABASE_URL$path").openConnection() as HttpURLConnection).apply {
        requestMethod = "POST"; connectTimeout = 15000; readTimeout = 15000; doOutput = true
        setRequestProperty("apikey", SUPABASE_PUBLISHABLE_KEY); setRequestProperty("Authorization", "Bearer $SUPABASE_PUBLISHABLE_KEY")
        setRequestProperty("Content-Type", "application/json"); setRequestProperty("Accept", "application/json")
    }
    try {
        connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        val status = connection.responseCode
        val stream = if (status in 200..299) connection.inputStream else connection.errorStream
        val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
        val json = if (text.isBlank()) JSONObject() else JSONObject(text)
        if (status !in 200..299) {
            val detail = json.optString("msg").ifBlank { json.optString("message").ifBlank { json.optString("error_description").ifBlank { "Request failed ($status)." } } }
            throw IllegalStateException(detail)
        }
        return json
    } finally { connection.disconnect() }
}

private data class RecruiterAccountState(
    val role: String,
    val accountStatus: String,
    val employerStatus: String = "",
    val rejectionReason: String = ""
)

private fun loadRecruiterAccountState(userId: String, token: String): RecruiterAccountState {
    val profile = supabaseRestGet("/rest/v1/profiles?select=role,account_status&id=eq.$userId", token)
    if (profile.length() == 0) throw IllegalStateException("Account profile not found. Please contact support.")
    val row = profile.getJSONObject(0)
    val accountRole = row.optString("role")
    val accountStatus = row.optString("account_status")
    if (accountRole == "employer") {
        val employer = supabaseRestGet("/rest/v1/employer_profiles?select=approval_status,rejection_reason&user_id=eq.$userId", token)
        val employerRow = if (employer.length() > 0) employer.getJSONObject(0) else JSONObject()
        return RecruiterAccountState(accountRole, accountStatus, employerRow.optString("approval_status"), employerRow.optString("rejection_reason"))
    }
    return RecruiterAccountState(accountRole, accountStatus)
}

private fun supabaseRestGet(path: String, token: String): org.json.JSONArray {
    val connection = (URL("$SUPABASE_URL$path").openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"; connectTimeout = 15000; readTimeout = 15000
        setRequestProperty("apikey", SUPABASE_PUBLISHABLE_KEY)
        setRequestProperty("Authorization", "Bearer $token")
        setRequestProperty("Accept", "application/json")
    }
    try {
        val status = connection.responseCode
        val stream = if (status in 200..299) connection.inputStream else connection.errorStream
        val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
        if (status !in 200..299) {
            val detail = try {
                val error = JSONObject(text)
                error.optString("message").ifBlank { error.optString("details").ifBlank { error.optString("hint").ifBlank { text } } }
            } catch (_: Exception) { text }
            throw IllegalStateException("Could not load account profile ($status): " + detail.take(260))
        }
        return org.json.JSONArray(text)
    } finally { connection.disconnect() }
}

@Composable
private fun StarterDashboard(role: String, hasSession: Boolean, accessToken: String, userId: String, onLogout: () -> Unit) {
    var accountState by remember { mutableStateOf<RecruiterAccountState?>(null) }
    var loadError by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(userId, accessToken) {
        loading = true
        try { accountState = withContext(Dispatchers.IO) { loadRecruiterAccountState(userId, accessToken) }; loadError = "" }
        catch (e: Exception) { loadError = e.message ?: "Unable to verify account."; accountState = null }
        finally { loading = false }
    }
    val selectedRole = when (role) { "HR / Employer" -> "employer"; "Super Admin" -> "super_admin"; else -> "job_seeker" }
    val roleMismatch = accountState != null && accountState!!.role != selectedRole
    val employerApproved = accountState?.role == "employer" && accountState?.employerStatus == "approved" && accountState?.accountStatus == "active"
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Starlette", fontWeight = FontWeight.Bold, color = Purple, fontSize = 22.sp)
                Text("Recruiter", color = Muted, fontSize = 11.sp)
            }
            IconButton(onClick = onLogout) { Icon(Icons.Rounded.Logout, contentDescription = "Logout", tint = Purple) }
        }
        Spacer(Modifier.height(22.dp))
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFEDE4FF))) {
            Column(Modifier.padding(20.dp)) {
                Text("YOUR CAREER SPACE", color = Purple, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp)
                Spacer(Modifier.height(7.dp))
                Text("Welcome to Starlette", fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                Text("Your account and access are securely verified.", color = Muted, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(22.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(20.dp)) {
                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = Purple, modifier = Modifier.size(32.dp))
                Spacer(Modifier.height(12.dp))
                when {
                    loading -> { CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp); Text("Verifying your account...", color = Muted) }
                    loadError.isNotBlank() -> { Text("Account verification failed", fontWeight = FontWeight.Bold, color = Ink); Text(loadError, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
                    roleMismatch -> { Text("Account type mismatch", fontWeight = FontWeight.Bold, color = Ink); Text("Please log in using the account type selected when you registered.", color = Muted, fontSize = 13.sp) }
                    accountState?.accountStatus == "suspended" || accountState?.employerStatus == "suspended" -> { Text("Account suspended", fontWeight = FontWeight.Bold, color = Ink); Text("Your account is currently suspended. Please contact Starlette support.", color = Muted, fontSize = 13.sp) }
                    accountState?.role == "employer" && accountState?.employerStatus == "pending" -> { Text("Employer approval pending", fontWeight = FontWeight.Bold, color = Ink, fontSize = 18.sp); Text("Your company account is waiting for Super Admin verification. Job posting remains locked until approval.", color = Muted, fontSize = 13.sp) }
                    accountState?.role == "employer" && accountState?.employerStatus == "rejected" -> { Text("Employer application rejected", fontWeight = FontWeight.Bold, color = Ink); Text(accountState?.rejectionReason?.ifBlank { "Please contact Starlette support for details." } ?: "Please contact Starlette support.", color = Muted, fontSize = 13.sp) }
                    accountState?.role == "employer" && employerApproved -> { Text("Employer account approved", fontWeight = FontWeight.Bold, color = Ink, fontSize = 18.sp); Text("Your company is verified. You can now publish vacancies, manage jobs and review applicants.", color = Muted, fontSize = 13.sp) }
                    accountState?.role == "super_admin" && accountState?.accountStatus == "active" -> { Text("Super Admin access verified", fontWeight = FontWeight.Bold, color = Ink, fontSize = 18.sp); Text("Platform owner dashboard access.", color = Muted, fontSize = 13.sp) }
                    accountState?.role == "job_seeker" && accountState?.accountStatus == "active" -> { Text("Job Seeker account active", fontWeight = FontWeight.Bold, color = Ink, fontSize = 18.sp); Text("Your account is active. Profile setup and job discovery are the next features.", color = Muted, fontSize = 13.sp) }
                    else -> { Text("Account access restricted", fontWeight = FontWeight.Bold, color = Ink); Text("Your account is not active. Please contact Starlette support.", color = Muted, fontSize = 13.sp) }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        if (accountState?.role == "super_admin" && accountState?.accountStatus == "active" && loadError.isBlank() && !loading) {
            Spacer(Modifier.height(22.dp))
            AdminApprovalDashboard(adminUserId = userId, token = accessToken)
        }
        if (accountState?.role == "job_seeker" && accountState?.accountStatus == "active" && loadError.isBlank() && !loading) {
            Spacer(Modifier.height(22.dp))
            JobSeekerWorkspace(userId = userId, token = accessToken)
        }
        if (accountState?.role == "employer" && accountState?.employerStatus == "pending" && loadError.isBlank() && !loading) {
            Spacer(Modifier.height(22.dp))
            EmployerProfileEditor(userId = userId, token = accessToken)
        }
        if (accountState?.role == "employer" && employerApproved && loadError.isBlank() && !loading) {
            Spacer(Modifier.height(22.dp))
            EmployerJobsDashboard(userId = userId, token = accessToken)
        }
        Spacer(Modifier.height(20.dp))
        Text("Secure account verification", color = Purple, fontWeight = FontWeight.SemiBold)
        Text("Access is controlled by your verified account role, account status and employer approval. Contact Starlette support if you need help.", color = Muted, fontSize = 12.sp)
    }
}

private fun saveJobSeekerProfile(userId: String, token: String, fullName: String, phone: String, city: String, state: String, education: String, skills: String, experience: String, resumeUrl: String) {
    val body = JSONObject()
        .put("full_name", fullName)
        .put("phone", phone)
        .put("city", city)
        .put("state", state)
        .put("education", education)
        .put("skills", org.json.JSONArray(skills.split(",").map { it.trim() }.filter { it.isNotBlank() }))
        .put("experience_years", experience.toDoubleOrNull() ?: 0.0)
        .put("resume_url", resumeUrl.ifBlank { JSONObject.NULL })
    val connection = (URL("$SUPABASE_URL/rest/v1/job_seeker_profiles?user_id=eq.$userId").openConnection() as HttpURLConnection).apply {
        requestMethod = "PATCH"; connectTimeout = 15000; readTimeout = 15000; doOutput = true
        setRequestProperty("apikey", SUPABASE_PUBLISHABLE_KEY)
        setRequestProperty("Authorization", "Bearer $token")
        setRequestProperty("Content-Type", "application/json")
        setRequestProperty("Prefer", "return=minimal")
    }
    try {
        connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        val status = connection.responseCode
        if (status !in 200..299) {
            val detail = (connection.errorStream?.bufferedReader()?.use { it.readText() }).orEmpty()
            throw IllegalStateException("Profile save failed ($status): " + detail.take(220))
        }
    } finally { connection.disconnect() }
}

@Composable
private fun JobSeekerProfileEditor(userId: String, token: String, onSaved: () -> Unit) {
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("") }
    var education by remember { mutableStateOf("") }
    var skills by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("0") }
    var resumeUrl by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    LaunchedEffect(userId, token) {
        try {
            val rows = withContext(Dispatchers.IO) { supabaseRestGet("/rest/v1/job_seeker_profiles?select=full_name,phone,city,state,education,skills,experience_years,resume_url&user_id=eq.$userId", token) }
            if (rows.length() > 0) {
                val r = rows.getJSONObject(0)
                fullName = r.optString("full_name"); phone = r.optString("phone"); city = r.optString("city"); state = r.optString("state")
                education = r.optString("education"); skills = r.optJSONArray("skills")?.let { a -> (0 until a.length()).joinToString(", ") { a.optString(it) } }.orEmpty()
                experience = r.opt("experience_years")?.toString() ?: "0"; resumeUrl = r.optString("resume_url")
            }
        } catch (_: Exception) { }
    }
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Text("Complete your profile", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Add details so employers can understand your profile. Resume is optional.", color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(14.dp))
            @Composable fun field(value: String, update: (String) -> Unit, label: String, keyboard: KeyboardType = KeyboardType.Text) {
                OutlinedTextField(value = value, onValueChange = { update(it); message = "" }, label = { Text(label) }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = keyboard), shape = RoundedCornerShape(13.dp))
                Spacer(Modifier.height(9.dp))
            }
            field(fullName, { fullName = it }, "Full name")
            field(phone, { phone = it }, "Phone number", KeyboardType.Phone)
            field(city, { city = it }, "City")
            field(state, { state = it }, "State")
            field(education, { education = it }, "Education / Qualification")
            field(skills, { skills = it }, "Skills (comma separated)")
            field(experience, { experience = it }, "Experience in years (e.g. 0)", KeyboardType.Decimal)
            field(resumeUrl, { resumeUrl = it }, "Resume link (optional)")
            Button(onClick = {
                if (fullName.isBlank()) { message = "Please enter your full name." }
                else if (phone.isNotBlank() && phone.filter { it.isDigit() }.length < 10) { message = "Please enter a valid phone number." }
                else {
                    saving = true; message = ""
                    scope.launch {
                        try {
                            withContext(Dispatchers.IO) { saveJobSeekerProfile(userId, token, fullName, phone, city, state, education, skills, experience, resumeUrl) }
                            message = "Profile saved successfully."
                            onSaved()
                        } catch (e: Exception) { message = e.message ?: "Unable to save profile." }
                        finally { saving = false }
                    }
                }
            }, enabled = !saving, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) {
                if (saving) CircularProgressIndicator(Modifier.size(19.dp), color = Color.White, strokeWidth = 2.dp) else Text("Save Profile")
            }
            if (message.isNotBlank()) Text(message, color = if (message.startsWith("Profile saved")) Purple else MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp))
        }
    }
}


private fun saveEmployerProfile(userId: String, token: String, companyName: String, contactName: String, phone: String, address: String, gst: String, website: String, documentLinks: String) {
    val docs = org.json.JSONArray(documentLinks.split("\\n", ",").map { it.trim() }.filter { it.isNotBlank() })
    val body = JSONObject()
        .put("company_name", companyName)
        .put("contact_name", contactName)
        .put("phone", phone)
        .put("address", address)
        .put("gst_number", gst)
        .put("website", website)
        .put("document_urls", docs)
        .put("approval_status", "pending")
    val connection = (URL("$SUPABASE_URL/rest/v1/employer_profiles?user_id=eq.$userId").openConnection() as HttpURLConnection).apply {
        requestMethod = "PATCH"; connectTimeout = 15000; readTimeout = 15000; doOutput = true
        setRequestProperty("apikey", SUPABASE_PUBLISHABLE_KEY)
        setRequestProperty("Authorization", "Bearer $token")
        setRequestProperty("Content-Type", "application/json")
        setRequestProperty("Prefer", "return=minimal")
    }
    try {
        connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        val status = connection.responseCode
        if (status !in 200..299) {
            val detail = (connection.errorStream?.bufferedReader()?.use { it.readText() }).orEmpty()
            throw IllegalStateException("Company profile save failed ($status): " + detail.take(220))
        }
    } finally { connection.disconnect() }
}

@Composable
private fun EmployerProfileEditor(userId: String, token: String, readOnly: Boolean = false) {
    var company by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var gst by remember { mutableStateOf("") }
    var website by remember { mutableStateOf("") }
    var documents by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    LaunchedEffect(userId, token) {
        try {
            val rows = withContext(Dispatchers.IO) { supabaseRestGet("/rest/v1/employer_profiles?select=company_name,contact_name,phone,address,gst_number,website,document_urls&user_id=eq.$userId", token) }
            if (rows.length() > 0) {
                val r = rows.getJSONObject(0)
                company = r.optString("company_name"); contact = r.optString("contact_name"); phone = r.optString("phone"); address = r.optString("address")
                gst = r.optString("gst_number"); website = r.optString("website")
                documents = r.optJSONArray("document_urls")?.let { a -> (0 until a.length()).joinToString("\\n") { a.optString(it) } }.orEmpty()
            }
        } catch (_: Exception) { }
    }
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Text("Company verification", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Submit company details for Starlette Super Admin review. Your account stays pending until approved.", color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(14.dp))
            @Composable fun field(value: String, update: (String) -> Unit, label: String, keyboard: KeyboardType = KeyboardType.Text) {
                OutlinedTextField(value = value, onValueChange = { update(it); message = "" }, label = { Text(label) }, modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = !readOnly, keyboardOptions = KeyboardOptions(keyboardType = keyboard), shape = RoundedCornerShape(13.dp))
                Spacer(Modifier.height(9.dp))
            }
            field(company, { company = it }, "Company / Business name")
            field(contact, { contact = it }, "Contact person name")
            field(phone, { phone = it }, "Phone number", KeyboardType.Phone)
            field(address, { address = it }, "Business address")
            field(gst, { gst = it }, "GST number (if available)")
            field(website, { website = it }, "Website (optional)")
            OutlinedTextField(value = documents, onValueChange = { documents = it; message = "" }, label = { Text("Document links (one URL per line)") }, modifier = Modifier.fillMaxWidth(), minLines = 3, enabled = !readOnly, shape = RoundedCornerShape(13.dp))
            Spacer(Modifier.height(12.dp))
            Button(onClick = {
                if (company.isBlank() || contact.isBlank() || phone.filter { it.isDigit() }.length < 10 || address.isBlank()) {
                    message = "Company, contact name, valid phone and address are required."
                } else {
                    saving = true; message = ""
                    scope.launch {
                        try {
                            withContext(Dispatchers.IO) { saveEmployerProfile(userId, token, company, contact, phone, address, gst, website, documents) }
                            message = "Company details submitted. Your account remains pending Super Admin approval."
                        } catch (e: Exception) { message = e.message ?: "Unable to submit company details." }
                        finally { saving = false }
                    }
                }
            }, enabled = !saving && !readOnly, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) {
                if (saving) CircularProgressIndicator(Modifier.size(19.dp), color = Color.White, strokeWidth = 2.dp) else Text("Submit for Verification")
            }
            if (message.isNotBlank()) Text(message, color = if (message.startsWith("Company details submitted")) Purple else MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp))
        }
    }
}


private data class PendingEmployer(
    val userId: String,
    val company: String,
    val contact: String,
    val phone: String,
    val address: String,
    val gst: String,
    val website: String,
    val documents: String
)

private fun loadPendingEmployers(token: String): List<PendingEmployer> {
    val rows = supabaseRestGet("/rest/v1/employer_profiles?select=user_id,company_name,contact_name,phone,address,gst_number,website,document_urls&approval_status=eq.pending&order=created_at.asc", token)
    return (0 until rows.length()).map { i ->
        val r = rows.getJSONObject(i)
        val docs = r.optJSONArray("document_urls")?.let { a -> (0 until a.length()).joinToString("\\n") { a.optString(it) } }.orEmpty()
        PendingEmployer(r.optString("user_id"), r.optString("company_name"), r.optString("contact_name"), r.optString("phone"), r.optString("address"), r.optString("gst_number"), r.optString("website"), docs)
    }
}

private fun adminReviewEmployer(adminId: String, targetId: String, token: String, decision: String, reason: String = "") {
    val employerBody = JSONObject()
        .put("approval_status", decision)
        .put("rejection_reason", if (decision == "rejected") reason else JSONObject.NULL)
        .put("reviewed_by", adminId)
    supabaseRestPatch("/rest/v1/employer_profiles?user_id=eq.$targetId", token, employerBody)
    val accountBody = JSONObject().put("account_status", if (decision == "approved") "active" else "rejected")
    supabaseRestPatch("/rest/v1/profiles?id=eq.$targetId", token, accountBody)
}

private fun supabaseRestPatch(path: String, token: String, body: JSONObject) {
    val c = (URL("$SUPABASE_URL$path").openConnection() as HttpURLConnection).apply {
        requestMethod = "PATCH"; connectTimeout = 15000; readTimeout = 15000; doOutput = true
        setRequestProperty("apikey", SUPABASE_PUBLISHABLE_KEY)
        setRequestProperty("Authorization", "Bearer $token")
        setRequestProperty("Content-Type", "application/json")
        setRequestProperty("Prefer", "return=minimal")
    }
    try {
        c.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        val status = c.responseCode
        if (status !in 200..299) {
            val detail = (c.errorStream?.bufferedReader()?.use { it.readText() }).orEmpty()
            throw IllegalStateException("Admin action failed ($status): " + detail.take(220))
        }
    } finally { c.disconnect() }
}

private data class AdminAccount(val id: String, val email: String, val role: String, val status: String)

private fun loadAdminAccounts(token: String): List<AdminAccount> {
    val rows = supabaseRestGet("/rest/v1/profiles?select=id,email,role,account_status&role=in.(job_seeker,employer)&order=created_at.desc", token)
    return (0 until rows.length()).map { i -> rows.getJSONObject(i).let { AdminAccount(it.optString("id"), it.optString("email"), it.optString("role"), it.optString("account_status")) } }
}

private fun updateAdminAccountStatus(userId: String, token: String, status: String) {
    supabaseRestWrite("/rest/v1/profiles?id=eq.$userId", token, JSONObject().put("account_status", status), "PATCH")
}

@Composable
private fun AdminApprovalDashboard(adminUserId: String, token: String) {
    var employers by remember { mutableStateOf<List<PendingEmployer>>(emptyList()) }
    var accounts by remember { mutableStateOf<List<AdminAccount>>(emptyList()) }
    var accountSearch by remember { mutableStateOf("") }
    var accountBusyId by remember { mutableStateOf("") }
    val filteredAccounts = accounts.filter { (it.email + " " + it.role + " " + it.status).contains(accountSearch, ignoreCase = true) }
    var loading by remember { mutableStateOf(true) }
    var busyId by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var rejectionReason by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    suspend fun refresh() {
        loading = true
        try {
            val data = withContext(Dispatchers.IO) { Pair(loadPendingEmployers(token), loadAdminAccounts(token)) }
            employers = data.first; accounts = data.second; message = ""
        }
        catch (e: Exception) { message = e.message ?: "Could not load pending employers." }
        finally { loading = false }
    }
    LaunchedEffect(token) { refresh() }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Employer Approvals", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("${employers.size} pending requests", fontSize = 12.sp, color = Muted)
            }
            OutlinedButton(onClick = { scope.launch { refresh() } }, enabled = !loading) { Text("Refresh") }
        }
        if (loading) CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
        if (!loading && employers.isEmpty()) Text("No pending employer requests.", color = Muted)
        employers.forEach { employer ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(employer.company.ifBlank { "Company name not provided" }, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Text("Contact: ${employer.contact}  •  ${employer.phone}", color = Muted, fontSize = 12.sp)
                    Text("Address: ${employer.address}", color = Ink, fontSize = 13.sp)
                    Text("GST: ${employer.gst.ifBlank { "Not provided" }}", color = Muted, fontSize = 12.sp)
                    if (employer.website.isNotBlank()) Text("Website: ${employer.website}", color = Muted, fontSize = 12.sp)
                    if (employer.documents.isNotBlank()) Text("Document links:\\n${employer.documents}", color = Purple, fontSize = 12.sp)
                    OutlinedTextField(value = rejectionReason, onValueChange = { rejectionReason = it }, label = { Text("Rejection reason (if rejecting)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            busyId = employer.userId
                            scope.launch {
                                try { withContext(Dispatchers.IO) { adminReviewEmployer(adminUserId, employer.userId, token, "approved") }; message = "Employer approved."; refresh() }
                                catch (e: Exception) { message = e.message ?: "Approval failed." }
                                finally { busyId = "" }
                            }
                        }, enabled = busyId.isBlank(), modifier = Modifier.weight(1f)) { Text(if (busyId == employer.userId) "Please wait" else "Approve") }
                        OutlinedButton(onClick = {
                            if (rejectionReason.isBlank()) message = "Enter a rejection reason first."
                            else {
                                busyId = employer.userId
                                scope.launch {
                                    try { withContext(Dispatchers.IO) { adminReviewEmployer(adminUserId, employer.userId, token, "rejected", rejectionReason) }; rejectionReason = ""; message = "Employer rejected."; refresh() }
                                    catch (e: Exception) { message = e.message ?: "Rejection failed." }
                                    finally { busyId = "" }
                                }
                            }
                        }, enabled = busyId.isBlank(), modifier = Modifier.weight(1f)) { Text("Reject") }
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Divider(color = Color(0xFFEAE5F2))
        Text("Account Management", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Manage candidate and employer access. Super Admin accounts are protected.", color = Muted, fontSize = 12.sp)
        OutlinedTextField(value = accountSearch, onValueChange = { accountSearch = it }, label = { Text("Search email or role") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Text("${accounts.size} user accounts", color = Muted, fontSize = 12.sp)
        filteredAccounts.forEach { account ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(15.dp)) {
                Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(account.email.ifBlank { "No email" }, color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(account.role.replace("_", " ").replaceFirstChar { it.uppercase() } + " • " + account.status.uppercase(), color = Muted, fontSize = 11.sp)
                    }
                    if (account.status == "suspended") {
                        OutlinedButton(onClick = { accountBusyId = account.id; scope.launch { try { withContext(Dispatchers.IO) { updateAdminAccountStatus(account.id, token, "active") }; accounts = accounts.map { if (it.id == account.id) it.copy(status = "active") else it }; message = "Account reactivated." } catch (e: Exception) { message = e.message ?: "Could not reactivate account." } finally { accountBusyId = "" } } }, enabled = accountBusyId.isBlank()) { Text(if (accountBusyId == account.id) "Wait" else "Reactivate") }
                    } else {
                        OutlinedButton(onClick = { accountBusyId = account.id; scope.launch { try { withContext(Dispatchers.IO) { updateAdminAccountStatus(account.id, token, "suspended") }; accounts = accounts.map { if (it.id == account.id) it.copy(status = "suspended") else it }; message = "Account suspended." } catch (e: Exception) { message = e.message ?: "Could not suspend account." } finally { accountBusyId = "" } } }, enabled = accountBusyId.isBlank()) { Text(if (accountBusyId == account.id) "Wait" else "Suspend") }
                    }
                }
            }
        }
        if (message.isNotBlank()) Text(message, color = if (message.contains("failed", true) || message.contains("could not", true)) MaterialTheme.colorScheme.error else Purple, fontSize = 12.sp)
    }
}


private data class EmployerJob(
    val id: String,
    val title: String,
    val description: String,
    val location: String,
    val employmentType: String,
    val salaryMin: String,
    val salaryMax: String,
    val openings: String,
    val experience: String,
    val qualification: String,
    val skills: String,
    val status: String
)

private fun loadEmployerJobs(userId: String, token: String): List<EmployerJob> {
    val rows = supabaseRestGet(
        "/rest/v1/jobs?select=id,title,description,location,employment_type,salary_min,salary_max,openings,experience_required,qualification,skills,status&employer_user_id=eq.$userId&order=created_at.desc",
        token
    )
    return (0 until rows.length()).map { i ->
        val r = rows.getJSONObject(i)
        EmployerJob(
            r.optString("id"), r.optString("title"), r.optString("description"),
            r.optString("location"), r.optString("employment_type"),
            r.opt("salary_min").takeUnless { it == null || it == JSONObject.NULL }?.toString().orEmpty(),
            r.opt("salary_max").takeUnless { it == null || it == JSONObject.NULL }?.toString().orEmpty(),
            r.optInt("openings", 1).toString(), r.optString("experience_required"),
            r.optString("qualification"),
            r.optJSONArray("skills")?.let { a -> (0 until a.length()).joinToString(", ") { a.optString(it) } }.orEmpty(),
            r.optString("status", "open")
        )
    }
}

private fun saveEmployerJob(
    userId: String, token: String, jobId: String, title: String, description: String,
    location: String, employmentType: String, salaryMin: String, salaryMax: String,
    openings: String, experience: String, qualification: String, skills: String
) {
    val body = JSONObject()
        .put("employer_user_id", userId)
        .put("title", title.trim())
        .put("description", description.trim())
        .put("location", location.trim())
        .put("employment_type", employmentType)
        .put("salary_min", salaryMin.toDoubleOrNull() ?: JSONObject.NULL)
        .put("salary_max", salaryMax.toDoubleOrNull() ?: JSONObject.NULL)
        .put("openings", openings.toIntOrNull() ?: 1)
        .put("experience_required", experience.trim())
        .put("qualification", qualification.trim())
        .put("skills", org.json.JSONArray(skills.split(",").map { it.trim() }.filter { it.isNotBlank() }))
    if (jobId.isBlank()) {
        supabaseRestWrite("/rest/v1/jobs", token, body, "POST")
    } else {
        body.remove("employer_user_id")
        supabaseRestWrite("/rest/v1/jobs?id=eq.$jobId&employer_user_id=eq.$userId", token, body, "PATCH")
    }
}

private fun updateEmployerJobStatus(jobId: String, userId: String, token: String, status: String) {
    supabaseRestWrite(
        "/rest/v1/jobs?id=eq.$jobId&employer_user_id=eq.$userId",
        token, JSONObject().put("status", status), "PATCH"
    )
}

private fun supabaseRestWrite(path: String, token: String, body: JSONObject, method: String) {
    val c = (URL("$SUPABASE_URL$path").openConnection() as HttpURLConnection).apply {
        requestMethod = method
        connectTimeout = 15000
        readTimeout = 15000
        doOutput = true
        setRequestProperty("apikey", SUPABASE_PUBLISHABLE_KEY)
        setRequestProperty("Authorization", "Bearer $token")
        setRequestProperty("Content-Type", "application/json")
        setRequestProperty("Prefer", "return=minimal")
    }
    try {
        c.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        val status = c.responseCode
        if (status !in 200..299) {
            val detail = (c.errorStream?.bufferedReader()?.use { it.readText() }).orEmpty()
            throw IllegalStateException("Job save failed ($status): " + detail.take(240))
        }
    } finally { c.disconnect() }
}


private data class EmployerApplicant(
    val id: String, val jobId: String, val candidateId: String, val status: String,
    val jobTitle: String, val name: String, val phone: String, val city: String,
    val education: String, val skills: String, val experience: String, val resumeUrl: String
)

private fun loadEmployerApplicants(userId: String, token: String): List<EmployerApplicant> {
    val rows = supabaseRestGet("/rest/v1/job_applications?select=id,job_id,job_seeker_user_id,status,jobs(title),job_seeker_profiles(full_name,phone,city,education,skills,experience_years,resume_url)&jobs.employer_user_id=eq.$userId&order=created_at.desc", token)
    return (0 until rows.length()).map { i ->
        val r = rows.getJSONObject(i)
        val profile = r.optJSONObject("job_seeker_profiles") ?: JSONObject()
        val job = r.optJSONObject("jobs") ?: JSONObject()
        EmployerApplicant(
            r.optString("id"), r.optString("job_id"), r.optString("job_seeker_user_id"),
            r.optString("status", "applied"), job.optString("title", "Job"),
            profile.optString("full_name", "Candidate"), profile.optString("phone"),
            profile.optString("city"), profile.optString("education"),
            profile.optJSONArray("skills")?.let { a -> (0 until a.length()).joinToString(", ") { a.optString(it) } }.orEmpty(),
            profile.opt("experience_years")?.toString().orEmpty(), profile.optString("resume_url")
        )
    }
}

private fun updateApplicantStatus(applicationId: String, token: String, status: String) {
    supabaseRestWrite("/rest/v1/job_applications?id=eq.$applicationId", token, JSONObject().put("status", status), "PATCH")
}

private data class CandidateJob(val id: String, val title: String, val description: String, val location: String, val type: String, val salaryMin: String, val salaryMax: String, val openings: String, val qualification: String, val experience: String)

private fun loadOpenCandidateJobs(token: String): List<CandidateJob> {
    val rows = supabaseRestGet("/rest/v1/jobs?select=id,title,description,location,employment_type,salary_min,salary_max,openings,qualification,experience_required&status=eq.open&order=created_at.desc", token)
    return (0 until rows.length()).map { i ->
        val r = rows.getJSONObject(i)
        CandidateJob(r.optString("id"), r.optString("title"), r.optString("description"), r.optString("location"), r.optString("employment_type"),
            r.opt("salary_min").takeUnless { it == null || it == JSONObject.NULL }?.toString().orEmpty(),
            r.opt("salary_max").takeUnless { it == null || it == JSONObject.NULL }?.toString().orEmpty(),
            r.optInt("openings", 1).toString(), r.optString("qualification"), r.optString("experience_required"))
    }
}

private fun applyForCandidateJob(jobId: String, userId: String, token: String, note: String) {
    val body = JSONObject().put("job_id", jobId).put("job_seeker_user_id", userId).put("cover_note", note.trim())
    supabaseRestWrite("/rest/v1/job_applications", token, body, "POST")
}

private fun saveCandidateJob(jobId: String, userId: String, token: String) {
    supabaseRestWrite("/rest/v1/saved_jobs", token, JSONObject().put("job_id", jobId).put("job_seeker_user_id", userId), "POST")
}

private fun unsaveCandidateJob(jobId: String, userId: String, token: String) {
    supabaseRestWrite("/rest/v1/saved_jobs?job_id=eq.$jobId&job_seeker_user_id=eq.$userId", token, JSONObject(), "DELETE")
}

@Composable
private fun JobSeekerWorkspace(userId: String, token: String) {
    var tab by remember { mutableStateOf("jobs") }
    var jobs by remember { mutableStateOf<List<CandidateJob>>(emptyList()) }
    var appliedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var savedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var applicationRows by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var selected by remember { mutableStateOf<CandidateJob?>(null) }
    var note by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var jobSearch by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf("All") }
    val filteredJobs = jobs.filter { job ->
        val query = jobSearch.trim().lowercase()
        (query.isBlank() || job.title.lowercase().contains(query) || job.location.lowercase().contains(query) || job.qualification.lowercase().contains(query) || job.description.lowercase().contains(query)) &&
            (typeFilter == "All" || job.type.equals(typeFilter, ignoreCase = true))
    }
    val scope = rememberCoroutineScope()
    BackHandler(enabled = selected != null) { selected = null }
    suspend fun refresh() {
        loading = true
        try {
            val result = withContext(Dispatchers.IO) {
                val openJobs = loadOpenCandidateJobs(token)
                val mine = supabaseRestGet("/rest/v1/job_applications?select=id,job_id,status,created_at,updated_at,jobs(title,location)&job_seeker_user_id=eq.$userId&order=created_at.desc", token)
                val saved = supabaseRestGet("/rest/v1/saved_jobs?select=job_id&job_seeker_user_id=eq.$userId", token)
                Triple(openJobs, mine, saved)
            }
            jobs = result.first
            applicationRows = (0 until result.second.length()).map { result.second.getJSONObject(it) }
            appliedIds = applicationRows.map { it.optString("job_id") }.toSet()
            savedIds = (0 until result.third.length()).map { result.third.getJSONObject(it).optString("job_id") }.toSet()
            message = ""
        } catch (e: Exception) { message = e.message ?: "Could not load jobs." }
        finally { loading = false }
    }
    LaunchedEffect(userId, token) { refresh() }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Your career workspace", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Text("Everything you need, organised in one place.", color = Muted, fontSize = 12.sp)
        val sections = listOf(
            Triple("jobs", "Find Jobs", Icons.Rounded.Work),
            Triple("saved", "Saved Jobs", Icons.Rounded.Bookmark),
            Triple("mine", "My Applications", Icons.Rounded.Assignment),
            Triple("profile", "My Profile", Icons.Rounded.Person)
        )
        sections.chunked(2).forEach { rowItems ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowItems.forEach { item ->
                    val active = tab == item.first
                    Card(
                        Modifier.weight(1f).clickable { tab = item.first; selected = null },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = if (active) Color(0xFFEDE4FF) else Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (active) 2.dp else 0.dp)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(38.dp).background(if (active) DeepPurple else Color(0xFFF2EDFA), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                                Icon(item.third, contentDescription = item.second, tint = if (active) Color.White else Purple, modifier = Modifier.size(21.dp))
                            }
                            Spacer(Modifier.width(9.dp))
                            Text(item.second, color = if (active) DeepPurple else Ink, fontWeight = FontWeight.Bold, fontSize = 11.sp, lineHeight = 14.sp)
                        }
                    }
                }
            }
        }
        if (tab != "profile") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { TextButton(onClick = { scope.launch { refresh() } }, enabled = !loading) { Icon(Icons.Rounded.Refresh, contentDescription = null); Spacer(Modifier.width(4.dp)); Text("Refresh") } }
        }
        if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        if (tab == "profile") {
            JobSeekerProfileEditor(userId = userId, token = token, onSaved = { tab = "jobs"; message = "Profile saved successfully." })
        } else if (loading) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
        else if (tab == "jobs") {
            if (selected == null) {
                OutlinedTextField(value = jobSearch, onValueChange = { jobSearch = it }, label = { Text("Search job, skill or city") }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp), leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) })
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) { listOf("All", "Full-time", "Part-time", "Contract", "Internship").forEach { type -> FilterChip(selected = typeFilter == type, onClick = { typeFilter = type }, label = { Text(type, fontSize = 10.sp) }) } }
                if (jobs.isEmpty()) Text("No open vacancies right now. Please check again later.", color = Muted, fontSize = 13.sp)
                else if (filteredJobs.isEmpty()) Text("No jobs match your search. Try another keyword or filter.", color = Muted, fontSize = 13.sp)
                filteredJobs.forEach { job ->
                    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f).clickable { selected = job; note = "" }, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(job.title, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                Text(job.location + " • " + job.type, color = Purple, fontSize = 12.sp)
                                Text(job.qualification.ifBlank { "Qualification not specified" } + " • " + job.experience.ifBlank { "Experience not specified" }, color = Muted, fontSize = 11.sp)
                                Text("View details  →", color = Purple, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            IconButton(onClick = { scope.launch { try { if (job.id in savedIds) { withContext(Dispatchers.IO) { unsaveCandidateJob(job.id, userId, token) }; savedIds = savedIds - job.id } else { withContext(Dispatchers.IO) { saveCandidateJob(job.id, userId, token) }; savedIds = savedIds + job.id }; message = "" } catch (e: Exception) { message = e.message ?: "Could not update saved job." } } }) {
                                Icon(if (job.id in savedIds) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, contentDescription = "Save job", tint = Purple)
                            }
                        }
                    }
                }
            } else {
                TextButton(onClick = { selected = null }) { Text("← Back to jobs") }
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text(selected!!.title, color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Text(selected!!.location + " • " + selected!!.type + " • " + selected!!.openings + " opening(s)", color = Purple, fontSize = 12.sp)
                        Text("Salary: " + selected!!.salaryMin.ifBlank { "Not specified" } + " - " + selected!!.salaryMax.ifBlank { "Not specified" }, color = Muted, fontSize = 12.sp)
                        Text(selected!!.description, color = Ink, fontSize = 13.sp)
                        Text("Qualification: " + selected!!.qualification.ifBlank { "Not specified" }, color = Muted, fontSize = 12.sp)
                        Text("Experience: " + selected!!.experience.ifBlank { "Not specified" }, color = Muted, fontSize = 12.sp)
                        OutlinedTextField(note, { note = it }, label = { Text("Cover note (optional)") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                        OutlinedButton(onClick = { scope.launch { try { if (selected!!.id in savedIds) { withContext(Dispatchers.IO) { unsaveCandidateJob(selected!!.id, userId, token) }; savedIds = savedIds - selected!!.id } else { withContext(Dispatchers.IO) { saveCandidateJob(selected!!.id, userId, token) }; savedIds = savedIds + selected!!.id }; message = "" } catch (e: Exception) { message = e.message ?: "Could not update saved job." } } }, modifier = Modifier.fillMaxWidth()) { Icon(if (selected!!.id in savedIds) Icons.Rounded.BookmarkRemove else Icons.Rounded.BookmarkAdd, contentDescription = null); Spacer(Modifier.width(6.dp)); Text(if (selected!!.id in savedIds) "Remove from Saved Jobs" else "Save Job") }
                        Button(onClick = {
                            if (selected!!.id in appliedIds) message = "You have already applied for this job."
                            else { busy = true; scope.launch { try { withContext(Dispatchers.IO) { applyForCandidateJob(selected!!.id, userId, token, note) }; message = "Application submitted successfully."; selected = null; tab = "mine"; refresh() } catch (e: Exception) { message = e.message ?: "Application failed." } finally { busy = false } } }
                        }, enabled = !busy && selected!!.id !in appliedIds, modifier = Modifier.fillMaxWidth()) {
                            Text(if (selected!!.id in appliedIds) "Already Applied" else if (busy) "Submitting..." else "Apply Now")
                        }
                    }
                }
            }
        } else if (tab == "saved") {
            val savedJobs = jobs.filter { it.id in savedIds }
            if (savedJobs.isEmpty()) Text("No saved open jobs yet. Bookmark a vacancy to keep it here.", color = Muted, fontSize = 13.sp)
            savedJobs.forEach { job ->
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).clickable { selected = job; tab = "jobs"; note = "" }, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(job.title, color = Ink, fontWeight = FontWeight.Bold)
                            Text(job.location + " • " + job.type, color = Muted, fontSize = 12.sp)
                            Text("View vacancy", color = Purple, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = { scope.launch { try { withContext(Dispatchers.IO) { unsaveCandidateJob(job.id, userId, token) }; savedIds = savedIds - job.id } catch (e: Exception) { message = e.message ?: "Could not remove saved job." } } }) { Icon(Icons.Rounded.BookmarkRemove, contentDescription = "Remove saved job", tint = Purple) }
                    }
                }
            }
        } else {
            if (applicationRows.isEmpty()) Text("You have not applied to any jobs yet.", color = Muted, fontSize = 13.sp)
            applicationRows.forEach { app ->
                val job = app.optJSONObject("jobs") ?: JSONObject()
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(job.optString("title", "Job"), color = Ink, fontWeight = FontWeight.Bold)
                        Text(job.optString("location"), color = Muted, fontSize = 12.sp)
                        AssistChip(onClick = {}, label = { Text(app.optString("status", "applied").replaceFirstChar { it.uppercase() }) })
                        val updated = app.optString("updated_at").ifBlank { app.optString("created_at") }
                        if (updated.length >= 10) Text("Last update: " + updated.take(10), color = Muted, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmployerJobsDashboard(userId: String, token: String) {
    var jobs by remember { mutableStateOf<List<EmployerJob>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf("") }
    var screen by remember { mutableStateOf("home") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var employmentType by remember { mutableStateOf("Full-time") }
    var salaryMin by remember { mutableStateOf("") }
    var salaryMax by remember { mutableStateOf("") }
    var openings by remember { mutableStateOf("1") }
    var experience by remember { mutableStateOf("") }
    var qualification by remember { mutableStateOf("") }
    var skills by remember { mutableStateOf("") }
    var applicantRows by remember { mutableStateOf<List<EmployerApplicant>>(emptyList()) }
    var applicantsLoading by remember { mutableStateOf(false) }
    var applicantSearch by remember { mutableStateOf("") }
    var applicantStatusFilter by remember { mutableStateOf("All") }
    val filteredApplicants = applicantRows.filter { applicant ->
        val query = applicantSearch.trim().lowercase()
        (query.isBlank() || applicant.name.lowercase().contains(query) || applicant.jobTitle.lowercase().contains(query) || applicant.city.lowercase().contains(query) || applicant.skills.lowercase().contains(query)) &&
            (applicantStatusFilter == "All" || applicant.status.equals(applicantStatusFilter, ignoreCase = true))
    }
    val scope = rememberCoroutineScope()
    BackHandler(enabled = screen != "home") { screen = "home"; message = "" }
    val context = LocalContext.current

    suspend fun refreshJobs() {
        loading = true
        try { jobs = withContext(Dispatchers.IO) { loadEmployerJobs(userId, token) }; message = "" }
        catch (e: Exception) { message = e.message ?: "Could not load jobs." }
        finally { loading = false }
    }
    fun clearForm() {
        editingId = ""; title = ""; description = ""; location = ""; employmentType = "Full-time"
        salaryMin = ""; salaryMax = ""; openings = "1"; experience = ""; qualification = ""; skills = ""
    }
    LaunchedEffect(userId, token) { refreshJobs() }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column { Text("STARLETTE", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp); Text("Employer workspace", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold) }
            IconButton(onClick = { scope.launch { refreshJobs() } }, enabled = !loading) { Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = Purple) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf("home" to "Home", "post" to "Post a Job", "list" to "Posted Jobs", "applicants" to "Applicants").forEach { item ->
                val selected = screen == item.first
                Surface(Modifier.weight(1f).clickable { screen = item.first; message = ""; if (item.first == "post" && editingId.isBlank()) clearForm() }, shape = RoundedCornerShape(13.dp), color = if (selected) DeepPurple else Color.White) {
                    Text(item.second, Modifier.padding(horizontal = 3.dp, vertical = 13.dp), color = if (selected) Color.White else Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
        }
        if (screen == "home") {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = DeepPurple)) {
                Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF8050DE), Color(0xFF3E197E)))).padding(20.dp)) {
                    Text("YOUR HIRING OVERVIEW", color = Color(0xFFE8DAFF), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(8.dp)); Text("Build your team. Find the right talent.", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        listOf("Total jobs" to jobs.size.toString(), "Active" to jobs.count { it.status == "open" }.toString(), "Closed" to jobs.count { it.status != "open" }.toString()).forEach { stat ->
                            Column(Modifier.weight(1f).background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(13.dp)).padding(10.dp)) { Text(stat.second, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold); Text(stat.first, color = Color(0xFFE8DAFF), fontSize = 10.sp) }
                        }
                    }
                }
            }
            Button(onClick = { clearForm(); screen = "post"; message = "" }, Modifier.fillMaxWidth().height(51.dp), shape = RoundedCornerShape(15.dp)) { Icon(Icons.Rounded.Add, null); Spacer(Modifier.width(7.dp)); Text("Post a New Job") }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Recent postings", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold); TextButton(onClick = { screen = "list" }) { Text("View all") } }
            if (loading) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
            else if (jobs.isEmpty()) Text("No jobs posted yet. Create your first vacancy.", color = Muted, fontSize = 13.sp)
            else jobs.take(3).forEach { job -> Card(Modifier.fillMaxWidth().clickable { screen = "list" }, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) { Column(Modifier.padding(14.dp)) { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(job.title, color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)); Text(if (job.status == "open") "ACTIVE" else "CLOSED", color = if (job.status == "open") Color(0xFF16834A) else Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold) }; Text(job.location + " • " + job.employmentType, color = Muted, fontSize = 12.sp) } } }
        }
        if (screen == "post") {
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(if (editingId.isBlank()) "Create a vacancy" else "Edit vacancy", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text("Share the role details with candidates.", color = Muted, fontSize = 12.sp)
                    @Composable fun field(value: String, update: (String) -> Unit, label: String, lines: Int = 1, keyboard: KeyboardType = KeyboardType.Text) { OutlinedTextField(value = value, onValueChange = { update(it); message = "" }, label = { Text(label) }, modifier = Modifier.fillMaxWidth(), singleLine = lines == 1, minLines = lines, keyboardOptions = KeyboardOptions(keyboardType = keyboard), shape = RoundedCornerShape(13.dp)) }
                    field(title, { title = it }, "Job title *"); field(description, { description = it }, "Job description *", 4); field(location, { location = it }, "Job location *")
                    Text("Employment type", color = Muted, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) { listOf("Full-time", "Part-time", "Contract", "Internship").forEach { type -> FilterChip(selected = employmentType == type, onClick = { employmentType = type }, label = { Text(type, fontSize = 9.sp) }) } }
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) { Box(Modifier.weight(1f)) { field(salaryMin, { salaryMin = it }, "Min salary", keyboard = KeyboardType.Number) }; Box(Modifier.weight(1f)) { field(salaryMax, { salaryMax = it }, "Max salary", keyboard = KeyboardType.Number) } }
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) { Box(Modifier.weight(1f)) { field(openings, { openings = it }, "Openings", keyboard = KeyboardType.Number) }; Box(Modifier.weight(1f)) { field(experience, { experience = it }, "Experience") } }
                    field(qualification, { qualification = it }, "Qualification"); field(skills, { skills = it }, "Skills (comma separated)")
                    Button(onClick = {
                        if (title.isBlank() || description.isBlank() || location.isBlank()) message = "Job title, description and location are required."
                        else if ((salaryMin.isNotBlank() && salaryMin.toDoubleOrNull() == null) || (salaryMax.isNotBlank() && salaryMax.toDoubleOrNull() == null) || openings.toIntOrNull() == null || openings.toInt() < 1) message = "Please enter valid salary and opening values."
                        else { saving = true; message = ""; scope.launch { try { withContext(Dispatchers.IO) { saveEmployerJob(userId, token, editingId, title, description, location, employmentType, salaryMin, salaryMax, openings, experience, qualification, skills) }; message = if (editingId.isBlank()) "Job posted successfully." else "Job updated successfully."; clearForm(); refreshJobs(); screen = "list" } catch (e: Exception) { message = e.message ?: "Unable to save job." } finally { saving = false } } }
                    }, enabled = !saving, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) { if (saving) CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp) else Text(if (editingId.isBlank()) "Publish Job" else "Save Changes") }
                    if (editingId.isNotBlank()) OutlinedButton(onClick = { clearForm(); screen = "list"; message = "" }, modifier = Modifier.fillMaxWidth()) { Text("Cancel editing") }
                    if (message.isNotBlank()) Text(message, color = if (message.contains("failed", true) || message.contains("error", true)) MaterialTheme.colorScheme.error else Purple, fontSize = 12.sp)
                }
            }
        }

        if (screen == "applicants") {
            LaunchedEffect(userId, token) {
                applicantsLoading = true
                try { applicantRows = withContext(Dispatchers.IO) { loadEmployerApplicants(userId, token) }; message = "" }
                catch (e: Exception) { message = e.message ?: "Could not load applicants." }
                finally { applicantsLoading = false }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column { Text("Applicants", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold); Text(applicantRows.size.toString() + " applications received", color = Muted, fontSize = 12.sp) }
                OutlinedButton(onClick = { scope.launch { applicantsLoading = true; try { applicantRows = withContext(Dispatchers.IO) { loadEmployerApplicants(userId, token) }; message = "" } catch (e: Exception) { message = e.message ?: "Refresh failed." } finally { applicantsLoading = false } } }, enabled = !applicantsLoading) { Text("Refresh") }
            }
            if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            if (applicantsLoading) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
            else if (applicantRows.isEmpty()) Text("No applications yet. Applicants will appear here when candidates apply to your open jobs.", color = Muted, fontSize = 13.sp)
            else {
                OutlinedTextField(value = applicantSearch, onValueChange = { applicantSearch = it }, label = { Text("Search candidate, job, city or skill") }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp), leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) })
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) { listOf("All", "applied", "shortlisted", "rejected").forEach { status -> FilterChip(selected = applicantStatusFilter == status, onClick = { applicantStatusFilter = status }, label = { Text(status.replaceFirstChar { it.uppercase() }, fontSize = 10.sp) }) } }
                if (filteredApplicants.isEmpty()) Text("No applicants match this search or status.", color = Muted, fontSize = 13.sp)
            }
            filteredApplicants.forEach { applicant ->
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(applicant.name, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text(applicant.jobTitle, color = Purple, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Text(listOf(applicant.city, applicant.education, if (applicant.experience.isNotBlank()) applicant.experience + " years exp." else "").filter { it.isNotBlank() }.joinToString(" • "), color = Muted, fontSize = 11.sp)
                        if (applicant.phone.isNotBlank()) Text("Phone: " + applicant.phone, color = Ink, fontSize = 12.sp)
                        if (applicant.skills.isNotBlank()) Text("Skills: " + applicant.skills, color = Muted, fontSize = 12.sp)
                        AssistChip(onClick = {}, label = { Text(applicant.status.replaceFirstChar { it.uppercase() }) })
                        if (applicant.resumeUrl.isNotBlank()) TextButton(onClick = { try { context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(applicant.resumeUrl))) } catch (_: Exception) { message = "No app available to open this resume link." } }) { Text("Open Resume", maxLines = 1) }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { scope.launch { try { withContext(Dispatchers.IO) { updateApplicantStatus(applicant.id, token, "shortlisted") }; applicantRows = applicantRows.map { if (it.id == applicant.id) it.copy(status = "shortlisted") else it } } catch (e: Exception) { message = e.message ?: "Could not update applicant." } } }, enabled = applicant.status != "shortlisted", modifier = Modifier.weight(1f)) { Text("Shortlist") }
                            OutlinedButton(onClick = { scope.launch { try { withContext(Dispatchers.IO) { updateApplicantStatus(applicant.id, token, "rejected") }; applicantRows = applicantRows.map { if (it.id == applicant.id) it.copy(status = "rejected") else it } } catch (e: Exception) { message = e.message ?: "Could not update applicant." } } }, enabled = applicant.status != "rejected", modifier = Modifier.weight(1f)) { Text("Reject") }
                        }
                    }
                }
            }
        }

        if (screen == "list") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Column { Text("Posted Jobs", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold); Text(jobs.size.toString() + " vacancies in your account", color = Muted, fontSize = 12.sp) }; OutlinedButton(onClick = { scope.launch { refreshJobs() } }, enabled = !loading) { Text("Refresh") } }
            if (message.isNotBlank()) Text(message, color = if (message.contains("failed", true) || message.contains("could not", true)) MaterialTheme.colorScheme.error else Purple, fontSize = 12.sp)
            if (loading) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp) else if (jobs.isEmpty()) Text("No jobs posted yet. Use Post a Job to add your first vacancy.", color = Muted, fontSize = 13.sp)
            jobs.forEach { job -> Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) { Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(job.title, color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)); AssistChip(onClick = {}, label = { Text(job.status.uppercase()) }) }
                Text(job.location + " • " + job.employmentType + " • " + job.openings + " opening(s)", color = Muted, fontSize = 12.sp)
                if (job.salaryMin.isNotBlank() || job.salaryMax.isNotBlank()) Text("Monthly salary: " + job.salaryMin.ifBlank { "Not specified" } + " - " + job.salaryMax.ifBlank { "Not specified" }, color = Muted, fontSize = 12.sp)
                Text(job.description, color = Ink, fontSize = 13.sp, maxLines = 3)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { editingId = job.id; title = job.title; description = job.description; location = job.location; employmentType = job.employmentType.ifBlank { "Full-time" }; salaryMin = job.salaryMin; salaryMax = job.salaryMax; openings = job.openings; experience = job.experience; qualification = job.qualification; skills = job.skills; message = ""; screen = "post" }) { Text("Edit") }
                    TextButton(onClick = { scope.launch { try { withContext(Dispatchers.IO) { updateEmployerJobStatus(job.id, userId, token, if (job.status == "open") "closed" else "open") }; message = if (job.status == "open") "Vacancy closed." else "Vacancy reopened."; refreshJobs() } catch (e: Exception) { message = e.message ?: "Could not update vacancy." } } }) { Text(if (job.status == "open") "Close vacancy" else "Reopen") }
                }
            } } }
        }
    }
}
