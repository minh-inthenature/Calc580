package com.calc580.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.calc580.core.settings.CalculatorSettings
import com.calc580.core.settings.Language

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    settings: CalculatorSettings,
    hasResult: Boolean,
    hasHistory: Boolean,
    onContrastChanged: (Float) -> Unit,
    onHapticsChanged: (Boolean) -> Unit,
    onKeySoundChanged: (Boolean) -> Unit,
    onKeepAwakeChanged: (Boolean) -> Unit,
    onLanguageChanged: (Language) -> Unit,
    onEnlargedKeypadChanged: (Boolean) -> Unit,
    onCopyResult: () -> Unit,
    onExportHistory: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = settings.text("Calc580 App Settings", "Cài đặt ứng dụng Calc580"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(settings.text("Language", "Ngôn ngữ"))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = settings.language == Language.VI, onClick = { onLanguageChanged(Language.VI) }, label = { Text("Tiếng Việt") })
                    FilterChip(selected = settings.language == Language.EN, onClick = { onLanguageChanged(Language.EN) }, label = { Text("English") })
                }
            }

            Column {
                Text(settings.text("LCD Contrast (${(settings.normalizedContrast * 100).toInt()}%)", "Độ tương phản LCD (${(settings.normalizedContrast * 100).toInt()}%)"))
                Slider(value = settings.normalizedContrast, onValueChange = onContrastChanged, valueRange = 0.25f..1.0f)
            }

            SettingToggleRow(settings.text("Haptic Feedback", "Rung phím"), settings.hapticEnabled, onHapticsChanged)
            SettingToggleRow(settings.text("Key Sound", "Âm thanh phím"), settings.keySoundEnabled, onKeySoundChanged)
            SettingToggleRow(settings.text("Keep Screen Awake", "Giữ sáng màn hình"), settings.keepScreenAwake, onKeepAwakeChanged)
            SettingToggleRow(settings.text("Enlarged Keypad", "Bàn phím phóng to"), settings.enlargedKeypad, onEnlargedKeypadChanged)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(onClick = onCopyResult, enabled = hasResult, modifier = Modifier.weight(1f)) {
                    Text(settings.text("Copy Result", "Sao chép KQ"))
                }
                OutlinedButton(onClick = onExportHistory, enabled = hasHistory, modifier = Modifier.weight(1f)) {
                    Text(settings.text("Export History", "Xuất lịch sử"))
                }
            }

            HorizontalDivider()

            Text(
                text = settings.text(
                    "Calc580 v1.0.0 — Offline scientific calculator simulator. Independent project; not affiliated with Casio. Zero internet permissions, zero analytics, zero ads.",
                    "Calc580 v1.0.0 — Trình mô phỏng máy tính khoa học ngoại tuyến. Dự án độc lập, không phải sản phẩm chính thức của Casio. Không quyền mạng, không quảng cáo, không theo dõi.",
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 14.dp),
            )
        }
    }
}

@Composable
private fun SettingToggleRow(label: String, checked: Boolean, onChanged: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label)
        Switch(checked = checked, onCheckedChange = onChanged)
    }
}
