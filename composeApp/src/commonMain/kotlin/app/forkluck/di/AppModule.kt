package app.forkluck.di

import app.forkluck.AppInfo
import app.forkluck.ui.cook.CookViewModel
import app.forkluck.ui.detail.DetailViewModel
import app.forkluck.ui.home.HomeRequestStore
import app.forkluck.ui.home.HomeViewModel
import app.forkluck.ui.onboarding.calorie.CalorieCeilingViewModel
import app.forkluck.ui.onboarding.diet.DietAllergiesViewModel
import app.forkluck.ui.onboarding.household.HouseholdSizeViewModel
import app.forkluck.ui.onboarding.reveal.RevealViewModel
import app.forkluck.ui.onboarding.time.TimeCeilingViewModel
import app.forkluck.ui.onboarding.welcome.WelcomeViewModel
import app.forkluck.ui.profile.ProfileViewModel
import app.forkluck.ui.results.ResultsViewModel
import app.forkluck.ui.root.RootViewModel
import app.forkluck.ui.subscription.SubscriptionViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * Application-wide Koin module. Layer modules live with their layer; this one only binds the
 * view models that drive the app shell.
 */
fun appModule(versionName: String): Module = module {
    single { AppInfo(versionName) }

    // One subscription authority for the whole app: Results raises paywalls, Profile reads status.
    single { SubscriptionViewModel(get()) }

    // Home records the question so Results can read the craving and fridge field together.
    single { HomeRequestStore() }

    viewModelOf(::RootViewModel)
    viewModelOf(::HomeViewModel)
    viewModel { params ->
        ResultsViewModel(
            craving = params.get(),
            requests = get(),
            recipes = get(),
            preferences = get(),
        )
    }
    viewModelOf(::DetailViewModel)
    viewModelOf(::CookViewModel)
    viewModelOf(::WelcomeViewModel)
    viewModelOf(::CalorieCeilingViewModel)
    viewModelOf(::TimeCeilingViewModel)
    viewModelOf(::DietAllergiesViewModel)
    viewModelOf(::HouseholdSizeViewModel)
    viewModelOf(::RevealViewModel)
    viewModelOf(::ProfileViewModel)
}
