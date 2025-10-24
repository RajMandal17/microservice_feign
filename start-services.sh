#!/bin/bash

# 🚀 FeignClient Demo Startup Script
# This script starts both services and demonstrates FeignClient functionality

echo "🎯 Starting FeignClient Microservices Demo"
echo "=========================================="

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to check if port is available
check_port() {
    if lsof -Pi :$1 -sTCP:LISTEN -t >/dev/null ; then
        return 1  # Port is in use
    else
        return 0  # Port is available
    fi
}

# Function to wait for service to be ready
wait_for_service() {
    local url=$1
    local service_name=$2
    echo -e "${YELLOW}⏳ Waiting for $service_name to start...${NC}"
    
    for i in {1..30}; do
        if curl -s "$url" > /dev/null 2>&1; then
            echo -e "${GREEN}✅ $service_name is ready!${NC}"
            return 0
        fi
        echo -e "${YELLOW}   Attempt $i/30 - Still waiting...${NC}"
        sleep 2
    done
    
    echo -e "${RED}❌ $service_name failed to start after 60 seconds${NC}"
    return 1
}

echo -e "${BLUE}📋 Step 1: Checking prerequisites...${NC}"

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo -e "${RED}❌ Java is not installed. Please install Java 17 or higher.${NC}"
    exit 1
fi

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo -e "${RED}❌ Maven is not installed. Please install Maven.${NC}"
    exit 1
fi

echo -e "${GREEN}✅ Prerequisites check passed${NC}"

# Check if ports are available
echo -e "${BLUE}📋 Step 2: Checking port availability...${NC}"

if ! check_port 8081; then
    echo -e "${RED}❌ Port 8081 is already in use. Please free the port and try again.${NC}"
    exit 1
fi

if ! check_port 8082; then
    echo -e "${RED}❌ Port 8082 is already in use. Please free the port and try again.${NC}"
    exit 1
fi

echo -e "${GREEN}✅ Ports 8081 and 8082 are available${NC}"

# Build and start Product Service
echo -e "${BLUE}📋 Step 3: Building and starting Product Service (Port 8081)...${NC}"
cd product-service

# Check if pom.xml exists
if [ ! -f "pom.xml" ]; then
    echo -e "${RED}❌ pom.xml not found in product-service directory${NC}"
    exit 1
fi

echo -e "${YELLOW}🔨 Building Product Service...${NC}"
mvn clean compile > build-product.log 2>&1
if [ $? -ne 0 ]; then
    echo -e "${RED}❌ Failed to build Product Service. Check build-product.log for errors.${NC}"
    exit 1
fi

echo -e "${YELLOW}🚀 Starting Product Service...${NC}"
mvn spring-boot:run > product-service.log 2>&1 &
PRODUCT_PID=$!
cd ..

# Wait for Product Service to be ready
if ! wait_for_service "http://localhost:8081/products/health" "Product Service"; then
    echo -e "${RED}❌ Product Service startup failed. Check product-service/product-service.log for errors.${NC}"
    kill $PRODUCT_PID 2>/dev/null
    exit 1
fi

# Build and start Order Service
echo -e "${BLUE}📋 Step 4: Building and starting Order Service (Port 8082)...${NC}"
cd order-service

# Check if pom.xml exists
if [ ! -f "pom.xml" ]; then
    echo -e "${RED}❌ pom.xml not found in order-service directory${NC}"
    kill $PRODUCT_PID 2>/dev/null
    exit 1
fi

echo -e "${YELLOW}🔨 Building Order Service...${NC}"
mvn clean compile > build-order.log 2>&1
if [ $? -ne 0 ]; then
    echo -e "${RED}❌ Failed to build Order Service. Check build-order.log for errors.${NC}"
    kill $PRODUCT_PID 2>/dev/null
    exit 1
fi

echo -e "${YELLOW}🚀 Starting Order Service with FeignClient...${NC}"
mvn spring-boot:run > order-service.log 2>&1 &
ORDER_PID=$!
cd ..

# Wait for Order Service to be ready
if ! wait_for_service "http://localhost:8082/orders/health" "Order Service"; then
    echo -e "${RED}❌ Order Service startup failed. Check order-service/order-service.log for errors.${NC}"
    kill $PRODUCT_PID 2>/dev/null
    kill $ORDER_PID 2>/dev/null
    exit 1
fi

# Success message
echo -e "${GREEN}🎉 SUCCESS! Both services are running!${NC}"
echo ""
echo -e "${BLUE}📊 Service Status:${NC}"
echo -e "   📦 Product Service: ${GREEN}http://localhost:8081${NC}"
echo -e "   🛒 Order Service:   ${GREEN}http://localhost:8082${NC}"
echo ""
echo -e "${BLUE}🔗 FeignClient Connection:${NC}"
echo -e "   Order Service → Product Service via FeignClient"
echo ""
echo -e "${YELLOW}📚 Next Steps:${NC}"
echo "1. Run the test script: ./test-feign-client.sh"
echo "2. Check the logs in product-service/product-service.log and order-service/order-service.log"
echo "3. Review the INTERVIEW_GUIDE.md for comprehensive FeignClient concepts"
echo ""
echo -e "${BLUE}🛑 To stop services:${NC}"
echo "   kill $PRODUCT_PID $ORDER_PID"
echo ""
echo -e "${GREEN}✨ FeignClient Demo is ready for testing!${NC}"

# Save PIDs to file for easy cleanup
echo "$PRODUCT_PID" > .product-service.pid
echo "$ORDER_PID" > .order-service.pid

echo ""
echo -e "${YELLOW}💡 Tip: Keep this terminal open to see the PID numbers for stopping services later.${NC}"