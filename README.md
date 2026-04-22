# Smart Campus API

## Overview
The Smart Campus API is a RESTful web service built using JAX-RS (Jersey) 
and deployed on an embedded Grizzly HTTP server. It manages Rooms and Sensors 
across a university campus. The API supports full CRUD operations for rooms 
and sensors, historical sensor readings, advanced error handling with proper 
HTTP status codes, and request/response logging.

**Base URL:** http://localhost:9091/api/v1

**Technology Stack:**
- Java JAX-RS (Jersey)
- Grizzly Embedded HTTP Server
- Maven
- In-memory storage using HashMap

**Core Resources:**
- Rooms - Manage campus rooms
- Sensors - Manage sensors deployed in rooms
- Sensor Readings - Track historical readings for each sensor

---

## How to Build and Run

### Prerequisites
- Java JDK 8 or higher
- Apache Maven
- NetBeans IDE (recommended)

### Steps to Run

1. Clone the repository:
https://github.com/TashmithBopage/Smart-Campus-API.git

2. Open the project in NetBeans:
   - Click File
   - Click Open Project
   - Select the cloned folder
   - Click Open Project

3. Build the project:
   - Right click the project name
   - Click Clean and Build
   - Wait for BUILD SUCCESS message

4. Run the project:
   - Right click the project name
   - Click Run
   - OR open Main.java and click the green Run button

5. Server will start and you will see this in the console:
Server started at http://localhost:9091/api/v1/
Press ENTER to stop the server...

6. Open Postman and start testing at:
http://localhost:9091/api/v1

---

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/v1 | Discovery endpoint |
| GET | /api/v1/rooms | Get all rooms |
| POST | /api/v1/rooms | Create a new room |
| GET | /api/v1/rooms/{id} | Get a specific room |
| DELETE | /api/v1/rooms/{id} | Delete a room |
| GET | /api/v1/sensors | Get all sensors |
| POST | /api/v1/sensors | Create a new sensor |
| GET | /api/v1/sensors?type={type} | Filter sensors by type |
| GET | /api/v1/sensors/{id}/readings | Get readings for a sensor |
| POST | /api/v1/sensors/{id}/readings | Add a reading for a sensor |

---

## Sample curl Commands

### 1. GET Discovery Endpoint
curl -X GET http://localhost:9091/api/v1

### 2. POST Create a Room
curl -X POST http://localhost:9091/api/v1/rooms 
-H "Content-Type: application/json" 
-d "{"id":"R1","name":"Lab","capacity":30}"

### 3. POST Create a Sensor
curl -X POST http://localhost:9091/api/v1/sensors 
-H "Content-Type: application/json" 
-d "{"id":"S1","type":"Temperature","status":"ACTIVE","currentValue":0.0,"roomId":"R1"}"

### 4. GET All Sensors Filtered by Type
curl -X GET "http://localhost:9091/api/v1/sensors?type=Temperature"

### 5. POST Add a Sensor Reading
curl -X POST http://localhost:9091/api/v1/sensors/S1/readings 
-H "Content-Type: application/json" 
-d "{"id":"READ1","timestamp":1710028800000,"value":30.5}"

### 6. DELETE a Room
curl -X DELETE http://localhost:9091/api/v1/rooms/R1

### 7. GET All Rooms
curl -X GET http://localhost:9091/api/v1/rooms

---

## Error Handling

| Status Code | Scenario |
|-------------|----------|
| 409 Conflict | Deleting a room that still has sensors |
| 422 Unprocessable Entity | Creating a sensor with invalid roomId |
| 403 Forbidden | Posting a reading to a MAINTENANCE sensor |
| 404 Not Found | Sensor or Room does not exist |
| 500 Internal Server Error | Unexpected server error |

Smart Campus API Report Question Answers: 

Part 1: Service Architecture and Setup 

1. JAX-RS Resource Lifecycle 

 The default behavior of the JAX-RS framework is to instantiate its resources classes for    each 
 request. What this implies is that a new instance of the resource will be generated each time 
 there is a request from the client side. 
 This is positive since there will be no state sharing among different clients. But since we are 
 using a centralized DataStore object in our coursework, which uses shared data structures like 
 HashMap, then we should pay attention to concurrent modifications. 
 Having more than one request at a certain time may lead to inconsistent results. 

