@echo off
cd /d "d:\新建文件夹\kebi-supermarket\backend\src\main\resources"
mysql -u root -proot --default-character-set=utf8mb4 -e "DROP DATABASE IF EXISTS kebi_supermarket; CREATE DATABASE kebi_supermarket CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
mysql -u root -proot --default-character-set=utf8mb4 kebi_supermarket < schema.sql
mysql -u root -proot --default-character-set=utf8mb4 kebi_supermarket < data.sql
echo Database initialized successfully!