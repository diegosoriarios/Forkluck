package app.forkluck.core.subscriptions

/**
 * iOS store integration is not wired in this build.
 *
 * The shared contract, entitlement state and paywall are platform-independent; only the SDK bridge
 * is missing. To finish it on macOS: add the RevenueCat iOS SDK (CocoaPods `RevenueCat`) to
 * `iosApp`, add the `purchases-kmp` dependency to `iosMain`, and replace this actual with the same
 * `awaitOfferings`/`awaitPurchase`/`awaitRestore` wrapper used on Android. Until then iOS reports
 * Free and every store action is Unavailable, which the paywall and Settings state explicitly.
 */
actual fun createPurchaseService(configuration: SubscriptionConfiguration): PurchaseService =
    UnavailablePurchaseService()
