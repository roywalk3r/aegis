# Aegis

Aegis is a JavaFX login and signup interface developed by Group Eight as a group project. It uses FXML for the screen layouts and CSS for styling.

## Login preview

![Aegis login screen with username and password fields](src/main/resources/com/groupeight/aegis/aegis-login.png)

## Features

- Login screen with username and password fields, Login and Cancel buttons, and a Create an account link.
- Signup form with first name, last name, username, password, and password confirmation fields.
- Registration screen replaces the login screen when Create an account is clicked, with a Log in link to return.
- PostgreSQL-backed registration and login, with matching-password checks for signup and salted password hashes.
- Press Enter to submit either form.
- Shared styling and Aegis branding.

## Technology

- Java 21
- JavaFX 21.0.6
- FXML and CSS
- Maven, with the Maven Wrapper included

## Build and run

Install JDK 21 and ensure `JAVA_HOME` points to it. From the project root, build with:

```sh
./mvnw clean verify
```

The JavaFX launch command is:

```sh
./mvnw javafx:run
```

On Windows, use `mvnw.cmd` in place of `./mvnw`.

In IntelliJ IDEA, select the shared **Aegis** run configuration. Both that configuration and the Maven launch command enable native access for `javafx.graphics`, which loads JavaFX's native libraries. If you use an existing IntelliJ run configuration, add `--enable-native-access=javafx.graphics` to its **VM options** to prevent the restricted native-access warning on newer JDKs.

Use JDK 21 for both the IntelliJ project SDK and Maven runner to match the project's Java version.

### Database setup

Run [database/users.sql](database/users.sql) in the PostgreSQL database you want Aegis to use. Set `DATABASE_URL` to that database's full JDBC URL in your run configuration or in a local `.env` file at the project root. A run configuration's environment variable takes precedence over `.env`.

### Troubleshooting

- **`package javafx.event is not visible`**: Reload the Maven project in IntelliJ and rebuild. Ensure `src/main/java/module-info.java` is included in the build and the JavaFX Maven dependencies are loaded.
- **Restricted native-access warning**: Add `--enable-native-access=javafx.graphics` to the active run configuration's VM options. Selecting a different configuration does not inherit the shared configuration's options.
- **`sun.misc.Unsafe` warning on JDK 27**: This comes from JavaFX's rendering internals. Use JDK 21 for this project. A run ending with exit code `0` completed normally.

## Project structure

```text
src/main/
├── java/com/groupeight/aegis/
│   ├── Aegis.java                 # JavaFX application entry point
│   ├── AegisLauncher.java         # Launcher class
│   ├── controller/
│   │   └── AegisController.java   # Forms, dialogs, and navigation
│   └── model/
│       ├── Database.java          # JDBC connection setup
│       └── User.java              # Registration and password verification
└── resources/com/groupeight/aegis/
    ├── auth-view.fxml             # Login layout
    ├── registration-view.fxml     # Signup layout
    ├── auth.css                   # Shared styles
    ├── aegis-logo.svg             # Logo asset
    └── aegis-login.png            # Login screenshot
```
