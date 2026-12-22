package id.my.byhilwa.preelovamoments.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CloudCream),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(
                        Brush.verticalGradient(listOf(SunsetPink, SoftPeach, LavenderSky)),
                        RoundedCornerShape(30.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                PLHeartLogo(modifier = Modifier.size(70.dp))
            }
            Spacer(Modifier.height(24.dp))
            Text(
                "Preelova Moments",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = SunsetBrown,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Capturing your cherished memories",
                fontSize = 14.sp,
                color = MutedBrown,
                textAlign = TextAlign.Center
            )
        }
    }
}
