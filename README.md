# RU Crime Incident Analysis Database

A Java-based crime incident analysis system that organizes and queries real-world Rutgers University public safety records using a custom hash table implementation.

## Overview

This project ingests Rutgers campus public safety datasets and provides efficient lookup, categorization, and analytical operations over thousands of incident records. The core data structure is a separate-chaining hash table with dynamic rehashing, designed to maintain O(1) average-case performance as dataset size grows.

## Features

- **Hash Table Engine** — Custom separate-chaining hash table with collision handling and load-factor-based dynamic rehashing
- **CSV Ingestion** — Parses and validates real Rutgers NB public safety records (May–July 2025)
- **Incident Categorization** — Groups incidents by category, location, and time
- **Location Ranking** — Ranks campus locations by incident frequency
- **Dataset Merging** — Combines multiple monthly datasets into a unified database
- **Deletion Support** — Removes individual records while preserving table integrity

## Project Structure

```
ru-crime-database/
├── src/crime/
│   ├── RUCrimeDatabase.java   # Core hash table implementation
│   ├── Incident.java          # Incident data model
│   ├── Category.java          # Category classification logic
│   ├── Driver.java            # Entry point & demo
│   ├── StdIn.java             # Input utility
│   └── StdOut.java            # Output utility
├── test/
│   └── RUCrimesDatabaseTest.java  # JUnit test suite
├── data/
│   ├── NB2025May.csv
│   ├── NB2025June.csv
│   ├── NB2025July.csv
│   └── NB2025Combined.csv
└── lib/
    ├── cs112.jar
    ├── junit-4.13.2.jar
    └── hamcrest-core-1.3.jar
```

## Technical Highlights

- Separate-chaining collision resolution for uniform distribution of records
- Load-factor monitoring triggers automatic rehashing to preserve lookup efficiency
- Analytical pipeline supporting multi-field queries (category, location, date range)
- Processes real-world datasets: New Brunswick campus safety records from May–July 2025

## How to Run

**Compile:**
```bash
javac -cp lib/cs112.jar -d out src/crime/*.java
```

**Run:**
```bash
java -cp out:lib/cs112.jar crime.Driver
```

**Run Tests:**
```bash
javac -cp lib/cs112.jar:lib/junit-4.13.2.jar:lib/hamcrest-core-1.3.jar:out -d out test/*.java
java -cp out:lib/cs112.jar:lib/junit-4.13.2.jar:lib/hamcrest-core-1.3.jar org.junit.runner.JUnitCore crime.RUCrimesDatabaseTest
```

## Technologies

- **Language:** Java
- **Data Structures:** Hash Table (separate chaining), dynamic resizing
- **Testing:** JUnit 4
- **Data:** Real Rutgers University NB public safety incident records (CSV)
