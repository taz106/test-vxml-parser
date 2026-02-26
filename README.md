# HomeTask - VXML Parser & REST API

This project is a Spring Boot application that parses VXML files, stores the extracted fields and items into MongoDB, and provides a REST API to retrieve them.

## Features
- **VXML Parsing**: Automatically parses `vol/SampleVXML.xml` on startup.
- **Persistence**: Stores parsed data in a MongoDB collection.
- **REST API**: Single endpoint to fetch items associated with a specific field name.
- **Validation**: Strict alphanumeric and length validation for API parameters.
- **Dockerized**: Multi-stage Docker build for easy deployment.

## Prerequisites
- Docker and Docker Compose installed.

## How to Run

### 1. Start the Stack
Bring up the application and MongoDB containers:
```bash
docker-compose up --build
```

### 2. Verify Startup
Check the logs to ensure the VXML file was parsed and fields were inserted:
```bash
docker-compose logs -f app
```
You should see: `[VXML] Successfully inserted X fields into MongoDB.`

### 3. Use the API
Retrieve items for a specific `fieldName`:
```bash
curl "http://localhost:8080/GetItemsFromField?fieldName=confirm"
```

## API Specification

### GET `/GetItemsFromField`
Fetches a list of responses for a given field name.

**Parameters:**
- `fieldName` (Required): String, alphanumeric, max 100 characters.

**Example Response:**
```json
{
  "responses": ["out=\"yes\"", "out=\"no\""]
}
```

**Error Handling:**
- `400 Bad Request`: If `fieldName` is empty, contains special characters, or is too long.
- `404 Not Found`: If no items exist for the provided field name.

## Configuration
- The VXML file to parse is located at `./vol/SampleVXML.xml`.
- Database settings are managed via environment variables in `docker-compose.yaml`.
