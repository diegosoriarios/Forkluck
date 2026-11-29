package app.forkluck.di

import app.forkluck.AppInfo
import app.forkluck.ui.cook.CookViewModel
import app.forkluck.ui.decide.DecideViewModel
import app.forkluck.ui.detail.DetailViewModel
import app.forkluck.ui.onboarding.calorie.CalorieCeilingViewModel
import app.forkluck.ui.onboarding.diet.DietAllergiesViewModel
import app.forkluck.ui.onboarding.household.HouseholdSizeViewModel
import app.forkluck.ui.onboarding.reveal.RevealViewModel
import app.forkluck.ui.onboarding.time.TimeCeilingViewModel
import app.forkluck.ui.onboarding.welcome.WelcomeViewModel
import app.forkluck.ui.root.RootViewModel
import app.forkluck.ui.settings.SettingsViewModel
import app.forkluck.ui.subscription.SubscriptionViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * Application-wide Koin module. Layer modules live with their layer; this one only binds the
 * view models that drive the app shell.
 */
fun appModule(versionName: String): Module = module {
    single { AppInfo(versionName) }

    // One subscription authority for the whole app: Decide raises paywalls, Settings reads status.
    single { SubscriptionViewModel(get()) }

    viewModelOf(::RootViewModel)
    viewModelOf(::DecideViewModel)
    viewModelOf(::DetailViewModel)
    viewModelOf(::CookViewModel)
    viewModelOf(::WelcomeViewModel)
    viewModelOf(::CalorieCeilingViewModel)
    viewModelOf(::TimeCeilingViewModel)
    viewModelOf(::DietAllergiesViewModel)
    viewModelOf(::HouseholdSizeViewModel)
    viewModelOf(::RevealViewModel)
    viewModelOf(::SettingsViewModel)
}
