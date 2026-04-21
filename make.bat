@echo off

cd /d %~dp0

call mvn clean package -Dmaven.build.skipAssembly=false -DskipTests