import Foundation
import StoreKit

@MainActor
class StoreKitManager: ObservableObject {
    @Published var isSubscribed: Bool = false
    @Published var subscriptions: [Product] = []
    @Published var isLoading: Bool = false
    
    // Product IDs (configurados en App Store Connect)
    private let productIDs = [
        "com.legacy.app180.monthly",
        "com.legacy.app180.yearly"
    ]
    
    private var updateListenerTask: Task<Void, Error>? = nil
    
    init() {
        updateListenerTask = listenForTransactions()
        Task {
            await requestProducts()
            await updateSubscriptionStatus()
        }
    }
    
    deinit {
        updateListenerTask?.cancel()
    }
    
    func requestProducts() async {
        isLoading = true
        do {
            self.subscriptions = try await Product.products(for: productIDs)
            self.isLoading = false
        } catch {
            print("Failed product request from the App Store: \(error)")
            self.isLoading = false
        }
    }
    
    func purchase(_ product: Product) async -> Bool {
        isLoading = true
        do {
            let result = try await product.purchase()
            switch result {
            case .success(let verification):
                let transaction = try checkVerified(verification)
                await updateSubscriptionStatus()
                await transaction.finish()
                isLoading = false
                return true
            case .userCancelled, .pending:
                isLoading = false
                return false
            @unknown default:
                isLoading = false
                return false
            }
        } catch {
            print("Failed purchase: \(error)")
            isLoading = false
            return false
        }
    }
    
    func updateSubscriptionStatus() async {
        var hasActiveSub = false
        for await result in Transaction.currentEntitlements {
            do {
                let transaction = try checkVerified(result)
                if transaction.revocationDate == nil {
                    hasActiveSub = true
                }
            } catch {
                print("Failed verification: \(error)")
            }
        }
        self.isSubscribed = hasActiveSub
    }
    
    private func checkVerified<T>(_ result: VerificationResult<T>) throws -> T {
        switch result {
        case .unverified:
            throw StoreKitError.unknown
        case .verified(let safe):
            return safe
        }
    }
    
    private func listenForTransactions() -> Task<Void, Error> {
        return Task.detached {
            for await result in Transaction.updates {
                do {
                    let transaction = try await self.checkVerified(result)
                    await self.updateSubscriptionStatus()
                    await transaction.finish()
                } catch {
                    print("Transaction failed verification: \(error)")
                }
            }
        }
    }
}
