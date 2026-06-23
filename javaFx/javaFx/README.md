# First Bank Uganda Account Opening App

Desktop Swing application for capturing new fictional First Bank Uganda account applications.

## Features

- Required fields for applicant identity, contact details, DOB, account type, branch, PIN, and opening deposit.
- DOB year/month/day combo boxes with automatic month length and leap-year handling.
- Inline validation errors plus a summary dialog.
- Object-oriented account model with an abstract `Account` class and concrete subclasses for each account type.
- Polymorphic minimum-deposit validation.
- Account numbers generated as `BRANCHCODE-YYYY-xxxxxx`.
- MS Access persistence through UCanAccess JDBC into `FirstBankUganda.accdb`.

## Build

```powershell
javac -d out src\firstbank\*.java
```

## Start the GUI quickly

Double-click `run-app.bat`, or run:

```powershell
.\run-app.bat
```

## Run without database saving

The UI and validation compile with the JDK alone. Submit will require the UCanAccess driver to save.

```powershell
java -cp out firstbank.FirstBankUgandaApp
```

## Run with MS Access persistence

Download UCanAccess and put its required jars in a `lib` folder, then run:

```powershell
java -cp "out;lib\*" firstbank.FirstBankUgandaApp
```

On first successful save, the app creates `FirstBankUganda.accdb` and the required tables if they do not already exist.
