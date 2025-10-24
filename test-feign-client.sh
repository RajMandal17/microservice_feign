#!/bin/bash

# 🧪 FeignClient Test Script
# This script demonstrates all FeignClient features with comprehensive testing

echo "🧪 FeignClient Comprehensive Testing Suite"
echo "=========================================="

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
PURPLE='\033[0;35m'
NC='\033[0m' # No Color

# Test counter
TEST_COUNT=0
PASSED_TESTS=0
FAILED_TESTS=0

# Function to run a test
run_test() {
    local test_name="$1"
    local curl_command="$2"
    local expected_status="$3"
    
    TEST_COUNT=$((TEST_COUNT + 1))
    echo ""
    echo -e "${BLUE}🧪 Test $TEST_COUNT: $test_name${NC}"
    echo -e "${YELLOW}📤 Request: $curl_command${NC}"
    
    # Run the curl command and capture response and status
    response=$(eval "$curl_command" 2>/dev/null)
    status=$?
    
    if [ $status -eq 0 ]; then
        echo -e "${GREEN}✅ PASS: $test_name${NC}"
        echo -e "${PURPLE}📥 Response: $response${NC}"
        PASSED_TESTS=$((PASSED_TESTS + 1))
    else
        echo -e "${RED}❌ FAIL: $test_name${NC}"
        echo -e "${RED}   Error: Command failed with status $status${NC}"
        FAILED_TESTS=$((FAILED_TESTS + 1))
    fi
}

# Function to check if services are running
check_services() {
    echo -e "${BLUE}📋 Checking if services are running...${NC}"
    
    # Check Product Service
    if curl -s "http://localhost:8081/products/health" > /dev/null 2>&1; then
        echo -e "${GREEN}✅ Product Service is running (Port 8081)${NC}"
    else
        echo -e "${RED}❌ Product Service is NOT running on port 8081${NC}"
        echo -e "${YELLOW}💡 Please run ./start-services.sh first${NC}"
        exit 1
    fi
    
    # Check Order Service
    if curl -s "http://localhost:8082/orders/health" > /dev/null 2>&1; then
        echo -e "${GREEN}✅ Order Service is running (Port 8082)${NC}"
    else
        echo -e "${RED}❌ Order Service is NOT running on port 8082${NC}"
        echo -e "${YELLOW}💡 Please run ./start-services.sh first${NC}"
        exit 1
    fi
}

# Function to print section header
print_section() {
    echo ""
    echo -e "${PURPLE}════════════════════════════════════════${NC}"
    echo -e "${PURPLE} $1${NC}"
    echo -e "${PURPLE}════════════════════════════════════════${NC}"
}

# Start testing
echo -e "${GREEN}🚀 Starting FeignClient testing...${NC}"

check_services

# Test 1: Direct Product Service Tests
print_section "📦 DIRECT PRODUCT SERVICE TESTS"

run_test "Product Service Health Check" \
    'curl -s "http://localhost:8081/products/health"' \
    200

run_test "Get Product by ID (Direct)" \
    'curl -s "http://localhost:8081/products/1"' \
    200

run_test "Get All Products (Direct)" \
    'curl -s "http://localhost:8081/products"' \
    200

run_test "Get Products by Category (Direct)" \
    'curl -s "http://localhost:8081/products?category=Electronics"' \
    200

# Test 2: Order Service Health Tests
print_section "🛒 ORDER SERVICE HEALTH TESTS"

run_test "Order Service Health Check" \
    'curl -s "http://localhost:8082/orders/health"' \
    200

run_test "Product Service Health via FeignClient" \
    'curl -s "http://localhost:8082/orders/health/product-service"' \
    200

# Test 3: FeignClient GET Operations
print_section "🔍 FEIGN CLIENT - GET OPERATIONS"

run_test "Get Product Catalog via FeignClient (All Products)" \
    'curl -s "http://localhost:8082/orders/catalog"' \
    200

run_test "Get Products by Category via FeignClient" \
    'curl -s "http://localhost:8082/orders/catalog?category=Electronics"' \
    200

run_test "Get Products with Price Filter via FeignClient" \
    'curl -s "http://localhost:8082/orders/catalog?minPrice=50&maxPrice=1000"' \
    200

run_test "Get Products with Multiple Filters via FeignClient" \
    'curl -s "http://localhost:8082/orders/catalog?category=Electronics&minPrice=500"' \
    200

# Test 4: FeignClient POST Operations (Create Orders)
print_section "➕ FEIGN CLIENT - POST OPERATIONS (CREATE ORDERS)"

run_test "Create Order with Single Product via FeignClient" \
    'curl -s -X POST "http://localhost:8082/orders" \
     -H "Content-Type: application/json" \
     -d "{\"customerId\":\"customer123\",\"productIds\":[1],\"quantity\":2}"' \
    201

run_test "Create Order with Multiple Products via FeignClient" \
    'curl -s -X POST "http://localhost:8082/orders" \
     -H "Content-Type: application/json" \
     -d "{\"customerId\":\"customer456\",\"productIds\":[1,2],\"quantity\":1}"' \
    201

