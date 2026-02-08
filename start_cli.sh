#!/bin/bash

# WebX CLI Starter Script
# Startet die WebX Command Line Interface im CLI-only Modus

echo "======================================"
echo "  Starting WebX CLI (German UI)"
echo "======================================"
echo ""

# Navigate to webX directory
cd "$(dirname "$0")/webX" || exit 1

# Check if JAR exists
if [ ! -f "target/webX-0.0.1-SNAPSHOT.jar" ]; then
    echo "❌ JAR file not found. Building project..."
    echo ""
    ./mvnw clean package -DskipTests -q
    echo ""
    if [ ! -f "target/webX-0.0.1-SNAPSHOT.jar" ]; then
        echo "❌ Build failed. Please check the build output."
        exit 1
    fi
    echo "✅ Build successful!"
    echo ""
fi

echo "🚀 Starting WebX CLI..."
echo ""
echo "Main Menu Options:"
echo "  1 → Benutzerverwaltung (User Management)"
echo "  2 → Programme & Tenants (Program & Tenant Management)"
echo "  3 → Notenverwaltung (Grade Management)"
echo "  4 → Authentifizierung (Authentication)"
echo "  5 → Service-Status (Service Status)"
echo "  0 → Beenden (Exit)"
echo ""
echo "======================================"
echo ""

# Start CLI
java -jar target/webX-0.0.1-SNAPSHOT.jar --webx.cli=true
