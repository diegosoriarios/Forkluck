package app.forkluck.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import app.forkluck.core.designsystem.theme.ForkluckTheme
import app.forkluck.core.designsystem.token.ForkluckMode
import app.forkluck.ui.cook.CookScreen
import app.forkluck.ui.detail.DetailScreen
import app.forkluck.ui.home.HomeScreen
import app.forkluck.ui.onboarding.calorie.CalorieCeilingScreen
import app.forkluck.ui.onboarding.diet.DietAllergiesScreen
import app.forkluck.ui.onboarding.household.HouseholdSizeScreen
import app.forkluck.ui.onboarding.reveal.RevealScreen
import app.forkluck.ui.onboarding.time.TimeCeilingScreen
import app.forkluck.ui.onboarding.welcome.WelcomeScreen
import app.forkluck.ui.profile.ProfileScreen
import app.forkluck.ui.results.ResultsScreen

/**
 * The whole navigation graph. Mode transitions use the DESIGN.md motion token (220ms, ease-out)
 * as a restrained cross-fade; the theme itself is switched per destination by [ModeTheme].
 */
@Composable
fun ForkluckNavHost(
    startDestination: ForkluckRoute,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val motion = ForkluckTheme.motion
    val enterSpec = tween<Float>(durationMillis = motion.durationModeMillis, easing = motion.easeOut)
    val exitSpec = tween<Float>(durationMillis = motion.durationModeMillis, easing = motion.easeOut)

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = { fadeIn(animationSpec = enterSpec) },
        exitTransition = { fadeOut(animationSpec = exitSpec) },
        popEnterTransition = { fadeIn(animationSpec = enterSpec) },
        popExitTransition = { fadeOut(animationSpec = exitSpec) },
    ) {
        composable<OnboardingWelcomeRoute> {
            ModeTheme(ForkluckMode.Decide) {
                WelcomeScreen(
                    onContinue = {
                        navController.navigate(OnboardingCalorieRoute) {
                            launchSingleTop = true
                        }
                    },
                )
            }
        }

        composable<OnboardingCalorieRoute> {
            ModeTheme(ForkluckMode.Decide) {
                CalorieCeilingScreen(
                    onContinue = {
                        navController.navigate(OnboardingTimeRoute) {
                            launchSingleTop = true
                        }
                    },
                )
            }
        }

        composable<OnboardingTimeRoute> {
            ModeTheme(ForkluckMode.Decide) {
                TimeCeilingScreen(
                    onContinue = {
                        navController.navigate(OnboardingDietRoute) {
                            launchSingleTop = true
                        }
                    },
                )
            }
        }

        composable<OnboardingDietRoute> {
            ModeTheme(ForkluckMode.Decide) {
                DietAllergiesScreen(
                    onContinue = {
                        navController.navigate(OnboardingHouseholdRoute) {
                            launchSingleTop = true
                        }
                    },
                )
            }
        }

        composable<OnboardingHouseholdRoute> {
            ModeTheme(ForkluckMode.Decide) {
                HouseholdSizeScreen(
                    onContinue = {
                        navController.navigate(OnboardingRevealRoute) {
                            launchSingleTop = true
                        }
                    },
                )
            }
        }

        composable<OnboardingRevealRoute> {
            ModeTheme(ForkluckMode.Decide) {
                RevealScreen(
                    onFinished = {
                        navController.navigate(HomeRoute) {
                            popUpTo(OnboardingWelcomeRoute) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                )
            }
        }

        composable<HomeRoute> {
            ModeTheme(ForkluckMode.Decide) {
                HomeScreen(
                    onOpenProfile = {
                        navController.navigate(ProfileRoute) {
                            launchSingleTop = true
                        }
                    },
                    onSearch = { craving ->
                        navController.navigate(ResultsRoute(craving)) {
                            launchSingleTop = true
                        }
                    },
                )
            }
        }

        composable<ResultsRoute> { entry ->
            val route = entry.toRoute<ResultsRoute>()
            ModeTheme(ForkluckMode.Decide) {
                ResultsScreen(
                    craving = route.craving,
                    onBack = { navController.popBackStack() },
                    onOpenDetail = { variantId ->
                        navController.navigate(DetailRoute(variantId)) {
                            launchSingleTop = true
                        }
                    },
                )
            }
        }

        composable<DetailRoute> { entry ->
            val route = entry.toRoute<DetailRoute>()
            ModeTheme(ForkluckMode.Detail) {
                DetailScreen(
                    variantId = route.variantId,
                    onStartCooking = {
                        navController.navigate(CookRoute(route.variantId)) {
                            launchSingleTop = true
                        }
                    },
                    onBack = { navController.popBackStack() },
                )
            }
        }

        composable<CookRoute> { entry ->
            val route = entry.toRoute<CookRoute>()
            ModeTheme(ForkluckMode.Cook) {
                CookScreen(
                    variantId = route.variantId,
                    onExit = { navController.popBackStack() },
                )
            }
        }

        composable<ProfileRoute> {
            ModeTheme(ForkluckMode.Decide) {
                ProfileScreen(
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}
