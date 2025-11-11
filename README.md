# GARDE-Chat - The University of Utah Chatbot Authoring Tool - README

GARDE-Chat is an open-source platform designed to facilitate the development, deployment, and dissemination of chatbot-based digital health interventions across different domains and settings. GARDE-Chat allows users to create rules-based chatbots, Large Language Models (LLM)-based chatbots, or hybrid chatbots with rule-based and LLM-based components. The platform also provides API integration so external system can register, monitor, and receive notifications about the status of chatbot sessions. Chatbot sessions include data content (discrete data collected by the chatbot), conversation transcript, and chatbot session metadata (i.e., when a chatbot session started and when it finished).

GARDE-Chat project website (https://bitbucket.org/bmi-delfiol/garde-chat-repository)

GARDE project website (https://bitbucket.org/RickSlc/garde-project/)

## GARDE-Chat Project Tech

GARDE-Chat requires two servers:

1. GARDE-Chat Webapplication - SpringBoot application with an embedded Angular webapp

2. Database - a PostgreSQL database

Each one of the servers has been implemented using Docker as follows:

| Project                                                 | Docker build                                    | Docker image               | Docker container  |
|---------------------------------------------------------|-------------------------------------------------|----------------------------|-------------------|
| uauthorbot-webapp                                       | source/docker-build.sh | uauthorbot/uauthorbot-webapp | uauthorbot-webapp |
| (See [PostgreSQL project](https://www.postgresql.org/)) | [postgreSQL](https://hub.docker.com/_/postgres) | postgres         | uauthorbot-db     |


## Deploying GARDE-Chat using Docker


The following instructions explain how to deploy GARDE-Chat using Docker and initialize a database with pre-authored chatbot.

Prerequisite - Docker is installed running.

1. Setup access to the Nexus Image repository to download GARDE-Chat docker image at https://nexus.chpc.utah.edu/

Contact a member of the Knowledge Management Mobiliziation Team to set up access (KMM team)

2. Create 3 folders in your local directory to store the following data: application properties, application logs, and bot Import. 
The Bot Import is optional, but it is required if initialize a database is desirable.
```shell
mkdir /yourLocalDirectory/properties
mkdir /yourLocalDirectory/logs
mkdir /yourLocalDirectory/botImport
```
The application logs will be stored in the logs folder.

3. Edit the following content in a file named docker-compose.yml (in directory) and replace the following
- database password from <span style="color: red">uauthorbotChangeme</span> to a password of choice.
- Your local directory to the existing directories created on the previous step 

```yaml
version: '3.8'
services:
  # Postgres
  uauthorbot-db:
    image: postgres
    restart: always
    environment:
      - POSTGRES_DB=uauthorbot
      - POSTGRES_USER=uauthorbot
      - POSTGRES_PASSWORD=uauthorbotChangeme
    ports:
      - 5433:5432
    networks:
      - uauthorbotNetwork

  uauthorbot-webapp:
    image: nexus.chpc.utah.edu:8083/uauthorbot/uauthorbot-webapp
    restart: always
    depends_on:
      - uauthorbot-db
    environment:
      - SPRING_PROFILES_ACTIVE=dockerpostgresql
    ports:
      - 8080:8080
    networks:
      - uauthorbotNetwork
    volumes:
      - /yourLocalDirectory/botImport:/shared/uauthorbot/botImport
      - /yourLocalDirectory/logs:/shared/uauthorbot/logs
      - /yourLocalDirectory/properties:/shared/uauthorbot/properties

networks:
  uauthorbotNetwork:
    name: uauthorbotNetwork
```

4. Application configuration: In order to run Uauthorbot application, it is necessary to setup some variables for the 
   system. These variables are: database password, Jason Webtoken Secret, and enviroment name. To set those variables, 
   create a file named application-dockerpostgresql.properties and place that file in the directory 
   /youLocalDirectory/properties edit the file so it contains the following content:
```properties
spring.datasource.url=jdbc:postgresql://uauthorbot-db:5432/uauthorbot
spring.datasource.password=uauthorbotChangeme

#Json Webtoken secret (must be 128 char long minimum)
jwt.secret=SecretkeyChangemeSecretkeyChangemeSecretkeyChangemeSecretkeyChangemeSecretkeyChangemeSecretkeyChangemeSecretkeyChangemeSecretkeyChangemeSecretkeyChangemeSecretkeyChangemeSecretkeyChangemeSecretkeyChangeme
#3 minutes validity - in milliseconds
jwt.token.validity=180000

settings.cors_origin:http://localhost:4200,http://localhost:4201,https://yourServerUrlHere 
uauthorbot.environment=DOCKER-PRODUCTION
uauthorbot.log.path = /shared/uauthorbot/logs/
uauthorbot.server-base-url = https://yourServerUrlHere
```

Set the spring.datasource.password as the password previously entered in the docker-compose.yml file.

Set the jwt.secret with a value you wish for the authentication keys. This secret is used by the system to generate a
authentication token that is delivered to the client's browser in a cookie. That authentication key is then used 
in subsequent communication exchange between the client's browser and the server.

Set the property uauthorbot.environment to a value that represents the environment for that server. This could be DEV, TEST, 
PROD.

5. Database initialization. Before you run the above docker compose script you may have been provided with initial 
   chatbot content (a file named botImportContent.json). If so that file is provide, please place that file in a folder
   /youLocalDirectory/botImport
```shell
cp botImportContent.json /youLocalDirectory/botImport
```


6. After updating the docker-compose.yml file, run the docker-compose.
```shell
docker-compose up
```

7. Open Docker Desktop and validate the GARDE-Chat is running. The two containers should be green. Watch
   carefully to ensure they are NOT constantly restarting after a few seconds. This means there is a problem with the
   configuration. If a container is restarting, stop it and check the /yourLocalDirectory/logs files.

8. Once the two containers are running, run the demo - open a web browser to http://YOURSERVERURL:8080/ubot and login.
   If the database has been initialized, the initial(/default) username is 'admin' and password is 'secret123'.
   If the database has not been initialized, then click on "Sign up" and enter the username and password of your choice 
   and mark the user as Admin. Only administrator users can create other users. After the first user is created the 
   Sign up option will no longer allow future sign ups.

   <img src="images/signup.png" alt="GARDE-Chat initial user sign up"/>


## Endpoints API

### Register Chatbot Session Endpoint

`POST https://<YOUR-SERVER-URL>/ubot/coordinator/registerSession`

#### Curl Command

You can use the curl command below to send a POST request to the register session endpoint.

```bash
curl -X POST https://YOUR-SERVER-URL/ubot/coordinator/registerSession \
     -H 'Content-Type: application/json' \
     -d '{...}'
```

Replace `{...}` with the JSON-formatted string of the parameters you need to provide.

#### Parameters

Here is brief documentation about the JSON-formatted parameters:

- `chatbotId`: Identifier for the chatbot.
- `sessionId`: (Optional) If not provided, one will be created. Must be unique.
- `initialIntent`: Initial node where the conversation should start.
- `startBy`: (Optional) Session start time.
- `finishBy`: (Optional) Session finish time.
- `initialData`: (Optional) Initial data for the session, this is a map of value pair data based on the chatbot slots
- `label`: (Optional) Label for the bot.
- `profile`: (Optional) Profile information for the session.
- `callbackUrl`: (Optional) Callback url for the session.
- `chatbotDisplayAvatar`: (Optional) Avatar url for the chatbot.
- `chatbotDisplayName`: (Optional) Display name for the chatbot.
- `userDisplayAvatar`: (Optional) Avatar url for the user.
- `userDisplayName`: (Optional) Display name for the user.
- `smsPhoneNumber`: (Optional) A ten (10) digit, US only, phone number of the user. If a twilio account is present for the chatbot, the system will automatically launch a chatbot session by texting the user on this phone number. This automatic launch will happen immediately, or by the startBy date (if provided).
- `allowMappedTransitionInput`: (Optional) If this flag is on, the chatbot will accept entry from the user to map the buttons. The first button will be mapped to the number "1", the second to the number "2", and so on. It is important to set this value to true when the chatbot session will be carried over SMS texting with the user.
- `offerMappedTransitionsInputUtterance`: (Optional) If this flag is on, the chatbot will offer mapped transitions injected in the text (on the proper language). It is important to set this value to true when the chatbot session will be carried over SMS texting with the user.
- `createSessionSecret`: Secret key for the session creation.

#### Response

| Field       | Type | Description                            |
|-------------| ------ |----------------------------------------|
| `sessionId` | `string` | The ID of the newly created session.   |

For successful API call, the `status` will be 'Success' and for failed API call, it will be 'Failure'. The message field will contain further details on the outcome of the API call.

#### Example
```bash
curl -X POST https://YOUR-SERVER-URL/ubot/coordinator/registerSession \
     -H 'Content-Type: application/json' \
     -d '{
         "chatbotId":"chatbotUrlId",
         "sessionId": "OptionalID"
         "initialIntent":"ID-OF-THE-INITIAL-NODE",
         "startBy":"2024-07-02T06:00:00.000Z",
         "finishBy":"2024-07-03T06:00:00.000Z",
         "initialData":{
                         "language":"",
                         "patient_name", "John Doe",
                         "sisters":"1",
                         "brothers":"4",
                         "sons":"1",
                         "daughters":"1"
                     },
         "label":"BOT LABEL HERE. E.g. Virtual Assistant",
         "profile":"profile1|profile2",
         "callbackUrl":"http://localhost:8080/ubot/callback/test",
         "chatbotDisplayAvatar":"https://randomuser.me/api/portraits/women/2.jpg",
         "chatbotDisplayName":"ChatbotDisplayNameHere",
         "userDisplayAvatar":"https://randomuser.me/api/portraits/men/1.jpg",
         "userDisplayName":"UserDisplayNameHere",
         "smsPhoneNumber": "5554441122",
         "allowMappedTransitionInput":true,
         "offerMappedTransitionsInputUtterance":true,
         "createSessionSecret":"sessionSecret123"
        }'
```

#### Launch Chatbot Session

A chatbot session can be launched with following URL
https://YOUR-SERVER-URL/ubot/chatapp/SESSION-ID

### Retrieve Chatbot Session Info Endpoint

A GET request to the "Retrieve Chatbot Session" endpoint returns the details of a specific chatbot session.


`GET https://SERVERURL/ubot/coordinator/chatbot/CHATBOTURLID/CHABOTSESSIONSECRET/session/SESSIONID`

Note: You need to replace `SERVERURL`, `CHATBOTURLID`, `CHABOTSESSIONSECRET` and `SESSIONID` with actual values.

#### Curl Command

```bash
curl -X GET 'https://SERVERURL/ubot/coordinator/chatbot/CHATBOTURLID/CHABOTSESSIONSECRET/session/SESSIONID'
```

### Response

The response includes session ID, label, timestamps, status, and user details. It also provides transcript entries from the chatbot session.

Here is a sample response:

```json
{
    "sessionId": "SESSIONID",
    "label": "Virtual Assistant",
    "createTsMillis": 1719605438162,
    "finishTsMillis": 0,
    "status": "IN_PROGRESS",
    "statusReason": "",
    "userDisplayName": "You",
    "chatbotDisplayName": "EVA",
    "userDisplayAvatar": "",
    "chatbotDisplayAvatar": "",
    "allowMappedTransitionInput": null,
    "offerMappedTransitionsInputUtterance": null,
    "profile": null,
    "data": {
        "language": "",
        "openchattext": "",
        "openai_thread_id": "",
        "llm_utterance_reference": "",
        "sisters": "",
        "brothers": "",
        "sons": "",
        "daughters": ""
    },
   "transcript": {
      "entries": [
         {
            "source": "USER",
            "chatNodeId": "ID-OF-THE-INITIAL-NODE",
            "content": {
               "recipient_id": null,
               "text": null,
               "image": null,
               "payload": "/ID-OF-THE-INITIAL-NODE",
               "buttons": []
            },
            "datetimeMillis": 1719605439827
         },
         {
            "source": "CHATBOT",
            "chatNodeId": "ID-OF-THE-INITIAL-NODE",
            "content": {
               "recipient_id": null,
               "text": "Hi valuable customer",
               "image": null,
               "payload": null,
               "buttons": []
            },
            "datetimeMillis": 1719605439827
         },
         {
            "source": "CHATBOT",
            "chatNodeId": "greet-e88ebc7a-0370-691a-b2bc-e15f9b3dd50d",
            "content": {
               "recipient_id": null,
               "text": "I'm a chatbot. An automated virtual assistant.",
               "image": null,
               "payload": null,
               "buttons": []
            },
            "datetimeMillis": 1719605439827
         },
         {
            "source": "CHATBOT",
            "chatNodeId": "ID-OF-THE-INITIAL-NODE",
            "content": {
               "recipient_id": null,
               "text": "On behalf of the Organization ABC, I’m reaching out to people who might benefit from a new lab testing.",
               "image": null,
               "payload": null,
               "buttons": [
                  {
                     "title": "Hi",
                     "payload": "/intro",
                     "profile": null
                  },
                  {
                     "title": "I do not wish to chat",
                     "payload": "/do-not-wish-to-chat",
                     "profile": null
                  }
               ]
            },
            "datetimeMillis": 1719605439827
         }
      ]
   }
}
```

#### Important Note

This API does not have any input parameters. The required parameters are embedded within the URL itself. Server-side authentication may be in place, so ensure that the secret keys and tokens used in the URL path parameters (`CHATBOTURLID`, `CHABOTSESSIONSECRET` and `SESSIONID`) are valid and have necessary permissions.

Ensure that you replace `SERVERURL`, `CHATBOTURLID`, `CHABOTSESSIONSECRET`, and `SESSIONID` in the URL with the actual values.

