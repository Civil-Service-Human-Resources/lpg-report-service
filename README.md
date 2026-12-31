# Report Service

## Purpose

Spring Boot based RESTful API for generating CSV reports for modules completed, bookings made and learner record summaries. Report Service is called by the management site, acts as a client of identity, CSRS, learner record and learning catalogue, aggregating the four data sources together into an extract for admin users.

### Booking Report

The booking report generates an MI extract of the bookings registered within a given time window. The data dependencies of bookings (from learner-record), civil servants (from CSRS), events (from learning-catalogue) and identities (from identity-service) are requested asynchronously, synchronising on report generation after all requests are complete, enabling the data to be collected in parallel.

### Module Report

The module completion report generates an MI extract of the learning modules completed by users within a given time window, and filtered depending on the roles such that organisation reporters see only module completion records for users within their organisation. A full breakdown of roles is available in Confluence. The data dependencies of module records (from learner-record), civil servants (from CSRS), course modules (from learning-catalogue) and identities (from identity-service) are requested asynchronously, synchronising on report generation after all requests are complete, enabling the data to be collected in parallel.

### Learner Record Export

The learner record export generates a zipped CSV export of course completion events.

Endpoints under `/learner-record`:
- `GET /learner-record/export` or `GET /learner-record/download`: Exports and downloads the learner record zip archive for the currently authenticated user.
- `GET /learner-record/export/{userId}` or `GET /learner-record/download/{userId}`: Exports and downloads the learner record zip archive for the specified user ID (`userId`).
- `GET /learner-record/events`: Exports learner record events as a CSV report.

### Logging

Booking and Module Report generation requests are logged at the controller level by default at the INFO log level, logging the user ID and from/to date parameters for each report request.


## Component overview

![C4 Component diagram for Report Service](diagram/report-service-component.png)

See the `diagram` folder for diagram source in draw.io XML format

# Implementation

lpg-report-service includes the following technical implementation:

* Actuator is included to monitor the application health.

### Build

* Java 25
* Spring Boot 4.2.0
* Maven 3.10.2
* Maven Wrapper 3.3.4
* Docker 4.15.0
* Other dependencies are available in [pom.xml](pom.xml)

### Running Locally

The application requires Java 25 installed to build and run.

Run the application either using IDE e.g. Intellij or Maven or Docker as follows:

* Intellij: Use any one of the following run config option:
  * `` Run -> Run 'lpg-report-service [bootRun]' ``
  * `` Run -> Debug 'lpg-report-service [bootRun]' ``

* Maven:
  * `` ./mvnw clean install ``
  * `` ./mvnw spring-boot:run ``

* Docker:
    * `` docker build -t lpg-report-service:latest . ``
    * `` docker run -it --rm -p 8080:8080 lpg-report-service ``

### Azure Build Pipeline

* Azure build pipeline is used for the docker container build for the deployment in higher environment.
* Azure build pipeline configuration is available in [azure-pipeline.yml](azure-pipelines.yml) file.

### Runtime 

#### Other LPG Services

- `identity-service` for oAuth2 token validation on all requests
- `learner-record` for retrieving learner record data on bookings and course completion
- `civil-servant-registry-service` for getting civil servant user profile data
- `learning-catalogue` for fetching the course details for completed courses

## Licenses

Report Service is licensed by the MIT license, see `LICENSE` in the root folder for details. Dependent applications are licensed as according to their respective readme and license files.

