#!/usr/bin/env bash
# ============================================================
#  Запуск Minecraft-сервера (Paper/Purpur/Spigot и т.д.) на Linux/macOS
#
#  1) Положи этот файл в ТУ ЖЕ папку, что и server.jar
#     (если jar называется иначе — переименуй в server.jar
#      или поправь переменную JAR ниже)
#  2) Поставь нужный объём памяти в RAM
#  3) chmod +x start.sh && ./start.sh
# ============================================================

RAM="4G"
JAR="server.jar"

cd "$(dirname "$0")"

if [ ! -f "$JAR" ]; then
  echo "[!] Не найден $JAR рядом со start.sh."
  echo "    Переименуй файл ядра сервера в server.jar или поправь переменную JAR в start.sh."
  exit 1
fi

if [ ! -f eula.txt ]; then
  echo "eula=true" > eula.txt
  echo "[i] Создан eula.txt со значением true (ты подтверждаешь EULA Minecraft)."
fi

exec java -Xms"$RAM" -Xmx"$RAM" \
  -XX:+UseG1GC -XX:+ParallelRefProcEnabled -XX:MaxGCPauseMillis=200 \
  -XX:+UnlockExperimentalVMOptions -XX:+DisableExplicitGC -XX:+AlwaysPreTouch \
  -XX:G1NewSizePercent=30 -XX:G1MaxNewSizePercent=40 -XX:G1HeapRegionSize=8M \
  -XX:G1ReservePercent=20 -XX:G1HeapWastePercent=5 -XX:G1MixedGCCountTarget=4 \
  -XX:InitiatingHeapOccupancyPercent=15 -XX:G1MixedGCLiveThresholdPercent=90 \
  -XX:G1RSetUpdatingPauseTimePercent=5 -XX:SurvivorRatio=32 \
  -XX:MaxTenuringThreshold=1 -Dusing.aikars.flags=https://mcflags.emc.gs \
  -Daikars.new.flags=true \
  -jar "$JAR" nogui
