# Technical specification

## Request

Un usuario reporta que no puede conectarse desde la app Android a la API, a pesar de que si llama al endpoint /status desde el navegador funciona bien, usa conexión HTTP con IP, puerto definido, nada en el path y sin autenticación. Mira a ver si el hecho de usar una conexión no segura o no usar autenticación puede jugar algún factor, porque por lo demás lo veo bien. -> Implementa el fix y ademas añade un mensaje diferente para cuando el error es de decodificacion

Route quick.

## Findings

F1 · crowdsec-monitor-api sends csLapi.lastSuccessfulSync as string|null (StatusSnapshot.model.ts; monitor-status-store.ts initialises it to null until first successful sync). Android declares ApiStatusResponseCSLapi.lastSuccessfulSync: String (non-null, no default) in ApiStatusResponse.kt:25. Reproduced in previous turn with a temporary unit test using HttpClient's Json{ignoreUnknownKeys; coerceInputValues=true}: JsonDecodingException 'Expected string literal but null literal was found at path: $.csLapi.lastSuccessfulSync'. coerceInputValues does not rescue null without a default. CrowdSecApiClient.checkApiStatus maps SerializationException to HttpClientException.DecodingError.
F2 · ConnectionFormViewModel.connect() catch(HttpClientException) maps Unauthorized/InvalidConnectionValues/HttpErrorWithMessage/HttpError explicitly; DecodingError falls to else -> R.string.connection_error_no_response, indistinguishable from network failure. Existing connection_error_* strings live in values/strings.xml, values-es/strings.xml, values-de/strings.xml.
F3 · grep in app/src/main shows no reader of lastSuccessfulSync (only the model declaration); test constructions pass a String named argument, assignable to String?. Widening to nullable is source-compatible for readers and existing constructions.
F4 · Previous investigation: cleartext HTTP is explicitly permitted (AndroidManifest usesCleartextTraffic=true + network_security_config cleartextTrafficPermitted=true, targetSdk 37) and no-auth works when server API_PASSWORD is unset (browser proof). Out of scope: no changes to auth, cleartext, networking or server code.
F5 · Pre-existing uncommitted change in RoundedCornersListTile.kt (removed @OptIn line) is unrelated third-party work; must not be touched or included in scope.

## Acceptance criteria

- **S1** Payload de GET /api/v1/status con csLapi.lastSuccessfulSync=null decodifica vía checkApiStatus: successful=true, codigo 200 y lastSuccessfulSync==null, en lugar de lanzar DecodingError.

- **S2** Cuando connect() recibe DecodingError (el servidor responde 200 pero el cuerpo no decodifica), connectionErrorMessage es el nuevo string connection_error_decoding y difiere de connection_error_no_response; el resto de mapeos de error no cambia.

- **S3** Sin regresiones: un payload con lastSuccessfulSync como string sigue decodificando (test existente) y la suite unitaria completa pasa.

## Design and implementation

D1 · S1/F1 · ApiStatusResponseCSLapi.lastSuccessfulSync becomes String? = null. Nothing else in the model changes; default also tolerates a missing key.
D2 · S2/F2 · Add new string resource connection_error_decoding to values (EN: 'The server responded, but its response could not be interpreted. Please make sure the server is running a version compatible with this app.'), values-es (ES: 'El servidor respondió, pero su respuesta no se pudo interpretar. Por favor, comprueba que el servidor ejecuta una versión compatible con esta app.') and values-de (DE: 'Der Server hat geantwortet, aber seine Antwort konnte nicht interpretiert werden. Bitte stelle sicher, dass auf dem Server eine mit dieser App kompatible Version läuft.'). In ConnectionFormViewModel.connect() add explicit branch is HttpClientException.DecodingError -> context.getString(R.string.connection_error_decoding) before the else. Other mappings unchanged.
D3 · S1/S2 · Tests at public interfaces. Add fixture apiStatusJsonWithNullLastSuccessfulSync alongside apiStatusJson in TestFixtures (lapiConnected=false, lastSuccessfulSync=null). Test 1 CrowdSecApiClientTest `checkApiStatus decodes null lastSuccessfulSync`: enqueue 200 with that fixture, assert successful, statusCode 200, assertNull(body.csLapi.lastSuccessfulSync). Test 2 ConnectionFormViewModelConnectTest `connect shows decoding message on invalid response`: build VM with a stubbed Context whose getString(connection_error_decoding) returns 'DECODING_ERROR_MESSAGE' and getString(connection_error_no_response) returns 'NO_RESPONSE_MESSAGE' (mockk every{}), enqueue 200 with a body whose csLapi has a wrong type so decoding fails, fill valid form fields against MockWebServer, assert connect()==false, connectionErrorAlert true, connectionErrorMessage=='DECODING_ERROR_MESSAGE'. Adding the string resources before writing Test 2 is allowed so the test compiles; RED must be the behavioural failure (DecodingError thrown / no-response message), never a compile error.

## Test plan

### focus · test · S1, S2

    ./gradlew :app:testDebugUnitTest --tests 'com.jgeek00.crowdsecmonitor.data.api.CrowdSecApiClientTest.checkApiStatus decodes null lastSuccessfulSync' --tests 'com.jgeek00.crowdsecmonitor.viewmodel.ConnectionFormViewModelConnectTest.connect shows decoding message on invalid response' --rerun-tasks

Expected passing evidence: BUILD SUCCESSFUL.

Required report: {"format": "junit", "path": "app/build/test-results/testDebugUnitTest/TEST-*.xml", "cases": ["com.jgeek00.crowdsecmonitor.data.api.CrowdSecApiClientTest.checkApiStatus decodes null lastSuccessfulSync", "com.jgeek00.crowdsecmonitor.viewmodel.ConnectionFormViewModelConnectTest.connect shows decoding message on invalid response"]}

Expected failure before implementation: (checkApiStatus decodes null lastSuccessfulSync FAILED|connect shows decoding message on invalid response FAILED).

### suite · test · S3

    ./gradlew :app:testDebugUnitTest --rerun-tasks

Expected passing evidence: BUILD SUCCESSFUL.

TDD exception for S3 · Comportamiento ya correcto en la base (payload con string decodifica; test existente 'checkApiStatus returns success'); no admite RED sin forzar un fallo artificial. Alternativa: suite completa testDebugUnitTest como guarda de regresion.
