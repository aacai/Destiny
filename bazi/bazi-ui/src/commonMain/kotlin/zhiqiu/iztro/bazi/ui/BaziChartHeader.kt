package zhiqiu.iztro.bazi.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import zhiqiu.app.destiny.oinkcompat.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BaziChartHeader(
    solarLabel: String,
    termLabel: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Text(text = solarLabel, color = WuXingColors.Muted, fontSize = 13.sp, lineHeight = 15.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = termLabel, color = WuXingColors.Muted, fontSize = 12.sp, lineHeight = 14.sp)
    }
}
