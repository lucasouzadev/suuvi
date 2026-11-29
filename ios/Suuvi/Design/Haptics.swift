import UIKit

/// Tipos de resposta haptica do app (mapa em docs/HAPTICS.md). Um unico ponto de entrada.
enum Haptic {
    case tap          // toque leve: botoes de icone, linhas, chips, cartoes
    case select       // troca de selecao: alternadores, picker, toggle, reordenar
    case confirm      // acao concluida: criar, salvar, adicionar
    case destructive  // acao destrutiva: apagar, remover
}

enum Haptics {
    static func play(_ kind: Haptic) {
        switch kind {
        case .tap: UIImpactFeedbackGenerator(style: .light).impactOccurred()
        case .select: UISelectionFeedbackGenerator().selectionChanged()
        case .confirm: UINotificationFeedbackGenerator().notificationOccurred(.success)
        case .destructive: UINotificationFeedbackGenerator().notificationOccurred(.warning)
        }
    }

    /// Embrulha uma acao: toca o haptic e depois executa a acao.
    static func wrap(_ kind: Haptic = .tap, _ action: @escaping () -> Void) -> () -> Void {
        { play(kind); action() }
    }
}
