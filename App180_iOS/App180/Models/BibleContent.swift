import Foundation

struct RescueText: Identifiable {
    let id = UUID()
    let title: String
    let reference: String
    let passage: String
    let commentary: String
}

struct BibleContent {
    static let rescueTexts: [RescueText] = [
        RescueText(
            title: "La Tentación No Es Tu Identidad",
            reference: "1 Corintios 10:12-13 (NVI)",
            passage: "Por lo tanto, si alguien piensa que está firme, tenga cuidado de no caer. Ustedes no han sufrido ninguna tentación que no sea común al género humano. Pero Dios es fiel, y no permitirá que ustedes sean tentados más allá de lo que puedan aguantar. Más bien, cuando llegue la tentación, él les dará también una salida a fin de que puedan resistir.",
            commentary: "La lujuria intenta aislarte y convencerte de que eres el único luchando con esto, llenándote de vergüenza y distorsionando tu valor propio. Este pasaje te recuerda que la tentación es humana; no define quién eres. Dios es fiel y no te ha dejado solo. Ceder a la pornografía afecta tu cerebro y tu capacidad de tener intimidad real con otros, cambiándola por una fantasía. Pero Dios siempre provee una vía de escape. Tomar esa salida es un acto de adoración que protege tu mente, tus relaciones futuras y tu comunión con Él."
        ),
        RescueText(
            title: "Huye Para Ser Útil",
            reference: "2 Timoteo 2:20-22 (NVI)",
            passage: "En una casa grande no solo hay vasos de oro y de plata, sino también de madera y de barro, unos para los usos más nobles y otros para los usos más bajos. Si alguien se mantiene limpio de todo lo malo, será un vaso noble, santificado, útil para el Señor y preparado para toda obra buena. Huye de las malas pasiones de la juventud, y esmérate en seguir la justicia, la fe, el amor y la paz, junto con los que invocan al Señor con un corazón limpio.",
            commentary: "El pecado de la lujuria te lleva a 'cosificar' a las personas, viéndolas como instrumentos de consumo en lugar de seres humanos amados por Dios. Cuando consumes pornografía, te rebajas a usos 'bajos', afectando tu autoestima y tu propósito. Huir no es cobardía; es la estrategia divina. Al huir de la pantalla y perseguir la justicia en comunidad (con quienes invocan al Señor), restauras tu capacidad de amar de verdad, recuperas tu dignidad como un vaso noble, y te preparas para los grandes propósitos que Dios tiene para tu vida."
        ),
        RescueText(
            title: "El Antídoto en el Corazón",
            reference: "Salmo 119:9-11 (NVI)",
            passage: "¿Cómo puede el joven llevar una vida íntegra? Viviendo conforme a tu palabra. Yo te busco con todo el corazón; no dejes que me desvíe de tus mandamientos. En mi corazón atesoro tus dichos para no pecar contra ti.",
            commentary: "La pureza no se logra solo bloqueando pantallas (aunque ayuda), sino transformando el corazón. La lujuria se alimenta de vacíos emocionales y estrés, prometiendo un alivio que en realidad destruye tu alma y te aleja de Dios. Atesorar la Palabra de Dios llena esos vacíos con verdad eterna. Tu relación con Dios y tu percepción de ti mismo sanan cuando valoras más Sus promesas que el placer momentáneo. Hoy, decide que tu corazón es un tesoro reservado para Dios y para conexiones humanas reales, no para imágenes vacías."
        )
    ]
}
