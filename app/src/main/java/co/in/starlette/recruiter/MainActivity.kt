package co.in.starlette.recruiter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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

@Composable
fun StarletteRecruiterApp() {
    var role by remember { mutableStateOf("Job Seeker") }
    var page by remember { mutableStateOf("Welcome") }
    MaterialTheme(
        colorScheme = lightColorScheme(primary = Purple, secondary = DeepPurple, background = Canvas, surface = Color.White)
    ) {
        Surface(Modifier.fillMaxSize(), color = Canvas) {
            when (page) {
                "Welcome" -> WelcomeScreen(
                    onRole = { role = it; page = "Sign in" },
                    onAdmin = { role = "Super Admin"; page = "Sign in" }
                )
                "Sign in" -> SignInScreen(role = role, onBack = { page = "Welcome" }, onContinue = { page = "Dashboard" })
                else -> StarterDashboard(role = role, onBack = { page = "Welcome" })
            }
        }
    }
}

@Composable
private fun BrandLockup() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("S", fontSize = 48.sp, fontWeight = FontWeight.Black,
                style = androidx.compose.ui.text.TextStyle(
                    brush = Brush.linearGradient(listOf(Color(0xFFB18AFF), Purple, DeepPurple))
                ))
            Text("tarlette", fontSize = 31.sp, color = Ink, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp)
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Purple, modifier = Modifier.size(19.dp))
        }
        Text("RECRUITER", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
        Text("Find Talent. Build Careers. Shine Together.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun WelcomeScreen(onRole: (String) -> Unit, onAdmin: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(26.dp))
        BrandLockup()
        Spacer(Modifier.height(34.dp))
        Box(
            Modifier.fillMaxWidth().height(180.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(Modifier.fillMaxSize().background(
                Brush.linearGradient(listOf(Color(0xFFEDE3FF), Color(0xFFF8F4FF))),
                RoundedCornerShape(30.dp)
            ))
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
        Spacer(Modifier.height(12.dp))
        TextButton(onClick = onAdmin) {
            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(7.dp))
            Text("Super Admin")
        }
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
private fun SignInScreen(role: String, onBack: () -> Unit, onContinue: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        TextButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, null); Text(" Back") }
        Spacer(Modifier.height(20.dp))
        BrandLockup()
        Spacer(Modifier.height(35.dp))
        Text("Welcome back", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("Sign in as $role", color = Muted)
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), label = { Text("Email address") }, singleLine = true)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(password, { password = it }, Modifier.fillMaxWidth(), label = { Text("Password") }, singleLine = true)
        Spacer(Modifier.height(20.dp))
        Button(onClick = onContinue, Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(15.dp)) {
            Text("Continue")
        }
        Spacer(Modifier.height(12.dp))
        Text(
            if (role == "HR / Employer") "Employer accounts require Super Admin approval before access is granted." else "New here? Account registration will be available in the next setup phase.",
            color = Muted, fontSize = 12.sp
        )
    }
}

@Composable
private fun StarterDashboard(role: String, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Starlette", fontWeight = FontWeight.Bold, color = Purple, fontSize = 22.sp)
                Text("Recruiter", color = Muted, fontSize = 11.sp)
            }
            IconButton(onClick = onBack) { Icon(Icons.Rounded.Logout, contentDescription = "Back to welcome", tint = Purple) }
        }
        Spacer(Modifier.height(30.dp))
        Text("Hello, $role", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("Your recruitment workspace is getting ready.", color = Muted)
        Spacer(Modifier.height(22.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(20.dp)) {
                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = Purple, modifier = Modifier.size(32.dp))
                Spacer(Modifier.height(12.dp))
                Text(if (role == "HR / Employer") "Admin verification required" else "Welcome to Starlette Recruiter", fontWeight = FontWeight.Bold, color = Ink, fontSize = 18.sp)
                Text(
                    if (role == "HR / Employer") "Your employer account must be reviewed and approved by the Super Admin. Job posting stays locked until approval."
                    else "Job discovery, profile setup and application tracking will appear here as development progresses.",
                    color = Muted, fontSize = 13.sp
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("Development preview", color = Purple, fontWeight = FontWeight.SemiBold)
        Text("This is the initial UI scaffold. Authentication, database-backed roles and admin approval will be connected before production release.", color = Muted, fontSize = 12.sp)
    }
}
