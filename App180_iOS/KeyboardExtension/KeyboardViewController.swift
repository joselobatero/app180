import UIKit
import os

class KeyboardViewController: UIInputViewController {

    @IBOutlet var nextKeyboardButton: UIButton!
    
    // Lista negra (En producción, esto se sincroniza vía App Groups con Firebase)
    let blacklistedWords = ["onlyfans", "pornhub", "xvideos", "nsfw", "bikini", "lencería", "sensual"]

    override func updateViewConstraints() {
        super.updateViewConstraints()
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        
        // Agregar botón para cambiar de teclado (Requisito de Apple)
        self.nextKeyboardButton = UIButton(type: .system)
        self.nextKeyboardButton.setTitle(NSLocalizedString("Next Keyboard", comment: "Title for 'Next Keyboard' button"), for: .normal)
        self.nextKeyboardButton.sizeToFit()
        self.nextKeyboardButton.translatesAutoresizingMaskIntoConstraints = false
        
        self.nextKeyboardButton.addTarget(self, action: #selector(handleInputModeList(from:with:)), for: .allTouchEvents)
        self.view.addSubview(self.nextKeyboardButton)
        
        self.nextKeyboardButton.leftAnchor.constraint(equalTo: self.view.leftAnchor).isActive = true
        self.nextKeyboardButton.bottomAnchor.constraint(equalTo: self.view.bottomAnchor).isActive = true
    }

    override func textDidChange(_ textInput: UITextInput?) {
        super.textDidChange(textInput)
        
        // 1. Obtener lo que el usuario está escribiendo o el contexto del campo de texto
        guard let contextBefore = textDocumentProxy.documentContextBeforeInput?.lowercased() else { return }
        
        // 2. Analizar el contexto en busca de palabras prohibidas o sugerentes
        for word in blacklistedWords {
            if contextBefore.contains(word) {
                // ¡Peligro detectado!
                triggerBlockMechanism(reason: word)
                
                // Borrar preventivamente la palabra peligrosa que escribieron
                for _ in 0..<word.count {
                    textDocumentProxy.deleteBackward()
                }
                break
            }
        }
    }
    
    private func triggerBlockMechanism(reason: String) {
        // En iOS, el teclado no puede lanzar la app principal directamente (restricción de Apple).
        // La estrategia de "Covenant Eyes" y similares es:
        // 1. Guardar el incidente en un UserDefaults compartido (App Group).
        // 2. Enviar una Notificación Local Crítica al usuario ("Toca aquí para iniciar tu bloqueo 180").
        
        let sharedDefaults = UserDefaults(suiteName: "group.com.example.app180")
        sharedDefaults?.set(true, forKey: "trigger_block")
        sharedDefaults?.set(reason, forKey: "block_reason")
        
        // Registrar en el log de Apple para depuración
        let logger = OSLog(subsystem: "com.example.app180.keyboard", category: "Monitoring")
        os_log("Palabra peligrosa detectada: %{public}@", log: logger, type: .fault, reason)
        
        // Aquí iría el código para disparar UNUserNotificationCenter (Notificación Local)
    }
}
