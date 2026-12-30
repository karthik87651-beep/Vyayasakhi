# Vyaya

*Vyaya* (Sanskrit for "expense") is a calm, minimalist personal expense tracker for Android built with **Kotlin** and **Jetpack Compose**. It stores all data privately on your device with no login, cloud sync, or backend required.

## Highlights

- **Dashboard**: Total balance hero card with animated currency count-up, monthly Income / Expenses / Savings summaries, interactive spending-by-category donut chart, 6-month income vs. expenses bar chart, and the 5 most recent entries.
- **Transactions**: Full ledger grouped by date with live search, type/category/date-range filters, sorting (newest, oldest, highest, lowest), editing, and delete confirmation.
- **Add / Edit Entry**: Clean bottom-sheet modal with a large amount input, expense/income toggle, category picker, date picker, optional note, and input validation.
- **Custom Categories**: Includes 11 default categories (*Food, Transport, Shopping, Bills, Health, Entertainment, Education, Travel, Rent, Salary, Other*) plus the ability to create and remove custom categories with pastel colors and icons.
- **Budgets**: Monthly spending ceilings per category with animated color-shifting progress bars and gentle warnings starting at 80%.
- **Insights**: Average daily spend, savings rate, month-over-month comparisons, and top spending categories.
- **Settings**: Multi-currency formatting (default **INR ₹**), Light / Dark / System theme modes, CSV export via Android's Storage Access Framework (no storage permissions needed), one-click sample data removal, and clear-all-data confirmation.
- **Adaptive Layout**: Bottom navigation bar with floating action button on phones, and a slim left sidebar navigation layout on tablets and wide screens.
- **Month Switcher**: Browse any past or upcoming month across Dashboard, Transactions, Budgets, and Insights.

## Design Direction

- **Palette**: Warm off-white canvas (`#FAF8F5`), crisp white cards, deep ink text (`#1F2430`), deep emerald accent (`#1F6F5C`), green for income, and soft terracotta (`#C8553D`) for expenses—paired with a matching deep charcoal dark theme (`#141619`).
- **Typography**: Locally bundled **Playfair Display** for the logo and display headings, paired with **Inter** for UI copy and figures.
- **Motion**: Subtle, quick transitions for screen switching, number count-ups, donut/bar chart animations, and budget progress bars.

## Tech Stack

- **Language & UI**: Kotlin, Jetpack Compose, Material Design 3
- **Architecture**: MVVM (`ViewModel`, `StateFlow`, `collectAsStateWithLifecycle`) + Repository pattern
- **Local Persistence**: Room Database (transactions, categories, budgets) & Jetpack DataStore Preferences (currency, theme, first-launch seed flag)
- **Charts**: Custom animated Jetpack Compose `Canvas` donut and grouped bar charts
- **Compatibility**: `minSdk 24` • `targetSdk 37` • `compileSdk 37`

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # Edge-to-edge host & adaptive navigation shells
├── data/
│   ├── local/
│   │   ├── Entities.kt              # Room entities (Category, Transaction, Budget)
│   │   ├── Daos.kt                  # Reactive Flow DAOs & suspend CRUD operations
│   │   ├── VyayaDatabase.kt         # Room database singleton
│   │   └── SampleData.kt            # Default categories, starter budgets & 6-month samples
│   ├── model/Models.kt              # Domain enums, currency options, MonthYear helper
│   ├── preferences/
│   │   └── PreferencesRepository.kt # DataStore for currency, theme & seed status
│   └── repository/
│       └── VyayaRepository.kt       # Data coordination & CSV export builder
└── ui/
    ├── VyayaViewModel.kt            # Combined UI state & user actions
    ├── components/                  # Cards, charts, logo, month switcher & modals
    ├── screens/                     # Dashboard, Transactions, Budgets, Insights, Settings
    ├── theme/                       # Light/dark colors, Playfair/Inter typography, shapes
    └── util/Formatters.kt           # Locale-aware currency & date formatting
```

## Getting Started

1. Clone the repository:
   ```bash
   git clone <your-repo-url>
   cd <your-repo-folder>
   ```
2. Open the project in **Android Studio** (with AGP 9.1+ and JDK 11+).
3. Let Gradle sync dependencies.
4. Run the **app** configuration on an Android emulator or physical device (API 24+).

### Build from the command line

```bash
./gradlew :app:assembleDebug
```

## Privacy & Sample Data

On first launch, Vyaya preloads a small set of realistic 6-month sample transactions and starter budgets so every screen is easy to explore. You can remove the sample entries in one tap from the Dashboard banner or from **Settings → Remove sample data**. All entries stay strictly on the device unless you explicitly export them to CSV.

## License

This project is available for personal use and customization.
