package com.alpriest.energystats.ui.flow

import com.alpriest.energystats.shared.config.ConfigManaging
import com.alpriest.energystats.shared.models.AppSettings
import com.alpriest.energystats.shared.network.Networking
import com.alpriest.energystats.ui.flow.home.LoadedPowerFlowViewModel
import com.alpriest.energystats.ui.login.UserManaging
import com.alpriest.energystats.ui.settings.inverter.schedule.templates.TemplateStoring
import kotlinx.coroutines.flow.StateFlow

fun LoadedLatestDataAsListView(
    viewModel: PowerFlowTabViewModel,
    configManager: ConfigManaging,
    loadedPowerFlowViewModel: LoadedPowerFlowViewModel,
    appSettingsStream: StateFlow<AppSettings>,
    network: Networking,
    userManager: UserManaging,
    templateStore: TemplateStoring
) {
}