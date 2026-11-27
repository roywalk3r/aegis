# Aegis

Aegis is a JavaFX login and signup interface developed by Group Eight as a group project. It uses FXML for the screen layouts and CSS for styling.

## Login preview

![Aegis login screen with username and password fields](src/main/resources/com/groupeight/aegis/aegis-login.png)

## Features

- Login screen with username and password fields, Login and Cancel buttons, and a Create an account link.
- Signup form with first name, last name, username, password, and password confirmation fields.
- Registration screen replaces the login screen when Create an account is clicked, with a Log in link to return.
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

**Current status:** The app launches the login screen, and Create an account switches the window to registration. Cancel and Close close the window. Login and registration submission, validation, and account storage are not yet implemented.

## Project structure

```text
src/main/
├── java/com/groupeight/aegis/
│   ├── Aegis.java                 # JavaFX application entry point
│   ├── Launcher.java              # Launcher class
│   └── AuthController.java        # Registration navigation and window closing
└── resources/com/groupeight/aegis/
    ├── auth-view.fxml             # Login layout
    ├── registration-view.fxml     # Signup layout
    ├── auth.css                   # Shared styles
    ├── aegis-logo.svg             # Logo asset
    └── aegis-login.png            # Login screenshot
```
