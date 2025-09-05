#!/bin/bash
PORT=$1
cd source_code/engine_source_code
java -jar target/engine-1.0-SNAPSHOT-jar-with-dependencies.jar $PORT &