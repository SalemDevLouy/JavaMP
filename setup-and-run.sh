#!/bin/bash

# CloudMP University Management System - Complete Setup Script
# Sets up database and runs the application

set -e  # Exit on error

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "CloudMP University Management System - Setup & Run"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

# Configuration
DB_NAME="cloudmpdb"
DB_USER="cloudmp_user"
DB_PASS="cloudmp_pass"
MAVEN_BIN="$HOME/tools/apache-maven-3.9.6/bin/mvn"

# Check if database setup is needed
echo ""
echo "📊 Checking database..."
if PGPASSWORD=$DB_PASS psql -U $DB_USER -d $DB_NAME -c '\q' 2>/dev/null; then
    echo "✅ Database '$DB_NAME' exists and is accessible"
    read -p "Do you want to reset the database? (y/N): " reset_db
    if [[ $reset_db =~ ^[Yy]$ ]]; then
        echo "🔄 Resetting database..."
        sudo -u postgres psql -d $DB_NAME -c "TRUNCATE users, departments, courses, enrollments, classrooms, schedules, announcements, tasks, attendance CASCADE;" -q
        sudo -u postgres psql -d $DB_NAME -f sql/schema.sql -q
        sudo -u postgres psql -d $DB_NAME -f sql/seed.sql -q
        echo "✅ Database reset complete"
    fi
else
    echo "⚠️  Cannot connect to database '$DB_NAME' as user '$DB_USER'"
    echo "Please ensure:"
    echo "  1. PostgreSQL is running"
    echo "  2. Database '$DB_NAME' exists"
    echo "  3. User '$DB_USER' has access"
    echo ""
    echo "Quick setup (run as postgres superuser):"
    echo "  sudo -u postgres psql -c \"CREATE DATABASE $DB_NAME;\""
    echo "  sudo -u postgres psql -c \"CREATE USER $DB_USER WITH PASSWORD '$DB_PASS';\""
    echo "  sudo -u postgres psql -c \"GRANT ALL PRIVILEGES ON DATABASE $DB_NAME TO $DB_USER;\""
    echo "  PGPASSWORD=$DB_PASS psql -U $DB_USER -d $DB_NAME -f sql/schema.sql"
    echo "  PGPASSWORD=$DB_PASS psql -U $DB_USER -d $DB_NAME -f sql/seed.sql"
    echo ""
    read -p "Do you want to try automatic setup? (y/N): " auto_setup
    if [[ $auto_setup =~ ^[Yy]$ ]]; then
        echo "🔧 Setting up database..."
        sudo -u postgres psql -c "CREATE DATABASE $DB_NAME;" 2>/dev/null || echo "  (Database may already exist)"
        sudo -u postgres psql -c "CREATE USER $DB_USER WITH PASSWORD '$DB_PASS';" 2>/dev/null || echo "  (User may already exist)"
        sudo -u postgres psql -c "GRANT ALL PRIVILEGES ON DATABASE $DB_NAME TO $DB_USER;"
        sudo -u postgres psql -d $DB_NAME -c "GRANT ALL ON SCHEMA public TO $DB_USER;"
        sudo -u postgres psql -d $DB_NAME -c "ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO $DB_USER;"
        sudo -u postgres psql -d $DB_NAME -c "ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO $DB_USER;"
        echo "📋 Loading schema..."
        sudo -u postgres psql -d $DB_NAME -f sql/schema.sql -q
        echo "📊 Loading seed data..."
        sudo -u postgres psql -d $DB_NAME -f sql/seed.sql -q
        echo "✅ Database setup complete"
    else
        echo "❌ Exiting. Please set up the database manually."
        exit 1
    fi
fi

# Check Maven installation
echo ""
echo "🔧 Checking Maven..."
if [ -x "$MAVEN_BIN" ]; then
    echo "✅ Maven found at $MAVEN_BIN"
else
    echo "❌ Maven not found at $MAVEN_BIN"
    echo "Please install Maven or update the MAVEN_BIN variable in this script"
    exit 1
fi

# Compile the project
echo ""
echo "🔨 Compiling project..."
$MAVEN_BIN compile -q
if [ $? -eq 0 ]; then
    echo "✅ Compilation successful"
else
    echo "❌ Compilation failed"
    exit 1
fi

# Run the application
echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "🚀 Starting CloudMP Application..."
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "📧 FAKE EMAIL SERVICE ACTIVE - No real emails will be sent"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""
echo "Test Accounts:"
echo "  Admin:    admin@example.com / admin123"
echo "  Teacher:  ahmed.hassan@university.com / teacher123"
echo "  Student:  mohamed.ali@university.com / student123"
echo "  Manager:  omar.slimani@university.com / manager123"
echo "  Worker:   karim.bennani@university.com / worker123"
echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

$MAVEN_BIN javafx:run
