# JDM Tracker

Java application for processing and analyzing Juvenile Dermatomyositis healthcare data.

## Project Description
JDM Tracker is a Java application built to work with longitudinal medical data from patients with Juvenile Dermatomyositis (JDM).

The application is designed to:
- load patient data from the provided dataset
- represent patients, visits, lab results, biomarkers, and CMAS scores as Java objects
- track how a patient changes over time
- compare biomarker values with CMAS scores
- generate simple patient summaries

## Features
- Load data from multiple CSV files
- Store patients in a repository
- Create visits from dated measurements
- Load CMAS scores
- Detect biomarkers such as CXCL10, TNFR2, and Gal-9
- Show patient history through a CLI menu
- Show simple patient progression analysis

## Project Structure
- `model`: domain classes
- `repository`: stores patients
- `service`: loading, analysis, reporting
- `ui`: command-line interface

## How to Compile
```bash
javac src/Main.java src/model/*.java src/repository/*.java src/service/*.java src/ui/*.java
