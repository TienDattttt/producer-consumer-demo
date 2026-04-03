# Producer Consumer Demo Run Guide

This workspace now contains a self-contained Maven project that demonstrates the Java implementation of the one-producer, one-consumer, single-slot Producer-Consumer model. The Java demo is for implementation illustration and test evidence only; Promela/SPIN model checking is still the formal verification tool for the thesis.

## Requirements

- JDK 17 or newer
- Maven 3.9 or newer

## Windows PowerShell

```powershell
mvn clean test
mvn verify
mvn surefire-report:report-only -DlinkXRef=false
java -cp target/classes org.example.producerconsumer.ProducerConsumerDemo
Start-Process target\site\jacoco\index.html
Start-Process target\reports\surefire.html
```

## Bash

```bash
mvn clean test
mvn verify
mvn surefire-report:report-only -DlinkXRef=false
java -cp target/classes org.example.producerconsumer.ProducerConsumerDemo
xdg-open target/site/jacoco/index.html
xdg-open target/reports/surefire.html
```

## Useful Commands

- Run unit tests only: `mvn test`
- Run tests and JaCoCo coverage: `mvn verify`
- Generate Surefire HTML report: `mvn surefire-report:report-only -DlinkXRef=false`
- Run the demo main class: `java -cp target/classes org.example.producerconsumer.ProducerConsumerDemo`
- Check Allure CLI: `allure --version`
- If Allure CLI exists, generate HTML report: `allure generate target/allure-results --clean -o target/allure-report`
- After the first successful dependency download, you can optionally add `-o` for offline reruns.

## Report Locations

- JaCoCo HTML: `target/site/jacoco/index.html`
- Surefire HTML: `target/reports/surefire.html`
- Raw test XML/TXT: `target/surefire-reports`
- Allure raw results: `target/allure-results`
- Demo console log: `artifacts/outputs/demo-run.txt`
- Maven logs saved for Word: `artifacts/outputs`
