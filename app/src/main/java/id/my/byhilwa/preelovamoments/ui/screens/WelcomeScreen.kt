package id.my.byhilwa.preelovamoments.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.my.byhilwa.preelovamoments.ui.components.PLHeartLogo
import id.my.byhilwa.preelovamoments.ui.theme.*

@Composable
fun WelcomeScreen(onGetStarted: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(CloudCream).padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier.fillMaxWidth().height(280.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(SunsetPink, SoftPeach, LavenderSky)),
                    RoundedCornerShape(36.dp)
                ),
                contentAlignment = Alignment.Center
            ) {
                PLHeartLogo(modifier = Modifier.size(130.dp))
            }
        }
        Spacer(Modifier.height(34.dp))
        Text(
            "Welcome to\nPreelova Moments",
            fontSize = 29.sp, fontWeight = FontWeight.Bold,
            color = SunsetBrown, textAlign = TextAlign.Center, lineHeight = 36.sp
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "Your little space to keep life's beautiful memories.",
            color = MutedBrown, fontSize = 15.sp, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(30.dp))
        Button(
            onClick = onGetStarted,
            modifier = Modifier.fillMaxWidth().height(55.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SunsetPink, contentColor = White)
        ) { Text("Get Started", fontWeight = FontWeight.SemiBold) }
    }
}
