package co.starlette.recruiter

import android.os.Bundle
import androidx.activity.ComponentActivity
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

    MaterialTheme(colorScheme = lightColorScheme(primary = Purple, secondary = DeepPurple, background = Canvas, surface = Color.White)) {
        Surface(Modifier.fillMaxSize(), color = Canvas) {
            when (page) {
                AuthPage.WELCOME -> WelcomeScreen(
                    onRole = { role = it; page = AuthPage.EMAIL }
                )
                AuthPage.EMAIL -> EmailLoginScreen(role = role, onBack = { page = AuthPage.WELCOME }, onAuthenticated = { userEmail, token -> email = userEmail; accessToken = token; page = AuthPage.DASHBOARD })
                AuthPage.DASHBOARD -> StarterDashboard(
                    role = role,
                    hasSession = accessToken != null,
                    onLogout = { accessToken = null; email = ""; page = AuthPage.WELCOME }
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
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(26.dp))
        BrandLockup()
        Spacer(Modifier.height(34.dp))
        Box(Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFFEDE3FF), Color(0xFFF8F4FF))), RoundedCornerShape(30.dp)))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.WorkOutline, contentDescription = null, tint = Purple, modifier = Modifier.size(55.dp))
                Spacer(Modifier.height(10.dp))
                Text("Your next opportunity starts here", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("Connect people with possibilities", color = Muted, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(30.dp))
        Text("Continue as", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("Choose how you want to use Starlette Recruiter", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(18.dp))
        RoleCard("Job Seeker", "Discover jobs and track applications", Icons.Rounded.PersonSearch) { onRole("Job Seeker") }
        RoleCard("HR / Employer", "Post vacancies and find great talent", Icons.Rounded.BusinessCenter) { onRole("HR / Employer") }
        Spacer(Modifier.height(18.dp))
        Text("Simple email and password login", color = Purple, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Text("Super Admin access is restricted and will not be available through public registration.", color = Muted, fontSize = 11.sp)
        Spacer(Modifier.height(12.dp))
        Text("By continuing, you agree to our Terms & Privacy Policy", color = Muted, fontSize = 10.sp)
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
private fun EmailLoginScreen(role: String, onBack: () -> Unit, onAuthenticated: (String, String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isSignUp by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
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
                        else onAuthenticated(email, result.first)
                    } catch (e: Exception) { message = e.message ?: "Authentication failed. Please try again." }
                    finally { busy = false }
                }
            }
        }, enabled = !busy, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(15.dp)) {
            if (busy) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp) else Text(if (isSignUp) "Create Account" else "Login")
        }
        TextButton(onClick = { isSignUp = !isSignUp; message = "" }, modifier = Modifier.fillMaxWidth()) {
            Text(if (isSignUp) "Already have an account? Login" else "New here? Create an account")
        }
        if (message.isNotBlank()) Text(message, color = if (message.startsWith("Account created")) Purple else MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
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

@Composable
private fun StarterDashboard(role: String, hasSession: Boolean, onLogout: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Starlette", fontWeight = FontWeight.Bold, color = Purple, fontSize = 22.sp)
                Text("Recruiter", color = Muted, fontSize = 11.sp)
            }
            IconButton(onClick = onLogout) { Icon(Icons.Rounded.Logout, contentDescription = "Logout", tint = Purple) }
        }
        Spacer(Modifier.height(30.dp))
        Text("Welcome to Starlette", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("Email login successful.", color = Muted)
        Spacer(Modifier.height(22.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(20.dp)) {
                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = Purple, modifier = Modifier.size(32.dp))
                Spacer(Modifier.height(12.dp))
                Text(if (role == "HR / Employer") "Employer approval pending" else "Welcome aboard", fontWeight = FontWeight.Bold, color = Ink, fontSize = 18.sp)
                Text(
                    if (role == "HR / Employer") "Your employer account must be reviewed by the Super Admin. Job posting will remain locked until approval."
                    else "Your email login is active. Profile setup, job discovery and application tracking will be connected in the next development phase.",
                    color = Muted, fontSize = 13.sp
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("Email authentication connected", color = Purple, fontWeight = FontWeight.SemiBold)
        Text("Supabase email/password authentication is connected. Database-backed roles, employer approval policies and persistent secure sessions are still to be configured before production use.", color = Muted, fontSize = 12.sp)
    }
}
