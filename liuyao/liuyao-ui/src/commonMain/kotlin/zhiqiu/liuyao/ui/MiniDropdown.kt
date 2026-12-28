package zhiqiu.liuyao.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import zhiqiu.app.destiny.oinkcompat.DropdownMenu
import zhiqiu.app.destiny.oinkcompat.DropdownMenuItem
import zhiqiu.app.destiny.oinkcompat.Text

/** 紧凑下拉框：结果页题头改占类用。 */
@Composable
internal fun MiniDropdown(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        Row(
            modifier = Modifier
                .clickable { expanded = true }
                .border(1.dp, PanLine, RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                selected,
                color = PanInk,
                fontSize = 13.sp,
                maxLines = 1,
                modifier = Modifier.weight(1f, fill = false),
            )
            Text(" ▾", color = PanMuted, fontSize = 11.sp)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(PanCardBg),
        ) {
            options.forEach { o ->
                DropdownMenuItem(
                    text = { Text(o, fontSize = 13.sp, color = PanInk) },
                    onClick = {
                        onSelect(o)
                        expanded = false
                    },
                )
            }
        }
    }
}
