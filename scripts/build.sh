#!/usr/bin/env bash
# ==============================================================================
#  Lokify Pure Native Android Build Automation Script
# ==============================================================================
set -euo pipefail

CYAN='\033[0;36m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo -e "${CYAN}============================================================${NC}"
echo -e "${CYAN}  LOKIFY NATIVE ANDROID (KOTLIN + JETPACK COMPOSE) BUILD ${NC}"
echo -e "${CYAN}============================================================${NC}"

cd android
chmod +x gradlew

echo -e "\n${YELLOW}[1/2] Running Android Kotlin Unit Tests...${NC}"
./gradlew testDebugUnitTest --no-daemon
echo -e "${GREEN}✓ Unit tests passed.${NC}"

echo -e "\n${YELLOW}[2/2] Building Signed Android Debug APK...${NC}"
./gradlew assembleDebug --no-daemon
echo -e "${GREEN}✓ Android APK built at android/app/build/outputs/apk/debug/app-debug.apk${NC}"
