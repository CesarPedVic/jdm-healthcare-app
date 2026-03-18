# JDM Tracker

Java application for processing and analyzing Juvenile Dermatomyositis healthcare data.

## Project structure
- model: domain classes
- service: loading, analysis, reports
- repository: patient storage
- ui: command-line interface<<<<<<< HEAD
# JDM Healthcare Data Application
# JDM Tracker
## Project Description
JDM Tracker is a Java application made to work with medical data from patients with **Juvenile Dermatomyositis (JDM)**. JDM is a rare disease in children that causes muscle weakness, and doctors often monitor it using **CMAS scores** and **biomarkers** such as **CXCL10**, **TNFR2**, and **Gal-9**.

The goal of this project is to use the provided dataset in a meaningful way by building an object-oriented Java program that can store, organize, and analyze patient data over time.

## What the Application Does
The application is designed as a simple **patient monitoring system**. It can:
- load data from the JDM dataset
- represent patients, visits, lab results, biomarkers, and CMAS scores as Java objects
- track how a patient changes over time
- compare biomarker values with CMAS scores
- generate simple patient summaries

## Why This Project
The dataset is longitudinal, which means each patient has data collected at different moments in time. Because of that, object-oriented programming is a good fit for this project. It allows the data to be modeled clearly using classes such as:
- `Patient`
- `Visit`
- `CMASScore`
- `BiomarkerMeasurement`
- `LabResult`

This makes the program easier to understand, organize, and extend.

## Main Idea
The main idea behind JDM Tracker is to help explore disease progression in JDM patients by combining clinical scores and biomarker data in one system. It can be used as a small prototype for a clinical or research support tool.

## Technologies Used
- Java
- Object-Oriented Programming
- File handling / CSV reading
- Java collections

## Conclusion
This project shows how real healthcare data can be modeled and processed in Java using object-oriented design. It provides a structured way to work with patient records and better understand changes in disease activity over time.
=======
cat > README.md <<'EOF'
# JDM Tracker

Java application for processing and analyzing Juvenile Dermatomyositis healthcare data.

## Project structure
- model: domain classes
- service: loading, analysis, reports
- repository: patient storage
- ui: command-line interface
EOF# JDM Healthcare Data Application
>>>>>>> 6aa2c2d (Create project folder structure)
