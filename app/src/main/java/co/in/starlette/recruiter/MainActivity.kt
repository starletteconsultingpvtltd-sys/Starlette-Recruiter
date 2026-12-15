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

private enum class AuthPage { WELCOME, PHONE, OTP, DASHBOARD }

@Composable
fun StarletteRecruiterApp() {
    var role by remember { mutableStateOf("Job Seeker") }
    var page by remember { mutableStateOf(AuthPage.WELCOME) }
    var phone by remember { mutableStateOf("") }
    var accessToken by remember { mutableStateOf<String?>(null) }

    MaterialTheme(colorScheme = lightColorScheme(primary = Purple, secondary = DeepPurple, background = Canvas, surface = Color.White)) {
        Surface(Modifier.fillMaxSize(), color = Canvas) {
            when (page) {
                AuthPage.WELCOME -> WelcomeScreen(
                    onRole = { role = it; page = AuthPage.PHONE }
                )
                AuthPage.PHONE -> PhoneLoginScreen(
                    role = role,
                    onBack = { page = AuthPage.WELCOME },
                    onOtpSent = { normalizedPhone -> phone = normalizedPhone; page = AuthPage.OTP }
                )
                AuthPage.OTP -> OtpScreen(
                    phone = phone,
                    onBack = { page = AuthPage.PHONE },
                    onVerified = { token -> accessToken = token; page = AuthPage.DASHBOARD }
                )
                AuthPage.DASHBOARD -> StarterDashboard(
                    role = role,
                    hasSession = accessToken != null,
                    onLogout = { accessToken = null; phone = ""; page = AuthPage.WELCOME }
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
        Text("Secure mobile number login with OTP", color = Purple, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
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
private fun PhoneLoginScreen(role: String, onBack: () -> Unit, onOtpSent: (String) -> Unit) {
    var mobile by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.Center) {
        TextButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, null); Text(" Back") }
        Spacer(Modifier.height(20.dp))
        BrandLockup()
        Spacer(Modifier.height(35.dp))
        Text("Login with mobile", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("Continue as $role", color = Muted)
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(
            value = mobile, onValueChange = { mobile = it.filter(Char::isDigit).take(10); message = "" },
            modifier = Modifier.fillMaxWidth(), label = { Text("10-digit mobile number") },
            leadingIcon = { Text("+91", color = Muted, fontWeight = FontWeight.SemiBold) },
            singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            shape = RoundedCornerShape(14.dp)
        )
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = {
                if (mobile.length != 10) { message = "Please enter a valid 10-digit mobile number." }
                else {
                    busy = true; message = ""
                    scope.launch {
                        try {
                            val e164 = "+91$mobile"
                            withContext(Dispatchers.IO) { requestSmsOtp(e164) }
                            onOtpSent(e164)
                        } catch (e: Exception) {
                            message = e.message ?: "Could not send OTP. Please try again."
                        } finally { busy = false }
                    }
                }
            },
            enabled = !busy, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(15.dp)
        ) {
            if (busy) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            else Text("Send OTP")
        }
        if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp))
        Spacer(Modifier.height(14.dp))
        Text("We will send a one-time verification code by SMS.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun OtpScreen(phone: String, onBack: () -> Unit, onVerified: (String) -> Unit) {
    var otp by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.Center) {
        TextButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, null); Text(" Change number") }
        Spacer(Modifier.height(20.dp))
        BrandLockup()
        Spacer(Modifier.height(35.dp))
        Text("Verify your number", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("Enter the SMS code sent to $phone", color = Muted)
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(
            value = otp, onValueChange = { otp = it.filter(Char::isDigit).take(8); message = "" },
            modifier = Modifier.fillMaxWidth(), label = { Text("OTP") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(14.dp)
        )
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = {
                if (otp.length !in 4..8) message = "Please enter the OTP received by SMS."
                else {
                    busy = true; message = ""
                    scope.launch {
                        try {
                            val token = withContext(Dispatchers.IO) { verifySmsOtp(phone, otp) }
                            onVerified(token)
                        } catch (e: Exception) {
                            message = e.message ?: "OTP verification failed. Please try again."
                        } finally { busy = false }
                    }
                }
            },
            enabled = !busy, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(15.dp)
        ) {
            if (busy) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            else Text("Verify & Continue")
        }
        if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp))
    }
}

private fun requestSmsOtp(phone: String) {
    val body = JSONObject().put("phone", phone).put("create_user", true)
    supabaseAuthRequest("/auth/v1/otp", body)
}

private fun verifySmsOtp(phone: String, otp: String): String {
    val body = JSONObject().put("phone", phone).put("token", otp).put("type", "sms")
    val response = supabaseAuthRequest("/auth/v1/verify", body)
    return response.optString("access_token").takeIf { it.isNotBlank() }
        ?: throw IllegalStateException("OTP verified but no login session was returned.")
}

private fun supabaseAuthRequest(path: String, body: JSONObject): JSONObject {
    val connection = (URL("$SUPABASE_URL$path").openConnection() as HttpURLConnection).apply {
        requestMethod = "POST"
        connectTimeout = 15000
        readTimeout = 15000
        doOutput = true
        setRequestProperty("apikey", SUPABASE_PUBLISHABLE_KEY)
        setRequestProperty("Authorization", "Bearer $SUPABASE_PUBLISHABLE_KEY")
        setRequestProperty("Content-Type", "application/json")
        setRequestProperty("Accept", "application/json")
    }
    try {
        connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        val status = connection.responseCode
        val stream = if (status in 200..299) connection.inputStream else connection.errorStream
        val responseText = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
        val json = if (responseText.isBlank()) JSONObject() else JSONObject(responseText)
        if (status !in 200..299) {
            val detail = json.optString("msg").ifBlank {
                json.optString("message").ifBlank { json.optString("error_description").ifBlank { "Request failed ($status)." } }
            }
            throw IllegalStateException(detail)
        }
        return json
    } finally {
        connection.disconnect()
    }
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
        Text("Mobile number verified successfully.", color = Muted)
        Spacer(Modifier.height(22.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(20.dp)) {
                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = Purple, modifier = Modifier.size(32.dp))
                Spacer(Modifier.height(12.dp))
                Text(if (role == "HR / Employer") "Employer approval pending" else "Phone verified", fontWeight = FontWeight.Bold, color = Ink, fontSize = 18.sp)
                Text(
                    if (role == "HR / Employer") "Your employer account must be reviewed by the Super Admin. Job posting will remain locked until approval."
                    else "Your phone login is active. Profile setup, job discovery and application tracking will be connected in the next development phase.",
                    color = Muted, fontSize = 13.sp
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("Authentication connected", color = Purple, fontWeight = FontWeight.SemiBold)
        Text("Supabase SMS OTP verification is active in the app code. Database-backed roles, employer approval policies and persistent secure sessions are still to be configured before production use.", color = Muted, fontSize = 12.sp)
    }
}
