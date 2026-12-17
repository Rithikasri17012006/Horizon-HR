
# Day 1 - HorizonHR Platform Information

## Objective
Understand Java runtime and JVM environment information
in the context of the HorizonHR application.

## Concepts Practised
- Java system properties
- Runtime class
- JVM memory information
- Available processors
- Compiling and executing Java without an IDE
- Bytecode inspection
- Class loading information

## Execution

Compile:

    javac HorizonHRPlatformInfo.java

Run:

    java HorizonHRPlatformInfo

Inspect bytecode:

    javap -c HorizonHRPlatformInfo

Inspect class loading:

    java -verbose:class HorizonHRPlatformInfo

## Project Connection
This exercise checks the Java runtime environment in which
the HorizonHR application executes.
