import Foundation
import FoundationModels

let model = SystemLanguageModel.default
switch model.availability {
case .available:
    print("AVAILABLE — the on-device model is usable on this machine")
case .unavailable(let reason):
    print("UNAVAILABLE — \(reason)")
@unknown default:
    print("UNAVAILABLE — unknown case")
}
print("isAvailable = \(model.isAvailable)")
