import SwiftUI

/// Configuracoes: lista agrupada nativa (perfil, preferencias, sobre). Tudo fica no aparelho.
struct SettingsView: View {
    @Environment(\.dismiss) private var dismiss
    @AppStorage("profileName") private var name = ""
    /// Tipo de objeto com que a Captura abre (KindRules.options).
    @AppStorage("defaultKind") private var defaultKind = KindRules.object
    @AppStorage("showDaily") private var showDaily = true
    /// Teste de escaneamento 3D (Object Capture): desligado por padrao; ligado, aparece a linha que abre a tela de teste.
    @AppStorage("scan3dTest") private var scanTest = false

    private var version: String { Bundle.main.object(forInfoDictionaryKey: "CFBundleShortVersionString") as? String ?? "" }

    private func sectionTitle(_ key: LocalizedStringKey) -> some View {
        Text(key).font(.system(size: 13)).foregroundStyle(SuuviColor.textMuted)
    }

    var body: some View {
        VStack(spacing: 0) {
            BackBar(title: "settings.title", onBack: { dismiss() })
                .padding(.horizontal, SuuviSpace.s5)
            List {
                Section {
                    HStack {
                        Text("settings.name")
                        TextField("settings.name.placeholder", text: $name)
                            .multilineTextAlignment(.trailing)
                            .foregroundStyle(SuuviColor.textMuted)
                            .submitLabel(.done)
                            .onSubmit { name = SettingsRules.normalizeName(name) }
                    }
                } header: { sectionTitle("settings.profile") }
                Section {
                    Picker("settings.kind", selection: Binding(get: { KindRules.option(defaultKind) }, set: { defaultKind = $0 })) {
                        ForEach(KindRules.options, id: \.self) { Text(LocalizedStringKey("kind." + $0)).tag($0) }
                    }
                    .tint(SuuviColor.textMuted)
                    Toggle("settings.daily", isOn: $showDaily).tint(SuuviColor.accent)
                        .onChange(of: showDaily) { Haptics.play(.select) }
                    HStack {
                        Text("settings.language")
                        Spacer()
                        Text("settings.language.value").foregroundStyle(SuuviColor.textMuted)
                    }
                } header: { sectionTitle("settings.preferences") }
                Section {
                    Toggle("settings.scan", isOn: $scanTest).tint(SuuviColor.accent)
                        .onChange(of: scanTest) { Haptics.play(.select) }
                    if scanTest {
                        NavigationLink(value: Route.scanTest) { Text("settings.scan.open") }
                    }
                } header: {
                    sectionTitle("settings.experimental")
                } footer: {
                    Text("settings.scan.footer").font(.system(size: 13)).foregroundStyle(SuuviColor.textMuted)
                }
                Section {
                    HStack {
                        Text("settings.version")
                        Spacer()
                        Text(version).foregroundStyle(SuuviColor.textMuted)
                    }
                    Text("settings.credits.icons").foregroundStyle(SuuviColor.textMuted)
                    Text("settings.credits.emoji").foregroundStyle(SuuviColor.textMuted)
                } header: {
                    sectionTitle("settings.about")
                } footer: {
                    Text("settings.privacy").font(.system(size: 13)).foregroundStyle(SuuviColor.textMuted)
                }
            }
            .listStyle(.insetGrouped)
            .scrollContentBackground(.hidden)
            .font(.system(size: 17))
            .foregroundStyle(SuuviColor.text)
        }
        .background(SuuviColor.canvas)
        .navigationBarBackButtonHidden(true)
    }
}
