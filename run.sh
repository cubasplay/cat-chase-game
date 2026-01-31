#!/bin/bash
mkdir -p bin
javac -d bin -sourcepath src src/com/catgame/Main.java
cp -r src/resources bin/
java -cp bin com.catgame.Main
