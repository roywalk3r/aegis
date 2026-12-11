# Aegis

Aegis is a JavaFX login and signup interface developed by Group Eight as a group project. It uses FXML for the screen layouts and CSS for styling.

## Login preview

![Aegis login screen with username and password fields](src/main/resources/com/groupeight/aegis/aegis-login.png)

## Features

- Login screen with username and password fields, Login and Cancel buttons, and a Create an account link.
- Signup form with first name, last name, username, password, and password confirmation fields.
- Registration screen replaces the login screen when Create an account is clicked, with a Log in link to return.
- MySQL or PostgreSQL registration and login, with matching-password checks for signup and salted password hashes.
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

For local MySQL, create a `.env` file at the project root with these settings. Use distinct random passwords and use the app password in both `AEGIS_MYSQL_PASSWORD` and the JDBC URL. URL-encode reserved characters in the URL.

```dotenv
AEGIS_MYSQL_PASSWORD=replace_with_app_password
AEGIS_MYSQL_ROOT_PASSWORD=replace_with_root_password
DATABASE_URL="jdbc:mysql://127.0.0.1:3308/aegis?user=aegis_app&password=replace_with_app_password&sslMode=REQUIRED"
```

From the project root, run `docker compose up -d mysql`. The container creates the `aegis` database and applies [database/users.mysql.sql](database/users.mysql.sql) when its data volume is first initialized.

For PostgreSQL, apply [database/users.sql](database/users.sql) and set `DATABASE_URL` to the PostgreSQL JDBC URL. An environment variable set in the IDE run configuration takes precedence over the value in `.env`.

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