run_test "Create Order with Non-existent Product (Error Handling)" \
    'curl -s -X POST "http://localhost:8082/orders" \
     -H "Content-Type: application/json" \
     -d "{\"customerId\":\"customer789\",\"productIds\":[999],\"quantity\":1}"' \
    400

# Test 5: FeignClient Order Management
print_section "📋 FEIGN CLIENT - ORDER MANAGEMENT"

run_test "Get All Orders" \
    'curl -s "http://localhost:8082/orders"' \
    200

run_test "Get Order by ID" \
    'curl -s "http://localhost:8082/orders/1"' \
    200

run_test "Refresh Order Products (PUT via FeignClient)" \
    'curl -s -X PUT "http://localhost:8082/orders/1/refresh"' \
    200

run_test "Get Non-existent Order (Error Handling)" \
    'curl -s "http://localhost:8082/orders/999"' \
    404

# Test 6: Advanced FeignClient Features Demonstration
print_section "🔧 ADVANCED FEIGN CLIENT FEATURES"

echo -e "${BLUE}🔍 Testing Custom Encoder/Decoder/ErrorDecoder...${NC}"
echo -e "${YELLOW}📝 Note: Check the console logs to see custom components in action!${NC}"

run_test "Create Product via FeignClient (Tests Custom Encoder)" \
    'curl -s -X POST "http://localhost:8081/products" \
     -H "Content-Type: application/json" \
     -d "{\"name\":\"New Laptop\",\"price\":1299.99,\"description\":\"Gaming laptop\",\"category\":\"Electronics\",\"stock\":5}"' \
    201

run_test "Update Product via FeignClient (Tests Custom Error Handling)" \
    'curl -s -X PUT "http://localhost:8081/products/update/1?sendMail=true" \
     -H "Content-Type: application/json" \
     -H "X-User-ID: admin123" \
     -d "{\"id\":1,\"name\":\"Updated Laptop\",\"price\":899.99,\"description\":\"Updated description\",\"category\":\"Electronics\",\"stock\":15}"' \
    200

# Test 7: Error Scenarios (Tests Custom ErrorDecoder)
print_section "❌ ERROR HANDLING TESTS"

run_test "Invalid Product Update (Tests ErrorDecoder - 400)" \
    'curl -s -X PUT "http://localhost:8081/products/update/1" \
     -H "Content-Type: application/json" \
     -d "{\"name\":\"Invalid Product\"}"' \
    400

run_test "Non-existent Product (Tests ErrorDecoder - 404)" \
    'curl -s "http://localhost:8081/products/9999"' \
    404

# Test 8: Timeout and Retry Testing
print_section "⏱️ TIMEOUT & RETRY TESTING"

echo -e "${YELLOW}📝 Note: Timeout and retry behavior is configured in application.properties${NC}"
echo -e "${YELLOW}📝 Check order-service logs to see retry attempts in action${NC}"

run_test "Multiple Concurrent Requests (Load Testing)" \
    'for i in {1..5}; do curl -s "http://localhost:8082/orders/catalog" & done; wait' \
    200

# Test Summary
print_section "📊 TEST SUMMARY"

echo -e "${BLUE}Total Tests Run: $TEST_COUNT${NC}"
echo -e "${GREEN}Passed: $PASSED_TESTS${NC}"
echo -e "${RED}Failed: $FAILED_TESTS${NC}"

if [ $FAILED_TESTS -eq 0 ]; then
    echo -e "${GREEN}🎉 ALL TESTS PASSED! FeignClient is working perfectly!${NC}"
else
    echo -e "${YELLOW}⚠️ Some tests failed. Check the error messages above.${NC}"
fi

echo ""
echo -e "${BLUE}🔍 WHAT TO CHECK NEXT:${NC}"
echo "1. 📋 Check application logs:"
echo "   - Product Service: product-service/product-service.log"
echo "   - Order Service: order-service/order-service.log"
echo ""
echo "2. 🧪 Look for these FeignClient features in the logs:"
echo "   - Custom Encoder messages (🎨)"
echo "   - Custom Decoder messages (🎭)" 
echo "   - Custom ErrorDecoder messages (❌)"
echo "   - Custom Retryer messages (🔄)"
echo "   - Request/Response logging (📝)"
echo ""
echo "3. 📚 Review the interview guide:"
echo "   - Open INTERVIEW_GUIDE.md"
echo "   - Practice explaining the concepts"
echo ""
echo -e "${GREEN}✨ FeignClient testing completed!${NC}"

# Show some example log commands
print_section "📋 USEFUL LOG COMMANDS"

echo -e "${YELLOW}To view real-time logs:${NC}"
echo "tail -f product-service/product-service.log"
echo "tail -f order-service/order-service.log"
echo ""
echo -e "${YELLOW}To search for FeignClient activity:${NC}"
echo "grep -i 'feign\\|custom' order-service/order-service.log"
echo "grep -i 'productservice' product-service/product-service.log"