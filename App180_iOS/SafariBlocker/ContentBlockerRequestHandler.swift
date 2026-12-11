import Foundation
import SafariServices
import os

class ContentBlockerRequestHandler: NSObject, NSExtensionRequestHandling {

    func beginRequest(with context: NSExtensionContext) {
        // En iOS, Safari Content Blocker lee un archivo JSON (blockerList.json) 
        // con las reglas de bloqueo (ej. bloquear dominios pornográficos).
        // Este archivo puede ser actualizado dinámicamente por la app principal descargando
        // las listas desde Firebase.
        
        guard let attachment = NSItemProvider(contentsOf: Bundle.main.url(forResource: "blockerList", withExtension: "json")) else {
            let logger = OSLog(subsystem: "com.legacy.app180.SafariBlocker", category: "Blocking")
            os_log("Error: No se pudo cargar blockerList.json", log: logger, type: .error)
            return
        }
        
        let item = NSExtensionItem()
        item.attachments = [attachment]
        
        context.completeRequest(returningItems: [item], completionHandler: nil)
    }
}
