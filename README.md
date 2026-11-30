# Na Garantia

Aplicativo Android para controlar as garantias dos seus produtos. Você tira uma foto do produto, informa a data da compra e o tempo de garantia, e o app avisa antes de vencer.

Todos os dados ficam no aparelho. Não há login nem servidor.

## Funcionalidades

- Cadastro de produto com foto (câmera), nome, data da compra e tempo de garantia.
- Seletor de garantia: 3 meses, 6 meses, 1 ano (padrão), 3 anos, 5 anos ou personalizado (dias, meses e anos).
- Lista ordenada pelo vencimento mais próximo, com situação em cores: verde (vigente), laranja (30 dias ou menos) e vermelha (vencida).
- Notificação 30 dias, 7 dias e no dia do vencimento, verificada uma vez por dia.
- Exclusão de produtos.

## Tecnologias

| Área | Tecnologia |
|---|---|
| Linguagem | Kotlin 1.9 |
| Interface | Jetpack Compose, Material 3 |
| Banco local | Room (SQLite) |
| Avisos | WorkManager e notificações locais |
| Imagens | Coil |
| Fonte | Poppins (licença OFL) |

Versões: `minSdk` 26 (Android 8.0), `targetSdk` e `compileSdk` 34.

## Como compilar

Pré-requisitos:

- JDK 17
- Android SDK com `platforms;android-34` e `build-tools;34.0.0`
- Variáveis `JAVA_HOME` e `ANDROID_HOME` configuradas (ou um arquivo `local.properties`, veja abaixo)

1. Crie o arquivo `local.properties` na raiz com o caminho do SDK (o arquivo não é versionado):

   ```properties
   sdk.dir=C\:/Users/SEU_USUARIO/AppData/Local/Android/Sdk
   ```

2. Compile o APK de depuração:

   ```powershell
   .\gradlew.bat assembleDebug
   ```

   No Linux ou macOS use `./gradlew assembleDebug`.

3. O APK sai em `app/build/outputs/apk/debug/app-debug.apk`.

A primeira compilação baixa as dependências e leva alguns minutos.

## Como instalar no celular

Com depuração USB ativa e o aparelho conectado:

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

Também é possível copiar o APK para o celular e abri-lo pelo gerenciador de arquivos, permitindo a instalação de apps desconhecidos.

## Estrutura

```
app/src/main/java/com/nagarantia/
├── MainActivity.kt          # ponto de entrada e navegação entre telas
├── data/Warranty.kt         # entidade, DAO e banco Room
├── notify/ExpiryWorker.kt   # verificação diária e notificações
└── ui/
    ├── ListScreen.kt        # lista de garantias
    ├── AddScreen.kt         # cadastro com foto e seletor de prazo
    ├── WarrantyViewModel.kt
    └── theme/Theme.kt       # cores e tipografia
```

## Roadmap

- [ ] Leitura da nota fiscal: QR Code da NFC-e e OCR (Google ML Kit) para preencher data de compra e loja.
- [ ] Anexar a foto da nota fiscal ao produto.
- [ ] Editar um produto já cadastrado.
- [ ] Opções de prazo de 90 dias e 2 anos.

## Sobre os prazos de garantia

No Brasil, o Código de Defesa do Consumidor (art. 26) prevê garantia legal de 90 dias para produtos duráveis e 30 dias para não duráveis. A garantia contratual, dada pelo fabricante ou pela loja, soma-se a ela. Confira sempre o termo de garantia do seu produto.

## Licença

Distribuído sob a licença MIT. Veja o arquivo [LICENSE](LICENSE). A fonte Poppins é distribuída sob a SIL Open Font License.
