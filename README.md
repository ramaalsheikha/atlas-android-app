# Atlas Android

Android client for **Atlas** — the financial-identity and funding platform for Jordanian small businesses. Every web portal ships on mobile: Company, Bank, Government Fund, Funding Institution and Platform Admin. Jetpack Compose, MVVM + Hilt, Kotlin Coroutines/StateFlow.

> **Hackathon team project (JoPACC Fintech Rally 2026)** — Lead Developer: built the web and Android apps end to end.
> Team credit: the backend, AI services, and the document-extraction features were built together with my hackathon teammates.

Companion web app: [Atlas Web](https://github.com/ramaalsheikha/atlas-web) (live demo: https://atlas-web-2a4.pages.dev). The backend lives in a separate private team repository.

| Dashboard | Marketplace | Funding readiness |
|---|---|---|
| ![Dashboard](docs/screenshots/m-atlas-home.jpg) | ![Marketplace](docs/screenshots/m-atlas-marketplace.jpg) | ![Readiness](docs/screenshots/m-atlas-readiness.jpg) |

*All company names and figures in the screenshots are demo seed data.*

---

## Stack

| | |
|---|---|
| Language | Kotlin (Java 17 target) |
| UI | **Jetpack Compose** + Material 3 |
| Architecture | MVVM, Clean Architecture (data → domain → presentation) |
| DI | Dagger Hilt |
| Networking | Retrofit + OkHttp + Gson |
| Async | Coroutines + StateFlow (UDF) |
| Build | Gradle (Kotlin DSL, AGP 9.1.1) |

| | |
|---|---|
| `applicationId` / `namespace` | `com.atlas.app` |
| `minSdk` / `targetSdk` / `compileSdk` | 24 / 36 / 37 |
| Base URL (debug) | prod backend by default; override with `-PatlasBaseUrl=…` or `atlasBaseUrl` in `local.properties` |
| Base URL (release) | `https://atlas-backend-f5i0.onrender.com/` |

Scope: **all portals** — Company (SME), Bank, Government Fund, Funding Institution and Platform Admin. The signed-in role from the JWT selects the portal, its navigation bar and its start screen. Investor is disabled on every platform.

---

## Structure

```
com.atlas.app
  AtlasApp.kt          @HiltAndroidApp
  MainActivity.kt      single-activity host
  data/
    remote/AtlasApi.kt   Retrofit endpoints
    repository/          SafeApiCall + repositories
  di/NetworkModule.kt  Retrofit/OkHttp/auth interceptor (BuildConfig.BASE_URL)
  domain/              models + use cases
  presentation/        Compose screens + ViewModels, grouped by feature:
    auth dashboard financial esg carbon kyb marketplace opportunity
    applications readiness advisor profile notifications navigation theme common
    admin bank gov companies portal
```

Base URL is a `buildConfigField`. Release points at the deployed backend; debug does too unless overridden with `-PatlasBaseUrl=http://<host>:5269` or an `atlasBaseUrl` entry in `local.properties` (useful for a local API on a physical device).

---

## Screens

**Shared** — login · account type · signup (company / government / funding institution / bank) · marketplace · opportunity detail · deal room · profile · notifications.

**Company** — dashboard · financial identity · ESG · carbon · KYB · funding readiness · AI advisor · applications · confirmation.

**Bank** — dashboard (risk, status and score distributions) · programmes · application review · credit memo · portfolio · SME discovery.

**Government fund / funding institution** — dashboard · impact dashboard · programmes · programme builder · programme detail · application review.

**Platform admin** — platform overview · companies · company detail · application review · user management · audit log · verification centre · system monitor.

---

## Build & run

Open in Android Studio, or CLI:

```bash
# debug build against the live backend (works on emulator and physical devices)
./gradlew :app:installDebug

# debug build against a local backend
./gradlew :app:installDebug -PatlasBaseUrl=http://10.0.2.2:5269      # emulator
./gradlew :app:installDebug -PatlasBaseUrl=http://192.168.1.10:5269  # physical device on the same Wi-Fi

./gradlew :app:assembleRelease
```

Run a local backend on all interfaces (`dotnet run --urls http://0.0.0.0:5269`) when testing from a physical device.

If network calls stall on macOS, pass `-Dorg.gradle.jvmargs=-Djava.net.preferIPv4Stack=true`.

Sign in with any account; the JWT role decides which portal opens.

---

## Feature usage & how to test each

Run the backend, launch the debug app, then sign in with an account of the portal you want to test.

| Feature | Screen | How to test |
|---|---|---|
| **Auth** | Login / Signup | Register an SME, log in → token cached, lands on dashboard. Wrong password → error surfaced. |
| **Dashboard** | Dashboard | KPI cards (financial identity, funding readiness, ESG, carbon, verification, applications) load from `/api/companies/{id}/summary`. |
| **Financial Identity + AI** | Financial | Enter figures → deterministic scores; AI insight shows in the active language (EN/AR). |
| **ESG** | ESG | Indicative grade + Scope 1/2/3 estimate; run assessment for a confirmed grade. |
| **Carbon** | Carbon | Enter Scope 1/2/3 → total + history. |
| **KYB** | KYB | Upload required documents; progress reflects verified count. |
| **Readiness** | Funding Readiness | Category checklist from real profile/score/doc state. |
| **Marketplace + apply** | Marketplace → Opportunity | Browse opportunities, open detail, apply → application created. |
| **Applications** | Applications | List with live statuses; open one for detail. |
| **Matched / advisor** | AI Advisor | AI-written guidance from the SME's real scores (EN/AR). |
| **Notifications** | Notifications | Application status changes appear as notifications. |
| **Dark theme** | system/toggle | Material 3 light + dark render correctly. |
| **Bank portal** | Bank dashboard | Sign in as a bank → pending review count, risk/status/score distributions, portfolio and SME discovery. |
| **Application review** | Applications → detail | Filter by status, open an application, approve/reject/move to review, open the credit memo. |
| **Programmes** | Programmes | Create a programme through the 4-step builder, publish or close it, open its detail. |
| **Government portal** | Gov dashboard / Impact | Programme performance, governorate and sector breakdowns, impact KPIs and trends. |
| **Admin portal** | Platform overview | Platform KPIs, funding trends, companies, user management, verification queue decisions, system monitor. |
| **Org registration** | Account type → signup | Register a government fund, funding institution or bank; account lands in the admin verification queue. |

Tests: `./gradlew :app:testDebugUnitTest` (JUnit).

---

## Branding

Shares the Atlas identity, applied via the Compose theme (`presentation/theme`):

| Token | Hex | Role |
|---|---|---|
| Midnight Ink | `#0A0C10` | primary / dark surface |
| Warm Gold | `#C9A24B` | signature accent |
| Deep Emerald | `#0F5132` | finance / success |

Type: Space Grotesk (display/numbers) + Inter (UI) + IBM Plex Sans Arabic. Material 3 light + dark; full RTL in Arabic. Web screenshots: see the [Atlas Web README](https://github.com/ramaalsheikha/atlas-web#screenshots).

---

## Release checklist

- Real `applicationId` (`com.atlas.app`) — done.
- Release base URL points at the live backend — done.
- Remove cleartext traffic for release, add signing config + ProGuard before Play upload.

---

## Author

Rama Alsheikha — Lead Developer (web and Android).
