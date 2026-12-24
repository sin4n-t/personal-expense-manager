# Personal Expense Manager

![Kotlin](https://img.shields.io/badge/Kotlin-Android-blue)
![Platform](https://img.shields.io/badge/Platform-Android-green)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-orange)
![Database](https://img.shields.io/badge/Database-Room-lightgrey)
![Version](https://img.shields.io/badge/Version-1.0.0-blue)

A modern personal finance management application developed for Android
using Kotlin, Jetpack Compose and Room Database.

This project was developed with the assistance of AI tools, including ChatGPT.

AI was used to support:
- Kotlin and Jetpack Compose code generation
- Application architecture and feature implementation
- Debugging and compilation error resolution
- UI/UX design and improvements
- Feature planning and development

I was responsible for defining the project requirements, testing the application, identifying issues, and directing its development and improvements.

The application is designed to help users understand their spending
habits, manage accounts, track financial goals and make more informed
purchasing decisions through a minimal, premium monochrome interface.

---

## Features

### Expense Tracking
- Record and categorize daily expenses.
- Track income and expenses.
- Mark expenses as essential or non-essential.
- Add notes to transactions.
- Rate purchases based on their personal value.

### Transaction History
- View previous transactions.
- Search and filter expenses.
- Edit transaction information.
- Delete transactions with confirmation.
- Review individual transaction details.

### Account Management
- Manage cash and bank accounts.
- Track individual account balances.
- Adjust account balances.
- Track spending across different accounts.

### Budget Management
- Create categorized budgets.
- Monitor spending against budget limits.
- Track financial progress.

### Financial Goals
- Create savings goals with target amounts and deadlines.
- Assign priority levels.
- Track goal completion.
- Contribute towards goals.
- Calculate the required daily savings.

### Savings Management
- Track savings progress.
- Organize financial savings.
- Monitor financial targets.

### Financial Analytics
- Visualize spending patterns.
- Analyze category-wise expenses.
- Compare essential and non-essential spending.
- View daily, weekly and monthly spending forecasts.

### Recurring Expenses
- Manage recurring financial commitments.
- Track upcoming payments.
- Monitor recurring expenses.

### Purchase Assistant
- Evaluate planned purchases.
- Track items on the to-buy list.
- Record completed purchases.

### To-Do List
- Create and manage tasks.
- Track task completion.

### Additional Features
- Local database storage.
- Backup management.
- App lock.
- Minimal monochrome design.
- Offline-first functionality.

---

## Screenshots

Screenshots will be added soon.

---

## Tech Stack

| Technology | Purpose |
|---|---|
| Kotlin | Primary programming language |
| Jetpack Compose | User interface |
| Material 3 | UI components |
| Room Database | Local data persistence |
| DataStore | Application preferences |
| MVVM | Application architecture |
| Kotlin Coroutines | Asynchronous operations |
| Navigation Compose | Screen navigation |
| WorkManager | Background tasks |
| Gradle | Build system |
| Android Studio | Development environment |

---

## Project Architecture

The application follows the MVVM (Model-View-ViewModel)
architectural pattern.

```text
UI Layer (Jetpack Compose)
          |
          v
      ViewModel
          |
          v
     Repository
          |
          v
  Room Database / DataStore
```

---

## Project Structure

```text
PersonalExpenseManager/
│
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/expensemanager/
│       │   │   ├── data/
│       │   │   │   ├── db/
│       │   │   │   ├── prefs/
│       │   │   │   ├── repo/
│       │   │   │   └── backup/
│       │   │   ├── domain/
│       │   │   ├── ui/
│       │   │   │   ├── theme/
│       │   │   │   ├── components/
│       │   │   │   ├── charts/
│       │   │   │   ├── nav/
│       │   │   │   └── screens/
│       │   │   ├── viewmodel/
│       │   │   ├── util/
│       │   │   └── work/
│       │   └── res/
│       └── test/
│
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
└── README.md
```

---

## Installation

### Requirements

- Android Studio
- JDK 17
- Android SDK 35
- Android 8.0 or above

### Setup

1. Clone the repository.

2. Open the project in Android Studio.

3. Allow Gradle to synchronize the dependencies.

4. Connect an Android device or launch an emulator.

5. Build and run the application.

---

## Design Philosophy

The application follows a premium monochrome design language
with an emphasis on:

- Minimalism
- Clean typography
- Consistent spacing
- High contrast
- Readable financial information
- Simple navigation
- Reduced visual clutter

---

## Project Goals

- Improve personal financial awareness.
- Encourage responsible spending habits.
- Provide meaningful financial insights.
- Develop practical Android development skills.
- Implement modern Android architecture and local storage.

---

## Future Improvements

- PDF and CSV financial reports
- Advanced spending analytics
- Customizable categories
- Multi-currency support
- Home screen widgets
- Improved purchase recommendations
- Automated testing
- Enhanced accessibility

---

## Development Status

Currently under active development.

Features and improvements are being added progressively.

---

## Contributions

Suggestions, feedback and contributions are welcome.

Feel free to open an issue or submit a pull request.

---

## Acknowledgements

Built using the Android development ecosystem and open-source
libraries provided by Google and the Kotlin community.
