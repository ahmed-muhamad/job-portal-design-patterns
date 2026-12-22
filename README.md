# Job Portal: Desktop Recruitment Platform with GoF Design Patterns

A desktop recruitment system in Java where applicants search for and apply to jobs, and companies post vacancies and review applications. It was built to apply Gang of Four design patterns (Singleton, Factory Method, Observer and Strategy) inside a working application with a custom dark-themed Swing interface. Alongside the application, the team produced a full project management plan for the same product.

| | |
|---|---|
| Course | CSE441 Software Project Management, Ain Shams University |
| Term | Fall 2025 |
| Stack | Java 17, Swing, Java object serialisation |
| Type | Team project, 4 members |

## Features

**Applicants**
- Register, sign in and maintain a profile
- Search jobs by keyword, location and type (full-time, part-time, remote, contract)
- Switch the result ordering at runtime: default, highest salary or title relevance
- Save jobs, apply with a tailored resume and track each application's status
- Receive notifications when a job they follow is changed

**Companies**
- Maintain a company profile
- Create, edit, deactivate and reactivate job postings
- Review applications and resumes, then accept or reject candidates

All users, jobs and applications are saved between sessions.

## Design patterns

| Pattern | Where | Why |
|---|---|---|
| Singleton | `services/DataManager` | One shared data store that owns all users, jobs and applications and handles saving to disk |
| Factory Method | `factory/UserFactory` | Creates `Applicant` or `Company` objects behind the abstract `User` type, so registration code does not depend on concrete classes |
| Observer | `observer/JobSubject`, `observer/JobObserver` | `Job` notifies every subscribed `Applicant` when its title, location, description, type or status changes |
| Strategy | `strategy/*` | `JobService` delegates searching to interchangeable `Default`, `SalaryPriority` and `Relevance` strategies selected at runtime |

```mermaid
classDiagram
    class JobSearchStrategy {
        <<interface>>
        +search(jobs, keyword, location, type, minSalary, maxSalary) List~Job~
    }
    JobSearchStrategy <|.. DefaultSearchStrategy
    JobSearchStrategy <|.. SalaryPrioritySearchStrategy
    JobSearchStrategy <|.. RelevanceSearchStrategy
    JobService o-- JobSearchStrategy : delegates to
    JobSubject <|.. Job
    JobObserver <|.. Applicant
    Job o-- JobObserver : notifies
    User <|-- Applicant
    User <|-- Company
    UserFactory ..> User : creates
```

## Project management plan

For the same product (as the Job Recruitment and Applicant Tracking System, JRATS) the team prepared a complete project plan covering the project charter, work breakdown structure, Gantt chart, activity-on-node network and critical path, PERT time estimates, cost estimate, cash flow, NPV, payback period and ROI, a probability-impact risk matrix, a RACI chart and resource allocation. See [docs/jrats-project-management-plan.pdf](docs/jrats-project-management-plan.pdf).

## Getting started

Requirements: JDK 11 or later (17 recommended).

```sh
# Linux / macOS
javac -d bin src/Main.java $(find src/com/jobportal -name "*.java")
java -cp bin Main
```

```powershell
# Windows PowerShell
javac -d bin src/Main.java (Get-ChildItem -Recurse src/com/jobportal/*.java | Select-Object -ExpandProperty FullName)
java -cp bin Main
```

The bundled `jobportal_data.bin` contains sample data. Demo accounts (password `123456`): applicants `omar` and `ahmed`, companies `Comp` and `comp2`.

## Repository structure

```
src/Main.java
src/com/jobportal/
  models/      User, Applicant, Company, Job, Application, profiles
  services/    AuthService, JobService, ApplicationService, DataManager
  factory/     UserFactory
  observer/    JobSubject, JobObserver
  strategy/    search strategies
  enums/       ApplicationStatus
  ui/          Swing front end, theme and reusable components
docs/          design report and project management plan
```

## Documentation

- [Application design report](docs/job-portal-design-report.pdf)
- [JRATS project management plan](docs/jrats-project-management-plan.pdf)

## Team

Ahmed Ehab El-Baramony, Ahmed Mohamed Mostafa, Omar Tamer, Hesham El-Afandi.
