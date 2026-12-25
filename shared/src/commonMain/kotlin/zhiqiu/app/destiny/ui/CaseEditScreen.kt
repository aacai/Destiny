package zhiqiu.app.destiny.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import zhiqiu.app.destiny.oinkcompat.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import zhiqiu.app.destiny.i18n.AppStrings
import zhiqiu.app.destiny.profile.CaseType
import zhiqiu.app.destiny.profile.Profile
import zhiqiu.app.destiny.ui.components.DestinyInputField
import zhiqiu.app.destiny.ui.components.DestinyPrimaryButton
import zhiqiu.app.destiny.ui.components.DestinyTopBar
import zhiqiu.app.destiny.ui.theme.DestinyTheme

/** 占卜案例的通用编辑页：改名称、占问与备注，一次性保存。 */
@Composable
fun CaseEditScreen(
    profile: Profile,
    question: String,
    onBack: () -> Unit,
    onSave: (name: String, question: String, note: String) -> Unit,
) {
    var name by remember(profile.id) { mutableStateOf(profile.name) }
    var questionDraft by remember(profile.id) { mutableStateOf(question) }
    var note by remember(profile.id) { mutableStateOf(profile.note) }

    Column(modifier = Modifier.fillMaxSize().background(DestinyTheme.page)) {
        DestinyTopBar(
            title = "${AppStrings.edit} · ${CaseType.label(profile.caseType)}",
            navigationIcon = { IosBackButton(onClick = onBack) },
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            Text(AppStrings.caseName, color = DestinyTheme.muted, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            DestinyInputField(value = name, onValueChange = { name = it }, singleLine = true)

            Spacer(Modifier.height(16.dp))
            Text(AppStrings.question, color = DestinyTheme.muted, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            DestinyInputField(value = questionDraft, onValueChange = { questionDraft = it }, singleLine = true)

            Spacer(Modifier.height(16.dp))
            Text(AppStrings.note, color = DestinyTheme.muted, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            DestinyInputField(
                value = note,
                onValueChange = { note = it },
                singleLine = false,
                modifier = Modifier.heightIn(min = 220.dp),
            )

            Spacer(Modifier.height(24.dp))
            DestinyPrimaryButton(
                text = AppStrings.save,
                modifier = Modifier.fillMaxWidth(),
                onClick = { onSave(name, questionDraft, note) },
            )
            Spacer(Modifier.height(32.dp))
        }
    }
}
