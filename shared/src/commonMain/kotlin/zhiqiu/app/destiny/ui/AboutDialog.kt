package zhiqiu.app.destiny.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import destiny.shared.generated.resources.Res
import destiny.shared.generated.resources.destiny_about_icon
import org.jetbrains.compose.resources.painterResource
import zhiqiu.app.destiny.i18n.AppStrings
import zhiqiu.app.destiny.oinkcompat.Text
import zhiqiu.app.destiny.ui.components.DestinyCardCorner
import zhiqiu.app.destiny.ui.components.DestinyDialogButtonSurface
import zhiqiu.app.destiny.ui.theme.DestinyTheme

@Composable
internal fun AboutDialog(onClose: () -> Unit) {
    val colors = DestinyTheme
    val shape = DestinyCardCorner
    Dialog(onDismissRequest = onClose) {
        Column(
            modifier = Modifier
                .widthIn(max = 340.dp)
                .clip(shape)
                .background(colors.card)
                .border(1.dp, colors.line, shape)
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(Res.drawable.destiny_about_icon),
                contentDescription = null,
                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(15.dp)),
            )
            Spacer(Modifier.height(14.dp))
            Text("Destiny", color = colors.ink, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text(
                AppStrings.t("about_description"),
                color = colors.muted,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            DestinyDialogButtonSurface(text = AppStrings.close, primary = true, onClick = onClose)
        }
    }
}