2. HATEOAS (Hypermedia) 

 The idea of Hypermedia (HATEOAS - Hypermedia as the Engine of Application State) is a REST 
 guideline which states that hyperlinks are present in the responses from the API. 
 Not just providing data, the API also returns navigation hyperlinks like these: 
  /api/v1/rooms 
  /api/v1/sensors 
 In such a way, the API can be explored by the client even if the client does not know 
 beforehand about any API endpoint. 
 There are some advantages of implementing Hypermedia: 
  • Reduces dependency on hardcoded URLs 
  • Makes the API self-descriptive 
  • Improves flexibility when endpoints change 
  • Helps clients navigate the system more easily 
 When compared with documentation, HATEOAS provides a better mechanism to navigate 
 through an API. 

Part 2: Room Management 
 
1. Returning IDs vs Full Objects 
 
 When retrieving a list of rooms, there are two options, which include either returning just the 
 IDs or returning full objects. 
 Returning just IDs: 
  • It takes up less space and bandwidth 
  • Further requests needed to retrieve other details 
 Returning full objects: 
  • Gives all the necessary information in one request 
  • Takes up more space and requires extra bandwidth 
 Thus, the decision to be made should depend on what works best for the particular use case 
 scenario. 

2. DELETE Idempotency 

 The DELETE operation is considered idempotent, which means that calling the same request 
 several times will have the same effect. 
 In this implementation: 
  • Calling the DELETE request the first time deletes the room 
  • Calling the DELETE request again for the same room will not affect the state of the 
 system in any way 
 Even when the room does not exist anymore, the API should still be able to handle the request 
 without causing any issues. 

Part 3: Sensor Operations and Linking 

1. @Consumes(MediaType.APPLICATION_JSON) 

 The @Consumes(MediaType.APPLICATION_JSON) states that the request must contain data in 
 JSON format. 
 In case the client submits the content in other formats, for instance: 
  • text/plain 
  • application/xml 
 Then JAX-RS will automatically reject the content and respond to the request with an error 
 status code of: 
 415 Unsupported Media Type 
 This ensures that API processes only correctly formatted data and prevents errors caused by 
 unsupported input formats.  

2. QueryParameters vs PathParameters 

 The use of parameters such as: 
  ▪ /api/v1/sensors?type=CO2 
 is usually more effective when performing filtering operations. 
 Benefits of using query parameters: 
  • Optional and flexible  
  • Easier to include several filters 
  • More appropriate when searching for collections 
 The use of path parameters such as: 
  ▪ /api/v1/sensors/type/CO2 
 is usually more limiting and difficult to expand to multiple parameters. 
 Thus, query parameters offer a better solution for resource filtering. 

Part 4: Deep Nesting with Sub Resources 

1. Sub-Resource Locator Pattern 

 The sub-resource locator pattern allows delegating handling of nested resources to separate 
 classes. 
 For example: 
  • SensorResource handles sensors 
  • SensorReadingResource handles readings 
 This approach improves: 
  • Code organization 
  • Readability 
  • Maintainability 
 Instead of placing all logic in one large class, responsibilities are divided into smaller, focused 
 components. This makes the API easier to manage and extend, especially in large systems. 

Part 5: Advanced Error Handling, Exception Mapping and Logging 

1. Why HTTP 422 instead of 404 

 HTTP 422 (Unprocessable Entity) is more appropriate when: 
  • The request structure is valid 
  • But the data inside the request is incorrect 
 In this case: 
  • The JSON is correct 
  • But the roomId does not exists  
 HTTP 404 is used when a resource itself cannot be found via the URL, not for invalid data inside 
 a request. 
 Therefore, 422 provides a more accurate and meaningful response. 

2. Security Risks of Stack Traces 

 Exploring internal Java stack traces is dangerous for security reasons. 
 Such information may include: 
  • Names of classes and packages 
  • Paths of files 
  • System behavior 
 The attacker can use such data to find vulnerabilities in the system and launch attacks on it. 
 In order to avoid such issues, the API must return only a general error code (500). 

3. Why Use Filters for Logging 

 Using JAX-RS filters for logging is better because they handle cross-cutting concerns in a 
 centralized way. This means the logging logic is written once and automatically applied to all 
 incoming requests and outgoing responses, which keeps resource classes clean and focused 
 only on business logic. It also makes the system easier to maintain and update. In apart, adding 
 logging inside every method would make the code repetitive and harder to manage. Therefore, 
 filters provide a clean, efficient, and scalable solution for handling logging across the entire API. 

