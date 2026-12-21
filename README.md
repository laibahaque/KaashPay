# KaashPay

KaashPay is a JavaFX desktop banking application that provides account registration, login, balance tracking, and money-transfer interfaces backed by a MySQL database.

## Features

- Create an account from existing account information.
- Sign in with email and password.
- View the current account balance.
- Send money to another account with an amount and payment purpose.
- Review the most recent transactions.
- Navigate between the home, login, signup, dashboard, and transfer screens.

## Technologies

- Java 22
- JavaFX
- FXML
- CSS
- MySQL
- JDBC
- Eclipse IDE / Eclipse JavaFX tooling

## Project Structure

```text
KaashPay/
├── src/
│   ├── application/
│   │   ├── Models/          # User, account, and transaction model classes
│   │   ├── css/             # JavaFX scene stylesheets
│   │   ├── fxml/            # UI layouts for each application screen
│   │   ├── images/          # Interface graphics
│   │   ├── *Controller.java # UI behavior and database operations
│   │   ├── Main.java        # JavaFX application entry point
│   │   ├── SceneController.java
│   │   └── UserSession.java
│   └── module-info.java     # Java module requirements
├── bin/                     # Compiled Eclipse output and application assets
├── build.fxbuild            # Eclipse JavaFX build configuration
├── .classpath               # Eclipse dependencies and output settings
└── .project                 # Eclipse project metadata
```

## Requirements

- Java 22
- JavaFX
- MySQL
- Eclipse IDE with JavaFX tooling
- A compatible JDBC MySQL driver

The repository is configured as an Eclipse Java project and does not contain Maven or Gradle build files.

## Local Setup

1. Install Java 22, JavaFX, MySQL, and Eclipse with JavaFX support.
2. Import the repository into Eclipse as an existing project.
3. Configure the project Java runtime and JavaFX library according to the checked-in Eclipse project settings.
4. Add the MySQL JDBC driver to the Eclipse project if it is not already available.
5. Create and configure the local database required by the application. The repository does not include a SQL schema or seed script.
6. Run `application.Main` from Eclipse as a JavaFX application.

## Application Modules

### Account Access

The home screen connects to signup and login views. Signup validates account details and prevents duplicate account registrations or repeated email/phone use. Login loads account-specific data into the active session.

### Dashboard

The dashboard displays the signed-in user's balance and up to four recent sent or received transactions. It also provides navigation to the transfer screen.

### Transfers

The transfer screen validates the recipient account and amount, updates account balances, and records the transaction with the purpose and recipient details.

## Important Files

- `src/application/Main.java` — JavaFX application entry point.
- `src/application/fxml/` — FXML definitions for the home, login, signup, dashboard, and transfer screens.
- `src/application/*Controller.java` — screen behavior and application operations.
- `src/application/Models/` — user, account-data, and transaction models.
- `src/application/UserSession.java` — stores the active account session.
- `src/module-info.java` — Java module dependencies.
- `build.fxbuild` — Eclipse JavaFX build metadata.

## Screenshots

No standalone screenshots are included. The repository contains interface image assets and FXML layouts but not a screenshot collection.
