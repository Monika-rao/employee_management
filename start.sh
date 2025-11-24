#!/bin/bash

# ===========================================
# Quick Start Script for Employee Management System
# ===========================================

echo "🚀 Starting Employee Management System..."
echo ""

# Step 1: Start infrastructure
echo "📦 Step 1: Starting Kafka, PostgreSQL, and Kafka UI..."
docker-compose up -d zookeeper kafka kafka-ui postgres

# Step 2: Wait for services
echo "⏳ Step 2: Waiting for services to be ready (30 seconds)..."
sleep 30

# Step 3: Check service health
echo "🔍 Step 3: Checking service health..."
docker-compose ps

# Step 4: Build application
echo "🔨 Step 4: Building Spring Boot application..."
./gradlew clean build

if [ $? -ne 0 ]; then
    echo "❌ Build failed! Please check errors above."
    exit 1
fi

# Step 5: Run application
echo "▶️  Step 5: Starting Spring Boot application..."
echo ""
echo "============================================"
echo "  Application will start in a few seconds"
echo "  Access points:"
echo "  - API: http://localhost:8080/api/employees"
echo "  - Kafka UI: http://localhost:8090"
echo "  - PostgreSQL: localhost:5432"
echo "============================================"
echo ""

./gradlew bootRun