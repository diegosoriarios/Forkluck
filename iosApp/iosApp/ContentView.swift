import SwiftUI
import ComposeApp

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        let url = Bundle.main.object(forInfoDictionaryKey: "SupabaseURL") as? String ?? ""
        let key = Bundle.main.object(forInfoDictionaryKey: "SupabaseAnonKey") as? String ?? ""
        let remoteValue = Bundle.main.object(forInfoDictionaryKey: "ForkluckRemoteRecipes") as? String ?? "NO"
        let remoteFlag = remoteValue.uppercased() == "YES"
        let version = Bundle.main.object(forInfoDictionaryKey: "CFBundleShortVersionString") as? String ?? ""
        let revenueCatKey = Bundle.main.object(forInfoDictionaryKey: "RevenueCatAPIKey") as? String ?? ""

        return MainViewControllerKt.MainViewController(
            supabaseUrl: url,
            supabaseAnonKey: key,
            useRemoteRecipes: remoteFlag,
            appVersion: version,
            revenueCatApiKey: revenueCatKey
        )
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

struct ContentView: View {
    var body: some View {
        ComposeView()
            .ignoresSafeArea(.keyboard)
    }
}
