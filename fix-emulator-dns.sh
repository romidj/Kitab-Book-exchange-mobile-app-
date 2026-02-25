#!/bin/zsh
# Fixes "no internet" on Android emulator by relaunching with Google DNS baked in
ADB="$HOME/Library/Android/sdk/platform-tools/adb"
EMULATOR="$HOME/Library/Android/sdk/emulator/emulator"
AVD="Medium_Phone_API_36.1"

echo "🔍 Checking running emulator..."
DEVICE=$($ADB devices | grep emulator | awk '{print $1}')

if [ -n "$DEVICE" ]; then
    echo "⚠️  Killing running emulator ($DEVICE)..."
    $ADB -s "$DEVICE" emu kill
    sleep 3
fi

echo "🚀 Launching emulator with Google DNS (8.8.8.8)..."
$EMULATOR -avd "$AVD" -dns-server 8.8.8.8,8.8.4.4 -no-snapshot-load &

echo "⏳ Waiting for emulator to boot (~30s)..."
$ADB wait-for-device
sleep 15

echo "🌐 Testing connectivity..."
$ADB shell ping -c 3 8.8.8.8

echo "✅ Done! Run your app from Android Studio."
