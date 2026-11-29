package app.forkluck.core.subscriptions

import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * The subscriptions layer's single Koin module. A blank key means "store not configured", which
 * keeps the rest of the app on the explicit unavailable service instead of failing at launch.
 */
fun subscriptionsModule(
    configuration: SubscriptionConfiguration = SubscriptionConfiguration(),
): Module = module {
    single<PurchaseService> {
        if (configuration.isConfigured) {
            createPurchaseService(configuration)
        } else {
            UnavailablePurchaseService()
        }
    }
}
