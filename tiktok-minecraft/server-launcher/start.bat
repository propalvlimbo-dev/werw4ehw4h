@echo off
title Minecraft Server (Paper 1.21.x + TikTokBridge)
chcp 65001 >nul

REM ============================================================
REM  Запуск Minecraft-сервера (Paper/Purpur/Spigot и т.д.)
REM
REM  1) Положи этот файл в ТУ ЖЕ папку, что и server.jar
REM     (если твой jar называется иначе, например paper-1.21.1-130.jar —
REM      либо переименуй его в server.jar, либо поправь имя в строке
REM      "java ... -jar server.jar nogui" ниже)
REM  2) Поставь нужный объём памяти в RAM= (в гигабайтах)
REM  3) Запусти этот .bat двойным кликом
REM ============================================================

set RAM=4G

if not exist server.jar (
  echo [!] Не найден server.jar рядом с этим start.bat.
  echo     Переименуй файл ядра сервера в server.jar, либо исправь
  echo     имя файла в start.bat вручную.
  pause
  exit /b 1
)

if not exist eula.txt (
  echo eula=true> eula.txt
  echo [i] Создан eula.txt со значением true ^(ты подтверждаешь EULA Minecraft^).
)

java -Xms%RAM% -Xmx%RAM% ^
  -XX:+UseG1GC -XX:+ParallelRefProcEnabled -XX:MaxGCPauseMillis=200 ^
  -XX:+UnlockExperimentalVMOptions -XX:+DisableExplicitGC -XX:+AlwaysPreTouch ^
  -XX:G1NewSizePercent=30 -XX:G1MaxNewSizePercent=40 -XX:G1HeapRegionSize=8M ^
  -XX:G1ReservePercent=20 -XX:G1HeapWastePercent=5 -XX:G1MixedGCCountTarget=4 ^
  -XX:InitiatingHeapOccupancyPercent=15 -XX:G1MixedGCLiveThresholdPercent=90 ^
  -XX:G1RSetUpdatingPauseTimePercent=5 -XX:SurvivorRatio=32 ^
  -XX:MaxTenuringThreshold=1 -Dusing.aikars.flags=https://mcflags.emc.gs ^
  -Daikars.new.flags=true ^
  -jar server.jar nogui

echo.
echo [i] Сервер остановлен. Окно не закроется само, чтобы ты видел лог ошибки (если была).
pause
