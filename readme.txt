E6Data Distributed Query Processing Engine
==========================================

Architecture:
- Multi-process distributed system with 3 engine instances
- Socket-based communication between driver and engines
- Parallel CSV processing with multi-threading within each engine
- Round-robin file distribution for load balancing

Source Code Layout:
- source_code/engine_source_code/ - Engine implementation
- source_code/driver_source_code/ - Driver implementation
- start_engine.sh - Shell script to start engine instances
- start_driver.sh - Shell script to run driver program

Design Notes:
- Pure Java implementation with no external dependencies
- Socket-based communication for minimal overhead
- Multi-threaded CSV processing within each engine
- Efficient aggregation using partial statistics
- Memory-optimized for processing large datasets
- Increased buffer-size from default, to reduce I/O overhead

Instructions to Compile:
cd source_code/engine_source_code && mvn clean package
cd ../driver_source_code && mvn clean package
