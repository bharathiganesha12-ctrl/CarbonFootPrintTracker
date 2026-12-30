# Carbon Emission Footprint Tracker

A Java web application for estimating the carbon footprint of daily activities. Users can log a bus journey, electricity use, food consumption or water use and review their estimated emissions in a personal report.

## How it works

1. Sign in and choose an activity.
2. Enter a positive quantity in the unit shown for that activity.
3. The backend associates the entry with the user and records the date in MySQL.
4. The report uses activity-specific emission factors to estimate the footprint.

**Estimated CO₂ = quantity logged × CO₂ per unit**

For example, a 12 km bus journey uses the bus emission factor per kilometre. The estimate depends on the factor stored in the database.

| Category | Example activities | Units |
| --- | --- | --- |
| Transportation | Bus, train, gasoline car, domestic flight | km |
| Energy | Electricity, natural gas, heating oil | kWh, m³, litres |
| Food | Vegetables, chicken, fish, dairy | kg |
| Water | Tap water, shower, dishwasher | litres, minutes, cycles |

## Technology

- **Frontend** — HTML5, CSS3 and JavaScript
- **Backend** — Java, Spring Boot and Spring MVC REST controllers
- **Persistence** — MySQL 8.0 and Jakarta Persistence (JPA)
- **Build** — Maven and Lombok

## Run locally

Open the folder containing `pom.xml`. Check the Java version specified there and install a compatible JDK. Use Maven or the project's Maven wrapper if included.

### 1. Prepare MySQL

Run this statement in MySQL Workbench.

```sql
CREATE DATABASE IF NOT EXISTS carbon_tracker_db;
```

Check the project's SQL scripts and JPA configuration for table creation. Import any required schema and seed data. An empty database alone does not provide user records or emission factors. Make sure each activity has a matching factor and unit before interpreting reports.

### 2. Configure the database connection

Set these Spring Boot environment variables in your IDE's run configuration or local shell. Replace the example credentials locally and keep passwords out of version control.

| Variable | Local example |
| --- | --- |
| SPRING_DATASOURCE_URL | jdbc:mysql://localhost:3306/carbon_tracker_db |
| SPRING_DATASOURCE_USERNAME | tracker_user |
| SPRING_DATASOURCE_PASSWORD | your_local_password |

### 3. Start the backend

Run the following from the folder containing `pom.xml` if the Spring Boot Maven plugin is configured.

```sh
mvn spring-boot:run
```

Alternatively, run `com.example.demo.DemoApplication` from your IDE.

### 4. Check the API

Use the port shown in the startup log. With the default port, open [the test endpoint](http://localhost:8080/api/activity/test). The response should include `API is working!`. This checks the controller only. Use an existing test account to check database writes and reports.

The controller allows browser requests from `http://localhost:8080`. If the frontend runs separately, check its origin and API URL against the backend configuration.

## Activity API

All paths below use the prefix `/api/activity`. Replace `{userId}` with an existing user's numeric ID.

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/test` | Check the API response |
| GET | `/categories` | List activities and their units |
| POST | `/log/{userId}` | Record an activity |
| GET | `/report/{userId}` | Retrieve a personal emissions report |
| GET | `/summary/{userId}` | Retrieve dashboard estimates |
| GET | `/recent/{userId}` | Reserved for recent activity history |

### Example request

To record a 12 km bus trip for an existing user with ID 1, send a POST request to `/api/activity/log/1` with the content type `application/json`.

```json
{
  "category": "Transportation",
  "subCategory": "Bus",
  "activityValue": 12
}
```

## Reporting limitations

In the documented controller, the recent activity endpoint returns an empty list. The summary reuses total emissions for the monthly figure, divides the total by 30 for the daily average and uses a fixed baseline of 100 for savings. These values are provisional. Date-filtered totals and a user-specific baseline are needed for reliable comparisons.
