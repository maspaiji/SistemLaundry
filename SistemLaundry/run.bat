@echo off
echo ============================================
echo   Sistem Laundry - JavaFX Application
echo ============================================

set JAVAFX_PATH=C:\Users\LENOVO\OneDrive\Documents\javafx\lib
set MYSQL_JAR=D:\BigProjectJava\SistemLaundry\lib\mysql-connector-j-9.3.0.jar
set JAVA_HOME=C:\Program Files\Java\jdk-26.0.1
set SRC=D:\BigProjectJava\SistemLaundry\src
set BIN=D:\BigProjectJava\SistemLaundry\bin

echo [1/2] Mengcompile kode...
if exist "%BIN%" rmdir /s /q "%BIN%"
mkdir "%BIN%"

"%JAVA_HOME%\bin\javac.exe" ^
  --module-path "%JAVAFX_PATH%" ^
  --add-modules javafx.controls,javafx.fxml ^
  -cp "%MYSQL_JAR%" ^
  -d "%BIN%" ^
  -sourcepath "%SRC%" ^
  "%SRC%\App.java" ^
  "%SRC%\db\DatabaseConnection.java" ^
  "%SRC%\model\User.java" ^
  "%SRC%\model\Pelanggan.java" ^
  "%SRC%\controller\LoginController.java" ^
  "%SRC%\controller\RegisterController.java" ^
  "%SRC%\controller\PelangganController.java" ^
  "%SRC%\view\LoginView.java" ^
  "%SRC%\view\RegisterView.java" ^
  "%SRC%\view\MainView.java" ^
  "%SRC%\view\PelangganView.java"

if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Compile gagal!
    pause
    exit /b 1
)

echo [2/2] Menjalankan aplikasi...
echo ============================================

"%JAVA_HOME%\bin\java.exe" ^
  --module-path "%JAVAFX_PATH%" ^
  --add-modules javafx.controls,javafx.fxml ^
  --enable-native-access=javafx.graphics ^
  -cp "%BIN%;%MYSQL_JAR%" ^
  App

pause
