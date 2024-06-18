# UAUTHORBOT - The University of Utan Chatbot Authoring Tool - README

UAUTHORBOT is a chatbot authoring tool and a chatbot engine that allows users to create rules based chatbot 
as well chatbots based on Large Language Models (LLM) or a mix of the two. The tool also provides API integration so 
external system can register, monitor, and get notifications about the status of chatbot sessions. Chatbot session data
include data content (discrete data collected by the chatbot), conversation transcript, and chatbot session metadata
(when chatbot started and when it finished)

UAUTHORBOT project website (TBD)

## UAUTHORBOT Project Tech

UAUTHORBOT requires two servers:

1. UAUTHORBOT Webapplication - SpringBoot application with an embedded Angular webapp

2. Database - a PostgreSQL database

Each of the servers have been implemented using Docker as follows:

| Project                                                 | Docker build                                    | Docker image               | Docker container  |
|---------------------------------------------------------|-------------------------------------------------|----------------------------|-------------------|
| uauthorbot-webapp                                       | source/docker-build.sh | uauthorbot/uauthorbot-webapp | uauthorbot-webapp |
| (See [PostgreSQL project](https://www.postgresql.org/)) | [postgreSQL](https://hub.docker.com/_/postgres) | postgres         | uauthorbot-db     |


## Deploying UAUTHORBOT using Docker


The following instructions explain how to deploy UAUTHORBOT using Docker and initialize a database with pre-authored chatbot.

Prerequisite - Docker is installed running.

1. Setup access to the Nexus Image repository to download UAUTHORBOT docker image at https://nexus.chpc.utah.edu/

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

settings.cors_origin:http://localhost:4200,http://localhost:4201
uauthorbot.environment=DOCKER-PRODUCTION
uauthorbot.log.path = /shared/uauthorbot/logs/
```

Set the spring.datasource.password as the password previously entered in the docker-compose.yml file.

Set the jwt.secret with a value you wish for the authentication keys. This secret is used by the system to generate a
authentication token that is delivered to the client's browser in a cookie. That authentication key is then used 
in subsequent communication exchange between the client's browser and the server.

Set the property uauthorbot.environment to a value that represents the environment for that server. It is could be DEV, TEST, 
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

7. Open Docker Desktop and validate the UAUTHORBOT is running. The two containers should be green. Watch
   carefully to ensure they are NOT constantly restarting after a few seconds. This means there is a problem with the
   configuration. If a container is restarting, stop it and check the /yourLocalDirectory/logs files.

8. Once the two containers are running, run the demo - open a web browser to http://YOURSERVERURL:8080/ubot and login.
   If the database has been initialized, the initial(/default) username is 'admin' and password is 'secret123'.
   If the database has not been initialized, then click on "Sign up" and enter the username and password of your choice 
   and mark the user as Admin. Only administrator users can create other users. After the first user is created the 
   Sign up option will no longer allow future sign ups.

   <img src="images/signup.png" alt="UAUTHORBOT initial user sign up"/>
