package com.alpriest.energystats.ui.summary

import com.google.gson.annotations.SerializedName

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.alpriest.energystats.R
import com.alpriest.energystats.preview.FakeConfigManager
import com.alpriest.energystats.shared.models.SummaryDateRange
import com.alpriest.energystats.shared.config.ConfigManaging
import com.alpriest.energystats.ui.helpers.MonthPicker
import com.alpriest.energystats.ui.helpers.YearPicker
import com.alpriest.energystats.shared.models.ColorThemeMode
import com.alpriest.energystats.ui.settings.ContentWithBottomButtonPair
import com.alpriest.energystats.ui.settings.SettingsCheckbox
import com.alpriest.energystats.ui.settings.SettingsPage
import com.alpriest.energystats.ui.theme.EnergyStatsTheme
import java.time.LocalDate

data class SummaryDateRangeSerialised(
    @field:SerializedName("automatic") var automatic: Boolean,
    @field:SerializedName("from") var from: MonthYear?,
    @field:SerializedName("to") var to: MonthYear?
)

data class MonthYear(
    @field:SerializedName("month") val month: Int,
    @field:SerializedName("year") val year: Int
)

data class EditSummaryViewData(
    val automatic: Boolean,
    val fromYear: Int,
    val fromMonth: Int,
    val toYear: Int,
    val toMonth: Int
)

class EditSummaryView(
    private val configManager: ConfigManaging,
    private val navController: NavHostController,
    private val onChange: (SummaryDateRange) -> Unit
) {
    @Composable
    fun Content(
        viewModel: EditSummaryViewModel = viewModel(
            factory = EditSummaryViewModelFactory(
                configManager,
                onChange
            )
        ),
    ) {
        val viewData = viewModel.viewDataStream.collectAsStateWithLifecycle().value
        val dirtyState = viewModel.dirtyState.collectAsStateWithLifecycle().value

        val textColor = if (viewData.automatic) {
            MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)
        } else {
            MaterialTheme.colorScheme.onBackground
        }

        ContentWithBottomButtonPair(
            navController,
            onConfirm = {
                navController.popBackStack()
                viewModel.save()
            },
            dirtyStateFlow = viewModel.dirtyState,
            content = { innerModifier ->
                SettingsPage(innerModifier) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        SettingsCheckbox(
                            title = stringResource(R.string.automatic),
                            state = mutableStateOf(viewData.automatic),
                            onUpdate = { viewModel.didChangeAutomatic(it) }
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "From",
                                modifier = Modifier.weight(1f),
                                color = textColor
                            )

                            MonthPicker(month = viewData.fromMonth, onPrimary = false, enabled = !viewData.automatic) { viewModel.didChangeFromMonth(it) }
                            YearPicker(year = viewData.fromYear, onPrimary = false, enabled = !viewData.automatic) { viewModel.didChangeFromYear(it) }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "To",
                                modifier = Modifier.weight(1f),
                                color = textColor
                            )

                            MonthPicker(month = viewData.toMonth, onPrimary = false, enabled = !viewData.automatic) { viewModel.didChangeToMonth(it) }
                            YearPicker(year = viewData.toYear, onPrimary = false, enabled = !viewData.automatic) { viewModel.didChangeToYear(it) }
                        }
                    }
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EditSummaryViewPreview() {
    EnergyStatsTheme(colorThemeMode = ColorThemeMode.Light) {
        EditSummaryView(
            FakeConfigManager(),
            navController = NavHostController(LocalContext.current),
            { }
        ).Content(previewEditSummaryViewModel)
    }
}