#!/bin/bash

# 🛑 Stop FeignClient Services Script
# This script gracefully stops both Product and Order services

echo "🛑 Stopping FeignClient Microservices"
echo "====================================="

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to stop a service by PID
stop_service() {
    local service_name="$1"
    local pid_file="$2"
    
    if [ -f "$pid_file" ]; then
        local pid=$(cat "$pid_file")
        echo -e "${BLUE}🛑 Stopping $service_name (PID: $pid)...${NC}"
        
        # Check if process is still running
        if kill -0 "$pid" 2>/dev/null; then
            # Send SIGTERM first (graceful shutdown)
            kill "$pid" 2>/dev/null
            
            # Wait up to 10 seconds for graceful shutdown
            for i in {1..10}; do
                if ! kill -0 "$pid" 2>/dev/null; then
                    echo -e "${GREEN}✅ $service_name stopped gracefully${NC}"
                    rm -f "$pid_file"
                    return 0
                fi
                sleep 1
            done
            
            # Force kill if still running
            echo -e "${YELLOW}⚠️ Force killing $service_name...${NC}"
            kill -9 "$pid" 2>/dev/null
            sleep 2
            
            if ! kill -0 "$pid" 2>/dev/null; then
                echo -e "${GREEN}✅ $service_name force stopped${NC}"
                rm -f "$pid_file"
            else
                echo -e "${RED}❌ Failed to stop $service_name${NC}"
                return 1
            fi
        else
            echo -e "${YELLOW}⚠️ $service_name was not running${NC}"
            rm -f "$pid_file"
        fi
    else
        echo -e "${YELLOW}⚠️ No PID file found for $service_name${NC}"
    fi
}

# Stop Order Service first (depends on Product Service)
stop_service "Order Service" ".order-service.pid"

# Stop Product Service
stop_service "Product Service" ".product-service.pid"

# Also try to kill any remaining Java processes on these ports
echo -e "${BLUE}🔍 Checking for any remaining processes on ports 8081 and 8082...${NC}"

# Find and kill processes on port 8081
port_8081_pid=$(lsof -t -i:8081 2>/dev/null)
if [ ! -z "$port_8081_pid" ]; then
    echo -e "${YELLOW}⚠️ Found process on port 8081 (PID: $port_8081_pid), killing...${NC}"
    kill -9 "$port_8081_pid" 2>/dev/null
fi

# Find and kill processes on port 8082
port_8082_pid=$(lsof -t -i:8082 2>/dev/null)
if [ ! -z "$port_8082_pid" ]; then
    echo -e "${YELLOW}⚠️ Found process on port 8082 (PID: $port_8082_pid), killing...${NC}"
    kill -9 "$port_8082_pid" 2>/dev/null
fi

# Clean up log files (optional)
echo -e "${BLUE}🧹 Cleaning up temporary files...${NC}"
rm -f .product-service.pid .order-service.pid

# Check if ports are now free
echo -e "${BLUE}✅ Verifying ports are free...${NC}"

if lsof -Pi :8081 -sTCP:LISTEN -t >/dev/null 2>&1; then
    echo -e "${RED}❌ Port 8081 is still in use${NC}"
else
    echo -e "${GREEN}✅ Port 8081 is free${NC}"
fi

if lsof -Pi :8082 -sTCP:LISTEN -t >/dev/null 2>&1; then
    echo -e "${RED}❌ Port 8082 is still in use${NC}"
else
    echo -e "${GREEN}✅ Port 8082 is free${NC}"
fi

echo ""
echo -e "${GREEN}🎉 Services stopped successfully!${NC}"
echo ""
echo -e "${BLUE}📋 Log files are preserved:${NC}"
echo "   - product-service/product-service.log"
echo "   - order-service/order-service.log"
echo "   - product-service/build-product.log"
echo "   - order-service/build-order.log"
echo ""
echo -e "${YELLOW}💡 To restart services: ./start-services.sh${NC}"