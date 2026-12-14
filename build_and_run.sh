#!/bin/bash
mkdir -p out
echo "Mengompilasi package model, logic, ui, dan App.java..."
javac -d out src/model/*.java src/logic/*.java src/ui/*.java src/App.java || { echo "Kompilasi gagal."; exit 1; }
echo "Membuat FraudMergeSortApp.jar..."
jar cfe FraudMergeSortApp.jar App -C out .
echo "Menjalankan aplikasi..."
java -jar FraudMergeSortApp.jar
