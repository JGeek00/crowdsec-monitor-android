# Technical specification

## Request

En el modal que aparece con el error de conexión en la app de Android cuando añades un servidor quiero que añadas un desplegable donde se muestre el mensaje de error concreto que ha tirado el catch

Route quick.

## Findings

F1 · Code: Android module crowdsec-monitor-android. The add-server connection error modal is the AlertDialog at the end of ConnectionForm.kt (ui/components/connectionForm/ConnectionForm.kt), shown when viewModel.connectionErrorAlert is true; its text is only the friendly mapped connectionErrorMessage. F2 · Code: ConnectionFormViewModel.connect() catches HttpClientException and maps it to a friendly string (Unauthorized/InvalidConnectionValues/HttpErrorWithMessage/HttpError/DecodingError/else), discarding the concrete exception; the generic catch is catch (_: Exception) and also discards it. NetworkError and DecodingError carry message=null with the real failure as cause (data/models/NetworkModels.kt, data/api/CrowdSecApiClient.kt maps IOException->NetworkError and SerializationException->DecodingError), so the concrete message lives in the cause chain and must be unwrapped, not just e.message. F3 · Patterns in project: AnimatedVisibility is already used for expandable UI (CheckDomainReachableScreen, BlocklistDetailsScreen); strings for the dialog live in values/strings.xml plus values-es and values-de; unit tests for connect() already exist in ConnectionFormViewModelConnectTest using MockWebServer (401, 500, invalid body, port 1).

## Acceptance criteria

- **S1** When connect() fails, ConnectionFormViewModel.connectionErrorDetail contains the concrete exception thrown by the catch, unwrapped through the cause chain: a 401 yields detail containing 'Unauthorized', a refused connection (port 1) yields detail containing the underlying connect failure message/class, and an undecodable 200 body yields detail containing the SerializationException entry. The friendly connectionErrorMessage mapping is unchanged.

- **S2** The connection-error AlertDialog shows the friendly message plus a collapsed-by-default expandable 'Show details' control (with 'Hide details' when expanded); expanding reveals the concrete detail text (selectable, scroll-capped) and collapsing hides it. The control only appears when the detail is non-blank.

- **S3** Existing behavior preserved: successful connect shows no alert and leaves connectionErrorDetail blank; reset() clears connectionErrorAlert and connectionErrorDetail; dismissing the dialog still only sets connectionErrorAlert=false.

## Design and implementation

D1 · S1/F1,F2 · Add connectionErrorDetail state to ConnectionFormViewModel, cleared at connect() start and in reset(). In both catch blocks (HttpClientException and generic Exception, now binding e) set connectionErrorDetail from a private Throwable helper that walks the cause chain cycle-safely and formats each entry as SimpleClassName plus ': message' when non-blank, subsequent entries prefixed 'Caused by: '. This surfaces the concrete thrown message for wrapped failures (NetworkError/DecodingError) and direct ones (Unauthorized, HttpError). Friendly connectionErrorMessage mapping stays unchanged. D2 · S2/F1,F3 · In the AlertDialog text slot, keep the friendly message, then if connectionErrorDetail is not blank show a TextButton 'Show/Hide details' with ExpandMore/ExpandLess icon toggling an AnimatedVisibility; when expanded show the detail in SelectionContainer Text (bodySmall) inside a heightIn(max=160.dp) verticalScroll box so long messages cannot overflow the dialog. Expanded state is local remember keyed by the detail so each new error starts collapsed. Add show_details/hide_details strings to values, values-es and values-de. D3 · S3/F2 · Success path and reset() clear detail along with the alert, so no stale detail from a previous attempt can appear.

## Test plan

### focus · test · S1, S3

    ./gradlew :app:cleanTestDebugUnitTest :app:testDebugUnitTest --tests '*ConnectionFormViewModelConnectTest'

Expected passing evidence: BUILD SUCCESSFUL.

Required report: {"format": "junit", "path": "app/build/test-results/testDebugUnitTest/TEST-*.xml", "cases": ["connect exposes concrete detail on unauthorized", "connect exposes concrete detail on network error", "connect exposes concrete detail on decoding error"]}

Expected failure before implementation: connectionErrorDetail|Unresolved reference|AssertionError.

### build · build · S2

    ./gradlew :app:assembleDebug

Expected passing evidence: BUILD SUCCESSFUL.

### suite · test · S1, S3

    ./gradlew :app:cleanTestDebugUnitTest :app:testDebugUnitTest

Expected passing evidence: BUILD SUCCESSFUL.

Required report: {"format": "junit", "path": "app/build/test-results/testDebugUnitTest/TEST-*.xml", "cases": ["connect exposes concrete detail on unauthorized", "connect exposes concrete detail on network error", "connect exposes concrete detail on decoding error"]}

TDD exception for S2 · UI expand/collapse not exercised on a device: no emulator or device is attached in this environment (adb devices is empty). Alternative evidence: assembleDebug compiles and links all locales, the ViewModel detail that feeds the expandable is proven by unit tests (S1), and acceptance inspects the integrated dialog code against S2.
