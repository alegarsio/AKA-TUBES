@echo off
title Build & Run FraudMergeSortApp (Layered Architecture)
if not exist out mkdir out
echo Mengompilasi package model, logic, ui, dan App.java...
javac -d out src/model/*.java src/logic/*.java src/ui/*.java src/App.java
if %errorlevel% neq 0 (
    echo [ERROR] Kompilasi gagal. Pastikan JDK 14+ terinstal.
    pause
    exit /b %errorlevel%
)
echo Membuat FraudMergeSortApp.jar...
jar cfe FraudMergeSortApp.jar App -C out .
echo Menjalankan aplikasi...
java -jar FraudMergeSortApp.jar
pause
