#!/bin/bash

# create a network for the project
docker network create uauthorbotNetwork

# stop running container
docker container stop uauthorbot-db

# remove the container anticpating rebuild
docker container rm uauthorbot-db

# Remove image of the container
docker image rm uauthorbot/uauthorbot-db

# Rebuild the image of the container using Dockerfile
docker build -t uauthorbot/uauthorbot-db .

