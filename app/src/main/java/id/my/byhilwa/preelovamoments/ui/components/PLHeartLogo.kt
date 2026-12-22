package id.my.byhilwa.preelovamoments.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import id.my.byhilwa.preelovamoments.R

@Composable
fun PLHeartLogo(
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = R.drawable.mylogo),
        contentDescription = "Custom Logo",
        modifier = modifier
    )
}
