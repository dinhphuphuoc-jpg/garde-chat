#!/bin/bash

date

# stop running container
docker container stop uauthorbot-webapp

# remove the container anticipating rebuild
docker container rm uauthorbot-webapp

# Remove image of the container
docker image rm uauthorbot/uauthorbot-webapp

# Rebuild the image of the container using Dockerfile
docker buildx build --platform linux/amd64 -t uauthorbot/uauthorbot-webapp .