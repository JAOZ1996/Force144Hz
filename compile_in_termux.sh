#!/bin/bash
# ============================================
# Force144Hz - Script para compilar APK en Termux
# Infinix GT 30 Pro
# ============================================

echo "⚡ Force144Hz Compiler"
echo "====================="
echo ""

# Verificar Termux
if [ ! -d "/data/data/com.termux/files/home" ]; then
    echo "❌ Instale Termux desde F-Droid o Google Play"
    echo "   https://f-droid.org/packages/com.termux/"
    exit 1
fi

# Actualizar Termux
echo "📦 Actualizando Termux..."
pkg update && pkg upgrade -y

# Instalar dependencias
echo ""
echo "🔧 Instalando dependencias..."
pkg install -y openjdk-17 git wget curl unzip

# Configurar Java
export JAVA_HOME=/data/data/com.termux/files/usr/opt/jdk-17
export PATH=$JAVA_HOME/bin:$PATH

# Descargar Android SDK
echo ""
echo "📥 Descargando Android SDK..."
if [ ! -d "$HOME/android-sdk" ]; then
    mkdir -p $HOME/android-sdk/cmdline-tools
    cd $HOME/android-sdk/cmdline-tools
    
    wget -q https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip -O cmdline-tools.zip
    unzip -q cmdline-tools.zip
    mv cmdline-tools latest
    
    export ANDROID_HOME=$HOME/android-sdk
    export PATH=$PATH:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools
    
    # Aceptar licencias
    yes | sdkmanager --licenses > /dev/null 2>&1
    
    # Instalar build-tools y platform
    echo "   Instalando build-tools..."
    sdkmanager --install "build-tools;34.0.0" "platforms;android-34" > /dev/null 2>&1
    
    echo "   Instalando platform-tools..."
    sdkmanager --install "platform-tools" > /dev/null 2>&1
fi

# Crear directorio del proyecto
mkdir -p $HOME/Force144Hz
cd $HOME/Force144Hz

# Si no existe, crear estructura del proyecto
if [ ! -f "build.gradle" ]; then
    echo ""
    echo "📁 Creando proyecto Force144Hz..."
    
    # Crear build.gradle raíz
    cat > build.gradle << 'GRADLEOF'
plugins {
    id 'com.android.application' version '8.2.0' apply false
}
GRADLEOF
    
    mkdir -p app/src/main/java/com/gt30pro/force144hz
    mkdir -p app/src/main/res/layout
    mkdir -p app/src/main/res/values
    mkdir -p app/src/main/res/drawable
    
    # Aquí irían los archivos del proyecto...
    echo "   ⚠️ Necesita copiar los archivos .java y .xml manualmente"
fi

# Compilar
echo ""
echo "🔨 Compilando APK..."
export JAVA_HOME=/data/data/com.termux/files/usr/opt/jdk-17
export PATH=$JAVA_HOME/bin:$PATH
export ANDROID_HOME=$HOME/android-sdk

cd $HOME/Force144Hz
./gradlew assembleDebug

echo ""
if [ -f "app/build/outputs/apk/debug/app-debug.apk" ]; then
    echo "✅ APK creada exitosamente!"
    echo "📍 Ubicación: app/build/outputs/apk/debug/app-debug.apk"
    cp app/build/outputs/apk/debug/app-debug.apk $HOME/Force144Hz.apk
    echo "📱 Copia rápida: $HOME/Force144Hz.apk"
else
    echo "❌ Error en la compilación"
fi

echo ""
echo "========================================"
echo "⚡ Force144Hz - Hecho para GT 30 Pro"
echo "========================================"