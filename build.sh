#!/data/data/com.termux/files/usr/bin/bash
# Force144Hz - Compilar APK en Termux
# Ejecutar en Termux después de instalar buildAPKs

echo "⚡ Force144Hz Compiler para Infinix GT 30 Pro"
echo "============================================"
echo ""

# Verificar si buildAPKs está instalado
if [ ! -d ~/buildAPKs ]; then
    echo "Instalando buildAPKs..."
    pkg update && pkg install git
    git clone https://github.com/BuildAPKs/buildAPKs.git
fi

cd ~/buildAPKs

# Compilar el proyecto
echo "Compilando Force144Hz..."
./build.github.bash https://github.com/TU_USUARIO/Force144Hz

echo ""
echo "✅ Compilación iniciada"
echo "La APK estará en: ~/buildAPKs/builtAPKs/"
